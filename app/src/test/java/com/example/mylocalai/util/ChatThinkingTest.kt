package com.example.mylocalai.util

import com.example.mylocalai.model.ChatMessage
import com.example.mylocalai.model.ChatResponse
import com.example.mylocalai.model.MessageDto
import com.example.mylocalai.model.ToolResultDto
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ChatThinkingTest {
    @Test
    fun fromResponse_prefersTopLevelThenNestedThinking() {
        assertEquals(
            "reasoning",
            ChatThinking.fromResponse(ChatResponse(thinking = "  reasoning \n", message = MessageDto("assistant", "A", "nested"))),
        )
        assertEquals(
            "nested",
            ChatThinking.fromResponse(ChatResponse(message = MessageDto("assistant", "A", "  nested "))),
        )
        assertEquals("", ChatThinking.fromResponse(null))
    }

    @Test
    fun mergeStreamedAndFinal_neverDuplicatesReasoning() {
        assertEquals("full reasoning", ChatThinking.mergeStreamedAndFinal("full", "full reasoning"))
        assertEquals("full reasoning", ChatThinking.mergeStreamedAndFinal("full reasoning", "full"))
        assertEquals("final", ChatThinking.mergeStreamedAndFinal("partial", "final"))
        assertEquals("streamed", ChatThinking.mergeStreamedAndFinal("streamed", ""))
    }

    @Test
    fun appendDelta_ignoresReplayAndKeepsOrder() {
        assertEquals("abc", ChatThinking.appendDelta("ab", "c"))
        assertEquals("abc", ChatThinking.appendDelta("abc", "abc"))
        assertEquals("abc", ChatThinking.appendDelta("abc", ""))
    }

    @Test
    fun formatChars_matchesPortalStyle() {
        assertEquals("0", ChatThinking.formatChars(0))
        assertEquals("464", ChatThinking.formatChars(464))
        assertEquals("1.2k", ChatThinking.formatChars(1234))
        assertEquals("2k", ChatThinking.formatChars(2000))
    }

    @Test
    fun liveLabelAndMeta_matchCommandCenter() {
        val live = ChatMessage(role = "assistant", content = "", thinking = "thinking…", isStreaming = true)
        assertTrue(ChatThinking.isLive(live))
        assertEquals("Thinking", ChatThinking.label(ChatThinking.isLive(live)))
        assertEquals("8 chars · live", ChatThinking.meta(8, ChatThinking.isLive(live)))
        val done = live.copy(content = "Answer", isStreaming = false)
        assertFalse(ChatThinking.isLive(done))
        assertEquals("Thought process", ChatThinking.label(ChatThinking.isLive(done)))
        assertEquals("8 chars", ChatThinking.meta(8, ChatThinking.isLive(done)))
    }

    @Test
    fun longUserMessageFold_boundaries() {
        assertFalse(ChatThinking.shouldFoldUserMessage("a".repeat(1200)))
        assertTrue(ChatThinking.shouldFoldUserMessage("a".repeat(1201)))
        assertEquals(500, ChatThinking.userMessagePreview("x".repeat(2000)).length)
    }

    @Test
    fun toolResultFailed_detectsDeniedPrivilegedCommands() {
        val denied = ToolResultDto(
            tool = "run_command",
            output = "EXIT None\nSTDERR:\nThis privileged command is not in the safe command allowlist.",
            exit_code = null,
            stderr = "This privileged command is not in the safe command allowlist.",
        )
        assertTrue(ChatThinking.toolResultFailed(denied))
        assertTrue(ChatThinking.toolResultFailed(ToolResultDto(tool = "write_file", output = "Error writing file: refusing...")))
        assertTrue(ChatThinking.toolResultFailed(ToolResultDto(tool = "run_command", exit_code = 1)))
        assertFalse(ChatThinking.toolResultFailed(ToolResultDto(tool = "run_command", exit_code = 0, output = "EXIT 0")))
    }

    @Test
    fun repairAndVerificationStepClassification() {
        assertTrue(ChatThinking.isRepairOrVerificationEvent("repair"))
        assertTrue(ChatThinking.isRepairOrVerificationEvent("verification"))
        assertFalse(ChatThinking.isRepairOrVerificationEvent("token"))
        assertEquals("repair", ChatThinking.stepKind("Repair 1/3: run_command failed (allowlist)"))
        assertEquals("verified", ChatThinking.stepKind("Verification passed: read-back matched"))
        assertNull(ChatThinking.stepKind("Tool started"))
    }

    @Test
    fun gsonParsesBridgeThinkingFieldsFromJobResponse() {
        val raw = """
            {"request_id":"r1","assistant_text":"OK","thinking":"top thought",
             "message":{"role":"assistant","content":"OK","thinking":"nested thought"}}
        """.trimIndent()
        val parsed = Gson().fromJson(raw, ChatResponse::class.java)
        assertEquals("top thought", ChatThinking.fromResponse(parsed))
        assertEquals("nested thought", parsed.message?.thinking)
    }
}
