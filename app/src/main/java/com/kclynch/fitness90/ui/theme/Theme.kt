package com.kclynch.fitness90.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val Teal = Color(0xFF0F766E)
private val TealDark = Color(0xFF6FD3C7)
private val Amber = Color(0xFFF59E0B)
private val AmberDark = Color(0xFFFFC978)
private val SlateGray = Color(0xFF4B5563)
private val SlateGrayDark = Color(0xFFC3CAD3)
private val AppBackgroundLight = Color(0xFFF7FAF9)
private val AppBackgroundDark = Color(0xFF14201E)

/** Per-goal accent colors, matching the approved designs — each goal tab's
 * primary CTAs and charts use its own accent rather than the app-wide teal. */
val WeightAccent = Color(0xFF2563EB)
val LiftsAccent = Color(0xFFD97706)
val GolfAccent = Color(0xFF16A34A)

private val LightColors = lightColorScheme(
    primary = Teal,
    secondary = SlateGray,
    tertiary = Amber,
    background = AppBackgroundLight,
    surface = Color.White
)

private val DarkColors = darkColorScheme(
    primary = TealDark,
    secondary = SlateGrayDark,
    tertiary = AmberDark,
    background = AppBackgroundDark,
    surface = Color(0xFF1C2A27)
)

@Composable
fun Fitness90Theme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Off by default: Material You's wallpaper-derived palette otherwise
    // overrides the app's own brand colors entirely on Android 12+.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

/**
 * Swaps just [accent] in for the current primary color, keeping everything
 * else (background, surface, tertiary target-line color, etc.) from the
 * surrounding theme. Used to give each goal tab its own CTA/chart accent —
 * blue for Weight, amber for Lifts, green for Golf — over the app-wide teal.
 */
@Composable
fun GoalAccentTheme(accent: Color, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MaterialTheme.colorScheme.copy(primary = accent, onPrimary = Color.White),
        typography = MaterialTheme.typography,
        content = content
    )
}
