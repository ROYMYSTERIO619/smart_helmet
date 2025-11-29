package com.smarthelmet.companion.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/**
 * Dark color scheme for the app.
 * 
 * Optimized for safety and visibility in low-light conditions
 * (e.g., riding at night).
 */
private val DarkColorScheme = darkColorScheme(
    primary = Primary,
    onPrimary = TextPrimaryDark,
    primaryContainer = PrimaryVariant,
    onPrimaryContainer = TextPrimaryDark,
    
    secondary = Secondary,
    onSecondary = TextPrimaryDark,
    secondaryContainer = SecondaryVariant,
    onSecondaryContainer = TextPrimaryDark,
    
    tertiary = Info,
    onTertiary = TextPrimaryDark,
    
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    
    error = Error,
    onError = TextPrimaryDark
)

/**
 * Light color scheme for the app.
 * 
 * Provides good contrast and readability in bright conditions.
 */
private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = TextPrimaryLight,
    primaryContainer = PrimaryVariant,
    onPrimaryContainer = TextPrimaryLight,
    
    secondary = Secondary,
    onSecondary = TextPrimaryLight,
    secondaryContainer = SecondaryVariant,
    onSecondaryContainer = TextPrimaryLight,
    
    tertiary = Info,
    onTertiary = TextPrimaryLight,
    
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    
    error = Error,
    onError = TextPrimaryLight
)

/**
 * Main theme composable for the Smart Helmet app.
 * 
 * Applies Material Design 3 theming with custom colors and typography.
 * Supports both light and dark themes based on user preference.
 * 
 * @param darkTheme Whether to use dark theme (defaults to system setting)
 * @param content The composable content to theme
 */
@Composable
fun SmartHelmetTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.background.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
