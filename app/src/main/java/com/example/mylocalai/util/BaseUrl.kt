package com.example.mylocalai.util

import okhttp3.HttpUrl.Companion.toHttpUrlOrNull

/**
 * Normalizes a user-entered bridge URL. A missing scheme defaults to http://
 * because the bridge is normally reached over Tailscale/LAN, where users type
 * "100.x.y.z:8081". Returns null when the value cannot be parsed, so callers
 * keep the last known-good URL instead of letting OkHttp throw from inside a
 * request builder (which would crash the app on the next connection probe).
 */
object BaseUrl {

    fun normalize(raw: String?): String? {
        val trimmed = raw?.trim()?.takeIf { it.isNotEmpty() } ?: return null
        // Detect the scheme before trimming slashes: "http://" must stay
        // invalid instead of becoming "http:/" and being re-prefixed.
        val candidate = if ("://" in trimmed) {
            trimmed.trimEnd('/')
        } else {
            "http://${trimmed.trimEnd('/')}"
        }
        val parsed = candidate.toHttpUrlOrNull() ?: return null
        if (parsed.host.isBlank()) return null
        return candidate
    }
}
