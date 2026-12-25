package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AiRepository
import com.example.data.PlaceholderAiRepository
import com.example.model.ChatMessage
import com.example.model.ChatUiState
import com.example.model.MessageSender
import com.example.model.VoiceLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class ChatViewModel(
    private val aiRepository: AiRepository = PlaceholderAiRepository(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(ChatUiState())
    val uiState: StateFlow<ChatUiState> = _uiState.asStateFlow()

    private var activeGenerationJob: Job? = null
    private var copiedResetJob: Job? = null

    fun onInputChanged(value: String) {
        _uiState.update { it.copy(inputText = value, errorMessage = null) }
    }

    fun toggleVoiceLanguage() {
        _uiState.update { state ->
            val next = if (state.voiceLanguage == VoiceLanguage.HINDI) {
                VoiceLanguage.ENGLISH_INDIA
            } else {
                VoiceLanguage.HINDI
            }
            state.copy(voiceLanguage = next)
        }
    }

    fun onListeningStateChanged(listening: Boolean) {
        _uiState.update { state ->
            state.copy(
                isListening = listening,
                partialVoiceText = if (listening) "" else state.partialVoiceText,
            )
        }
    }

    fun onPartialVoiceResult(partial: String) {
        _uiState.update { it.copy(partialVoiceText = partial) }
    }

    fun onFinalVoiceResult(spokenText: String) {
        _uiState.update { state ->
            val merged = if (state.inputText.isBlank()) {
                spokenText
            } else {
                "${state.inputText.trimEnd()} $spokenText"
            }
            state.copy(
                inputText = merged,
                partialVoiceText = "",
                isListening = false,
            )
        }
    }

    fun sendMessage(overridePrompt: String? = null) {
        val text = (overridePrompt ?: _uiState.value.inputText).trim()
        if (text.isEmpty()) return

        stopGenerating()

        val userMessage = ChatMessage(
            sender = MessageSender.USER,
            content = text,
        )
        val assistantPlaceholder = ChatMessage(
            sender = MessageSender.ASSISTANT,
            content = "",
            isStreaming = true,
            isSampleResponse = aiRepository.isPlaceholderMode,
        )

        val historySnapshot = _uiState.value.messages
        _uiState.update { state ->
            state.copy(
                messages = state.messages + userMessage + assistantPlaceholder,
                inputText = if (overridePrompt == null) "" else state.inputText,
                isGenerating = true,
                partialVoiceText = "",
                errorMessage = null,
            )
        }

        val targetId = assistantPlaceholder.id
        activeGenerationJob = viewModelScope.launch {
            try {
                aiRepository.streamReply(prompt = text, history = historySnapshot)
                    .collect { partialText ->
                        _uiState.update { state ->
                            state.copy(
                                messages = state.messages.map { msg ->
                                    if (msg.id == targetId) {
                                        msg.copy(content = partialText, isStreaming = true)
                                    } else {
                                        msg
                                    }
                                },
                            )
                        }
                    }

                _uiState.update { state ->
                    state.copy(
                        isGenerating = false,
                        messages = state.messages.map { msg ->
                            if (msg.id == targetId) msg.copy(isStreaming = false) else msg
                        },
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        isGenerating = false,
                        errorMessage = e.localizedMessage ?: "Something went wrong.",
                        messages = state.messages.map { msg ->
                            if (msg.id == targetId && msg.content.isBlank()) {
                                msg.copy(
                                    content = "Sorry, could not complete that response right now.",
                                    isStreaming = false,
                                )
                            } else if (msg.id == targetId) {
                                msg.copy(isStreaming = false)
                            } else {
                                msg
                            }
                        },
                    )
                }
            }
        }
    }

    fun stopGenerating() {
        activeGenerationJob?.cancel()
        activeGenerationJob = null
        _uiState.update { state ->
            if (!state.isGenerating) {
                state
            } else {
                state.copy(
                    isGenerating = false,
                    messages = state.messages.map { msg ->
                        if (msg.isStreaming) {
                            val finalText = if (msg.content.isBlank()) {
                                "Generation stopped."
                            } else {
                                msg.content
                            }
                            msg.copy(content = finalText, isStreaming = false)
                        } else {
                            msg
                        }
                    },
                )
            }
        }
    }

    fun startNewChat() {
        stopGenerating()
        copiedResetJob?.cancel()
        _uiState.update { state ->
            ChatUiState(
                voiceLanguage = state.voiceLanguage,
                showPreviewNotice = state.showPreviewNotice,
            )
        }
    }

    fun markMessageCopied(messageId: String) {
        copiedResetJob?.cancel()
        _uiState.update { it.copy(copiedMessageId = messageId) }
        copiedResetJob = viewModelScope.launch {
            delay(1800L)
            _uiState.update { state ->
                if (state.copiedMessageId == messageId) {
                    state.copy(copiedMessageId = null)
                } else {
                    state
                }
            }
        }
    }

    fun dismissPreviewNotice() {
        _uiState.update { it.copy(showPreviewNotice = false) }
    }

    override fun onCleared() {
        super.onCleared()
        activeGenerationJob?.cancel()
        copiedResetJob?.cancel()
    }
}
