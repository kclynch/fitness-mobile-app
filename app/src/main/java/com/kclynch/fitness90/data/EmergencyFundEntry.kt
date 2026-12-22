package com.kclynch.fitness90.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * A single logged emergency-fund balance for a given calendar day. Unique
 * on epochDay so logging a second value for the same day edits it in
 * place, same convention as [GolfHandicapEntry]/[ProteinEntry].
 */
@Entity(
    tableName = "emergency_fund_entries",
    indices = [Index(value = ["epochDay"], unique = true)]
)
data class EmergencyFundEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val epochDay: Long,
    val balanceUsd: Float
)
