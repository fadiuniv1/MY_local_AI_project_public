package com.example.mylocalai.util

/** Removes raw tool-call narration and JSON dumps from a model's final answer. */
object AgentAnswerSanitizer {
    fun sanitize(text: String): String {
        if (text.isBlank()) return text
        val kept = mutableListOf<String>()
        var fenceOpen: String? = null
        val fenceBuffer = mutableListOf<String>()
        var skipDelegatedSentence = false
        for (raw in text.lines()) {
            val line = raw.trim()
            if (fenceOpen != null) {
                if (line.startsWith("```")) {
                    val isJsonPayload = fenceBuffer.firstOrNull()?.trim()?.startsWith("{") == true
                    if (!isJsonPayload) {
                        kept.add(fenceOpen!!)
                        kept.addAll(fenceBuffer)
                        kept.add("```")
                    }
                    fenceOpen = null
                    fenceBuffer.clear()
                } else {
                    fenceBuffer.add(raw)
                }
                continue
            }
            if (line.startsWith("```")) {
                fenceOpen = line
                continue
            }
            if (line == "**Remote Execution Summary:**" || line.startsWith("- `")) continue
            if (line.equals("## Tool output", ignoreCase = true) || line.startsWith("### ")) continue
            if (line.startsWith("[Task delegated]")) {
                skipDelegatedSentence = true
                continue
            }
            if (skipDelegatedSentence) {
                if (line.isBlank()) continue
                skipDelegatedSentence = false
            }
            kept.add(raw)
        }
        return kept.joinToString("\n").trim()
    }
}
