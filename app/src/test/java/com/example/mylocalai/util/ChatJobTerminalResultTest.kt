package com.example.mylocalai.util

import com.example.mylocalai.model.AsyncChatJobStatus
import com.example.mylocalai.model.ChatResponse
import com.example.mylocalai.model.MessageDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatJobTerminalResultTest {

    @Test
    fun completed_prefersMessageContent() {
        val job = AsyncChatJobStatus(
            status = "completed",
            response = ChatResponse(
                message = MessageDto("assistant", "The files are ready."),
                assistant_text = "ignored fallback",
            ),
        )

        assertEquals("The files are ready.", ChatJobTerminalResult.content(job))
    }

    @Test
    fun completed_fallsBackToAssistantText() {
        val job = AsyncChatJobStatus(
            status = "completed",
            response = ChatResponse(assistant_text = "Done on the PC."),
        )

        assertEquals("Done on the PC.", ChatJobTerminalResult.content(job))
    }

    @Test
    fun completed_blankAnswerFallsBackToStatus() {
        val job = AsyncChatJobStatus(status = "completed", response = ChatResponse())

        assertEquals("Job completed", ChatJobTerminalResult.content(job))
    }

    @Test
    fun failed_surfacesServerError() {
        val job = AsyncChatJobStatus(
            status = "failed",
            error = "Ollama was unreachable.",
        )

        assertEquals(
            "[Error] The agent job failed: Ollama was unreachable.",
            ChatJobTerminalResult.content(job),
        )
    }

    @Test
    fun cancelled_usesStatusLabelAndResponseError() {
        val job = AsyncChatJobStatus(
            status = "cancelled",
            response = ChatResponse(error = "Stopped by the user."),
        )

        assertEquals(
            "[Error] The agent job was cancelled: Stopped by the user.",
            ChatJobTerminalResult.content(job),
        )
    }

    @Test
    fun isFailure_onlyForTerminalFailures() {
        assertTrue(ChatJobTerminalResult.isFailure("failed"))
        assertTrue(ChatJobTerminalResult.isFailure("CANCELLED"))
        assertTrue(ChatJobTerminalResult.isFailure("interrupted"))
        assertFalse(ChatJobTerminalResult.isFailure("completed"))
        assertFalse(ChatJobTerminalResult.isFailure("delegated"))
        assertFalse(ChatJobTerminalResult.isFailure(null))
    }
}
