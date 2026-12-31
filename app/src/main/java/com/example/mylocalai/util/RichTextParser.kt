package com.example.mylocalai.util

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.sp
import com.example.mylocalai.ui.theme.AppMono
import com.example.mylocalai.ui.theme.AppTokens

/**
 * Lightweight markdown parser matching the Command Center chat's renderRich:
 * headings, bullets, quotes, bold, italic, inline code and http(s) links.
 * Fenced code blocks and tables are split out beforehand by CodeBlockView.
 */
object RichTextParser {
    const val URL_TAG = "URL"

    private val INLINE = Regex(
        "(`[^`\\n]+`|\\*\\*[^*]+\\*\\*|\\[[^\\]]+\\]\\(https?://[^)\\s]+\\)|\\*[^*\\n]+\\*)"
    )
    private val HEADING = Regex("^(#{1,4})\\s+(.+?)\\s*#*$")
    private val BULLET = Regex("^\\s*[-*-]\\s+(.+)$")
    private val QUOTE = Regex("^>\\s?(.*)$")
    private val LINK = Regex("^\\[([^\\]]+)\\]\\((https?://[^)\\s]+)\\)$")

    fun parse(
        raw: String,
        baseColor: Color = Color.Unspecified,
        accentColor: Color = AppTokens.Accent,
        monoFont: FontFamily = AppMono,
    ): AnnotatedString = buildAnnotatedString {
        val lines = raw.trim().split("\n")
        lines.forEachIndexed { index, line ->
            when {
                HEADING.matches(line) -> {
                    val m = HEADING.find(line)!!
                    val size = when (m.groupValues[1].length) {
                        1 -> 21.sp
                        2 -> 18.sp
                        else -> 15.sp
                    }
                    withStyle(SpanStyle(fontWeight = FontWeight.SemiBold, fontSize = size, color = baseColor)) {
                        appendInline(m.groupValues[2], baseColor, accentColor, monoFont)
                    }
                }
                BULLET.matches(line) -> {
                    val content = BULLET.find(line)!!.groupValues[1]
                    withStyle(SpanStyle(color = accentColor, fontWeight = FontWeight.Bold)) { append("• ") }
                    appendInline(content, baseColor, accentColor, monoFont)
                }
                QUOTE.matches(line) -> {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = AppTokens.TextMuted)) {
                        appendInline(QUOTE.find(line)!!.groupValues[1], baseColor, accentColor, monoFont)
                    }
                }
                else -> appendInline(line, baseColor, accentColor, monoFont)
            }
            if (index < lines.lastIndex) append("\n")
        }
    }

    private fun AnnotatedString.Builder.appendInline(
        line: String,
        baseColor: Color,
        accentColor: Color,
        monoFont: FontFamily,
    ) {
        var cursor = 0
        for (match in INLINE.findAll(line)) {
            if (match.range.first > cursor) append(line.substring(cursor, match.range.first))
            val token = match.value
            when {
                token.startsWith("`") && token.endsWith("`") -> {
                    withStyle(SpanStyle(fontFamily = monoFont, color = accentColor)) {
                        append(token.drop(1).dropLast(1))
                    }
                }
                token.startsWith("**") && token.endsWith("**") -> {
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = baseColor)) {
                        append(token.drop(2).dropLast(2))
                    }
                }
                token.startsWith("*") && token.endsWith("*") -> {
                    withStyle(SpanStyle(fontStyle = FontStyle.Italic, color = baseColor)) {
                        append(token.drop(1).dropLast(1))
                    }
                }
                token.startsWith("[") -> {
                    val link = LINK.find(token)
                    if (link != null) {
                        pushStringAnnotation(URL_TAG, link.groupValues[2])
                        withStyle(SpanStyle(color = accentColor, textDecoration = TextDecoration.Underline)) {
                            append(link.groupValues[1])
                        }
                        pop()
                    } else append(token)
                }
                else -> append(token)
            }
            cursor = match.range.last + 1
        }
        if (cursor < line.length) append(line.substring(cursor))
    }

    fun urls(annotated: AnnotatedString): List<String> =
        annotated.getStringAnnotations(URL_TAG, 0, annotated.length).map { it.item }
}
