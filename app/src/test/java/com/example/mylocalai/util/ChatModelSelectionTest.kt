package com.example.mylocalai.util

import org.junit.Assert.assertEquals
import org.junit.Test

class ChatModelSelectionTest {
    private val installed = listOf(
        "maternion/spark-x2.5-heretic:4b",
        "qwen3:4b",
        "qwen2.5-coder:7b",
        "artifish/llama3.2-uncensored:latest",
    )

    @Test
    fun resolvesLegacyAndStaleDefaultsToPreferredInstalledModel() {
        for (stale in listOf("", "auto", "qwen3.5:4b", "qwen2.5-coder:1.5b", "not-installed:7b")) {
            assertEquals(
                "maternion/spark-x2.5-heretic:4b",
                ChatModelSelection.resolve(stale, installed),
            )
        }
    }

    @Test
    fun preservesExplicitInstalledModel() {
        assertEquals("qwen3:4b", ChatModelSelection.resolve("qwen3:4b", installed))
        assertEquals(
            "artifish/llama3.2-uncensored:latest",
            ChatModelSelection.resolve("artifish/llama3.2-uncensored:latest", installed),
        )
    }

    @Test
    fun emptyCatalogKeepsRequestedName() {
        assertEquals("qwen3.5:4b", ChatModelSelection.resolve("qwen3.5:4b", emptyList()))
    }

    @Test
    fun shortNameStripsOrgAndLatestTag() {
        assertEquals("spark-x2.5-heretic:4b", ChatModelSelection.shortName("maternion/spark-x2.5-heretic:4b"))
        assertEquals("llama3.2-uncensored", ChatModelSelection.shortName("artifish/llama3.2-uncensored:latest"))
    }
}
