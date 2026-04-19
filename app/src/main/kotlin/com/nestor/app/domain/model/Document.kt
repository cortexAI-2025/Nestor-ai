package com.nestor.app.domain.model

import java.time.Instant

data class GeneratedDocument(
    val id: Long = 0,
    val type: DocumentType,
    val recipientName: String,
    val senderName: String,
    val subject: String,
    val content: String,
    val createdAt: Instant = Instant.now(),
)

enum class DocumentType(val label: String, val description: String) {
    COMPLAINT("Complaint", "Formal complaint letter"),
    REQUEST("Request", "Official request letter"),
    CANCELLATION("Cancellation", "Service cancellation notice"),
    APPEAL("Appeal", "Administrative appeal"),
    INQUIRY("Inquiry", "Information inquiry letter"),
}
