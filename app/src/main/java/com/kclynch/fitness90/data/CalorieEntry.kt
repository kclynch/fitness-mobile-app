package com.kclynch.fitness90.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Total calories consumed on a given calendar day. Unique on epochDay so
 * logging a second total for the same day edits it in place, same as
 * [WeightEntry].
 */
@Entity(
    tableName = "calorie_entries",
    indices = [Index(value = ["epochDay"], unique = true)]
)
data class CalorieEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val epochDay: Long,
    val calories: Int
)
