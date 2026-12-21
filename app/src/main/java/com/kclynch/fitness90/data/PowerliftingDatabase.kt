package com.kclynch.fitness90.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Its own database file, same reasoning as [WeightDatabase]: a brand-new
 * feature gets a brand-new database rather than a migration against the
 * existing, already-deployed challenge database.
 */
@Database(entities = [PowerliftingEntry::class], version = 1, exportSchema = false)
abstract class PowerliftingDatabase : RoomDatabase() {
    abstract fun powerliftingDao(): PowerliftingDao

    companion object {
        @Volatile
        private var INSTANCE: PowerliftingDatabase? = null

        fun getInstance(context: Context): PowerliftingDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PowerliftingDatabase::class.java,
                    "powerlifting.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
