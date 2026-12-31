package com.example.mylocalai.util

import com.example.mylocalai.model.ChatMessage
import com.example.mylocalai.model.ChatResponse
import com.example.mylocalai.model.ToolResultDto

/**
 * Pure helpers for the collapsible reasoning panel so live SSE/polled events,
 * final job responses and Command Center sync all agree on the same text.
 */
object ChatThinking {
    private const val LONG_USER_MESSAGE_CHARS = 1200
    private const val USER_MESSAGE_PREVIEW_CHARS = 500

    fun fromResponse(response: ChatResponse?): String {
        val topLevel = response?.thinking.orEmpty().trim()
        val nested = response?.message?.thinking.orEmpty().trim()
        return if (topLevel.isNotBlank()) topLevel else nested
    }

    /** Prefer the complete final reasoning over partial streamed events. */
    fun mergeStreamedAndFinal(streamed: String, final: String): String {
        val a = streamed.trim()
        val b = final.trim()
        if (b.isBlank()) return a
        if (a.isBlank()) return b
        if (b.startsWith(a)) return b
        if (a.startsWith(b)) return a
        return b
    }

    /** Append a streamed delta once, ignoring SSE reconnect replays. */
    fun appendDelta(existing: String, delta: String): String {
        if (delta.isEmpty()) return existing
        // SSE reconnect can replay a whole chunk that is already at the tail.
        if (existing.isNotBlank() && (existing.endsWith(delta) || existing.contains(delta))) {
            return existing
        }
        return existing + delta
    }

    fun formatChars(length: Int): String {
        val n = length.coerceAtLeast(0)
        return if (n >= 1000) {
            val k = n / 1000.0
            val formatted = if (k >= 100) k.toInt().toString() else String.format(java.util.Locale.US, "%.1f", k)
            formatted.trimEnd('0').trimEnd('.') + "k"
        } else n.toString()
    }

    fun isLive(message: ChatMessage): Boolean =
        message.isStreaming && message.thinking.isNotBlank() && message.content.isBlank()

    fun label(isLive: Boolean): String = if (isLive) "Thinking" else "Thought process"

    fun meta(length: Int, isLive: Boolean): String =
        "${formatChars(length)} chars" + (if (isLive) " · live" else "")

    fun shouldFoldUserMessage(text: String): Boolean = text.length > LONG_USER_MESSAGE_CHARS

    fun userMessagePreview(text: String): String = text.take(USER_MESSAGE_PREVIEW_CHARS)

    fun isRepairOrVerificationEvent(eventType: String): Boolean =
        eventType == "repair" || eventType == "verification"

    /** Returns "verified" or "repair" for a self-check line, else null. */
    fun stepKind(line: String): String? {
        val text = line.trim()
        return when {
            text.startsWith("Verification passed", true) || text.startsWith("✓ Verified", true) -> "verified"
            text.startsWith("Repair ", true) || text.startsWith("↻ Self-check", true) ||
                text.startsWith("Unverified", true) -> "repair"
            else -> null
        }
    }

    /** Denied/aborted tool results have null exit_code; do not misreport them as successful. */
    fun toolResultFailed(result: ToolResultDto): Boolean {
        if (!result.error.isNullOrBlank() || result.timed_out == true) return true
        if (result.exit_code != null && result.exit_code != 0) return true
        val combined = listOfNotNull(result.stderr, result.output, result.error).joinToString("\n")
        return combined.contains("not in the safe command allowlist", ignoreCase = true) ||
            combined.contains("privileged shell operators are not allowed", ignoreCase = true) ||
            combined.contains("EXIT None", ignoreCase = true) ||
            combined.trimStart().startsWith("Error ", ignoreCase = true)
    }
}
