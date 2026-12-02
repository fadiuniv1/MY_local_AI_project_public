package com.example.mylocalai.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Small, explicit design-token layer inspired by OpenCode's app.
 *
 * We deliberately keep our Catppuccin-flavoured palette (rather than copying
 * OpenCode's exact hex values) but adopt its dense, terminal-like hierarchy:
 * deep base surfaces, one raised pane, one overlay pane, muted labels and a
 * single blue accent.
 */
object AppTokens {
    // Surfaces
    val BgDeep = Color(0xFF090B12)
    val BgBase = Color(0xFF0F111A)
    val SurfaceBase = Color(0xFF141722)
    val SurfaceRaised = Color(0xFF1B1F2D)
    val SurfaceOverlay = Color(0xFF232838)

    // Lines
    val Border = Color(0xFF2A3142)
    val BorderSubtle = Color(0xFF1E2432)

    // Text
    val TextBase = Color(0xFFD7DEEE)
    val TextMuted = Color(0xFF98A0B3)
    val TextFaint = Color(0xFF5F6879)

    // Semantic
    val Accent = Color(0xFF89B4FA)
    val AccentSoft = Color(0xFF93C5FD)
    val Success = Color(0xFFA6E3A1)
    val Danger = Color(0xFFF38BA8)
    val Warning = Color(0xFFF9E2AF)
    val Info = Color(0xFF89DCEB)

    // Chat
    val UserBubble = Color(0xFF25345A)
    val AssistantPane = SurfaceBase

    // Scrim for sheets/drawers
    val Scrim = Color(0xE606070B)

    // Brand gradient stops for the wordmark
    val BrandStart = Color(0xFF89B4FA)
    val BrandEnd = Color(0xFFA6E3A1)
}

/** Monospace family used for IDs, versions, paths, logs and key hints. */
val AppMono: FontFamily = FontFamily.Monospace

private val Default = Typography()

/** Dense typography, tuned for a terminal-adjacent workspace. */
val AppTypography = Typography(
    displaySmall = Default.displaySmall.copy(
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.5).sp,
    ),
    headlineSmall = Default.headlineSmall.copy(
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp,
    ),
    titleLarge = Default.titleLarge.copy(
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = Default.titleMedium.copy(
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.1).sp,
    ),
    titleSmall = Default.titleSmall.copy(
        fontWeight = FontWeight.SemiBold,
    ),
    bodyLarge = Default.bodyLarge.copy(lineHeight = 24.sp),
    bodyMedium = Default.bodyMedium.copy(lineHeight = 21.sp),
    bodySmall = Default.bodySmall.copy(lineHeight = 18.sp),
    labelLarge = Default.labelLarge.copy(fontWeight = FontWeight.SemiBold),
    labelMedium = Default.labelMedium.copy(fontWeight = FontWeight.Medium),
    labelSmall = Default.labelSmall.copy(
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.4.sp,
    ),
)

/** Slightly tighter radii than Material defaults, matching a desktop tool. */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(11.dp),
    large = RoundedCornerShape(15.dp),
    extraLarge = RoundedCornerShape(20.dp),
)
