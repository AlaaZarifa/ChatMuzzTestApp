package com.alaazarifa.chatmuzztest.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.alaazarifa.chatmuzztest.data.local.ChatDatabase
import com.alaazarifa.chatmuzztest.data.local.dao.MessageDao
import com.alaazarifa.chatmuzztest.data.local.dao.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideChatDatabase(@ApplicationContext context: Context): ChatDatabase {
        return Room.databaseBuilder(
            context,
            ChatDatabase::class.java,
            "chat_database"
        )
            .addCallback(object : RoomDatabase.Callback() {
                override fun onCreate(db: SupportSQLiteDatabase) {
                    super.onCreate(db)
                    // Using raw SQL to insert initial users.
                    // Since the database is still being built, we can't access the DAOs yet without causing dependency loops.
                    db.execSQL("INSERT INTO users (id, name) VALUES (1, 'Mike')")
                    db.execSQL("INSERT INTO users (id, name) VALUES (2, 'Sarah')")
                }
            })
            .build()
    }

    @Provides
    @Singleton
    fun provideMessageDao(database: ChatDatabase): MessageDao {
        return database.messageDao()
    }

    @Provides
    @Singleton
    fun provideUserDao(database: ChatDatabase): UserDao {
        return database.userDao()
    }

}
