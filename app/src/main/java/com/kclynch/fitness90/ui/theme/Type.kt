package com.kclynch.fitness90.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import com.kclynch.fitness90.R

/**
 * [R.font.inter] is a single variable-weight TTF (matching the designs'
 * Inter 400/500/600/700/800 weights), selected per instance via
 * [FontVariation.Settings] rather than bundling five separate static files.
 */
@OptIn(ExperimentalTextApi::class)
private fun interWeight(weight: FontWeight) = Font(
    resId = R.font.inter,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight))
)

val Inter = FontFamily(
    interWeight(FontWeight.Normal),
    interWeight(FontWeight.Medium),
    interWeight(FontWeight.SemiBold),
    interWeight(FontWeight.Bold),
    interWeight(FontWeight.ExtraBold)
)

// Keeps Material3's standard type scale (sizes, line heights, letter
// spacing) and only swaps in Inter plus the designs' heavier display/title
// weights, rather than hand-copying every numeric value.
private val Baseline = Typography()

val Typography = Baseline.copy(
    displayLarge = Baseline.displayLarge.copy(fontFamily = Inter),
    displayMedium = Baseline.displayMedium.copy(fontFamily = Inter),
    displaySmall = Baseline.displaySmall.copy(fontFamily = Inter),
    headlineLarge = Baseline.headlineLarge.copy(fontFamily = Inter, fontWeight = FontWeight.ExtraBold),
    headlineMedium = Baseline.headlineMedium.copy(fontFamily = Inter, fontWeight = FontWeight.ExtraBold),
    headlineSmall = Baseline.headlineSmall.copy(fontFamily = Inter, fontWeight = FontWeight.Bold),
    titleLarge = Baseline.titleLarge.copy(fontFamily = Inter, fontWeight = FontWeight.ExtraBold),
    titleMedium = Baseline.titleMedium.copy(fontFamily = Inter, fontWeight = FontWeight.Bold),
    titleSmall = Baseline.titleSmall.copy(fontFamily = Inter, fontWeight = FontWeight.Bold),
    bodyLarge = Baseline.bodyLarge.copy(fontFamily = Inter),
    bodyMedium = Baseline.bodyMedium.copy(fontFamily = Inter),
    bodySmall = Baseline.bodySmall.copy(fontFamily = Inter),
    labelLarge = Baseline.labelLarge.copy(fontFamily = Inter, fontWeight = FontWeight.Bold),
    labelMedium = Baseline.labelMedium.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold),
    labelSmall = Baseline.labelSmall.copy(fontFamily = Inter)
)
