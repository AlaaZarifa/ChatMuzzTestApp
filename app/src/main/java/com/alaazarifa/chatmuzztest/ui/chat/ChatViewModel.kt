package com.alaazarifa.chatmuzztest.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alaazarifa.chatmuzztest.domain.model.User
import com.alaazarifa.chatmuzztest.domain.usecase.GetAllUsersUseCase
import com.alaazarifa.chatmuzztest.domain.usecase.GetChatConversationUseCase
import com.alaazarifa.chatmuzztest.domain.usecase.MarkMessagesAsReadUseCase
import com.alaazarifa.chatmuzztest.domain.usecase.SendMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
open class ChatViewModel @Inject constructor(
    private val getChatConversationUseCase: GetChatConversationUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val markMessagesAsReadUseCase: MarkMessagesAsReadUseCase,
    private val getAllUsersUseCase: GetAllUsersUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var allUsers: List<User> = emptyList()

    // Keeps track of the current conversation loading job so we can cancel it when switching users
    private var conversationJob: Job? = null

    init {
        loadUsers()
    }

    // Loads all users from the database and automatically switches to the first user
    private fun loadUsers() {
        viewModelScope.launch {
            getAllUsersUseCase()
                .catch { e ->
                    _uiState.update { it.copy(error = e.message, isLoading = false) }
                }
                .collectLatest { users ->
                    allUsers = users
                    if (users.isNotEmpty()) {
                        switchUser(users[0].id)
                    } else {
                        _uiState.update { it.copy(isLoading = false) }
                    }
                }
        }
    }

    // Switches the chat to a different user and loads their conversation
    fun switchUser(userID: Int) {
        val currentUser = allUsers.find { it.id == userID }
        val otherUser = allUsers.find { it.id != userID }

        if (currentUser != null && otherUser != null) {
            _uiState.update {
                it.copy(
                    currentUser = currentUser,
                    otherUser = otherUser,
                    isLoading = false
                )
            }

            viewModelScope.launch {
                markMessagesAsReadUseCase(senderID = otherUser.id, receiverID = currentUser.id)
            }

            loadConversation(currentUser.id, otherUser.id)
        }
    }

    // Loads the conversation between two users and keeps listening for new messages
    private fun loadConversation(currentUserId: Int, otherUserId: Int) {
        // Cancel the previous conversation loading to avoid conflicts
        conversationJob?.cancel()

        conversationJob = viewModelScope.launch {
            getChatConversationUseCase(currentUserId, otherUserId)
                .catch { e ->
                    _uiState.update { it.copy(error = e.message) }
                }
                .collectLatest { messages ->
                    _uiState.update { state ->
                        val newMap = state.conversations.toMutableMap()
                        newMap[currentUserId] = messages
                        state.copy(conversations = newMap)
                    }
                }
        }
    }

    // Updates the message input field as the user types
    fun onMessageInputChange(input: String) {
        _uiState.update { it.copy(messageInput = input) }
    }

    // Sends the current message to the other user
    fun sendMessage() {
        val state = _uiState.value
        val currentUser = state.currentUser ?: return
        val otherUser = state.otherUser ?: return
        val content = state.messageInput.trim()

        if (content.isEmpty()) return

        viewModelScope.launch {
            sendMessageUseCase(
                senderID = currentUser.id,
                receiverID = otherUser.id,
                content = content,
            ).onSuccess {
                _uiState.update { it.copy(messageInput = "") }
            }.onFailure { e ->
                _uiState.update { it.copy(error = e.message) }
            }
        }
    }

}