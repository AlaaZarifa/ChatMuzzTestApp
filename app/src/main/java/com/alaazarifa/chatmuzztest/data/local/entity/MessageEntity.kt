package com.alaazarifa.chatmuzztest.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val timestamp: Long,
    val senderID: Int,
    val receiverID: Int,
    val content: String,
    val isRead: Boolean = false
)
