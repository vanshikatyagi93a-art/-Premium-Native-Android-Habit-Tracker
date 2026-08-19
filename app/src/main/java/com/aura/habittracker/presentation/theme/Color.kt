package com.aura.habittracker.presentation.theme

import androidx.compose.ui.graphics.Color

// Light Theme Palette
val IndigoPrimaryLight = Color(0xFF6366F1)
val IndigoSecondaryLight = Color(0xFF4F46E5)
val EmeraldAccentLight = Color(0xFF10B981)
val AmberAccentLight = Color(0xFFF59E0B)
val RoseAccentLight = Color(0xFFF43F5E)
val CyanAccentLight = Color(0xFF06B6D4)
val VioletAccentLight = Color(0xFF8B5CF6)

val BackgroundLight = Color(0xFFF8FAFC)
val SurfaceLight = Color(0xFFFFFFFF)
val SurfaceVariantLight = Color(0xFFF1F5F9)
val OutlineLight = Color(0xFFE2E8F0)
val TextPrimaryLight = Color(0xFF0F172A)
val TextSecondaryLight = Color(0xFF64748B)

// Dark Theme Palette
val IndigoPrimaryDark = Color(0xFF818CF8)
val IndigoSecondaryDark = Color(0xFF6366F1)
val EmeraldAccentDark = Color(0xFF34D399)
val AmberAccentDark = Color(0xFFFBBF24)
val RoseAccentDark = Color(0xFFFB7185)
val CyanAccentDark = Color(0xFF22D3EE)
val VioletAccentDark = Color(0xFFA78BFA)

val BackgroundDark = Color(0xFF090D16)
val SurfaceDark = Color(0xFF131B2E)
val SurfaceVariantDark = Color(0xFF1E293B)
val OutlineDark = Color(0xFF334155)
val TextPrimaryDark = Color(0xFFF8FAFC)
val TextSecondaryDark = Color(0xFF94A3B8)

// Color Utility helper
fun parseColorHex(hex: String, defaultColor: Color = IndigoPrimaryLight): Color {
    return try {
        val cleanHex = if (hex.startsWith("#")) hex.substring(1) else hex
        val colorInt = when (cleanHex.length) {
            6 -> "FF$cleanHex".toLong(16).toInt()
            8 -> cleanHex.toLong(16).toInt()
            else -> return defaultColor
        }
        Color(colorInt)
    } catch (e: Exception) {
        defaultColor
    }
}
