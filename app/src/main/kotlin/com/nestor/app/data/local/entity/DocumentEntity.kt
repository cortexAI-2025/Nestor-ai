package com.nestor.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.nestor.app.domain.model.DocumentType
import com.nestor.app.domain.model.GeneratedDocument
import java.time.Instant

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val type: String,
    val recipientName: String,
    val senderName: String,
    val subject: String,
    val content: String,
    val createdAt: Long,
) {
    fun toDomain() = GeneratedDocument(
        id = id,
        type = DocumentType.valueOf(type),
        recipientName = recipientName,
        senderName = senderName,
        subject = subject,
        content = content,
        createdAt = Instant.ofEpochMilli(createdAt),
    )
}

fun GeneratedDocument.toEntity() = DocumentEntity(
    id = id,
    type = type.name,
    recipientName = recipientName,
    senderName = senderName,
    subject = subject,
    content = content,
    createdAt = createdAt.toEpochMilli(),
)
