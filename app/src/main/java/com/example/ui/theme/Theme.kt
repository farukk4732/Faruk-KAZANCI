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

enum class AppThemeMode(val title: String) {
    SYSTEM("Sistem Varsayılanı"),
    LIGHT("Açık Tema"),
    DARK("Karanlık Tema"),
    AMOLED("Saf Siyah (AMOLED)")
}

private val ImmersiveDarkScheme = darkColorScheme(
    primary = ImmersivePrimary,
    onPrimary = ImmersiveOnPrimary,
    primaryContainer = ImmersivePrimaryContainer,
    onPrimaryContainer = ImmersiveOnPrimaryContainer,
    secondary = ImmersiveSecondary,
    onSecondary = ImmersiveOnSecondary,
    secondaryContainer = ImmersiveSecondaryContainer,
    onSecondaryContainer = ImmersiveOnSecondaryContainer,
    tertiary = ImmersiveTertiary,
    background = ImmersiveBackground,
    surface = ImmersiveSurface,
    surfaceVariant = ImmersiveSurfaceVariant,
    outline = ImmersiveOutline,
    onBackground = ImmersiveTextPrimary,
    onSurface = ImmersiveTextPrimary,
    onSurfaceVariant = ImmersiveTextSecondary
)

private val ImmersiveLightScheme = lightColorScheme(
    primary = ImmersivePrimaryLight,
    onPrimary = ImmersiveOnPrimaryLight,
    primaryContainer = ImmersivePrimaryContainerLight,
    onPrimaryContainer = ImmersiveOnPrimaryContainerLight,
    secondary = Color(0xFF625B71),
    onSecondary = Color(0xFFFFFFFF),
    tertiary = Color(0xFF7D5260),
    background = ImmersiveBackgroundLight,
    surface = ImmersiveSurfaceLight,
    surfaceVariant = Color(0xFFE7E0EC),
    outline = Color(0xFF79747E),
    onBackground = ImmersiveOnBackgroundLight,
    onSurface = ImmersiveOnSurfaceLight,
    onSurfaceVariant = Color(0xFF49454F)
)

private val AmoledDarkScheme = ImmersiveDarkScheme.copy(
    background = Color.Black,
    surface = Color(0xFF100E14),
    surfaceVariant = Color(0xFF1B1920)
)

@Composable
fun AppTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    themeAccent: ThemeAccent = ThemeAccent.IMMERSIVE,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val isDark = when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK, AppThemeMode.AMOLED -> true
    }

    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        themeMode == AppThemeMode.AMOLED -> {
            AmoledDarkScheme.copy(
                primary = themeAccent.primaryDark,
                primaryContainer = themeAccent.primaryDark.copy(alpha = 0.25f)
            )
        }
        isDark -> {
            ImmersiveDarkScheme.copy(
                primary = themeAccent.primaryDark,
                primaryContainer = themeAccent.primaryDark.copy(alpha = 0.25f)
            )
        }
        else -> {
            ImmersiveLightScheme.copy(
                primary = themeAccent.primaryLight,
                primaryContainer = themeAccent.primaryLight.copy(alpha = 0.15f)
            )
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    themeMode: AppThemeMode = AppThemeMode.DARK,
    themeAccent: ThemeAccent = ThemeAccent.IMMERSIVE,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    AppTheme(themeMode, themeAccent, dynamicColor, content)
}
