package com.alaazarifa.chatmuzztest.domain.repository

import com.alaazarifa.chatmuzztest.domain.model.Message
import com.alaazarifa.chatmuzztest.domain.model.User
import kotlinx.coroutines.flow.Flow

interface MessageRepository {

    suspend fun sendMessage(
        senderID: Int,
        receiverID: Int,
        content: String,
    ): Long

    fun getChatConversation(userID1: Int, userID2: Int): Flow<List<Message>>

    suspend fun markMessagesAsRead(senderID: Int, receiverID: Int)

    suspend fun getUserById(id: Int): User?

}