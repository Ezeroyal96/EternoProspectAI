package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = EternoNavy,
    onPrimary = EternoWhite,
    primaryContainer = Color(0xFFE0F2FE),
    onPrimaryContainer = EternoNavy,
    secondary = EternoSkyBlue,
    onSecondary = EternoWhite,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = EternoNavy,
    tertiary = EternoYellow,
    onTertiary = EternoNavy,
    background = EternoWhite,
    onBackground = EternoTextPrimary,
    surface = EternoWhite,
    onSurface = EternoTextPrimary,
    surfaceVariant = Color(0xFFF8FAFC),
    onSurfaceVariant = EternoTextSecondary,
    outline = Color(0xFFE2E8F0),
    error = EternoError,
    onError = EternoWhite
)

private val DarkColorScheme = darkColorScheme(
    primary = EternoSkyBlue,
    onPrimary = EternoNavy,
    primaryContainer = Color(0xFF0F172A),
    onPrimaryContainer = Color(0xFFE0F2FE),
    secondary = EternoYellow,
    onSecondary = EternoNavy,
    secondaryContainer = Color(0xFF1E293B),
    onSecondaryContainer = Color(0xFFF8FAFC),
    tertiary = EternoYellow,
    onTertiary = EternoNavy,
    background = Color(0xFF020817),
    onBackground = Color(0xFFF8FAFC),
    surface = Color(0xFF0F172A),
    onSurface = Color(0xFFF8FAFC),
    surfaceVariant = Color(0xFF1E293B),
    onSurfaceVariant = Color(0xFFCBD5E1),
    outline = Color(0xFF334155),
    error = EternoError,
    onError = EternoWhite
)

@Composable
fun EternoTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

