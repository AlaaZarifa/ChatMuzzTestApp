package com.alaazarifa.chatmuzztest.domain.model

data class Message(
    val id: Long,
    val senderID: Int,
    val receiverID: Int,
    val content: String,
    val timestamp: Long,
    val isRead: Boolean,
)