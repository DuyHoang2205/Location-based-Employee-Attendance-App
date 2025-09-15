package com.phuonghai.jscattendanceapp.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color


private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Black,
    primaryContainer = Teal,
    onPrimaryContainer = Cream,

    secondary = SoftPink,
    onSecondary = Black,
    secondaryContainer = SoftPinkLight,
    onSecondaryContainer = Black,

    background = Cream,
    onBackground = Black,
    surface = Color.White,
    onSurface = Black,

    surfaceVariant = SoftPinkLight,
    onSurfaceVariant = Black,

    outline = OutlineLight,
    outlineVariant = Color(0xFFEDEDED),

    inversePrimary = Teal
)

private val DarkColors = darkColorScheme(
    primary = DarkGreen,
    onPrimary = Cream,
    primaryContainer = DarkGreen,
    onPrimaryContainer = Cream,

    secondary = SoftPink,
    onSecondary = Black,
    secondaryContainer = Teal,
    onSecondaryContainer = Cream,

    background = Black,
    onBackground = Cream,
    surface = DarkGreen,
    onSurface = Cream,

    surfaceVariant = TealDim,
    onSurfaceVariant = Cream,

    outline = OutlineDark,
    outlineVariant = Color(0xFF0F0F0F),

    inversePrimary = Teal
)

@Composable
fun AppTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    androidx.compose.material3.MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = androidx.compose.material3.Typography(),
        content = content
    )
}
