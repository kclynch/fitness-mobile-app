package com.kclynch.fitness90.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class WeightRepository(private val db: WeightDatabase) {

    val allEntries: Flow<List<WeightEntry>> = db.weightDao().observeAll()
    val allCalorieEntries: Flow<List<CalorieEntry>> = db.calorieDao().observeAll()

    suspend fun logWeight(date: LocalDate, weightLbs: Float) {
        val existing = db.weightDao().findByDate(date.toEpochDay())
        db.weightDao().upsert(
            WeightEntry(id = existing?.id ?: 0, epochDay = date.toEpochDay(), weightLbs = weightLbs)
        )
    }

    suspend fun logCalories(date: LocalDate, calories: Int) {
        val existing = db.calorieDao().findByDate(date.toEpochDay())
        db.calorieDao().upsert(
            CalorieEntry(id = existing?.id ?: 0, epochDay = date.toEpochDay(), calories = calories)
        )
    }
}
