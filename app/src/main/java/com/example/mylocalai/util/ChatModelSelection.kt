package com.example.mylocalai.util

/**
 * Keeps the Android model picker aligned with the installed models on the
 * bridge. Legacy defaults such as qwen3.5:4b are mapped to the strongest
 * installed tool-capable model when they are not present, instead of sending
 * a model that Ollama rejects with HTTP 404.
 */
object ChatModelSelection {
    val PREFERRED_CHAIN = listOf(
        "maternion/spark-x2.5-heretic:4b",
        "qwen3:4b",
        "qwen2.5-coder:7b",
        "huihui-qwen3.5-4b-abliterated:latest",
        "qwen3.5:4b",
        "qwen2.5-coder:1.5b",
        "llama3.2:3b",
    )

    fun resolve(selected: String, available: List<String>): String {
        if (available.isEmpty()) return selected
        if (selected == "auto" || selected.isBlank() || selected !in available) {
            return PREFERRED_CHAIN.firstOrNull { it in available } ?: available.first()
        }
        return selected
    }

    fun shortName(model: String?): String =
        model.orEmpty().substringAfterLast('/').removeSuffix(":latest").take(42)
}
