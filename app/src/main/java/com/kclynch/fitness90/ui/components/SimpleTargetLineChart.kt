package com.kclynch.fitness90.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

/** Roughly 1 cm on a typical phone — dp is defined as 1/160 inch, so this is a fixed physical size, not a fraction of the chart. */
private val SecondaryTargetBandHeight = 64.dp

/** The shaded secondary-series target-range band spans the target value ± this fraction. */
private const val SecondaryTargetBandFraction = 0.05f

/**
 * A small line chart (value vs. date) with a dashed horizontal target line,
 * shared by the Lifts and Golf screens. Deliberately a separate component
 * from WeightLineChart rather than a refactor of it, to avoid any risk of
 * regressing the weight graph.
 *
 * The optional secondary series (used by Lifts for protein) gets its own
 * independent y-scale, same approach as the calories overlay on
 * [WeightLineChart] — it's plotted against its own min/max rather than the
 * primary series', since the two metrics are rarely on comparable scales.
 */
@Composable
fun SimpleTargetLineChart(
    points: List<Pair<LocalDate, Float>>,
    targetValue: Float,
    modifier: Modifier = Modifier,
    valueFormatter: (Float) -> String = { "%.0f".format(it) },
    primaryLabel: String? = null,
    secondarySeries: List<Pair<LocalDate, Float>> = emptyList(),
    secondaryTargetValue: Float? = null,
    secondaryLabel: String? = null,
    secondaryColor: Color = Color(0xFF7C3AED),
    secondaryValueFormatter: (Float) -> String = { "%.0f".format(it) }
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val targetColor = MaterialTheme.colorScheme.tertiary
    val showSecondary = secondarySeries.isNotEmpty()

    if (points.isEmpty()) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "Log your first entry to see a graph.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    val rangeStart = points.first().first
    val rangeEnd = points.last().first
    val totalDaySpan = ChronoUnit.DAYS.between(rangeStart, rangeEnd).toFloat().let { if (it < 1f) 1f else it }

    val minValue = points.minOf { it.second }.coerceAtMost(targetValue)
    val maxValue = points.maxOf { it.second }.coerceAtLeast(targetValue)
    val valueSpan = (maxValue - minValue).let { if (it < 1f) 1f else it }
    val dateFormatter = DateTimeFormatter.ofPattern("MMM d")

    Column(modifier = modifier) {
        Text(
            text = valueFormatter(maxValue),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val xFor = { date: LocalDate ->
                val fraction = (ChronoUnit.DAYS.between(rangeStart, date).toFloat() / totalDaySpan).coerceIn(0f, 1f)
                fraction * size.width
            }
            val yFor = { value: Float ->
                val fraction = ((value - minValue) / valueSpan).coerceIn(0f, 1f)
                size.height - fraction * size.height
            }

            val targetY = yFor(targetValue)
            drawLine(
                color = targetColor,
                start = Offset(0f, targetY),
                end = Offset(size.width, targetY),
                strokeWidth = 2.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
            )

            val offsets = points.map { (date, value) -> Offset(x = xFor(date), y = yFor(value)) }

            for (i in 0 until offsets.size - 1) {
                drawLine(
                    color = lineColor,
                    start = offsets[i],
                    end = offsets[i + 1],
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            offsets.forEach { point ->
                drawCircle(color = lineColor, radius = 4.dp.toPx(), center = point)
            }

            if (showSecondary) {
                val secondaryTarget = secondaryTargetValue
                val yForSecondary: (Float) -> Float
                val secondaryCenterY = size.height / 2f

                if (secondaryTarget != null && secondaryTarget > 0f) {
                    // A fixed-height band, not scaled to the data range: the
                    // target sits at the vertical center and ±5% around it
                    // always occupies the same small slice of screen, so a
                    // handful of entries near target don't get stretched
                    // into looking like a dramatic miss.
                    val bandHalfHeightPx = SecondaryTargetBandHeight.toPx() / 2f
                    val pixelsPerUnit = bandHalfHeightPx / (secondaryTarget * SecondaryTargetBandFraction)
                    yForSecondary = { value ->
                        (secondaryCenterY - (value - secondaryTarget) * pixelsPerUnit).coerceIn(0f, size.height)
                    }

                    drawRect(
                        color = secondaryColor.copy(alpha = 0.15f),
                        topLeft = Offset(0f, secondaryCenterY - bandHalfHeightPx),
                        size = androidx.compose.ui.geometry.Size(size.width, bandHalfHeightPx * 2f)
                    )
                    drawLine(
                        color = secondaryColor,
                        start = Offset(0f, secondaryCenterY),
                        end = Offset(size.width, secondaryCenterY),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 8f), 0f)
                    )
                } else {
                    val rawMinSecondary = secondarySeries.minOf { it.second }
                    val rawMaxSecondary = secondarySeries.maxOf { it.second }
                    val (minSecondary, maxSecondary) =
                        paddedSpan(rawMinSecondary, rawMaxSecondary, rawMaxSecondary.coerceAtLeast(1f))
                    val secondarySpan = (maxSecondary - minSecondary).let { if (it < 1f) 1f else it }
                    yForSecondary = { value ->
                        val fraction = ((value - minSecondary) / secondarySpan).coerceIn(0f, 1f)
                        size.height - fraction * size.height
                    }
                }

                val secondaryOffsets = secondarySeries.map { (date, value) ->
                    Offset(x = xFor(date), y = yForSecondary(value))
                }
                for (i in 0 until secondaryOffsets.size - 1) {
                    drawLine(
                        color = secondaryColor,
                        start = secondaryOffsets[i],
                        end = secondaryOffsets[i + 1],
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                    )
                }
                secondaryOffsets.forEach { point ->
                    drawCircle(color = secondaryColor, radius = 3.5.dp.toPx(), center = point)
                }
            }
        }
        Text(
            text = valueFormatter(minValue),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                text = rangeStart.format(dateFormatter),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "Target: ${valueFormatter(targetValue)}",
                style = MaterialTheme.typography.labelSmall,
                color = targetColor
            )
            Text(
                text = rangeEnd.format(dateFormatter),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (showSecondary && (primaryLabel != null || secondaryLabel != null)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                primaryLabel?.let { TargetChartLegendItem(it, lineColor) }
                secondaryLabel?.let { TargetChartLegendItem(it, secondaryColor) }
            }
        }
    }
}

/**
 * Expands [rawMin]..[rawMax] symmetrically, if needed, so the visible span
 * is never less than [minFraction] of [reference] (typically the goal
 * target). Without this, a metric with only a few entries sitting close to
 * its target — protein being the common case — gets its tiny natural range
 * stretched to fill the whole chart height, making a trivial difference
 * look like it's way off.
 */
private fun paddedSpan(rawMin: Float, rawMax: Float, reference: Float, minFraction: Float = 0.1f): Pair<Float, Float> {
    val minSpan = reference * minFraction
    val extra = (minSpan - (rawMax - rawMin)).coerceAtLeast(0f) / 2f
    return (rawMin - extra) to (rawMax + extra)
}

@Composable
private fun TargetChartLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
        Text(
            text = " $label",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
