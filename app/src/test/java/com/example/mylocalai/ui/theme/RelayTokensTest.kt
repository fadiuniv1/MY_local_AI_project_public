package com.example.mylocalai.ui.theme

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Relay dark palette (design/tokens.json) and WCAG 2.2 AA contrast contract. */
class RelayTokensTest {

    private fun Color.hex(): String =
        "#%02X%02X%02X".format((red * 255).toInt(), (green * 255).toInt(), (blue * 255).toInt())

    private fun luminance(c: Color): Double {
        fun channel(v: Float): Double {
            val x = v.toDouble()
            return if (x <= 0.03928) x / 12.92 else Math.pow((x + 0.055) / 1.055, 2.4)
        }
        return 0.2126 * channel(c.red) + 0.7152 * channel(c.green) + 0.0722 * channel(c.blue)
    }

    private fun contrast(a: Color, b: Color): Double {
        val l1 = luminance(a)
        val l2 = luminance(b)
        return (maxOf(l1, l2) + 0.05) / (minOf(l1, l2) + 0.05)
    }

    @Test
    fun relayDarkSurfaceAndTextTokensMatchDesignSource() {
        assertEquals("#0F172A", AppTokens.BgDeep.hex())
        assertEquals("#1B2336", AppTokens.SurfaceBase.hex())
        assertEquals("#272F42", AppTokens.SurfaceRaised.hex())
        assertEquals("#475569", AppTokens.Border.hex())
        assertEquals("#64748B", AppTokens.BorderStrong.hex())
        assertEquals("#F8FAFC", AppTokens.TextBase.hex())
        assertEquals("#CBD5E1", AppTokens.TextMuted.hex())
        assertEquals("#22C55E", AppTokens.Accent.hex())
        assertEquals("#4ADE80", AppTokens.AccentSoft.hex())
        assertEquals("#FBBF24", AppTokens.Warning.hex())
        assertEquals("#F87171", AppTokens.Danger.hex())
    }

    @Test
    fun relayDarkTextContrastMeetsWcagAA() {
        assertTrue("foreground on background", contrast(AppTokens.TextBase, AppTokens.BgDeep) >= 4.5)
        assertTrue("foreground on surface", contrast(AppTokens.TextBase, AppTokens.SurfaceBase) >= 4.5)
        assertTrue("muted on surface", contrast(AppTokens.TextMuted, AppTokens.SurfaceBase) >= 4.5)
        assertTrue("muted on surface-2", contrast(AppTokens.TextMuted, AppTokens.SurfaceRaised) >= 4.5)
        assertTrue("accent text on surface", contrast(AppTokens.AccentSoft, AppTokens.SurfaceBase) >= 4.5)
        assertTrue("danger on surface", contrast(AppTokens.Danger, AppTokens.SurfaceBase) >= 4.5)
        assertTrue("border-strong on surface", contrast(AppTokens.BorderStrong, AppTokens.SurfaceBase) >= 3.0)
    }
}
