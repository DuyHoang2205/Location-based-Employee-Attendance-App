package com.phuonghai.jscattendanceapp.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

@Composable
fun GradientHeader(text: String) {
    // Detect if dark theme is active
    val isDark = MaterialTheme.colorScheme.background == Color.Black ||
            MaterialTheme.colorScheme.background == MaterialTheme.colorScheme.surface

    val gradientColors = if (isDark) {
        listOf(Cream, Teal)   // 🌙 Dark mode: Cream → Teal
    } else {
        listOf(Color.White, SoftPink) // ☀️ Light mode: White → SoftPink
    }

    Text(
        text = text,
        style = MaterialTheme.typography.headlineSmall.copy(
            brush = Brush.linearGradient(colors = gradientColors)
        )
    )
}
