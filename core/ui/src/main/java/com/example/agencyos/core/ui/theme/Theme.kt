package com.example.agencyos.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

val LocalBranding = staticCompositionLocalOf { BrandConfig() }

@Composable
fun AgencyOSTheme(
    brandConfig: BrandConfig = LocalBranding.current,
    darkTheme: Boolean = isSystemInDarkTheme() || brandConfig.isDarkMode,
    content: @Composable () -> Unit
) {
    val primaryColor = brandConfig.primaryColor
    val secondaryColor = brandConfig.secondaryColor
    val accentColor = brandConfig.accentColor

    val colorScheme = if (darkTheme) {
        darkColorScheme(
            primary = primaryColor,
            secondary = secondaryColor,
            tertiary = accentColor,
            background = Color(0xFF121212),
            surface = Color(0xFF1E1E1E),
            onPrimary = Color.Black,
            onSecondary = Color.Black,
            onBackground = Color(0xFFECECEC),
            onSurface = Color(0xFFECECEC)
        )
    } else {
        lightColorScheme(
            primary = primaryColor,
            secondary = secondaryColor,
            tertiary = accentColor,
            background = Color(0xFFF8F9FA),
            surface = Color.White,
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = Color(0xFF1A1A1A),
            onSurface = Color(0xFF1A1A1A)
        )
    }

    CompositionLocalProvider(LocalBranding provides brandConfig) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
