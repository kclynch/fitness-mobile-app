package com.kclynch.fitness90.data

import java.time.LocalDate

/**
 * The three fixed 2027 goals this app is built around. Kept as plain
 * constants rather than user-editable settings since they were set once,
 * deliberately, with specific numbers — not something to drift by accident.
 */
object Goals2027 {
    val DEADLINE: LocalDate = LocalDate.of(2027, 12, 31)

    const val WEIGHT_STARTING_LBS = 355f
    const val WEIGHT_TARGET_LBS = 300f

    const val POWERLIFTING_STARTING_TOTAL_LBS = 865f
    const val POWERLIFTING_TOTAL_TARGET_LBS = 1000f

    const val GOLF_HANDICAP_STARTING = 21.4f
    const val GOLF_HANDICAP_TARGET = 18.0f

    /** Daily calorie ceiling supporting the weight goal, not a goal of its own. */
    const val DAILY_CALORIE_TARGET_KCAL = 2500

    /** Daily protein target supporting the lifting goal, not a goal of its own. */
    const val DAILY_PROTEIN_TARGET_G = 235
}
