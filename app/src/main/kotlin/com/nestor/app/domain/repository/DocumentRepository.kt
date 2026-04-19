package com.nestor.app.domain.repository

import com.nestor.app.domain.model.DocumentType
import com.nestor.app.domain.model.GeneratedDocument
import kotlinx.coroutines.flow.Flow

interface DocumentRepository {
    fun getSavedDocuments(): Flow<List<GeneratedDocument>>
    suspend fun generateDocument(
        type: DocumentType,
        senderName: String,
        recipientName: String,
        subject: String,
        details: String,
    ): Flow<String>
    suspend fun saveDocument(document: GeneratedDocument)
    suspend fun deleteDocument(id: Long)
}
