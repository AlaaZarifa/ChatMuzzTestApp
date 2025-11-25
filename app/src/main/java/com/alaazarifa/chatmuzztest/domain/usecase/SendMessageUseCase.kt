package com.alaazarifa.chatmuzztest.domain.usecase

import com.alaazarifa.chatmuzztest.domain.repository.MessageRepository
import javax.inject.Inject

// Sends a message after validating content is not empty
class SendMessageUseCase @Inject constructor(
    private val repository: MessageRepository,
) {

    suspend operator fun invoke(
        senderID: Int,
        receiverID: Int,
        content: String,
    ): Result<Long> {

        if (content.isBlank()) {
            return Result.failure(IllegalArgumentException("Message cannot be empty"))
        }

        return runCatching {
            repository.sendMessage(senderID, receiverID, content)
        }

    }

}