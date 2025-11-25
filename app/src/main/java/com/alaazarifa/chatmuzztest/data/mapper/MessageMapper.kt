package com.alaazarifa.chatmuzztest.data.mapper

import com.alaazarifa.chatmuzztest.data.local.entity.MessageEntity
import com.alaazarifa.chatmuzztest.domain.model.Message

fun MessageEntity.toDomain(): Message {
    return Message(
        id = this.id,
        senderID = this.senderID,
        receiverID = this.receiverID,
        content = this.content,
        timestamp = this.timestamp,
        isRead = this.isRead,
    )
}

fun Message.toEntity(): MessageEntity {
    return MessageEntity(
        id = this.id,
        timestamp = this.timestamp,
        senderID = this.senderID,
        receiverID = this.receiverID,
        content = this.content,
        isRead = this.isRead,
    )
}