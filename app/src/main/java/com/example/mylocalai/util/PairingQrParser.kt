package com.example.mylocalai.util

import org.json.JSONObject
import java.net.InetAddress
import java.net.URI

data class PairingInfo(
    val bridge: String,
    val portal: String,
    val code: String,
    val pureChat: String = bridge.replace(Regex(":\\d+$"), ":11434"),
)

/** Pure validation for QR payloads and pairing responses; no secrets are accepted or stored. */
object PairingQrParser {
    private val CODE_RE = Regex("^[A-HJ-NP-Z2-9]{8}$")

    fun isAllowedUrl(raw: String?): Boolean {
        val text = raw?.trim().orEmpty()
        if (text.isEmpty()) return false
        return runCatching {
            val uri = URI(text)
            if (uri.scheme !in setOf("http", "https")) return false
            if (uri.userInfo != null) return false
            val host = uri.host?.lowercase().orEmpty()
            if (host.isEmpty()) return false
            if (host in setOf("localhost", "127.0.0.1", "::1")) return true
            val addr = runCatching { InetAddress.getByName(host) }.getOrNull() ?: return false
            val bytes = addr.address
            if (bytes.size == 4) {
                val a = bytes[0].toInt() and 0xff
                val b = bytes[1].toInt() and 0xff
                if (a == 10 || (a == 192 && b == 168) || (a == 172 && b in 16..31) || (a == 127)) return true
                if (a == 100 && b in 64..127) return true // Tailscale CGNAT
                return false
            }
            addr.isLoopbackAddress || addr.isSiteLocalAddress
        }.getOrDefault(false)
    }

    fun parseQr(raw: String?): PairingInfo? {
        val obj = runCatching { JSONObject(raw ?: "") }.getOrNull() ?: return null
        if (obj.optInt("v", -1) != 1) return null
        val bridge = obj.optString("bridge", "").trimEnd('/')
        val portal = obj.optString("portal", "").trimEnd('/')
        val code = obj.optString("pair", "").trim().uppercase()
        if (!isAllowedUrl(bridge) || !isAllowedUrl(portal) || !CODE_RE.matches(code)) return null
        return PairingInfo(bridge = bridge, portal = portal, code = code)
    }

    fun parseVerifyResponse(raw: String?, fallbackCode: String = ""): PairingInfo? {
        val obj = runCatching { JSONObject(raw ?: "") }.getOrNull() ?: return null
        if (!obj.optBoolean("ok", false)) return null
        val bridge = obj.optString("bridge", "").trimEnd('/')
        val portal = obj.optString("portal", "").trimEnd('/')
        if (!isAllowedUrl(bridge) || !isAllowedUrl(portal)) return null
        val pure = obj.optString("pure_chat", "").trimEnd('/').takeIf { isAllowedUrl(it) }
        return PairingInfo(
            bridge = bridge,
            portal = portal,
            code = fallbackCode.uppercase(),
            pureChat = pure ?: bridge.replace(Regex(":\\d+$"), ":11434"),
        )
    }
}
