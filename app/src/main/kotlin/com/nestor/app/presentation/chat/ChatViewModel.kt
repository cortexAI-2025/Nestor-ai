package com.nestor.app.presentation.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nestor.app.domain.model.ChatMessage
import com.nestor.app.domain.repository.ChatRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ChatUiState(
    val inputText: String = "",
    val isSending: Boolean = false,
    val error: String? = null,
)

@HiltViewModel
class ChatViewModel @Inject constructor(
    private val chatRepository: ChatRepository,
) : ViewModel() {

    val messages: StateFlow<List<ChatMessage>> = chatRepository.getMessages()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    fun onInputChanged(text: String) = _uiState.update { it.copy(inputText = text) }

    fun sendMessage() {
        val text = _uiState.value.inputText.trim()
        if (text.isBlank() || _uiState.value.isSending) return

        _uiState.update { it.copy(inputText = "", isSending = true, error = null) }

        viewModelScope.launch {
            try {
                chatRepository.sendMessage(text).collect { /* stream consumed by repository */ }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = "Failed to send message") }
            } finally {
                _uiState.update { it.copy(isSending = false) }
            }
        }
    }

    fun clearHistory() = viewModelScope.launch { chatRepository.clearHistory() }

    fun dismissError() = _uiState.update { it.copy(error = null) }
}
