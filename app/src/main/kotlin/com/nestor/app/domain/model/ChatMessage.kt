package com.nestor.app.domain.model

import java.time.Instant

data class ChatMessage(
    val id: String,
    val content: String,
    val role: MessageRole,
    val timestamp: Instant = Instant.now(),
    val isStreaming: Boolean = false,
)

enum class MessageRole { USER, ASSISTANT }
