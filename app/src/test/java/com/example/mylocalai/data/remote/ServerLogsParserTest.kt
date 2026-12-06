package com.example.mylocalai.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class ServerLogsParserTest {

    @Test
    fun jsonEnvelope_returnsUnwrappedLogText() {
        val raw = """{"logs":"2026-12-06 09:00:00,000 [INFO] Startup complete"}"""

        assertEquals(
            "2026-12-06 09:00:00,000 [INFO] Startup complete",
            ServerLogsParser.extractLogText(raw),
        )
    }

    @Test
    fun jsonWithoutLogsField_returnsRawPayload() {
        assertEquals(
            """{"detail":"Not Found"}""",
            ServerLogsParser.extractLogText("""{"detail":"Not Found"}"""),
        )
    }

    @Test
    fun plainTextPayload_returnsRawText() {
        assertEquals("some log line", ServerLogsParser.extractLogText("some log line"))
    }

    @Test
    fun blankPayload_returnsFallbackMessage() {
        assertEquals("No server logs available.", ServerLogsParser.extractLogText(null))
        assertEquals("No server logs available.", ServerLogsParser.extractLogText("   "))
    }
}
