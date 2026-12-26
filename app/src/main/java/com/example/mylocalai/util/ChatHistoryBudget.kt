package com.example.mylocalai.util

import com.example.mylocalai.model.ChatMessage

/**
 * Keeps pure-chat requests cheap regardless of conversation length.
 *
 * Only the newest turns within a small character budget are sent to the
 * bridge. The newest user message is always kept (up to its role cap), every
 * message is capped by role, and older messages are dropped first. Kept pure
 * so both call sites and the JVM tests agree on the exact payload.
 */
object ChatHistoryBudget {
    const val DEFAULT_MAX_CHARS = 6000
    const val USER_MESSAGE_CAP = 2000
    const val ASSISTANT_MESSAGE_CAP = 1200

    internal fun clipWithEllipsis(text: String, cap: Int): String {
        if (text.length <= cap) return text
        if (cap <= 0) return ""
        if (cap == 1) return "…"
        val keep = cap - 1
        val head = (keep + 1) / 2
        val tail = keep - head
        val end = if (tail > 0) text.substring(text.length - tail) else ""
        return text.substring(0, head) + "…" + end
    }

    fun trimForApi(
        messages: List<ChatMessage>,
        maxChars: Int = DEFAULT_MAX_CHARS,
        userCap: Int = USER_MESSAGE_CAP,
        assistantCap: Int = ASSISTANT_MESSAGE_CAP,
    ): List<ChatMessage> {
        if (messages.isEmpty() || maxChars <= 0) return emptyList()
        val items = messages.filter { it.content.isNotBlank() }
        if (items.isEmpty()) return emptyList()
        val selected = HashMap<Int, ChatMessage>()
        var used = 0
        val newestUser = items.indexOfLast { it.role == "user" }
        if (newestUser >= 0) {
            val clipped = clipWithEllipsis(items[newestUser].content, minOf(userCap, maxChars))
            selected[newestUser] = items[newestUser].copy(content = clipped)
            used += clipped.length
        }
        for (index in items.indices.reversed()) {
            if (index in selected) continue
            val cap = if (items[index].role == "user") userCap else assistantCap
            val clipped = clipWithEllipsis(items[index].content, cap)
            if (used + clipped.length > maxChars) break
            selected[index] = items[index].copy(content = clipped)
            used += clipped.length
        }
        return items.indices.mapNotNull { selected[it] }
    }
}
