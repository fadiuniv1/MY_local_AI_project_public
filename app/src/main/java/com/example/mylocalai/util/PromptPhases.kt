package com.example.mylocalai.util

/**
 * Splits a large prompt into small chunks the model can actually run.
 *
 * A prompt that does not fit the model's context is condensed by the bridge,
 * which can drop the actual task. Running each chunk as its own queued prompt
 * keeps every request small and lets the model build on the previous answer.
 */
object PromptPhases {
    /** Only split prompts that are large enough to risk condensing. */
    const val MIN_TOTAL_CHARS = 3500

    /** Keep each chunk comfortably below the small-model context limits. */
    const val MAX_CHUNK_CHARS = 2000

    private val MARKER = Regex(
        "^(?:#{1,6}\\s*)?(?:phase|step)\\s*\\d+\\b.*$",
        RegexOption.IGNORE_CASE,
    )

    /**
     * Returns the chunks when [text] is large enough to risk condensing:
     * - prompts with at least two "Phase N"/"Step N" markers outside code fences
     *   are split per phase (preamble stays with the first phase);
     * - otherwise large free-form prompts are split into size-based chunks.
     * Returns null for small prompts or when no split applies.
     */
    fun split(
        text: String,
        minTotalChars: Int = MIN_TOTAL_CHARS,
        maxChars: Int = MAX_CHUNK_CHARS,
    ): List<String>? {
        val trimmed = text.trim()
        if (trimmed.length < minTotalChars) return null
        val markerLines = markerLineIndexes(trimmed)
        if (markerLines.size >= 2) return splitIntoPhases(trimmed, markerLines)
        if (markerLines.isNotEmpty()) return null
        return splitBySize(trimmed, maxChars)
    }

    private fun markerLineIndexes(text: String): List<Int> {
        val lines = text.split('\n')
        val markerLines = mutableListOf<Int>()
        var inFence = false
        lines.forEachIndexed { index, line ->
            if (line.trimStart().startsWith("```")) {
                inFence = !inFence
                return@forEachIndexed
            }
            if (!inFence && MARKER.matches(line.trim())) markerLines.add(index)
        }
        return markerLines
    }

    private fun splitIntoPhases(text: String, markerLines: List<Int>): List<String>? {
        val lines = text.split('\n')
        val starts = markerLines.map { index ->
            lines.take(index).sumOf { it.length + 1 }
        }
        val parts = starts.mapIndexed { index, start ->
            val from = if (index == 0) 0 else start
            val to = starts.getOrNull(index + 1) ?: text.length
            text.substring(from, to).trim()
        }.filter { it.isNotEmpty() }
        return parts.takeIf { it.size >= 2 }
    }

    /** Splits [text] into chunks of at most [maxChars], preferring newline boundaries. */
    private fun splitBySize(text: String, maxChars: Int): List<String>? {
        val chunks = mutableListOf<String>()
        var start = 0
        while (true) {
            val remaining = text.length - start
            if (remaining <= maxChars) {
                val tail = text.substring(start).trim()
                if (tail.isNotEmpty()) chunks.add(tail)
                break
            }
            var end = start + maxChars
            val boundary = text.lastIndexOf('\n', end - 1)
            val cut = if (boundary >= start) boundary + 1 else end
            val chunk = text.substring(start, cut).trim()
            if (chunk.isNotEmpty()) chunks.add(chunk)
            start = cut
        }
        return chunks.takeIf { it.size >= 2 }
    }
}
