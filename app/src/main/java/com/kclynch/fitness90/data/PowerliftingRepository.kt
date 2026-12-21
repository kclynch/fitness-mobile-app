package com.kclynch.fitness90.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class PowerliftingRepository(private val db: PowerliftingDatabase) {

    val allEntries: Flow<List<PowerliftingEntry>> = db.powerliftingDao().observeAll()
    val allWorkoutSets: Flow<List<WorkoutSetEntry>> = db.workoutSetDao().observeAll()
    val loggedExerciseNames: Flow<List<String>> = db.workoutSetDao().observeExerciseNames()
    val allProteinEntries: Flow<List<ProteinEntry>> = db.proteinDao().observeAll()

    suspend fun logProtein(date: LocalDate, grams: Int) {
        val existing = db.proteinDao().findByDate(date.toEpochDay())
        db.proteinDao().upsert(
            ProteinEntry(id = existing?.id ?: 0, epochDay = date.toEpochDay(), grams = grams)
        )
    }

    suspend fun logLift(lift: Lift, date: LocalDate, weightLbs: Float) {
        db.powerliftingDao().insert(
            PowerliftingEntry(liftName = lift.name, epochDay = date.toEpochDay(), weightLbs = weightLbs)
        )
    }

    suspend fun logWorkoutSet(exerciseName: String, date: LocalDate, weightLbs: Float, reps: Int) {
        val trimmed = exerciseName.trim()
        if (trimmed.isEmpty()) return
        db.workoutSetDao().insert(
            WorkoutSetEntry(exerciseName = trimmed, epochDay = date.toEpochDay(), weightLbs = weightLbs, reps = reps)
        )
    }

    /** Seeds the starting PRs exactly once, the first time this screen is ever opened. */
    suspend fun ensureSeeded() {
        if (db.powerliftingDao().observeAll().first().isNotEmpty()) return
        val today = LocalDate.now()
        logLift(Lift.SQUAT, today, 265f)
        logLift(Lift.BENCH, today, 235f)
        logLift(Lift.DEADLIFT, today, 365f)
    }
}
