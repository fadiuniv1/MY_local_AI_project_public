successfully downloaded text file (SHA: e7f44861d2fcd059ae9669ee6ddf10b31b402a2e)package com.example.mylocalai.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BaseUrlTest {

    @Test
    fun missingScheme_getsHttpPrefix() {
        assertEquals("http://100.64.0.1:8081", BaseUrl.normalize("100.64.0.1:8081"))
    }

    @Test
    fun keepsHttpsAndTrimsWhitespaceAndTrailingSlash() {
        assertEquals("https://example.com:8443", BaseUrl.normalize("  https://example.com:8443/  "))
    }

    @Test
    fun plainHostWithoutPort_isAccepted() {
        assertEquals("http://bridge.local", BaseUrl.normalize("bridge.local"))
    }

    @Test
    fun blankInput_isRejected() {
        assertNull(BaseUrl.normalize(null))
        assertNull(BaseUrl.normalize(""))
        assertNull(BaseUrl.normalize("   "))
    }

    @Test
    fun nonHttpScheme_isRejected() {
        assertNull(BaseUrl.normalize("ftp://example.com"))
        assertNull(BaseUrl.normalize("file:///tmp/bridge"))
    }

    @Test
    fun unparsableInput_isRejected() {
        assertNull(BaseUrl.normalize("not a url"))
        assertNull(BaseUrl.normalize("http://"))
        assertNull(BaseUrl.normalize("http://exa mple.com"))
    }
}
