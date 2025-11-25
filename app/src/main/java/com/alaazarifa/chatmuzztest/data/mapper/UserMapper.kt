package com.alaazarifa.chatmuzztest.data.mapper

import com.alaazarifa.chatmuzztest.data.local.entity.UserEntity
import com.alaazarifa.chatmuzztest.domain.model.User

fun UserEntity.toDomain(): User {
    return User(
        id = this.id,
        name = this.name,
    )
}

fun User.toEntity(): UserEntity {
    return UserEntity(
        id = this.id,
        name = this.name,
    )
}