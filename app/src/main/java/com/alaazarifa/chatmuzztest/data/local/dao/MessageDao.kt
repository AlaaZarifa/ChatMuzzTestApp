package com.alaazarifa.chatmuzztest.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.alaazarifa.chatmuzztest.data.local.entity.MessageEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MessageDao {

    @Insert
    suspend fun insertMessage(message: MessageEntity): Long

    // Fetches all messages exchanged between these two users (bidirectional)
    @Query(
        """
        SELECT * FROM messages
        WHERE (senderID = :userID1 AND receiverID = :userID2)
        OR    (senderID = :userID2 AND receiverID = :userID1)
        ORDER BY timestamp ASC
        """
    )
    fun getChatConversation(userID1: Int, userID2: Int): Flow<List<MessageEntity>>

    @Query(
        """
        UPDATE messages 
        SET isRead = 1 
        WHERE senderId = :senderId 
        AND receiverId = :receiverId 
        AND isRead = 0
    """
    )
    suspend fun markMessagesAsRead(senderId: Int, receiverId: Int)

}