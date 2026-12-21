package com.kclynch.fitness90.data

import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Breaking a big, distant goal into smaller checkpoints ("chunking") is one
 * of the more consistently useful findings in goal-setting research — it
 * makes a year-away target feel reachable in the near term.
 */
data class QuarterMilestone(val label: String, val date: LocalDate, val targetValue: Float)

/**
 * Linearly interpolates between a starting point and the goal across the
 * four 2027 quarter-end checkpoints. Works regardless of whether the metric
 * is meant to rise (lift totals) or fall (weight, golf score).
 */
fun quarterlyMilestones(
    fromDate: LocalDate,
    fromValue: Float,
    toDate: LocalDate,
    toValue: Float
): List<QuarterMilestone> {
    val quarterEnds = listOf(
        "Q1 2027" to LocalDate.of(2027, 3, 31),
        "Q2 2027" to LocalDate.of(2027, 6, 30),
        "Q3 2027" to LocalDate.of(2027, 9, 30),
        "Q4 2027" to toDate
    )
    val totalDays = ChronoUnit.DAYS.between(fromDate, toDate).toFloat().coerceAtLeast(1f)
    return quarterEnds.map { (label, date) ->
        val elapsedDays = ChronoUnit.DAYS.between(fromDate, date).toFloat().coerceIn(0f, totalDays)
        val fraction = elapsedDays / totalDays
        QuarterMilestone(label, date, fromValue + (toValue - fromValue) * fraction)
    }
}
