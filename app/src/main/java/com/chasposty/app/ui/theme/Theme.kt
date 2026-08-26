package com.chasposty.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = Accent,
    onPrimary = Surface,
    background = Paper,
    onBackground = Ink,
    surface = Surface,
    onSurface = Ink,
    surfaceVariant = Line,
    onSurfaceVariant = InkSoft,
    error = Critical,
    onError = Surface
)

private val DarkColors = darkColorScheme(
    primary = AccentDark,
    onPrimary = PaperDark,
    background = PaperDark,
    onBackground = InkDark,
    surface = SurfaceDark,
    onSurface = InkDark,
    surfaceVariant = LineDark,
    onSurfaceVariant = InkSoftDark,
    error = CriticalDark,
    onError = PaperDark
)

@Composable
fun ChasPoistyTheme(content: @Composable () -> Unit) {
    val colors = if (isSystemInDarkTheme()) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colors,
        typography = ChasPoistyTypography,
        content = content
    )
}
