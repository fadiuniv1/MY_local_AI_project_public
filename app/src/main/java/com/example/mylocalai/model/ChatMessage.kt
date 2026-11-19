package com.example.mylocalai.model

import java.util.UUID
import com.example.mylocalai.model.ToolResultDto

enum class ConnectionMode {
    AGENT,
    PURE_CHAT
}

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val role: String, // "user", "assistant", "system"
    val content: String = "",
    val thinking: String = "",
    val actionSummary: String = "",
    val toolResults: List<ToolResultDto> = emptyList(),
    val isThinkingExpanded: Boolean = false,
    val isActionExpanded: Boolean = true,
    val isStreaming: Boolean = false
)

data class StreamChunk(
    val content: String = "",
    val thinking: String = "",
    val actionSummary: String = "",
    val isDone: Boolean = false
)
