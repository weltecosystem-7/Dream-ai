package com.example.ui.theme

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color

// App Theme Configuration state holder
object AppThemeConfig {
    var activeThemeName by mutableStateOf("Cyber Punk")
    var primaryColor by mutableStateOf(Color(0xFF6366F1))
    var secondaryColor by mutableStateOf(Color(0xFF8B5CF6))
    var accentColor by mutableStateOf(Color(0xFFEC4899))
    var canvasColor by mutableStateOf(Color(0xFF0C0C0F))
    var isDarkTheme by mutableStateOf(true)
    var cornerRadius by mutableStateOf(8)
    var density by mutableStateOf("Comfortable")

    fun applyPreset(presetName: String) {
        activeThemeName = presetName
        when (presetName) {
            "Cyber Punk" -> {
                primaryColor = Color(0xFF6366F1)
                secondaryColor = Color(0xFF8B5CF6)
                accentColor = Color(0xFFEC4899)
                canvasColor = Color(0xFF0C0C0F)
                isDarkTheme = true
                cornerRadius = 8
                density = "Comfortable"
            }
            "rork AI" -> {
                primaryColor = Color(0xFFFFB800)
                secondaryColor = Color(0xFFE11D48)
                accentColor = Color(0xFFF97316)
                canvasColor = Color(0xFF050505)
                isDarkTheme = true
                cornerRadius = 4
                density = "Compact"
            }
            "Higgsfield AI" -> {
                primaryColor = Color(0xFF8A2BE2)
                secondaryColor = Color(0xFFFF007F)
                accentColor = Color(0xFFA78BFA)
                canvasColor = Color(0xFF0A0612)
                isDarkTheme = true
                cornerRadius = 24
                density = "Comfortable"
            }
            "Windows 95 Retro" -> {
                primaryColor = Color(0xFF008080)
                secondaryColor = Color(0xFFC0C0C0)
                accentColor = Color(0xFF000080)
                canvasColor = Color(0xFF008080) // retro teal
                isDarkTheme = false
                cornerRadius = 0
                density = "Compact"
            }
            "Classic Macintosh 1984" -> {
                primaryColor = Color(0xFF0A0A0A)
                secondaryColor = Color(0xFFFFFFFF)
                accentColor = Color(0xFF000000)
                canvasColor = Color(0xFFFFFFFF)
                isDarkTheme = false
                cornerRadius = 0
                density = "Compact"
            }
            "Emerald Matrix" -> {
                primaryColor = Color(0xFF10B981)
                secondaryColor = Color(0xFF84CC16)
                accentColor = Color(0xFF06B6D4)
                canvasColor = Color(0xFF0D1117)
                isDarkTheme = true
                cornerRadius = 10
                density = "Comfortable"
            }
            "Royal Orchid" -> {
                primaryColor = Color(0xFF8B5CF6)
                secondaryColor = Color(0xFFC084FC)
                accentColor = Color(0xFF4C1D95)
                canvasColor = Color(0xFF0A0518)
                isDarkTheme = true
                cornerRadius = 12
                density = "Comfortable"
            }
            "Bubble Blush" -> {
                primaryColor = Color(0xFFEC4899)
                secondaryColor = Color(0xFFFDA4AF)
                accentColor = Color(0xFF4C0519)
                canvasColor = Color(0xFFFFF1F2)
                isDarkTheme = false
                cornerRadius = 16
                density = "Comfortable"
            }
            "Steel Obsidian" -> {
                primaryColor = Color(0xFF3B82F6)
                secondaryColor = Color(0xFF64748B)
                accentColor = Color(0xFF0F766E)
                canvasColor = Color(0xFF0F172A)
                isDarkTheme = true
                cornerRadius = 8
                density = "Comfortable"
            }
            "Vortex Lime" -> {
                primaryColor = Color(0xFF22C55E)
                secondaryColor = Color(0xFF10B981)
                accentColor = Color(0xFFFFFFFF)
                canvasColor = Color(0xFF050505)
                isDarkTheme = true
                cornerRadius = 4
                density = "Compact"
            }
        }
    }
}

// Dynamic properties utilizing AppThemeConfig getters
val SpaceDark: Color
    get() = AppThemeConfig.canvasColor

val GlassDark: Color
    get() = if (AppThemeConfig.isDarkTheme) Color(0xFF1C1C26) else Color(0xFFF1F5F9)

val GlassBorderDark: Color
    get() = if (AppThemeConfig.isDarkTheme) Color(0x14FFFFFF) else Color(0x1A000000)

val CyberViolet: Color
    get() = AppThemeConfig.primaryColor

val ElectricCyan: Color
    get() = AppThemeConfig.secondaryColor

val HotPink: Color
    get() = AppThemeConfig.accentColor

val MutedSlate: Color
    get() = if (AppThemeConfig.isDarkTheme) Color(0xFF94A3B8) else Color(0xFF475569)

val Slate500: Color
    get() = if (AppThemeConfig.isDarkTheme) Color(0xFF64748B) else Color(0xFF64748B)


// Premium Light Palette
val PearlLight = Color(0xFFF8FAFC)
val CardLight = Color(0xFFFFFFFF)
val BorderLight = Color(0xFFE2E8F0)
val RoyalPurple = Color(0xFF6D28D9)
val DeepIndigo = Color(0xFF4F46E5)

// Backward compatible values for defaults if needed
val Purple80 = Color(0xFF6366F1)
val PurpleGrey80 = Color(0xFF94A3B8)
val Pink80 = Color(0xFFEC4899)
val Purple40 = Color(0xFF6D28D9)
val PurpleGrey40 = Color(0xFF4F46E5)
val Pink40 = Color(0xFFEC4899)

