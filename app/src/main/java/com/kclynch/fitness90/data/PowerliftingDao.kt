package com.kclynch.fitness90.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PowerliftingDao {
    @Query("SELECT * FROM lift_entries ORDER BY epochDay ASC, id ASC")
    fun observeAll(): Flow<List<PowerliftingEntry>>

    @Insert
    suspend fun insert(entry: PowerliftingEntry)
}

@Dao
interface WorkoutSetDao {
    @Query("SELECT * FROM workout_sets ORDER BY epochDay DESC, id DESC")
    fun observeAll(): Flow<List<WorkoutSetEntry>>

    @Query("SELECT DISTINCT exerciseName FROM workout_sets ORDER BY exerciseName ASC")
    fun observeExerciseNames(): Flow<List<String>>

    @Insert
    suspend fun insert(entry: WorkoutSetEntry)
}

@Dao
interface ProteinDao {
    @Query("SELECT * FROM protein_entries ORDER BY epochDay ASC")
    fun observeAll(): Flow<List<ProteinEntry>>

    @Query("SELECT * FROM protein_entries WHERE epochDay = :epochDay LIMIT 1")
    suspend fun findByDate(epochDay: Long): ProteinEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entry: ProteinEntry)
}
