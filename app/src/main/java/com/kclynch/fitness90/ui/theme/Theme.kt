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
private val TealContainer = Color(0xFFCCEAE7)
private val OnTealContainer = Color(0xFF003732)
private val Amber = Color(0xFFF59E0B)
private val AmberDark = Color(0xFFFFC978)
private val AmberContainer = Color(0xFFFEF3C7)
private val OnAmberContainer = Color(0xFF7C3E00)
private val SlateGray = Color(0xFF4B5563)
private val SlateGrayDark = Color(0xFFC3CAD3)
private val SlateContainer = Color(0xFFE5E7EB)
private val OnSlateContainer = Color(0xFF374151)
private val AppBackgroundLight = Color(0xFFF7FAF9)
private val AppBackgroundDark = Color(0xFF14201E)
private val TextPrimary = Color(0xFF111827)
private val TextSecondary = Color(0xFF6B7280)
private val BorderGray = Color(0xFFE5E7EB)

/** Fixed brand teal, independent of the current tab's accent — used where the
 * design keeps teal regardless of context (e.g. the day-picker's "today" ring,
 * same way the bottom nav's selected color never changes per tab). */
val BrandTeal = Teal

/** Per-goal accent colors, matching the approved designs — each goal tab's
 * primary CTAs and charts use its own accent rather than the app-wide teal. */
val WeightAccent = Color(0xFF2563EB)
val LiftsAccent = Color(0xFFD97706)
val GolfAccent = Color(0xFF16A34A)
val FinanceAccent = Color(0xFF4F46E5)

/** Neutral border/divider gray used by every bordered card in the designs. */
val AppBorderColor = BorderGray

/** Neutral track color behind every progress bar in the designs. */
val ProgressTrackColor = BorderGray

private val LightColors = lightColorScheme(
    primary = Teal,
    onPrimary = Color.White,
    primaryContainer = TealContainer,
    onPrimaryContainer = OnTealContainer,
    secondary = SlateGray,
    onSecondary = Color.White,
    secondaryContainer = SlateContainer,
    onSecondaryContainer = OnSlateContainer,
    tertiary = Amber,
    onTertiary = Color.White,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = OnAmberContainer,
    background = AppBackgroundLight,
    onBackground = TextPrimary,
    surface = Color.White,
    onSurface = TextPrimary,
    surfaceVariant = SlateContainer,
    onSurfaceVariant = TextSecondary,
    outline = TextSecondary,
    outlineVariant = BorderGray,
    surfaceTint = Teal
)

private val DarkColors = darkColorScheme(
    primary = TealDark,
    secondary = SlateGrayDark,
    tertiary = AmberDark,
    background = AppBackgroundDark,
    surface = Color(0xFF1C2A27),
    surfaceTint = TealDark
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
