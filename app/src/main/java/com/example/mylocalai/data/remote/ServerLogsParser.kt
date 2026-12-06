package com.example.mylocalai.data.remote

import org.json.JSONObject

/**
 * The bridge returns server logs as a JSON envelope: {"logs": "..."}.
 * The log text itself is what callers and the UI expect, so unwrap it and fall
 * back to the raw payload when no logs field is present (or when the payload is
 * not JSON at all).
 */
object ServerLogsParser {
    fun extractLogText(raw: String?): String {
        val trimmed = raw?.trim()
        if (trimmed.isNullOrBlank()) return "No server logs available."
        val logs = runCatching { JSONObject(trimmed).optString("logs") }.getOrNull()
        return if (!logs.isNullOrBlank()) logs else trimmed
    }
}
