package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val PremiumDarkColorScheme = darkColorScheme(
    primary = CyberViolet,
    secondary = ElectricCyan,
    tertiary = HotPink,
    background = SpaceDark,
    surface = Color(0xFF16161E),
    onPrimary = Color.White,
    onSecondary = Color.Black,
    onBackground = Color(0xFFF1F5F9),
    onSurface = Color(0xFFE2E8F0)
)

private val PremiumLightColorScheme = lightColorScheme(
    primary = RoyalPurple,
    secondary = DeepIndigo,
    tertiary = HotPink,
    background = PearlLight,
    surface = CardLight,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = Color(0xFF0F172A),
    onSurface = Color(0xFF334155)
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false, // Set default false to preserve our custom elite palette
    content: @Composable () -> Unit,
) {
    val activePrimary = AppThemeConfig.primaryColor
    val activeSecondary = AppThemeConfig.secondaryColor
    val activeTertiary = AppThemeConfig.accentColor
    val activeCanvas = AppThemeConfig.canvasColor
    val isDark = AppThemeConfig.isDarkTheme

    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = activePrimary,
            secondary = activeSecondary,
            tertiary = activeTertiary,
            background = activeCanvas,
            surface = if (activeCanvas == Color(0xFF0C0C0F) || activeCanvas == Color(0xFF050505) || activeCanvas == Color(0xFF0A0612)) Color(0xFF16161E) else activeCanvas,
            onPrimary = if (activePrimary == Color.White) Color.Black else Color.White,
            onSecondary = Color.White,
            onBackground = Color(0xFFF1F5F9),
            onSurface = Color(0xFFE2E8F0)
        )
    } else {
        lightColorScheme(
            primary = activePrimary,
            secondary = activeSecondary,
            tertiary = activeTertiary,
            background = activeCanvas,
            surface = if (activeCanvas == Color.White) Color(0xFFF8FAFC) else activeCanvas,
            onPrimary = if (activePrimary == Color.Black) Color.White else Color.Black,
            onSecondary = Color.Black,
            onBackground = Color(0xFF0F172A),
            onSurface = Color(0xFF334155)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

