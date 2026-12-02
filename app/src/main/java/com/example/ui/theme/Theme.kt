package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

enum class ThemeMode {
    SYSTEM, DARK, LIGHT
}

private val DarkColorScheme = darkColorScheme(
    primary = ElectricEmerald,
    onPrimary = Color(0xFF032111),
    primaryContainer = EmeraldContainerDark,
    onPrimaryContainer = EmeraldOnContainerDark,
    secondary = FloodlightGold,
    onSecondary = Color(0xFF291D00),
    secondaryContainer = GoldContainerDark,
    onSecondaryContainer = GoldOnContainerDark,
    tertiary = ChampionsCyan,
    onTertiary = Color(0xFF002130),
    background = PitchNightBg,
    onBackground = OnDarkPrimaryText,
    surface = PitchSurface,
    onSurface = OnDarkPrimaryText,
    surfaceVariant = PitchSurfaceElevated,
    onSurfaceVariant = OnDarkSecondaryText,
    surfaceContainerLow = PitchSurface,
    surfaceContainer = PitchSurfaceElevated,
    surfaceContainerHigh = PitchSurfaceHighlight,
    outline = PitchOutline,
    outlineVariant = Color(0xFF1F322A),
    error = LiveCrimson,
    onError = Color.White
)

private val LightColorScheme = lightColorScheme(
    primary = DaylightEmerald,
    onPrimary = Color.White,
    primaryContainer = DaylightEmeraldContainer,
    onPrimaryContainer = DaylightOnEmeraldContainer,
    secondary = DaylightGold,
    onSecondary = Color.White,
    secondaryContainer = DaylightGoldContainer,
    onSecondaryContainer = DaylightOnGoldContainer,
    tertiary = Color(0xFF0284C7),
    onTertiary = Color.White,
    background = DaylightBg,
    onBackground = OnLightPrimaryText,
    surface = DaylightSurface,
    onSurface = OnLightPrimaryText,
    surfaceVariant = DaylightSurfaceElevated,
    onSurfaceVariant = OnLightSecondaryText,
    surfaceContainerLow = DaylightSurface,
    surfaceContainer = DaylightSurfaceElevated,
    surfaceContainerHigh = Color(0xFFD8E6DF),
    outline = DaylightOutline,
    outlineVariant = Color(0xFFD8E5DE),
    error = Color(0xFFD92B4B),
    onError = Color.White
)

val GolazoShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GolazoTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val isDark = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
    }
    val colorScheme = if (isDark) DarkColorScheme else LightColorScheme

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !isDark
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = !isDark
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = GolazoTypography,
        shapes = GolazoShapes,
        content = content
    )
}
