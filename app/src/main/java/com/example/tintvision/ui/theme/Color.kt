package com.example.tintvision.ui.theme

import androidx.compose.ui.graphics.Color

private val ThemeDarkBackground get() =
    if (AppAppearance.isVioletNeon) Color(0xFF090314) else Color(0xFF0D0D12)
private val ThemeSurfaceDark get() =
    if (AppAppearance.isVioletNeon) Color(0xFF130924) else Color(0xFF19191F)
private val ThemeCardBackground get() =
    if (AppAppearance.isVioletNeon) Color(0xFF17092E) else Color(0xFF202027)
private val ThemeCardBorder get() =
    if (AppAppearance.isVioletNeon) Color(0xFF5A189A) else Color(0xFF51466A)
private val ThemeNeonViolet get() =
    if (AppAppearance.isVioletNeon) Color(0xFF9D4EDD) else Color(0xFF8A78A8)
private val ThemeNeonVioletLight get() =
    if (AppAppearance.isVioletNeon) Color(0xFFC77DFF) else Color(0xFFB6A8CC)
private val ThemeNeonPurpleBright get() =
    if (AppAppearance.isVioletNeon) Color(0xFF8B2CF5) else Color(0xFF776091)
private val ThemePurpleGlow get() =
    if (AppAppearance.isVioletNeon) Color(0xFF7B2CBF) else Color(0xFF625078)
private val ThemePurpleDark get() =
    if (AppAppearance.isVioletNeon) Color(0xFF240046) else Color(0xFF211A2B)

// Neon Violet Theme Palette (TintCheck)
val DarkBackground get() = ThemeDarkBackground
val SurfaceDark get() = ThemeSurfaceDark
val CardBackground get() = ThemeCardBackground
val CardBorder get() = ThemeCardBorder

val NeonViolet get() = ThemeNeonViolet
val NeonVioletLight get() = ThemeNeonVioletLight
val NeonPurpleBright get() = ThemeNeonPurpleBright
val PurpleGlow get() = ThemePurpleGlow
val PurpleDark get() = ThemePurpleDark

// Compatibility aliases
val Cyan get() = NeonViolet
val CyanDark get() = NeonPurpleBright
val Background get() = DarkBackground
val Surface get() = SurfaceDark
val OnSurfaceVariant = Color(0xFFB8A9D4)

val TintLight = Color(0xFF00E5A0)
val TintMedium = Color(0xFFFFB300)
val TintDark = Color(0xFFFF5252)
