package com.kclynch.fitness90.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PowerliftingDao {
    @Query("SELECT * FROM lift_entries ORDER BY epochDay ASC, id ASC")
    fun observeAll(): Flow<List<PowerliftingEntry>>

    @Insert
    suspend fun insert(entry: PowerliftingEntry)
}
