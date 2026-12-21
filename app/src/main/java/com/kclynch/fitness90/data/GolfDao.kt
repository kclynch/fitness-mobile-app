package com.kclynch.fitness90.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GolfDao {
    @Query("SELECT * FROM golf_rounds ORDER BY epochDay ASC, id ASC")
    fun observeAll(): Flow<List<GolfRoundEntry>>

    @Insert
    suspend fun insert(entry: GolfRoundEntry)
}

@Dao
interface GolfHandicapDao {
    @Query("SELECT * FROM golf_handicap_entries ORDER BY epochDay ASC")
    fun observeAll(): Flow<List<GolfHandicapEntry>>

    @Query("SELECT * FROM golf_handicap_entries WHERE epochDay = :epochDay LIMIT 1")
    suspend fun findByDate(epochDay: Long): GolfHandicapEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: GolfHandicapEntry)
}
