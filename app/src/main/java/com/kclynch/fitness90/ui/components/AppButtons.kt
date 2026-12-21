package com.kclynch.fitness90.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** Button corner radius used across the designs — plain [Button]/[OutlinedButton] hard-code a fully-rounded pill shape otherwise. */
private val AppButtonShape = RoundedCornerShape(12.dp)
private val AppButtonContentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)

/** Solid, accent-colored filled button matching the design's primary CTAs. */
@Composable
fun AppFilledButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = AppButtonShape,
        contentPadding = AppButtonContentPadding,
        content = content
    )
}

/** White background, accent-colored border + text — the design's secondary buttons. */
@Composable
fun AppOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = AppButtonShape,
        contentPadding = AppButtonContentPadding,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        content = content
    )
}

/**
 * Light tinted "chip" button (e.g. Lifts' amber "Log PR") — within a
 * [GoalAccentTheme], `tertiaryContainer` is the base theme's light amber and
 * `primary` is the tab's own accent, which happens to match the design's
 * amber-on-amber chip exactly.
 */
@Composable
fun AppTonalButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier,
        enabled = enabled,
        shape = RoundedCornerShape(10.dp),
        contentPadding = AppButtonContentPadding,
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.tertiaryContainer,
            contentColor = MaterialTheme.colorScheme.primary,
            disabledContainerColor = MaterialTheme.colorScheme.tertiaryContainer,
            disabledContentColor = MaterialTheme.colorScheme.primary
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp, pressedElevation = 0.dp),
        content = content
    )
}
