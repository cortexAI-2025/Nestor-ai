package com.nestor.app.data.remote.api

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject

class MockAiService @Inject constructor() : AiService {

    override suspend fun sendMessage(message: String): Flow<String> = flow {
        val response = buildAiResponse(message)
        val words = response.split(" ")
        val buffer = StringBuilder()
        for (word in words) {
            buffer.append(word).append(" ")
            emit(buffer.toString())
            delay(40L)
        }
    }

    override suspend fun generateDocument(prompt: String): Flow<String> = flow {
        val document = buildDocumentResponse(prompt)
        val chunks = document.chunked(8)
        val buffer = StringBuilder()
        for (chunk in chunks) {
            buffer.append(chunk)
            emit(buffer.toString())
            delay(30L)
        }
    }

    private fun buildAiResponse(message: String): String {
        val lower = message.lowercase()
        return when {
            lower.contains("budget") || lower.contains("expense") || lower.contains("money") ->
                "I can help you manage your finances effectively. " +
                "A good starting point is the 50/30/20 rule: allocate 50% of your income to needs, " +
                "30% to wants, and 20% to savings. Would you like me to help you track your expenses " +
                "or create a personalized budget plan?"

            lower.contains("document") || lower.contains("letter") || lower.contains("complaint") ->
                "I can help you draft professional documents. " +
                "Head to the Document Generator to create a complaint, request, or cancellation letter. " +
                "I'll generate a well-structured, formal document based on your details."

            lower.contains("organize") || lower.contains("schedule") || lower.contains("task") ->
                "Staying organized is key to managing daily life efficiently. " +
                "I recommend starting each morning with a 3-item priority list. " +
                "Focus on the most impactful task first — this is known as 'eating the frog'. " +
                "Would you like tips on a specific area of organization?"

            lower.contains("hello") || lower.contains("hi") || lower.contains("hey") ->
                "Hello! I'm Nestor, your personal household assistant. " +
                "I'm here to help you with budgeting, administrative tasks, document generation, " +
                "and daily organization. What can I help you with today?"

            else ->
                "That's a great question. As your household assistant, I'm here to help you " +
                "navigate the complexities of daily life — from managing budgets and drafting " +
                "official documents to organizing your schedule. Could you provide more details " +
                "so I can give you a more tailored response?"
        }
    }

    private fun buildDocumentResponse(prompt: String): String {
        return """Dear Sir/Madam,

I am writing to you regarding the matter described below.

$prompt

I kindly request that you review this matter at your earliest convenience and provide a written response within 14 business days.

I remain available for any further information or clarification you may require.

Yours faithfully,

[Your Name]
[Your Address]
[Date]"""
    }
}
