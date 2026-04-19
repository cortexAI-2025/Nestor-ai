package com.nestor.app.domain.usecase

import com.nestor.app.domain.model.DocumentType
import com.nestor.app.domain.repository.DocumentRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GenerateDocumentUseCase @Inject constructor(
    private val documentRepository: DocumentRepository,
) {
    suspend operator fun invoke(
        type: DocumentType,
        senderName: String,
        recipientName: String,
        subject: String,
        details: String,
    ): Flow<String> = documentRepository.generateDocument(
        type = type,
        senderName = senderName,
        recipientName = recipientName,
        subject = subject,
        details = details,
    )
}
