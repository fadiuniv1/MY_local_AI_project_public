package com.example.mylocalai.data.remote

import org.json.JSONArray
import org.json.JSONObject

/**
 * Bridge "tool" endpoints often return JSON envelopes, but the UI renders their
 * results as plain text. Unwrap common envelopes into readable text and
 * pretty-print other JSON objects/arrays so the Bridge Tools dialog doesn't show
 * escaped raw JSON. Non-JSON payloads are returned unchanged.
 */
object BridgeToolResultFormatter {
    fun format(raw: String?): String {
        val trimmed = raw?.trim().orEmpty()
        if (trimmed.isBlank()) return "No response."
        val obj = runCatching { JSONObject(trimmed) }.getOrNull()
        if (obj != null) return formatObject(obj, trimmed)
        val arr = runCatching { JSONArray(trimmed) }.getOrNull()
        if (arr != null) return arr.toString(2)
        return trimmed
    }

    private fun formatObject(obj: JSONObject, raw: String): String {
        // /api/processes -> {"processes":"...", "stderr":"..."}
        if (obj.has("processes") && !obj.has("status")) {
            val out = obj.optString("processes").trim()
            val err = obj.optString("stderr").trim()
            return when {
                out.isNotBlank() && err.isNotBlank() -> "$out\n\n[stderr]\n$err"
                out.isNotBlank() -> out
                err.isNotBlank() -> "[stderr]\n$err"
                else -> "No processes."
            }
        }
        // /api/apps -> {"applications":[...]}
        if (obj.has("applications")) {
            val apps = obj.optJSONArray("applications") ?: return "No applications."
            if (apps.length() == 0) return "No applications found."
            return buildString {
                for (i in 0 until apps.length()) {
                    val item = apps.opt(i)
                    when (item) {
                        is JSONObject -> {
                            val name = item.optString("name").ifBlank { item.optString("id").ifBlank { "app" } }
                            val id = item.optString("id")
                            val exec = item.optString("exec")
                            append("- ").append(name)
                            if (id.isNotBlank() && id != name) append(" [$id]")
                            if (exec.isNotBlank()) append("\n  ").append(exec)
                        }
                        else -> append("- ").append(item.toString())
                    }
                    if (i < apps.length() - 1) append('\n')
                }
            }
        }
        // /api/tags -> {"models":[...], ...}
        if (obj.has("models")) {
            val models = obj.optJSONArray("models") ?: JSONArray()
            val names = mutableListOf<String>()
            for (i in 0 until models.length()) {
                val m = models.optJSONObject(i) ?: continue
                val name = m.optString("name").ifBlank { m.optString("model") }
                if (name.isNotBlank()) names.add(name)
            }
            val err = obj.optString("error").trim()
            return when {
                names.isNotEmpty() && err.isNotBlank() -> (names.joinToString("\n") + "\n\n[error] $err")
                names.isNotEmpty() -> names.joinToString("\n")
                err.isNotBlank() -> err
                else -> "No models reported."
            }
        }
        // /api/desktop/diagnostics or other diagnostic objects -> pretty JSON
        // /api/agent-bridge/help -> pretty JSON (large but readable)
        return obj.toString(2)
    }
}
