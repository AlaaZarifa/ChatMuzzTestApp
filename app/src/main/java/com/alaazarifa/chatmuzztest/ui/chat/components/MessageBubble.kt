package com.alaazarifa.chatmuzztest.ui.chat.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.alaazarifa.chatmuzztest.R
import com.alaazarifa.chatmuzztest.domain.model.Message
import com.alaazarifa.chatmuzztest.ui.theme.ChatMuzzTestAlaaTheme
import com.alaazarifa.chatmuzztest.ui.theme.ReadIndicatorColor
import com.alaazarifa.chatmuzztest.ui.theme.TextSecondary
import com.alaazarifa.chatmuzztest.ui.theme.UnreadIndicatorColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MessageBubble(
    message: Message,
    isSentByCurrentUser: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = if (isSentByCurrentUser) Arrangement.End else Arrangement.Start,
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .background(
                    color = if (isSentByCurrentUser) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceVariant
                    },
                    shape = RoundedCornerShape(
                        topStart = 14.dp,
                        topEnd = 14.dp,
                        bottomStart = if (isSentByCurrentUser) 14.dp else 0.dp,
                        bottomEnd = if (isSentByCurrentUser) 0.dp else 14.dp,
                    )
                )
                .padding(
                    start = 12.dp,
                    end = 12.dp,
                    top = 8.dp,
                    bottom = if (isSentByCurrentUser) 0.dp else 8.dp
                )
        ) {
            Column {
                Text(
                    text = message.content,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (isSentByCurrentUser) Color.White else Color.Black,
                )

                Row(
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 0.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {

                    if (isSentByCurrentUser) {
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = if (message.isRead) "Read" else "Sent",
                            tint = if (message.isRead) ReadIndicatorColor else UnreadIndicatorColor,
                            modifier = Modifier
                                .padding(start = 2.dp)
                                .size(14.dp)
                                .offset(x = 6.dp, y = -3.5.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun formatTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("HH:mm", Locale.ENGLISH)
    return sdf.format(Date(timestamp))
}

@Preview
@Composable
fun MessageBubblePreview() {
    val message = Message(
        id = 1,
        senderID = 1,
        receiverID = 2,
        content = "Hello, how are you?",
        timestamp = System.currentTimeMillis(),
        isRead = false
    )
    ChatMuzzTestAlaaTheme {
        MessageBubble(
            message = message, isSentByCurrentUser = false
        )
    }
}
