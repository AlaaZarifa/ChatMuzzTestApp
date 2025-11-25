package com.alaazarifa.chatmuzztest.domain.usecase

import com.alaazarifa.chatmuzztest.domain.repository.MessageRepository
import javax.inject.Inject

class MarkMessagesAsReadUseCase @Inject constructor(
    private val repository: MessageRepository,
) {
    suspend operator fun invoke(senderID: Int, receiverID: Int) {
        repository.markMessagesAsRead(senderID, receiverID)
    }
}