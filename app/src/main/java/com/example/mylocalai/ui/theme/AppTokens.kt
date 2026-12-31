package com.example.mylocalai.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Relay identity (user-approved Direction 01, Dec 30 2026).
 * Applied from design/AppTokens.kt (source of truth: design/MASTER.md + design/tokens.json).
 *
 * Every existing symbol name is preserved verbatim so no call sites need renaming.
 * Source of truth: design/MASTER.md + design/tokens.json (W3C DTCG).
 * Dark is native/default; use RelayLightColorScheme only when light mode is enabled.
 * Adds 4 non-breaking tokens (OnAccent, AccentText, OnWarning, FocusRing).
 *
 * Contrast (WCAG 2.2 AA, design/contrast_check.py 40/40 pass):
 *   TextBase #F8FAFC on SurfaceBase #1B2336 = 14.98:1
 *   TextMuted/TextFaint #CBD5E1 on SurfaceBase = 10.55:1
 *   OnAccent #0F172A on Accent #22C55E = 7.83:1
 *   Danger #F87171 on SurfaceBase = 5.66:1
 *   BorderStrong #64748B on SurfaceBase = 3.29:1 (UI boundary >=3:1)
 */
object AppTokens {
    // Surfaces — 3 calm levels: canvas -> card -> raised control.
    val BgDeep = Color(0xFF0F172A)
    val BgBase = Color(0xFF0F172A)
    val SurfaceBase = Color(0xFF1B2336)
    val SurfaceRaised = Color(0xFF272F42)
    val SurfaceOverlay = Color(0xFF272F42)
    val SurfaceSunken = Color(0xFF0F172A)

    // Lines — hairline 1dp structural rules; strong >=3:1 on SurfaceBase.
    val Border = Color(0xFF475569)
    val BorderSubtle = Color(0xFF334155)
    val BorderStrong = Color(0xFF64748B)

    // Text — never below 4.5:1 for enabled text. TextDisabled is exempt (WCAG 1.4.3).
    val TextBase = Color(0xFFF8FAFC)
    val TextMuted = Color(0xFFCBD5E1)
    val TextFaint = Color(0xFFCBD5E1)
    val TextDisabled = Color(0xFF94A3B8)

    // Semantic — Relay status palette.
    val Accent = Color(0xFF22C55E)          // primary CTA / healthy status
    val AccentSoft = Color(0xFF4ADE80)      // accent text on dark surfaces (8.99:1)
    val AccentDim = Color(0xFF15803D)       // light-mode primary; dim badge only on dark
    val Success = Color(0xFF22C55E)
    val Danger = Color(0xFFF87171)
    val Warning = Color(0xFFFBBF24)
    val Info = Color(0xFF4ADE80)
    val Mauve = Color(0xFFCBD5E1)           // old symbol retained for compatibility (neutral secondary)

    // New additive tokens (non-breaking).
    val OnAccent = Color(0xFF0F172A)
    val AccentText = Color(0xFF4ADE80)
    val OnWarning = Color(0xFF1F1300)
    val FocusRing = Color(0xFF4ADE80)

    // Chat — neutral raised user bubble keeps TextBase at 9.00:1; accent stays for actions.
    val UserBubble = Color(0xFF272F42)
    val AssistantPane = Color.Transparent

    // Scrim for sheets/drawers — rgba(5,10,20,.78).
    val Scrim = Color(0xC7050A14)

    // Brand wordmark stops (local loop green, no purple gradient).
    val BrandStart = Color(0xFF22C55E)
    val BrandEnd = Color(0xFF4ADE80)
}

/** Monospace family used for IDs, versions, paths, logs, pairing codes and key hints. */
val AppMono: FontFamily = FontFamily.Monospace

private val Default = Typography()

/**
 * Relay typography: readable body (>=14sp, 1.5 line-height), tabular telemetry.
 * Platform SansSerif provides automatic Noto Sans Hebrew / Noto Sans Arabic fallback
 * for RTL locales. If downloadable fonts are added, bind Plus Jakarta Sans here.
 */
