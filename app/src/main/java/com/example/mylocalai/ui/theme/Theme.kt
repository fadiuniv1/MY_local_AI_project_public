package com.example.mylocalai.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable

// Backward-compatible aliases; prefer AppTokens for new code.
val PrimaryBlue = AppTokens.Accent
val OnPrimaryDark = AppTokens.OnAccent
val PrimaryContainerDark = AppTokens.SurfaceRaised
val OnPrimaryContainerDark = AppTokens.AccentText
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

@Composable
fun MYLocalAITheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = if (darkTheme) RelayDarkColorScheme else RelayLightColorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
