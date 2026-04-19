package com.nestor.app.domain.repository

import com.nestor.app.domain.model.ChatMessage
import kotlinx.coroutines.flow.Flow

interface ChatRepository {
    fun getMessages(): Flow<List<ChatMessage>>
    suspend fun sendMessage(userMessage: String): Flow<String>
    suspend fun clearHistory()
}
