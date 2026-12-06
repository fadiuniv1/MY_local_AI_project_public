package com.example.mylocalai

import com.example.mylocalai.data.remote.RetrofitClient
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RetrofitClientTest {
    @Test
    fun bridgeTokenIsSentToPrivateAndTailscaleHosts() {
        assertTrue(RetrofitClient.tokenAllowedFor("http://localhost:8081/".toHttpUrl()))
        assertTrue(RetrofitClient.tokenAllowedFor("http://127.0.0.1:8081/".toHttpUrl()))
        assertTrue(RetrofitClient.tokenAllowedFor("http://100.64.0.1:8081/".toHttpUrl()))
        assertTrue(RetrofitClient.tokenAllowedFor("http://192.168.1.20:8081/".toHttpUrl()))
        assertTrue(RetrofitClient.tokenAllowedFor("http://mac.tailnet.ts.net:8081/".toHttpUrl()))
    }

    @Test
    fun bridgeTokenIsNotSentToCleartextPublicHosts() {
        assertFalse(RetrofitClient.tokenAllowedFor("http://example.com/".toHttpUrl()))
        assertFalse(RetrofitClient.tokenAllowedFor("http://10.example.com/".toHttpUrl()))
        assertFalse(RetrofitClient.tokenAllowedFor("http://8.8.8.8/".toHttpUrl()))
    }

    @Test
    fun bridgeTokenIsSentOverTls() {
        assertTrue(RetrofitClient.tokenAllowedFor("https://example.com/".toHttpUrl()))
    }
}
