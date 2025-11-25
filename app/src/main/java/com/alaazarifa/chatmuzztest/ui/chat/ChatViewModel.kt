package com.alaazarifa.chatmuzztest.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.alaazarifa.chatmuzztest.domain.model.User
import com.alaazarifa.chatmuzztest.domain.usecase.GetAllUsersUseCase
import com.alaazarifa.chatmuzztest.domain.usecase.GetChatConversationUseCase
import com.alaazarifa.chatmuzztest.domain.usecase.MarkMessagesAsReadUseCase
import com.alaazarifa.chatmuzztest.domain.usecase.SendMessageUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val getChatConversationUseCase: GetChatConversationUseCase,
    private val sendMessageUseCase: SendMessageUseCase,
    private val markMessagesAsReadUseCase: MarkMessagesAsReadUseCase,
    private val getAllUsersUseCase: GetAllUsersUseCase,
    ) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var allUsers: List<User> = emptyList()

    init {
        loadUsers()
    }

    private fun loadUsers() {
        viewModelScope.launch {
            getAllUsersUseCase()
                .catch { e ->
                    _uiState.update { it.copy(error = e.message, isLoading = false) }
                }
                .collectLatest { users ->
                    allUsers = users
                    if (users.isNotEmpty()) {
                        // Start with first user (Mike)
                        switchUser(users[0].id)
                    }
                }
        }
    }

    fun switchUser(userID: Int) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val currentUser = allUsers.find { it.id == userID }
            val otherUser = allUsers.find { it.id != userID }

            if (currentUser != null && otherUser != null) {
                _uiState.update {
                    it.copy(
                        currentUser = currentUser,
                        otherUser = otherUser,
                        isLoading = false,
                    )
                }

                // Mark messages from other user as read
                markMessagesAsReadUseCase(senderID = otherUser.id, receiverID = currentUser.id)

                // Load conversation
                loadConversation(currentUser.id, otherUser.id)
            }
        }
    }

    private fun loadConversation(userID1: Int, userID2: Int) {
        viewModelScope.launch {
            getChatConversationUseCase(userID1, userID2)
                .catch { e ->
                    _uiState.update { it.copy(error = e.message) }
                }
                .collectLatest { messages ->
                    _uiState.update { it.copy(messages = messages) }
                }
        }
    }

    fun onMessageInputChange(input: String) {
        _uiState.update { it.copy(messageInput = input) }
    }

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