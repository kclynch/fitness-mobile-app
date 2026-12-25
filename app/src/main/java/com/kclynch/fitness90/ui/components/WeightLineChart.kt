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
import com.kclynch.fitness90.data.CalorieEntry
import com.kclynch.fitness90.data.DayCompletionCategory
import com.kclynch.fitness90.data.WeightEntry
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

private val CalorieColor = Color(0xFFEF6C00)

private val PerfectGreen = Color(0xFF2E7D32)
private val MissedOneGreen = Color(0xFF2E7D32)
private val MissedYellow = Color(0xFFFBC02D)
private val MissedRed = Color(0xFFE53935)

/**
 * Colors the optional "show day quality" overlay on this chart. Used to
 * live alongside [DayCategorySummary] (removed when the day-picker's own
 * color coding was dropped); this is now its only caller.
 */
fun DayCompletionCategory.color(): Color = when (this) {
    DayCompletionCategory.PERFECT -> PerfectGreen
    DayCompletionCategory.GREEN -> MissedOneGreen
    DayCompletionCategory.YELLOW -> MissedYellow
    DayCompletionCategory.RED -> MissedRed
}

@Composable
fun WeightLineChart(
    entries: List<WeightEntry>,
    rangeStart: LocalDate,
    rangeEnd: LocalDate,
    dayCategoryInRange: Map<LocalDate, DayCompletionCategory> = emptyMap(),
    showDayQuality: Boolean = false,
    targetWeight: Float? = null,
    calorieEntries: List<CalorieEntry> = emptyList(),
    showCalories: Boolean = false,
    calorieTarget: Float? = null,
    modifier: Modifier = Modifier
) {
    val lineColor = MaterialTheme.colorScheme.primary
    val targetColor = MaterialTheme.colorScheme.tertiary

    if (entries.size < 2) {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Text(
                text = "Log at least two weigh-ins in this range to see a graph.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
        return
    }

    val minWeight = entries.minOf { it.weightLbs }.let { if (targetWeight != null) minOf(it, targetWeight) else it }
    val maxWeight = entries.maxOf { it.weightLbs }.let { if (targetWeight != null) maxOf(it, targetWeight) else it }
    val weightSpan = (maxWeight - minWeight).let { if (it < 1f) 1f else it }
    val totalDaySpan = ChronoUnit.DAYS.between(rangeStart, rangeEnd).toFloat().let { if (it < 1f) 1f else it }
    val dateFormatter = DateTimeFormatter.ofPattern("MMM d")

    Column(modifier = modifier) {
        Text(
            text = "%.1f lbs".format(maxWeight),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            val xForDate = { date: LocalDate ->
                val xFraction = (ChronoUnit.DAYS.between(rangeStart, date).toFloat() / totalDaySpan).coerceIn(0f, 1f)
                xFraction * size.width
            }
            val yForWeight = { weight: Float ->
                val yFraction = ((weight - minWeight) / weightSpan).coerceIn(0f, 1f)
                size.height - yFraction * size.height
            }

            if (targetWeight != null) {
                val targetY = yForWeight(targetWeight)
                drawLine(
                    color = targetColor,
                    start = Offset(0f, targetY),
                    end = Offset(size.width, targetY),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(14f, 10f), 0f)
                )
            }

            val points = entries.map { entry ->
                val date = LocalDate.ofEpochDay(entry.epochDay)
                Offset(x = xForDate(date), y = yForWeight(entry.weightLbs))
            }

            for (i in 0 until points.size - 1) {
                // The segment running right from a given day's point takes
                // that day's quality color, up until the next point.
                val segmentDate = LocalDate.ofEpochDay(entries[i].epochDay)
                val category = if (showDayQuality) dayCategoryInRange[segmentDate] else null
                val segmentColor = category?.color() ?: lineColor
                drawLine(
                    color = segmentColor,
                    start = points[i],
                    end = points[i + 1],
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }
            points.forEach { point ->
                drawCircle(color = lineColor, radius = 4.dp.toPx(), center = point)
            }

            if (showCalories && calorieEntries.isNotEmpty()) {
                val rawMinCal = calorieEntries.minOf { it.calories }
                    .let { if (calorieTarget != null) minOf(it, calorieTarget.toInt()) else it }
                    .toFloat()
                val rawMaxCal = calorieEntries.maxOf { it.calories }
                    .let { if (calorieTarget != null) maxOf(it, calorieTarget.toInt()) else it }
                    .toFloat()
                val (minCal, maxCal) = paddedSpan(rawMinCal, rawMaxCal, calorieTarget ?: rawMaxCal.coerceAtLeast(1f))
                val calorieSpan = (maxCal - minCal).let { if (it < 1f) 1f else it }
                val yForCalories = { calories: Float ->
                    val fraction = ((calories - minCal) / calorieSpan).coerceIn(0f, 1f)
                    size.height - fraction * size.height
                }

                if (calorieTarget != null) {
                    val calorieTargetY = yForCalories(calorieTarget)
                    drawLine(
                        color = CalorieColor,
                        start = Offset(0f, calorieTargetY),
                        end = Offset(size.width, calorieTargetY),
                        strokeWidth = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 8f), 0f)
                    )
                }

                val caloriePoints = calorieEntries.map { entry ->
                    val date = LocalDate.ofEpochDay(entry.epochDay)
                    Offset(x = xForDate(date), y = yForCalories(entry.calories.toFloat()))
                }
                for (i in 0 until caloriePoints.size - 1) {
                    drawLine(
                        color = CalorieColor,
                        start = caloriePoints[i],
                        end = caloriePoints[i + 1],
                        strokeWidth = 3.dp.toPx(),
                        cap = StrokeCap.Round,
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f)
                    )
                }
                caloriePoints.forEach { point ->
                    drawCircle(color = CalorieColor, radius = 3.5.dp.toPx(), center = point)
                }
            }
        }
        Text(
            text = "%.1f lbs".format(minWeight),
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
                text = rangeEnd.format(dateFormatter),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        if (showDayQuality) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                DayQualityLegendItem("0-1 missed", DayCompletionCategory.GREEN.color())
                DayQualityLegendItem("Missed 2-3", DayCompletionCategory.YELLOW.color())
                DayQualityLegendItem("Missed 4+", DayCompletionCategory.RED.color())
            }
        }
        if (showCalories && calorieEntries.isNotEmpty()) {
            DayQualityLegendItem(
                label = if (calorieTarget != null) "Calories (target ${calorieTarget.toInt()})" else "Calories",
                color = CalorieColor
            )
        }
    }
}

/**
 * Expands [rawMin]..[rawMax] symmetrically, if needed, so the visible span
 * is never less than [minFraction] of [reference] (typically the goal
 * target). Without this, a metric with only a few entries sitting close to
 * its target — calories being the common case — gets its tiny natural range
 * stretched to fill the whole chart height, making a trivial difference
 * (e.g. 7 kcal off a 2500 target) look like it's way off.
 */
private fun paddedSpan(rawMin: Float, rawMax: Float, reference: Float, minFraction: Float = 0.1f): Pair<Float, Float> {
    val minSpan = reference * minFraction
    val extra = (minSpan - (rawMax - rawMin)).coerceAtLeast(0f) / 2f
    return (rawMin - extra) to (rawMax + extra)
}

@Composable
private fun DayQualityLegendItem(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).background(color, CircleShape))
        Text(
            text = " $label",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
