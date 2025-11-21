package com.sa.readid.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFF006D32),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFF96F7A9),
    onPrimaryContainer = Color(0xFF00210A),
    secondary = Color(0xFF006D32),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFF96F7A9),
    onSecondaryContainer = Color(0xFF00210A),
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF7ADA8E),
    onPrimary = Color(0xFF003916),
    primaryContainer = Color(0xFF005323),
    onPrimaryContainer = Color(0xFF96F7A9),
    secondary = Color(0xFF7ADA8E),
    onSecondary = Color(0xFF003916),
    secondaryContainer = Color(0xFF005323),
    onSecondaryContainer = Color(0xFF96F7A9),
)

@Composable
fun ReadIDTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}