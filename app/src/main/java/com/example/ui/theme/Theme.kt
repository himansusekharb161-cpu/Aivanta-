package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AIvantaColorScheme = darkColorScheme(
    primary = AIvantaPurple,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF1E2958),
    onPrimaryContainer = Color.White,
    secondary = AIvantaCyan,
    onSecondary = Color.Black,
    secondaryContainer = Color(0xFF0C2744),
    onSecondaryContainer = AIvantaBlue,
    tertiary = AIvantaMagenta,
    onTertiary = Color.White,
    background = AIvantaBackground,
    onBackground = TextPrimary,
    surface = AIvantaSurface,
    onSurface = TextPrimary,
    surfaceVariant = AIvantaSurfaceCard,
    onSurfaceVariant = TextSecondary,
    outline = AIvantaBorder
)

@Composable
fun AIvantaTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AIvantaColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun PunsuTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    AIvantaTheme(darkTheme, dynamicColor, content)
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    AIvantaTheme(darkTheme, dynamicColor, content)
}
