package com.example.mylocalai

import com.example.mylocalai.util.PromptPhases
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PromptPhasesTest {

    private fun body(times: Int = 60) = "Do the work carefully. ".repeat(times)

    @Test
    fun shortPromptIsNotSplit() {
        val text = "Phase 1: create it\nPhase 2: test it"
        assertNull(PromptPhases.split(text))
    }

    @Test
    fun largePromptSplitsIntoOnePromptPerPhase() {
        val text = buildString {
            append("Build the project in phases.\n")
            append("Phase 1: create the files\n")
            append(body())
            append("\nPhase 2: add the feature\n")
            append(body())
            append("\nPhase 3: verify everything\n")
            append(body())
        }
        val phases = PromptPhases.split(text)!!
        assertEquals(3, phases.size)
        // The preamble stays with the first phase.
        assertEquals(true, phases[0].startsWith("Build the project in phases."))
        assertEquals(true, phases[0].contains("Phase 1: create the files"))
        assertEquals(true, phases[1].startsWith("Phase 2: add the feature"))
        assertEquals(true, phases[2].startsWith("Phase 3: verify everything"))
    }

    @Test
    fun markersInsideCodeFencesAreIgnored() {
        val text = buildString {
            append("Phase 1: write the parser\n")
            append(body(100))
            append("\n```python\n# Phase 2: not a real phase\nprint('hi')\n```\n")
            append(body(100))
        }
        assertNull(PromptPhases.split(text))
    }

    @Test
    fun largePromptWithoutMarkersIsSplitBySize() {
        val text = body(200)
        val chunks = PromptPhases.split(text)!!
        assertEquals(3, chunks.size)
        assertEquals(true, chunks.all { it.length <= PromptPhases.MAX_CHUNK_CHARS })
        assertEquals(true, chunks[0].isNotEmpty())
        assertEquals(true, chunks[1].isNotEmpty())
        assertEquals(true, chunks[2].isNotEmpty())
    }

    @Test
    fun smallPromptWithoutMarkersIsNotSplit() {
        assertNull(PromptPhases.split(body(50)))
    }
}
