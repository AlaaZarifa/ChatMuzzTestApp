package com.alaazarifa.chatmuzztest.ui.chat

import com.alaazarifa.chatmuzztest.domain.model.Message
import com.alaazarifa.chatmuzztest.domain.model.User

data class ChatUiState(
    val currentUser: User? = null,
    val otherUser: User? = null,
    val conversations: Map<Int, List<Message>> = emptyMap(),
    val messageInput: String = "",
    val isLoading: Boolean = true,
    val error: String? = null,
)