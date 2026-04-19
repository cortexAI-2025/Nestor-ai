package com.nestor.app.domain.usecase

import com.nestor.app.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SendChatMessageUseCase @Inject constructor(
    private val chatRepository: ChatRepository,
) {
    suspend operator fun invoke(message: String): Flow<String> =
        chatRepository.sendMessage(message)
}
