package com.example.mylocalai.data.remote

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BridgeToolResultFormatterTest {

    @Test
    fun processesEnvelope_unwrapsStdout() {
        val raw = """{"processes":"  PID CMD\n  1 init","stderr":""}"""
        val formatted = BridgeToolResultFormatter.format(raw)
        assertTrue(formatted.contains("PID CMD"))
        assertTrue(!formatted.trimStart().startsWith("{"))
    }

    @Test
    fun appsEnvelope_listsNames() {
        val raw = """{"applications":[{"name":"Firefox","id":"firefox.desktop","exec":"firefox"}]}"""
        val formatted = BridgeToolResultFormatter.format(raw)
        assertTrue(formatted.contains("Firefox"))
        assertTrue(formatted.contains("firefox.desktop"))
    }

    @Test
    fun tagsEnvelope_listsModelNames() {
        val raw = """{"models":[{"name":"qwen3.5:4b"},{"name":"llama3:8b"}]}"""
        val formatted = BridgeToolResultFormatter.format(raw)
        assertEquals("qwen3.5:4b\nllama3:8b", formatted)
    }

    @Test
    fun nonJson_returnsTrimmedRaw() {
        assertEquals("plain text", BridgeToolResultFormatter.format("  plain text  "))
    }

    @Test
    fun blank_returnsFallback() {
        assertEquals("No response.", BridgeToolResultFormatter.format("  "))
        assertEquals("No response.", BridgeToolResultFormatter.format(null))
    }
}
