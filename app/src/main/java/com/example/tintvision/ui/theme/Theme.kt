package com.example.tintvision.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

@Composable
fun TintVisionTheme(content: @Composable () -> Unit) {
    val violetNeon = AppAppearance.isVioletNeon
    val colors = darkColorScheme(
        primary = if (violetNeon) NeonViolet else Color(0xFF8A78A8),
        onPrimary = Background,
        background = Background,
        onBackground = Color.White,
        surface = Surface,
        onSurface = Color.White,
        onSurfaceVariant = OnSurfaceVariant
    )
    MaterialTheme(colorScheme = colors, content = content)
}