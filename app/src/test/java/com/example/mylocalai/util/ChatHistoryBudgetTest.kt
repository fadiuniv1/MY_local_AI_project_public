package com.example.mylocalai.util

import com.example.mylocalai.model.ChatMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatHistoryBudgetTest {

    private fun msg(role: String, content: String) = ChatMessage(role = role, content = content)

    @Test
    fun longConversationStaysWithinBudgetAndDropsOldestFirst() {
        val history = buildList {
            for (index in 0 until 40) {
                add(msg("user", "question $index " + "q".repeat(1500)))
                add(msg("assistant", "answer $index " + "a".repeat(1500)))
            }
            add(msg("user", "hey"))
        }

        val trimmed = ChatHistoryBudget.trimForApi(history)

        val totalChars = trimmed.sumOf { it.content.length }
        assertTrue("total chars $totalChars should be <= ${ChatHistoryBudget.DEFAULT_MAX_CHARS}",
            totalChars <= ChatHistoryBudget.DEFAULT_MAX_CHARS)
        assertEquals("hey", trimmed.last().content)
        assertEquals("user", trimmed.last().role)
        assertFalse(trimmed.any { it.content.startsWith("question 0 ") })
    }

    @Test
    fun clipsAssistantAndUserMessagesWithMiddleEllipsis() {
        val assistant = "A".repeat(3000)
        val user = "U".repeat(5000)

        val trimmed = ChatHistoryBudget.trimForApi(
            listOf(msg("user", user), msg("assistant", assistant))
        )

        assertEquals(2, trimmed.size)
        assertEquals(ChatHistoryBudget.USER_MESSAGE_CAP, trimmed[0].content.length)
        assertTrue(trimmed[0].content.contains("…"))
        assertTrue(trimmed[0].content.startsWith("UUU"))
        assertTrue(trimmed[0].content.endsWith("UUU"))
        assertEquals(ChatHistoryBudget.ASSISTANT_MESSAGE_CAP, trimmed[1].content.length)
        assertTrue(trimmed[1].content.contains("…"))
        assertTrue(trimmed[1].content.startsWith("AAA"))
        assertTrue(trimmed[1].content.endsWith("AAA"))
    }

    @Test
    fun alwaysIncludesNewestUserMessageEvenWhenOlderTurnsFillBudget() {
        val history = buildList {
            repeat(10) { add(msg("assistant", "old $it " + "x".repeat(1500))) }
            add(msg("user", "newest question " + "y".repeat(500)))
        }

        val trimmed = ChatHistoryBudget.trimForApi(history)

        assertTrue(trimmed.isNotEmpty())
        val newest = trimmed.last()
        assertEquals("user", newest.role)
        assertTrue(newest.content.startsWith("newest question "))
        assertTrue(trimmed.sumOf { it.content.length } <= ChatHistoryBudget.DEFAULT_MAX_CHARS)
    }

    @Test
    fun blankMessagesAreIgnored() {
        val trimmed = ChatHistoryBudget.trimForApi(
            listOf(msg("user", "hi"), msg("assistant", "   "), msg("assistant", "hello"))
        )

        assertEquals(listOf("hi", "hello"), trimmed.map { it.content })
    }

    @Test
    fun shortMessagesAreUnchangedAndOrderedChronologically() {
        val history = listOf(
            msg("user", "older"),
            msg("assistant", "reply"),
            msg("user", "newest"),
        )

        val trimmed = ChatHistoryBudget.trimForApi(history)

        assertEquals(listOf("older", "reply", "newest"), trimmed.map { it.content })
        assertEquals(listOf("user", "assistant", "user"), trimmed.map { it.role })
    }
}
