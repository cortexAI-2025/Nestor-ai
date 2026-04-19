package com.nestor.app.data.repository

import com.nestor.app.data.remote.api.AiService
import com.nestor.app.domain.model.ChatMessage
import com.nestor.app.domain.model.MessageRole
import com.nestor.app.domain.repository.ChatRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.update
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ChatRepositoryImpl @Inject constructor(
    private val aiService: AiService,
) : ChatRepository {

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())

    override fun getMessages(): Flow<List<ChatMessage>> = _messages.asStateFlow()

    override suspend fun sendMessage(userMessage: String): Flow<String> {
        appendMessage(
            ChatMessage(
                id = UUID.randomUUID().toString(),
                content = userMessage,
                role = MessageRole.USER,
            )
        )

        val assistantId = UUID.randomUUID().toString()
        appendMessage(
            ChatMessage(
                id = assistantId,
                content = "",
                role = MessageRole.ASSISTANT,
                isStreaming = true,
            )
        )

        return flow {
            aiService.sendMessage(userMessage).collect { partialText ->
                updateAssistantMessage(assistantId, partialText, isStreaming = true)
                emit(partialText)
            }
            updateAssistantMessage(
                assistantId,
                _messages.value.find { it.id == assistantId }?.content ?: "",
                isStreaming = false,
            )
        }
    }

    override suspend fun clearHistory() = _messages.update { emptyList() }

    private fun appendMessage(message: ChatMessage) =
        _messages.update { it + message }

    private fun updateAssistantMessage(id: String, content: String, isStreaming: Boolean) =
        _messages.update { messages ->
            messages.map { if (it.id == id) it.copy(content = content, isStreaming = isStreaming) else it }
        }
}
