package com.kclynch.fitness90.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EmergencyFundDao {
    @Query("SELECT * FROM emergency_fund_entries ORDER BY epochDay ASC")
    fun observeAll(): Flow<List<EmergencyFundEntry>>

    @Query("SELECT * FROM emergency_fund_entries WHERE epochDay = :epochDay LIMIT 1")
    suspend fun findByDate(epochDay: Long): EmergencyFundEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: EmergencyFundEntry)
}

@Dao
interface RothContributionDao {
    @Query("SELECT * FROM roth_contribution_entries ORDER BY epochDay ASC, id ASC")
    fun observeAll(): Flow<List<RothContributionEntry>>

    @Insert
    suspend fun insert(entry: RothContributionEntry)
}

@Dao
interface Fund529ContributionDao {
    @Query("SELECT * FROM fund529_contribution_entries ORDER BY epochDay ASC, id ASC")
    fun observeAll(): Flow<List<Fund529ContributionEntry>>

    @Insert
    suspend fun insert(entry: Fund529ContributionEntry)
}
