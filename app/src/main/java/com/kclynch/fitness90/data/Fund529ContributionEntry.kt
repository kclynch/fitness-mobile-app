package com.kclynch.fitness90.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One logged 529 plan contribution. No uniqueness constraint — every
 * contribution is kept and summed cumulatively, same convention as
 * [RothContributionEntry].
 */
@Entity(tableName = "fund529_contribution_entries")
data class Fund529ContributionEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val epochDay: Long,
    val amountUsd: Float
)
