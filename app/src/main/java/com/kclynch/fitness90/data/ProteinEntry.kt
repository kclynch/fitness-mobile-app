package com.kclynch.fitness90.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Grams of protein logged for a given calendar day. Unique on epochDay so
 * logging a second value for the same day edits it in place, same
 * convention as [WeightEntry] and [CalorieEntry].
 */
@Entity(
    tableName = "protein_entries",
    indices = [Index(value = ["epochDay"], unique = true)]
)
data class ProteinEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val epochDay: Long,
    val grams: Int
)
