package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val RetroColorScheme = lightColorScheme(
    primary = WalnutMedium,
    onPrimary = BrassHighlight,
    primaryContainer = BrassGold,
    onPrimaryContainer = InkDark,
    secondary = BrassBorder,
    onSecondary = CreamLight,
    secondaryContainer = CreamButtonBottom,
    onSecondaryContainer = InkDark,
    tertiary = OverloadRed,
    onTertiary = Color.White,
    background = StudioBackdropBottom,
    onBackground = CreamLight,
    surface = CreamMid,
    onSurface = InkDark,
    surfaceVariant = DeckRecess,
    onSurfaceVariant = InkSection,
    outline = BrassBorder
)

@Composable
fun RetroRadioTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = RetroColorScheme,
        typography = AppTypography,
        content = content
    )
}
