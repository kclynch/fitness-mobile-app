package com.kclynch.fitness90.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One logged Roth IRA contribution. No uniqueness constraint — every
 * contribution is kept and summed cumulatively, same convention as
 * [PowerliftingEntry].
 */
@Entity(tableName = "roth_contribution_entries")
data class RothContributionEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val epochDay: Long,
    val amountUsd: Float
)
