package com.alaazarifa.chatmuzztest.data.repository

import com.alaazarifa.chatmuzztest.data.local.dao.MessageDao
import com.alaazarifa.chatmuzztest.data.local.dao.UserDao
import com.alaazarifa.chatmuzztest.data.local.entity.MessageEntity
import com.alaazarifa.chatmuzztest.data.mapper.toDomain
import com.alaazarifa.chatmuzztest.domain.model.Message
import com.alaazarifa.chatmuzztest.domain.model.User
import com.alaazarifa.chatmuzztest.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MessageRepositoryImpl @Inject constructor(
    private val messageDao: MessageDao,
    private val userDao: UserDao,
) : MessageRepository {

    override suspend fun sendMessage(
        senderID: Int,
        receiverID: Int,
        content: String,
    ): Long {
        val message = MessageEntity(
            senderID = senderID,
            receiverID = receiverID,
            content = content,
            timestamp = System.currentTimeMillis(),
            isRead = false, // New messages are unread until receiver opens chat
        )
        return messageDao.insertMessage(message)
    }

    override fun getChatConversation(userID1: Int, userID2: Int): Flow<List<Message>> {
        return messageDao.getChatConversation(userID1, userID2)
            .map { entities -> entities.map { it.toDomain() } }
    }

    override suspend fun markMessagesAsRead(senderID: Int, receiverID: Int) {
        messageDao.markMessagesAsRead(senderID, receiverID)
    }

    override suspend fun getUserById(id: Int): User? {
        return userDao.getUserById(id)?.toDomain()
    }

}