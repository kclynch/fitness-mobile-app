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
 *
 * [ProteinEntry] was added later still (version 2 -> 3), same pattern as
 * [WeightDatabase]'s [CalorieEntry] addition — protein is a second daily
 * metric supporting the lifting goal.
 */
@Database(
    entities = [PowerliftingEntry::class, WorkoutSetEntry::class, ProteinEntry::class],
    version = 3,
    exportSchema = false
)
abstract class PowerliftingDatabase : RoomDatabase() {
    abstract fun powerliftingDao(): PowerliftingDao
    abstract fun workoutSetDao(): WorkoutSetDao
    abstract fun proteinDao(): ProteinDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `workout_sets` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `exerciseName` TEXT NOT NULL, `epochDay` INTEGER NOT NULL, `weightLbs` REAL NOT NULL, `reps` INTEGER NOT NULL)"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `protein_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `epochDay` INTEGER NOT NULL, `grams` INTEGER NOT NULL)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_protein_entries_epochDay` ON `protein_entries` (`epochDay`)"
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
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { INSTANCE = it }
            }
        }
    }
}
