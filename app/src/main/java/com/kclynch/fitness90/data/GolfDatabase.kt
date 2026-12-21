package com.kclynch.fitness90.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

/**
 * Its own database file for the same reason as [WeightDatabase] and
 * [PowerliftingDatabase]. Version 2 only *adds* nullable columns for the
 * detailed round stats, so it carries no risk to already-logged rounds.
 *
 * [GolfHandicapEntry] was added later as a second table (version 2 -> 3),
 * same pattern as [WeightDatabase]'s [CalorieEntry] addition — handicap is
 * logged independently of a round, so it needed its own table rather than a
 * column on [GolfRoundEntry].
 */
@Database(entities = [GolfRoundEntry::class, GolfHandicapEntry::class], version = 3, exportSchema = false)
abstract class GolfDatabase : RoomDatabase() {
    abstract fun golfDao(): GolfDao
    abstract fun golfHandicapDao(): GolfHandicapDao

    companion object {
        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE golf_rounds ADD COLUMN fairwaysHit INTEGER")
                db.execSQL("ALTER TABLE golf_rounds ADD COLUMN fairwaysTotal INTEGER")
                db.execSQL("ALTER TABLE golf_rounds ADD COLUMN greensInRegulationHit INTEGER")
                db.execSQL("ALTER TABLE golf_rounds ADD COLUMN greensInRegulationTotal INTEGER")
                db.execSQL("ALTER TABLE golf_rounds ADD COLUMN puttsPerHole TEXT")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `golf_handicap_entries` (`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `epochDay` INTEGER NOT NULL, `handicap` REAL NOT NULL)"
                )
                db.execSQL(
                    "CREATE UNIQUE INDEX IF NOT EXISTS `index_golf_handicap_entries_epochDay` ON `golf_handicap_entries` (`epochDay`)"
                )
            }
        }

        @Volatile
        private var INSTANCE: GolfDatabase? = null

        fun getInstance(context: Context): GolfDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GolfDatabase::class.java,
                    "golf.db"
                ).addMigrations(MIGRATION_1_2, MIGRATION_2_3).build().also { INSTANCE = it }
            }
        }
    }
}
