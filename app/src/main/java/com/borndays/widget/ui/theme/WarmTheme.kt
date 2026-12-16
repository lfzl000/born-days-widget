package com.borndays.widget.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object WarmColors {
    val CreamCanvas = Color(0xFFFFFBF5)
    val CardSurface = Color(0xFFFFFFFF)
    val SoftPeachSurface = Color(0xFFFFF3E6)
    val PeachPrimary = Color(0xFFE0835A)
    val PeachPrimaryDark = Color(0xFFC86B43)
    val CaramelAccent = Color(0xFFEBA87C)
    val CocoaText = Color(0xFF4A342E)
    val MutedTaupe = Color(0xFF8C736A)
    val WarmDivider = Color(0xFFF1E4D7)
    val SelectedBorder = Color(0xFFE0835A)
}

private val WarmLightColorScheme = lightColorScheme(
    primary = WarmColors.PeachPrimary,
    onPrimary = Color.White,
    primaryContainer = WarmColors.SoftPeachSurface,
    onPrimaryContainer = WarmColors.CocoaText,
    secondary = WarmColors.CaramelAccent,
    onSecondary = Color.White,
    background = WarmColors.CreamCanvas,
    onBackground = WarmColors.CocoaText,
    surface = WarmColors.CardSurface,
    onSurface = WarmColors.CocoaText,
    surfaceVariant = WarmColors.SoftPeachSurface,
    onSurfaceVariant = WarmColors.MutedTaupe,
    outline = WarmColors.WarmDivider
)

@Composable
fun BornDaysTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WarmLightColorScheme,
        content = content
    )
}
