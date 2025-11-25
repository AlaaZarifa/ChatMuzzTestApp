package com.alaazarifa.chatmuzztest.domain.usecase

import com.alaazarifa.chatmuzztest.domain.model.User
import com.alaazarifa.chatmuzztest.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

/**
 * Use case to get the two specific users (Mike and Sara) needed for the
 * feature that lets us switch between them in the UI.
 *
 * * NOTE: We're using hardcoded IDs (1 and 2) here. This is a practical fix
 * because the assignment requires a simple, fixed setup (no login).
 * This still lets the ViewModel talk to a Use Case, keeping our architecture clean.
 */
class GetAllUsersUseCase @Inject constructor(
    private val repository: MessageRepository,
) {
    operator fun invoke(): Flow<List<User>> = flow {
        val mike = repository.getUserById(1)
        val sarah = repository.getUserById(2)
        emit(listOfNotNull(mike, sarah))
    }
}