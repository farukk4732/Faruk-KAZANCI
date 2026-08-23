package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// Immersive UI Palette
val ImmersiveBackground = Color(0xFF1C1B1F)
val ImmersiveSurface = Color(0xFF211F26)
val ImmersiveSurfaceCard = Color(0xFF2B2930)
val ImmersiveSurfaceVariant = Color(0xFF313033)
val ImmersiveOutline = Color(0xFF49454F)
val ImmersivePrimary = Color(0xFFD0BCFF)
val ImmersiveOnPrimary = Color(0xFF381E72)
val ImmersivePrimaryContainer = Color(0xFF381E72)
val ImmersiveOnPrimaryContainer = Color(0xFFEADDFF)
val ImmersiveSecondary = Color(0xFFCCC2DC)
val ImmersiveOnSecondary = Color(0xFF332D41)
val ImmersiveSecondaryContainer = Color(0xFF4A4458)
val ImmersiveOnSecondaryContainer = Color(0xFFE8DEF8)
val ImmersiveTertiary = Color(0xFFEFB8C8)
val ImmersiveTextPrimary = Color(0xFFE6E1E5)
val ImmersiveTextSecondary = Color(0xFFCAC4D0)
val ImmersiveTextMuted = Color(0xFF938F99)

// Light Palette (Complementary)
val ImmersivePrimaryLight = Color(0xFF6750A4)
val ImmersiveOnPrimaryLight = Color(0xFFFFFFFF)
val ImmersivePrimaryContainerLight = Color(0xFFEADDFF)
val ImmersiveOnPrimaryContainerLight = Color(0xFF21005D)
val ImmersiveBackgroundLight = Color(0xFFFEF7FF)
val ImmersiveSurfaceLight = Color(0xFFFEF7FF)
val ImmersiveOnBackgroundLight = Color(0xFF1D1B20)
val ImmersiveOnSurfaceLight = Color(0xFF1D1B20)

// Emerald Palette
val EmeraldPrimaryLight = Color(0xFF006C51)
val EmeraldOnPrimaryLight = Color(0xFFFFFFFF)
val EmeraldPrimaryContainerLight = Color(0xFF8CF8CF)
val EmeraldOnPrimaryContainerLight = Color(0xFF002116)
val EmeraldSecondaryLight = Color(0xFF4C6357)
val EmeraldOnSecondaryLight = Color(0xFFFFFFFF)
val EmeraldTertiaryLight = Color(0xFF855400)
val EmeraldBackgroundLight = Color(0xFFFBFDFA)
val EmeraldSurfaceLight = Color(0xFFFFFFFF)
val EmeraldOnBackgroundLight = Color(0xFF191C1B)
val EmeraldOnSurfaceLight = Color(0xFF191C1B)

val EmeraldPrimaryDark = Color(0xFF6FDBB4)
val EmeraldOnPrimaryDark = Color(0xFF003828)
val EmeraldPrimaryContainerDark = Color(0xFF00513C)
val EmeraldOnPrimaryContainerDark = Color(0xFF8CF8CF)
val EmeraldSecondaryDark = Color(0xFFB3CCBE)
val EmeraldOnSecondaryDark = Color(0xFF1E352B)
val EmeraldTertiaryDark = Color(0xFFFFB951)
val EmeraldBackgroundDark = Color(0xFF0F1513)
val EmeraldSurfaceDark = Color(0xFF161F1B)
val EmeraldOnBackgroundDark = Color(0xFFE1E3DF)
val EmeraldOnSurfaceDark = Color(0xFFE1E3DF)

// Gold & Amber Accents
val GoldAccent = Color(0xFFD4AF37)
val GoldAccentDark = Color(0xFFFFD54F)
val MosqueGreen = Color(0xFF1B5E20)
val DarkTealBackground = Color(0xFF0A1E1A)
val CardBackgroundDark = Color(0xFF182A26)
val CardBackgroundLight = Color(0xFFF2F7F4)

// Prayer Highlight Colors
val FajrColor = Color(0xFF80D8FF)
val SunriseColor = Color(0xFFFFB74D)
val DhuhrColor = Color(0xFFFFD54F)
val AsrColor = Color(0xFFFF8A65)
val MaghribColor = Color(0xFFF48FB1)
val IshaColor = Color(0xFFB388FF)

enum class ThemeAccent(val displayName: String, val primaryLight: Color, val primaryDark: Color) {
    IMMERSIVE("İmmersive Lavanta", Color(0xFF6750A4), Color(0xFFD0BCFF)),
    EMERALD("Zümrüt Yeşili", Color(0xFF006C51), Color(0xFF6FDBB4)),
    SAPPHIRE("Safir Mavisi", Color(0xFF00639C), Color(0xFF91CDFF)),
    GOLD("Altın Kehribar", Color(0xFF855400), Color(0xFFFFB951)),
    MIDNIGHT("Gece Karası", Color(0xFF325EA8), Color(0xFFAEC6FF))
}
