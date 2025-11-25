package com.alaazarifa.chatmuzztest.domain.usecase

import com.alaazarifa.chatmuzztest.domain.model.User
import com.alaazarifa.chatmuzztest.domain.repository.MessageRepository
import javax.inject.Inject

class GetUserByIdUseCase @Inject constructor(
    private val repository: MessageRepository,
) {
    suspend operator fun invoke(id: Int): Result<User?> {
        return runCatching {
            repository.getUserById(id)
        }
    }
}