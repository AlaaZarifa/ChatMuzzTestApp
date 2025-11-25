package com.alaazarifa.chatmuzztest.ui.chat


import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.ime
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.rounded.ArrowBackIosNew
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.alaazarifa.chatmuzztest.R
import com.alaazarifa.chatmuzztest.domain.model.Message
import com.alaazarifa.chatmuzztest.ui.chat.components.MessageBubble
import com.alaazarifa.chatmuzztest.ui.chat.components.MessageInputBar
import com.alaazarifa.chatmuzztest.ui.chat.components.UserBottomNavigation
import com.alaazarifa.chatmuzztest.ui.theme.ActionBarIconColor
import com.alaazarifa.chatmuzztest.ui.theme.BackgroundColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    viewModel: ChatViewModel = hiltViewModel(),
) {

    val uiState by viewModel.uiState.collectAsState()
    val listState = rememberLazyListState()

    // Track keyboard visibility to hide/show bottom navigation tabs
    val imeInsets = WindowInsets.ime
    val density = LocalDensity.current
    val isKeyboardVisible = remember {
        derivedStateOf {
            imeInsets.getBottom(density) > 0
        }
    }.value

    Scaffold(
        topBar = {
            Surface(
                modifier = Modifier.shadow(
                    elevation = 4.dp,
                    spotColor = Color.Black.copy(alpha = 0.25f)
                )
            )
            {
                TopAppBar(
                    title = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Image(
                                painter = painterResource(
                                    id = if (uiState.otherUser?.name == "Mike") R.drawable.avatar_male else R.drawable.avatar_female
                                ),
                                contentDescription = uiState.otherUser?.name,
                                modifier = Modifier.size(32.dp)
                            )
                            Text(
                                text = uiState.otherUser?.name ?: "",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { /* No logic for now */ }) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowBackIosNew,
                                contentDescription = "Back",
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { /* No logic for now */ }) {
                            Icon(
                                imageVector = Icons.Default.MoreHoriz,
                                contentDescription = "More options",
                                tint = ActionBarIconColor
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface,
                        navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                        actionIconContentColor = MaterialTheme.colorScheme.onSurface,
                    ),
                    windowInsets = WindowInsets.statusBars,
                )
            }
        },
        bottomBar = {
            Column {
                MessageInputBar(
                    value = uiState.messageInput,
                    onValueChange = { viewModel.onMessageInputChange(it) },
                    onSendClick = { viewModel.sendMessage() }
                )

                // Hide tabs when keyboard is open
                if (!isKeyboardVisible && uiState.currentUser != null && uiState.otherUser != null) {
                    UserBottomNavigation(
                        users = listOf(
                            uiState.currentUser!!,
                            uiState.otherUser!!
                        ).sortedBy { it.id },
                        selectedUserID = uiState.currentUser?.id,
                        onUserSelected = { userID -> viewModel.switchUser(userID) }
                    )
                }

                // Pushes content up when keyboard opens
                Spacer(modifier = Modifier.windowInsetsBottomHeight(WindowInsets.ime))
            }
        },
    )
    { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .background(BackgroundColor)
        ) {
            // Animates the chat when switching between users
            AnimatedContent(
                targetState = uiState.currentUser?.id ?: 0,
                modifier = Modifier.fillMaxSize(),
                transitionSpec = {
                    // No animation on first load
                    if (initialState == 0) {
                        (EnterTransition.None).togetherWith(ExitTransition.None)
                    } else {
                        // Slide left/right based on user ID order
                        val direction = if (targetState > initialState) 1 else -1
                        slideInHorizontally(
                            animationSpec = spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessLow
                            ),
                            initialOffsetX = { width -> width * direction }
                        ).togetherWith(
                            slideOutHorizontally(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessLow
                                ),
                                targetOffsetX = { width -> -width * direction }
                            )
                        )
                    }
                },
                label = "chatTransition"
            ) { currentUserId ->
                ChatContent(
                    currentUserId = currentUserId,
                    conversations = uiState.conversations,
                    isKeyboardVisible = isKeyboardVisible,
                    listState = listState
                )
            }
        }
    }
}

// Displays the chat messages list with loading and empty states
@Composable
private fun ChatContent(
    currentUserId: Int,
    conversations: Map<Int, List<Message>>,
    isKeyboardVisible: Boolean,
    listState: androidx.compose.foundation.lazy.LazyListState
) {
    // Get cached messages for this user
    // null = still loading, emptyList = no messages, list with items = show messages
    val messages = conversations[currentUserId]

    Box(
        modifier = Modifier.fillMaxSize()
    ) {
        when {
            messages == null -> {
                Text(
                    text = "Loading...",
                    modifier = Modifier.align(Alignment.Center),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.Bold
                    ),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.3f)
                )
            }

            messages.isEmpty() -> {
                Text(
                    text = "No messages here yet",
                    modifier = Modifier.align(Alignment.Center),
                    color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f)
                )
            }

            else -> {
                // Database returns messages oldest-first, but we need newest-first
                val reversedMessages = messages.reversed()

                // Auto-scroll to latest message when keyboard opens or new message arrives
                LaunchedEffect(isKeyboardVisible, messages.size) {
                    if (messages.isNotEmpty()) {
                        listState.animateScrollToItem(0)
                    }
                }

                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    reverseLayout = true, // Chat UI: display messages from bottom to top
                    contentPadding = PaddingValues(
                        horizontal = 10.dp,
                        vertical = 14.dp
                    ),
                ) {

                    itemsIndexed(
                        items = reversedMessages,
                        key = { _, message -> message.id }
                    ) { index, message ->
                        val previousMessage = reversedMessages.getOrNull(index + 1)
                        val isFirstMessage = index == reversedMessages.lastIndex

                        Column {
                            // Show time header if first message or 1+ hour gap from previous message
                            if (isFirstMessage || shouldShowTimeHeader(message, previousMessage)) {
                                TimeHeader(timestamp = message.timestamp)
                            }

                            MessageBubble(
                                message = message,
                                isSentByCurrentUser = message.senderID == currentUserId,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = getMessageSpacing(message, previousMessage).dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// Time header that shows day and time between message groups
@Composable
private fun TimeHeader(timestamp: Long) {
    val dayFormat = SimpleDateFormat("EEEE", Locale.ENGLISH)
    val timeFormat = SimpleDateFormat("HH:mm", Locale.ENGLISH)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = dayFormat.format(Date(timestamp)),
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Black
            ),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
        Text(
            text = " ${timeFormat.format(Date(timestamp))}",
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.Medium
            ),
            color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.6f)
        )
    }
}

private const val ONE_HOUR_MILLIS = 60 * 60 * 1000L
private const val TWENTY_SECONDS_MILLIS = 20 * 1000L

// Check if we should show a time header before this message (1+ hour gap)
private fun shouldShowTimeHeader(message: Message, previousMessage: Message?): Boolean {
    if (previousMessage == null) return false
    return message.timestamp - previousMessage.timestamp >= ONE_HOUR_MILLIS
}

// Calculate spacing between messages based on sender and time gap
private fun getMessageSpacing(message: Message, previousMessage: Message?): Int {
    if (previousMessage == null) return 0

    val isSameSender = previousMessage.senderID == message.senderID
    val isWithin20Seconds = message.timestamp - previousMessage.timestamp <= TWENTY_SECONDS_MILLIS

    return if (isSameSender && isWithin20Seconds) 4 else 12
}

