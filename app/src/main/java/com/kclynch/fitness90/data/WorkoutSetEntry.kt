package com.kclynch.fitness90.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One logged set of any exercise — general strength-training history,
 * separate from [PowerliftingEntry] (which is specifically the three PR
 * lifts counted toward the 1000 lb total goal). [exerciseName] is free
 * text rather than an enum so the user can log anything, including
 * exercises they type in for the first time.
 */
@Entity(tableName = "workout_sets")
data class WorkoutSetEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val exerciseName: String,
    val epochDay: Long,
    val weightLbs: Float,
    val reps: Int
) {
    companion object {
        /** Starting suggestions for the exercise typeahead before anything's been logged. */
        val COMMON_EXERCISES = listOf(
            "Squat",
            "Bench Press",
            "Deadlift",
            "Overhead Press",
            "Barbell Row",
            "Pull-up",
            "Leg Press",
            "Romanian Deadlift",
            "Incline Bench Press",
            "Lat Pulldown"
        )
    }
}
