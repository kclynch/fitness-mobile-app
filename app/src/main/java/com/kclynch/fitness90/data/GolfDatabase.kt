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
 */
@Database(entities = [GolfRoundEntry::class], version = 2, exportSchema = false)
abstract class GolfDatabase : RoomDatabase() {
    abstract fun golfDao(): GolfDao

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

        @Volatile
        private var INSTANCE: GolfDatabase? = null

        fun getInstance(context: Context): GolfDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    GolfDatabase::class.java,
                    "golf.db"
                ).addMigrations(MIGRATION_1_2).build().also { INSTANCE = it }
            }
        }
    }
}
