package com.example.mylocalai.data.remote

import org.json.JSONObject

/**
 * The bridge returns health info as a JSON envelope. Unwrap the fields the
 * diagnostics UI displays and fall back to the raw payload when no status is
 * present, so the Health dialog shows readable text instead of JSON.
 */
object HealthParser {
    fun extractHealthText(raw: String?): String {
        val trimmed = raw?.trim()
        if (trimmed.isNullOrBlank()) return "No health response."
        val root = runCatching { JSONObject(trimmed) }.getOrNull() ?: return trimmed
        val status = root.optString("status").ifBlank { return trimmed }
        val uptimeSeconds = root.optString("uptime_seconds").ifBlank { "0" }
        val jobs = root.optJSONObject("jobs")
        val running = jobs?.optInt("running", 0) ?: 0
        val queued = jobs?.optInt("queued", 0) ?: 0
        return listOf(
            "status: $status",
            "uptime: ${uptimeSeconds}s",
            "jobs running: $running, queued: $queued",
        ).joinToString("\n")
    }
}
