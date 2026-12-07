package com.example.mylocalai.util

/**
 * Chat-template control tokens that some models emit as visible text.
 *
 * The bridge strips these from new answers, but older saved messages may still
 * contain them, so the app also cleans text when it loads a transcript.
 */
object TemplateTokens {
    private val PATTERN = Regex(
        "<\\|(?:im_start|im_end|endoftext|eot_id|start_header_id|end_header_id|" +
            "begin_of_text|end_of_turn|start_of_turn)\\|>",
    )

    fun strip(text: String): String {
        if (text.isEmpty() || !text.contains("<|")) return text
        return PATTERN.replace(text, "").trim()
    }
}
