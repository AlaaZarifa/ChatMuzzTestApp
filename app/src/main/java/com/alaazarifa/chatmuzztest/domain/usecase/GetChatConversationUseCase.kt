package com.alaazarifa.chatmuzztest.domain.usecase

import com.alaazarifa.chatmuzztest.domain.model.Message
import com.alaazarifa.chatmuzztest.domain.repository.MessageRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject


class GetChatConversationUseCase @Inject constructor(
    private val repository: MessageRepository,
) {
    operator fun invoke(userID1: Int, userID2: Int): Flow<List<Message>> {
        return repository.getChatConversation(userID1, userID2)
    }
}