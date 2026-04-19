package com.nestor.app.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val DarkGreen = Color(0xFF1F3D2B)
val DarkGreenVariant = Color(0xFF2A5239)
val Beige = Color(0xFFF5F2E8)
val BeigeVariant = Color(0xFFEDE9D8)
val AccentGold = Color(0xFFC8A96A)
val AccentGoldDark = Color(0xFFAA8A4A)
val SurfaceDark = Color(0xFF162B1E)
val OnSurface = Color(0xFFF5F2E8)
val TextSecondary = Color(0xFFB0A99A)
val ErrorRed = Color(0xFFCF6679)

private val NestorColorScheme = darkColorScheme(
    primary = AccentGold,
    onPrimary = DarkGreen,
    primaryContainer = DarkGreenVariant,
    onPrimaryContainer = Beige,
    secondary = DarkGreenVariant,
    onSecondary = Beige,
    background = DarkGreen,
    onBackground = Beige,
    surface = SurfaceDark,
    onSurface = OnSurface,
    surfaceVariant = DarkGreenVariant,
    onSurfaceVariant = TextSecondary,
    error = ErrorRed,
    outline = AccentGoldDark,
)

@Composable
fun NestorTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NestorColorScheme,
        typography = NestorTypography,
        shapes = NestorShapes,
        content = content,
    )
}
