package com.nestor.app.data.remote.api

import kotlinx.coroutines.flow.Flow

interface AiService {
    suspend fun sendMessage(message: String): Flow<String>
    suspend fun generateDocument(prompt: String): Flow<String>
}
