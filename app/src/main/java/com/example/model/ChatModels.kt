package com.example.model

import androidx.compose.runtime.Immutable
import java.util.UUID

enum class MessageSender {
    USER,
    ASSISTANT,
}

enum class VoiceLanguage(val localeTag: String, val labelResName: String) {
    HINDI("hi-IN", "हिंदी"),
    ENGLISH_INDIA("en-IN", "EN-IN"),
}

@Immutable
data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val sender: MessageSender,
    val content: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val isStreaming: Boolean = false,
    val isSampleResponse: Boolean = false,
)

@Immutable
data class ChatUiState(
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val isGenerating: Boolean = false,
    val isListening: Boolean = false,
    val voiceLanguage: VoiceLanguage = VoiceLanguage.HINDI,
    val partialVoiceText: String = "",
    val showPreviewNotice: Boolean = true,
    val copiedMessageId: String? = null,
    val errorMessage: String? = null,
)
