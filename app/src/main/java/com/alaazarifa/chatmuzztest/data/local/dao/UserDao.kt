package com.alaazarifa.chatmuzztest.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import com.alaazarifa.chatmuzztest.data.local.entity.UserEntity

@Dao
interface UserDao {

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Int): UserEntity?

}