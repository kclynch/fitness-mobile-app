package com.kclynch.fitness90.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface GolfDao {
    @Query("SELECT * FROM golf_rounds ORDER BY epochDay ASC, id ASC")
    fun observeAll(): Flow<List<GolfRoundEntry>>

    @Insert
    suspend fun insert(entry: GolfRoundEntry)
}
