package com.example.mylocalai.data.remote

import org.junit.Assert.assertEquals
import org.junit.Test

class HealthParserTest {

    @Test
    fun jsonEnvelope_returnsReadableSummary() {
        val raw = """{"status":"ok","uptime_seconds":37711.6,"jobs":{"running":0,"queued":0}}"""

        assertEquals(
            listOf(
                "status: ok",
                "uptime: 37711.6s",
                "jobs running: 0, queued: 0",
            ).joinToString("\n"),
            HealthParser.extractHealthText(raw),
        )
    }

    @Test
    fun jsonWithoutStatus_returnsRawPayload() {
        assertEquals(
            """{"detail":"Not Found"}""",
            HealthParser.extractHealthText("""{"detail":"Not Found"}"""),
        )
    }

    @Test
    fun blankPayload_returnsFallbackMessage() {
        assertEquals("No health response.", HealthParser.extractHealthText(null))
        assertEquals("No health response.", HealthParser.extractHealthText("   "))
    }
}
