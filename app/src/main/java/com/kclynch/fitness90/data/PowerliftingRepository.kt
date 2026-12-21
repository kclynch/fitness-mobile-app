package com.kclynch.fitness90.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class PowerliftingRepository(private val db: PowerliftingDatabase) {

    val allEntries: Flow<List<PowerliftingEntry>> = db.powerliftingDao().observeAll()

    suspend fun logLift(lift: Lift, date: LocalDate, weightLbs: Float) {
        db.powerliftingDao().insert(
            PowerliftingEntry(liftName = lift.name, epochDay = date.toEpochDay(), weightLbs = weightLbs)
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
