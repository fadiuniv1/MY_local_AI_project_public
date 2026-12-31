package com.example.mylocalai.util

import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RichTextParserTest {
    @Test
    fun parsesHeadingsBulletsAndInlineStyles() {
        val rich = RichTextParser.parse(
            "## Audit\n• **bold** and `code`\n1. first\n> quoted\n[link](https://example.com/a)",
        )
        val text = rich.text
        assertTrue(text.contains("Audit"))
        assertTrue(text.contains("• bold and code"))
        assertTrue(text.contains("1. first"))
        assertTrue(text.contains("quoted"))
        assertTrue(text.contains("link"))
        assertTrue(rich.spanStyles.any { it.item.fontWeight == FontWeight.SemiBold })
        assertTrue(rich.spanStyles.any { it.item.fontWeight == FontWeight.Bold })
        assertTrue(rich.spanStyles.any { it.item.fontStyle == FontStyle.Italic })
        assertTrue(rich.spanStyles.any { it.item.fontFamily != null })
        val urls = RichTextParser.urls(rich)
        assertEquals(1, urls.size)
        assertEquals("https://example.com/a", urls.first())
    }

    @Test
    fun keepsPlainTextWithoutMarkdown() {
        val rich = RichTextParser.parse("Plain answer 17 * 23 = 391")
        assertEquals("Plain answer 17 * 23 = 391", rich.text)
        assertTrue(rich.spanStyles.isEmpty())
    }
}
