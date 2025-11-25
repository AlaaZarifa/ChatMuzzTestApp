package com.alaazarifa.chatmuzztest.data.local.dao

import androidx.room.Insert
import androidx.room.Query
import com.alaazarifa.chatmuzztest.data.local.entity.MessageEntity

interface MessageDao {

    @Insert
    suspend fun insertMessage(message: MessageEntity): Long

    @Query("""
        SELECT * FROM messages
        WHERE (senderID = :userID1 AND receiverID = :userID2)
        OR    (senderID = :userID2 AND receiverID = :userID1)
        ORDER BY timestamp ASC
        """)
    suspend fun getChatConversation(userID1: Int, userID2: Int): List<MessageEntity>

    @Query("""
        UPDATE messages 
        SET isRead = 1 
        WHERE senderId = :senderId 
        AND receiverId = :receiverId 
        AND isRead = 0
    """)
    suspend fun markMessagesAsRead(senderId: Int, receiverId: Int)

}