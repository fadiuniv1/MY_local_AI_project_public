package com.example.mylocalai.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PairingQrParserTest {
    @Test
    fun allowsOnlyPrivateAndTailscaleUrls() {
        assertTrue(PairingQrParser.isAllowedUrl("http://100.64.0.1:8081"))
        assertTrue(PairingQrParser.isAllowedUrl("http://100.64.0.1:8081"))
        assertTrue(PairingQrParser.isAllowedUrl("http://192.168.1.10:8888"))
        assertTrue(PairingQrParser.isAllowedUrl("http://localhost:8081"))
        assertFalse(PairingQrParser.isAllowedUrl("https://example.com:8081"))
        assertFalse(PairingQrParser.isAllowedUrl("http://user:pass@100.64.0.1:8081"))
        assertFalse(PairingQrParser.isAllowedUrl("ftp://100.64.0.1:8081"))
    }

    @Test
    fun parsesValidQrAndRejectsMalformed() {
        val raw = """{"v":1,"bridge":"http://100.64.0.1:8081","portal":"http://100.67.1.2:8888","pair":"AB2CD3EF"}"""
        val info = PairingQrParser.parseQr(raw)
        assertNotNull(info)
        assertEquals("http://100.64.0.1:8081", info!!.bridge)
        assertEquals("http://100.67.1.2:8888", info.portal)
        assertEquals("http://100.64.0.1:11434", info.pureChat)
        assertNull(PairingQrParser.parseQr(raw.replace("100.67.1.2", "evil.example")))
        assertNull(PairingQrParser.parseQr(raw.replace("AB2CD3EF", "SHORT")))
        assertNull(PairingQrParser.parseQr("not json"))
    }

    @Test
    fun parsesVerifyResponse() {
        val raw = """{"ok":true,"bridge":"http://100.64.0.1:8081","portal":"http://100.67.1.2:8888","pure_chat":"http://100.64.0.1:11434"}"""
        val info = PairingQrParser.parseVerifyResponse(raw, "AB2CD3EF")
        assertNotNull(info)
        assertEquals("AB2CD3EF", info!!.code)
        assertEquals("http://100.64.0.1:11434", info.pureChat)
        assertNull(PairingQrParser.parseVerifyResponse("""{"ok":false}"""))
    }
}
