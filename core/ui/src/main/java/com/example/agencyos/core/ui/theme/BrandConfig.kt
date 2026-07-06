package com.example.agencyos.core.ui.theme

import androidx.compose.ui.graphics.Color

data class BrandConfig(
    val companyName: String = "Jaipur Digital Agency",
    val primaryColorHex: String = "#1A73E8",    // Elegant Classic Blue
    val secondaryColorHex: String = "#0D9488",  // Premium Teal
    val accentColorHex: String = "#F59E0B",     // Amber Accent
    val isDarkMode: Boolean = false,
    val logoPath: String? = null
) {
    val primaryColor: Color get() = parseColor(primaryColorHex, Color(0xFF1A73E8))
    val secondaryColor: Color get() = parseColor(secondaryColorHex, Color(0xFF0D9488))
    val accentColor: Color get() = parseColor(accentColorHex, Color(0xFFF59E0B))

    private fun parseColor(hex: String, default: Color): Color {
        return try {
            val cleanHex = hex.removePrefix("#")
            val colorLong = cleanHex.toLong(16)
            if (cleanHex.length == 6) {
                Color(colorLong or 0xFF000000)
            } else {
                Color(colorLong)
            }
        } catch (e: Exception) {
            default
        }
    }
}
