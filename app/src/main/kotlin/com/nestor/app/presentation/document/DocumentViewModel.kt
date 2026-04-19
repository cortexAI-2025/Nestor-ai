package com.nestor.app.presentation.document

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nestor.app.domain.model.DocumentType
import com.nestor.app.domain.model.GeneratedDocument
import com.nestor.app.domain.usecase.GenerateDocumentUseCase
import com.nestor.app.domain.repository.DocumentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DocumentFormState(
    val documentType: DocumentType = DocumentType.COMPLAINT,
    val senderName: String = "",
    val recipientName: String = "",
    val subject: String = "",
    val details: String = "",
    val generatedContent: String = "",
    val isGenerating: Boolean = false,
    val showPreview: Boolean = false,
    val isSaved: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class DocumentViewModel @Inject constructor(
    private val generateDocumentUseCase: GenerateDocumentUseCase,
    private val documentRepository: DocumentRepository,
) : ViewModel() {

    private val _formState = MutableStateFlow(DocumentFormState())
    val formState: StateFlow<DocumentFormState> = _formState.asStateFlow()

    val savedDocuments = documentRepository.getSavedDocuments()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun onTypeSelected(type: DocumentType) = _formState.update { it.copy(documentType = type) }
    fun onSenderNameChanged(v: String) = _formState.update { it.copy(senderName = v) }
    fun onRecipientNameChanged(v: String) = _formState.update { it.copy(recipientName = v) }
    fun onSubjectChanged(v: String) = _formState.update { it.copy(subject = v) }
    fun onDetailsChanged(v: String) = _formState.update { it.copy(details = v) }

    fun generateDocument() {
        val state = _formState.value
        if (state.senderName.isBlank() || state.subject.isBlank()) {
            _formState.update { it.copy(error = "Please fill in all required fields") }
            return
        }
        _formState.update { it.copy(isGenerating = true, generatedContent = "", error = null, isSaved = false) }

        viewModelScope.launch {
            try {
                generateDocumentUseCase(
                    type = state.documentType,
                    senderName = state.senderName,
                    recipientName = state.recipientName,
                    subject = state.subject,
                    details = state.details,
                ).collect { partial ->
                    _formState.update { it.copy(generatedContent = partial, showPreview = true) }
                }
            } catch (e: Exception) {
                _formState.update { it.copy(error = "Generation failed. Please try again.") }
            } finally {
                _formState.update { it.copy(isGenerating = false) }
            }
        }
    }

    fun saveDocument() {
        val state = _formState.value
        if (state.generatedContent.isBlank()) return
        viewModelScope.launch {
            documentRepository.saveDocument(
                GeneratedDocument(
                    type = state.documentType,
                    recipientName = state.recipientName,
                    senderName = state.senderName,
                    subject = state.subject,
                    content = state.generatedContent,
                )
            )
            _formState.update { it.copy(isSaved = true) }
        }
    }

    fun resetForm() = _formState.update { DocumentFormState() }
    fun dismissError() = _formState.update { it.copy(error = null) }
}
