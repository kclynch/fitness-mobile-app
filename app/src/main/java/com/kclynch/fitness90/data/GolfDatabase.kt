package com.kclynch.fitness90.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/** Its own database file for the same reason as [WeightDatabase] and [PowerliftingDatabase]. */
@Database(entities = [GolfRoundEntry::class], version = 1, exportSchema = false)
abstract class GolfDatabase : RoomDatabase() {
    abstract fun golfDao(): GolfDao

    companion object {
        @Volatile
        private var INSTANCE: GolfDatabase? = null

        fun getInstance(context: Context): GolfDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GolfDatabase::class.java,
                    "golf.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
