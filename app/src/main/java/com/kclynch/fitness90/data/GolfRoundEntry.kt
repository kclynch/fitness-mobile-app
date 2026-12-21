package com.kclynch.fitness90.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/** One round of golf: the date it was played and the final score (strokes). */
@Entity(tableName = "golf_rounds")
data class GolfRoundEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val epochDay: Long,
    val score: Int
)
