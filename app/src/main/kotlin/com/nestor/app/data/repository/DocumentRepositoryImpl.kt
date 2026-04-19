package com.nestor.app.data.repository

import com.nestor.app.data.local.dao.DocumentDao
import com.nestor.app.data.local.entity.toEntity
import com.nestor.app.data.remote.api.AiService
import com.nestor.app.domain.model.DocumentType
import com.nestor.app.domain.model.GeneratedDocument
import com.nestor.app.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DocumentRepositoryImpl @Inject constructor(
    private val documentDao: DocumentDao,
    private val aiService: AiService,
) : DocumentRepository {

    override fun getSavedDocuments(): Flow<List<GeneratedDocument>> =
        documentDao.getAllDocuments().map { list -> list.map { it.toDomain() } }

    override suspend fun generateDocument(
        type: DocumentType,
        senderName: String,
        recipientName: String,
        subject: String,
        details: String,
    ): Flow<String> {
        val prompt = buildPrompt(type, senderName, recipientName, subject, details)
        return aiService.generateDocument(prompt)
    }

    override suspend fun saveDocument(document: GeneratedDocument) {
        documentDao.insertDocument(document.toEntity())
    }

    override suspend fun deleteDocument(id: Long) =
        documentDao.deleteDocument(id)

    private fun buildPrompt(
        type: DocumentType,
        senderName: String,
        recipientName: String,
        subject: String,
        details: String,
    ) = "Type: ${type.label}\nFrom: $senderName\nTo: $recipientName\nSubject: $subject\nDetails: $details"
}
