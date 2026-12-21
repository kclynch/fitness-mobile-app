package com.kclynch.fitness90.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Its own database file, same reasoning as [WeightDatabase]: a brand-new
 * feature gets a brand-new database rather than a migration against the
 * existing, already-deployed challenge database.
 *
 * [WorkoutSetEntry] was added later as a second table in this same
 * database (general workout history belongs with the lifting goal). That
 * migration only adds a table, so it carries no risk to logged PRs.
 */
@Database(entities = [PowerliftingEntry::class, WorkoutSetEntry::class], version = 2, exportSchema = false)
abstract class PowerliftingDatabase : RoomDatabase() {
    abstract fun powerliftingDao(): PowerliftingDao
    abstract fun workoutSetDao(): WorkoutSetDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `workout_sets` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `exerciseName` TEXT NOT NULL, `epochDay` INTEGER NOT NULL, `weightLbs` REAL NOT NULL, `reps` INTEGER NOT NULL)"
                )
            }
        }

        @Volatile
        private var INSTANCE: PowerliftingDatabase? = null

        fun getInstance(context: Context): PowerliftingDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    PowerliftingDatabase::class.java,
                    "powerlifting.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
        }
    }
}
