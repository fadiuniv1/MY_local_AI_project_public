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
 * Small, explicit design-token layer inspired by OpenCode's workspace app.
 *
 * The surfaces, text ramp and spacing follow OpenCode's dense, neutral
 * hierarchy, while the hues stay in our Catppuccin Mocha palette. We deliberately
 * avoid copying OpenCode's exact hex values or its bundled fonts: this is a
 * custom Material 3 adaptation built on system fonts.
 */
object AppTokens {
    // Surfaces — crust → mantle → base → raised, matching Catppuccin Mocha.
    val BgDeep = Color(0xFF11111B)
    val BgBase = Color(0xFF181825)
    val SurfaceBase = Color(0xFF1E1E2E)
    val SurfaceRaised = Color(0xFF26263A)
    val SurfaceOverlay = Color(0xFF313244)
    val SurfaceSunken = Color(0xFF0D0D15)

    // Lines
    val Border = Color(0xFF313244)
    val BorderSubtle = Color(0xFF29293D)
    val BorderStrong = Color(0xFF45475A)

    // Text
    val TextBase = Color(0xFFCDD6F4)
    val TextMuted = Color(0xFFA6ADC8)
    val TextFaint = Color(0xFF7F849C)
    val TextDisabled = Color(0xFF585B70)

    // Semantic
    val Accent = Color(0xFF89B4FA)
    val AccentSoft = Color(0xFFB4BEFE)
    val AccentDim = Color(0xFF5B7FB8)
    val Success = Color(0xFFA6E3A1)
    val Danger = Color(0xFFF38BA8)
    val Warning = Color(0xFFF9E2AF)
    val Info = Color(0xFF89DCEB)
    val Mauve = Color(0xFFCBA6F7)

    // Chat
    val UserBubble = Color(0xFF313244)
    val AssistantPane = Color.Transparent

    // Scrim for sheets/drawers
    val Scrim = Color(0xE606060C)

    // Brand gradient stops for the wordmark
    val BrandStart = Color(0xFF89B4FA)
    val BrandEnd = Color(0xFFCBA6F7)
}

/** Monospace family used for IDs, versions, paths, logs and key hints. */
val AppMono: FontFamily = FontFamily.Monospace

private val Default = Typography()

/**
 * Dense typography tuned for a terminal-adjacent workspace: small body sizes,
 * medium weights and tight leading, all rendered with the platform sans font.
 */
val AppTypography = Typography(
    displaySmall = Default.displaySmall.copy(
        fontSize = 30.sp,
        lineHeight = 36.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.6).sp,
    ),
    headlineSmall = Default.headlineSmall.copy(
        fontSize = 24.sp,
        lineHeight = 30.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.4).sp,
    ),
    titleLarge = Default.titleLarge.copy(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp,
    ),
    titleMedium = Default.titleMedium.copy(
        fontSize = 15.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.1).sp,
    ),
    titleSmall = Default.titleSmall.copy(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
    ),
    bodyLarge = Default.bodyLarge.copy(
        fontSize = 15.sp,
        lineHeight = 23.sp,
        letterSpacing = 0.sp,
    ),
    bodyMedium = Default.bodyMedium.copy(
        fontSize = 14.sp,
        lineHeight = 21.sp,
        letterSpacing = 0.sp,
    ),
    bodySmall = Default.bodySmall.copy(
        fontSize = 12.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp,
    ),
    labelLarge = Default.labelLarge.copy(
        fontSize = 13.sp,
        lineHeight = 18.sp,
        fontWeight = FontWeight.Medium,
    ),
    labelMedium = Default.labelMedium.copy(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.1.sp,
    ),
    labelSmall = Default.labelSmall.copy(
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.5.sp,
    ),
)

/** Slightly tighter radii than Material defaults, matching a desktop tool. */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(6.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(16.dp),
)
