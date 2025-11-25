package com.alaazarifa.chatmuzztest.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.alaazarifa.chatmuzztest.data.local.dao.MessageDao
import com.alaazarifa.chatmuzztest.data.local.dao.UserDao
import com.alaazarifa.chatmuzztest.data.local.entity.MessageEntity
import com.alaazarifa.chatmuzztest.data.local.entity.UserEntity

@Database(
    entities = [UserEntity::class, MessageEntity::class],
    version = 1,
    exportSchema = false
)
abstract class ChatDatabase : RoomDatabase() {
    abstract fun messageDao(): MessageDao
    abstract fun userDao(): UserDao
}