val AppTypography = Typography(
    displaySmall = Default.displaySmall.copy(
        fontSize = 28.sp,
        lineHeight = 34.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.4).sp,
    ),
    headlineSmall = Default.headlineSmall.copy(
        fontSize = 22.sp,
        lineHeight = 28.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.3).sp,
    ),
    titleLarge = Default.titleLarge.copy(
        fontSize = 20.sp,
        lineHeight = 26.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = (-0.2).sp,
    ),
    titleMedium = Default.titleMedium.copy(
        fontSize = 16.sp,
        lineHeight = 22.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
    ),
    titleSmall = Default.titleSmall.copy(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.SemiBold,
        letterSpacing = 0.sp,
    ),
    bodyLarge = Default.bodyLarge.copy(
        fontSize = 16.sp,
        lineHeight = 24.sp,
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
        letterSpacing = 0.sp,
    ),
    labelLarge = Default.labelLarge.copy(
        fontSize = 14.sp,
        lineHeight = 20.sp,
        fontWeight = FontWeight.Medium,
    ),
    labelMedium = Default.labelMedium.copy(
        fontSize = 12.sp,
        lineHeight = 16.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.sp,
    ),
    labelSmall = Default.labelSmall.copy(
        fontSize = 11.sp,
        lineHeight = 15.sp,
        fontWeight = FontWeight.Medium,
        letterSpacing = 0.2.sp,
    ),
)

/** Relay geometry: 12dp cards, 8dp controls, 4dp chips — 8dp spacing rhythm. */
val AppShapes = Shapes(
    extraSmall = RoundedCornerShape(4.dp),
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(8.dp),
    large = RoundedCornerShape(12.dp),
    extraLarge = RoundedCornerShape(12.dp),
)

/** Relay dark Material 3 scheme — assign to Theme.kt's DarkColorScheme. */
val RelayDarkColorScheme = darkColorScheme(
    primary = AppTokens.Accent,
    onPrimary = AppTokens.OnAccent,
    primaryContainer = AppTokens.SurfaceRaised,
    onPrimaryContainer = AppTokens.AccentText,
    secondary = AppTokens.Mauve,
    onSecondary = AppTokens.BgDeep,
    secondaryContainer = AppTokens.SurfaceRaised,
    onSecondaryContainer = AppTokens.TextBase,
    tertiary = AppTokens.Info,
    onTertiary = AppTokens.BgDeep,
    error = AppTokens.Danger,
    onError = AppTokens.BgDeep,
    errorContainer = AppTokens.SurfaceRaised,
    onErrorContainer = AppTokens.Danger,
    background = AppTokens.BgBase,
    onBackground = AppTokens.TextBase,
    surface = AppTokens.SurfaceBase,
    onSurface = AppTokens.TextBase,
    surfaceVariant = AppTokens.SurfaceRaised,
    onSurfaceVariant = AppTokens.TextMuted,
    outline = AppTokens.BorderStrong,
    outlineVariant = AppTokens.BorderSubtle,
    surfaceContainerLowest = AppTokens.BgDeep,
    surfaceContainerLow = AppTokens.BgBase,
    surfaceContainer = AppTokens.SurfaceBase,
    surfaceContainerHigh = AppTokens.SurfaceRaised,
    surfaceContainerHighest = AppTokens.SurfaceOverlay,
    scrim = AppTokens.Scrim,
    inverseSurface = AppTokens.TextBase,
    inverseOnSurface = AppTokens.BgDeep,
    inversePrimary = AppTokens.AccentSoft,
)

/** Relay light Material 3 scheme — use only when light theme is explicitly enabled. */
val RelayLightColorScheme = lightColorScheme(
    primary = Color(0xFF15803D),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEEF2F7),
    onPrimaryContainer = Color(0xFF166534),
    secondary = Color(0xFF475569),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFEEF2F7),
    onSecondaryContainer = Color(0xFF0F172A),
    tertiary = Color(0xFF166534),
    onTertiary = Color(0xFFFFFFFF),
    error = Color(0xFFB91C1C),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFEEF2F7),
    onErrorContainer = Color(0xFFB91C1C),
    background = Color(0xFFF8FAFC),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFEEF2F7),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF94A3B8),
    outlineVariant = Color(0xFFCBD5E1),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF8FAFC),
    surfaceContainer = Color(0xFFFFFFFF),
    surfaceContainerHigh = Color(0xFFEEF2F7),
    surfaceContainerHighest = Color(0xFFE2E8F0),
    scrim = Color(0x730F172A),
    inverseSurface = Color(0xFF0F172A),
    inverseOnSurface = Color(0xFFF8FAFC),
    inversePrimary = Color(0xFF22C55E),
)
