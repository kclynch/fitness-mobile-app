package com.kclynch.fitness90.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Deliberately a separate database file from [AppDatabase]. Adding a table
 * to the existing, already-deployed database would require a version bump
 * and a hand-written migration that can't be tested on a real device from
 * here — getting that wrong would risk the user's existing challenge
 * progress. A brand-new database for a brand-new feature has no such risk:
 * there's nothing to migrate.
 *
 * [CalorieEntry] was added later, inside this same database rather than a
 * new one, since it's a second metric on the same Weight goal. That one
 * migration (1 -> 2) only *adds* a table, so it carries no risk to the
 * existing weight_entries data.
 */
@Database(entities = [WeightEntry::class, CalorieEntry::class], version = 2, exportSchema = false)
abstract class WeightDatabase : RoomDatabase() {
    abstract fun weightDao(): WeightDao
    abstract fun calorieDao(): CalorieDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `calorie_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `epochDay` INTEGER NOT NULL, `calories` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_calorie_entries_epochDay` ON `calorie_entries` (`epochDay`)"
                )
            }
        }

        @Volatile
        private var INSTANCE: WeightDatabase? = null

        fun getInstance(context: Context): WeightDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    WeightDatabase::class.java,
                    "weight.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
        }
    }
}
