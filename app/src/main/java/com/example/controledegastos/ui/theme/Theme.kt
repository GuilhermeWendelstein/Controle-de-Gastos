package com.example.controledegastos.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val AppColorScheme = lightColorScheme(
    primary = Color(0xFF2E7D32),
    onPrimary = Color.White,

    primaryContainer = Color(0xFFE0F2E1),
    onPrimaryContainer = Color(0xFF174D25),

    secondary = Color(0xFF558B5A),
    onSecondary = Color.White,

    background = Color(0xFFF7F8F7),
    onBackground = Color(0xFF202420),

    surface = Color.White,
    onSurface = Color(0xFF202420),

    surfaceVariant = Color(0xFFEEF2EE),
    onSurfaceVariant = Color(0xFF5D665D),

    outline = Color(0xFFB8C3B8)
)

@Composable
fun ControleDeGastosTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AppColorScheme,
        typography = AppTypography,
        content = content
    )
}