package com.example.mylocalai

import com.example.mylocalai.model.ChatResponse
import com.google.gson.Gson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Bridge commit 66dd452 adds compaction telemetry; existing parsers must stay intact. */
class BridgeApiCompatibilityTest {
    @Test
    fun chatResponseIgnoresCompactionTelemetry() {
        val json = """
            {
              "assistant_text": "17 times 23 equals 391.",
              "thinking": "calculating",
              "model_used": "qwen3:4b",
              "grounded_by_tool": true,
              "compaction": {
                "performed": true,
                "mode": "digest",
                "removed_messages": 4,
                "sections": 2
              },
              "chunking": {"mode": "none", "parts": 1}
            }
        """.trimIndent()
        val response = Gson().fromJson(json, ChatResponse::class.java)
        assertEquals("17 times 23 equals 391.", response.assistant_text)
        assertEquals("qwen3:4b", response.model_used)
        assertEquals(true, response.grounded_by_tool)
        assertNull(response.error)
    }
}
