package com.kclynch.fitness90.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A single logged handicap index for a given calendar day. Unique on
 * epochDay so logging a second value for the same day edits it in place,
 * same convention as [WeightEntry].
 */
@Entity(
    tableName = "golf_handicap_entries",
    indices = [Index(value = ["epochDay"], unique = true)]
)
data class GolfHandicapEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val epochDay: Long,
    val handicap: Float
)
