package com.example.mylocalai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Backward-compatible aliases; prefer AppTokens for new code.
val PrimaryBlue = AppTokens.Accent
val OnPrimaryDark = AppTokens.BgDeep
val PrimaryContainerDark = AppTokens.SurfaceOverlay
val OnPrimaryContainerDark = AppTokens.AccentSoft
val SuccessGreen = AppTokens.Success
val ErrorRed = AppTokens.Danger
val BackgroundDark = AppTokens.BgBase
val SurfaceDark = AppTokens.SurfaceBase
val SurfaceVariantDark = AppTokens.SurfaceRaised
val OnSurfaceDark = AppTokens.TextBase
val OnSurfaceVariantDark = AppTokens.TextMuted
val CodeBlockBackground = AppTokens.BgDeep
val CodeBlockHeader = AppTokens.SurfaceRaised
val UserBubbleColor = AppTokens.UserBubble
val AssistantBubbleColor = AppTokens.SurfaceBase

private val DarkColorScheme = darkColorScheme(
    primary = AppTokens.Accent,
    onPrimary = AppTokens.BgDeep,
    primaryContainer = AppTokens.SurfaceOverlay,
    onPrimaryContainer = AppTokens.AccentSoft,
    secondary = AppTokens.Mauve,
    onSecondary = AppTokens.BgDeep,
    secondaryContainer = AppTokens.SurfaceRaised,
    onSecondaryContainer = AppTokens.TextBase,
    tertiary = AppTokens.Info,
    onTertiary = AppTokens.BgDeep,
    error = AppTokens.Danger,
    onError = AppTokens.BgDeep,
    errorContainer = Color(0xFF44232D),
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
    inversePrimary = AppTokens.AccentDim,
)

@Composable
fun MYLocalAITheme(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = DarkColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
