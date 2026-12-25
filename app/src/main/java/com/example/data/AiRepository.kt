package com.example.data

import com.example.model.ChatMessage
import kotlinx.coroutines.flow.Flow

/**
 * Single abstraction for all Surya AI model calls.
 * When Firebase AI Logic is enabled, swap [PlaceholderAiRepository] for a Firebase-backed implementation.
 */
interface AiRepository {
    val isPlaceholderMode: Boolean
    fun streamReply(prompt: String, history: List<ChatMessage>): Flow<String>
}
