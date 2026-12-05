package com.example.tintvision.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tintvision.data.repository.AiAssistantRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ChatMessage(val sender: String, val text: String, val isThinking: Boolean = false)

class AiAssistantViewModel(
    private val repository: AiAssistantRepository = AiAssistantRepository()
) : ViewModel() {

    private val _messages = MutableStateFlow<List<ChatMessage>>(
        listOf(
            ChatMessage("AI", "Hello! I am your TintCheck AI Advisor. Ask me anything about window tinting laws, VLT levels, ceramic films, or UV/IR protection!")
        )
    )
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isThinking = MutableStateFlow(false)
    val isThinking: StateFlow<Boolean> = _isThinking.asStateFlow()

    fun sendMessage(userText: String) {
        val trimmed = userText.trim()
        if (trimmed.isBlank()) return

        val userMessage = ChatMessage("User", trimmed)
        val thinkingMessage = ChatMessage("AI", "Thinking...", isThinking = true)

        _messages.value = _messages.value + userMessage + thinkingMessage
        _isThinking.value = true

        viewModelScope.launch {
            val response = repository.generateResponse(trimmed)

            _messages.value = _messages.value.filterNot { it.isThinking } + ChatMessage("AI", response)
            _isThinking.value = false
        }
    }
}
