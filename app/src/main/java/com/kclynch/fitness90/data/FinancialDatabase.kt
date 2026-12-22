package com.kclynch.fitness90.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

/**
 * Its own database file, same reasoning as [WeightDatabase]/[GolfDatabase]:
 * a brand-new goal area gets a brand-new database rather than sharing one
 * with an unrelated feature.
 */
@Database(
    entities = [EmergencyFundEntry::class, RothContributionEntry::class, Fund529ContributionEntry::class],
    version = 1,
    exportSchema = false
)
abstract class FinancialDatabase : RoomDatabase() {
    abstract fun emergencyFundDao(): EmergencyFundDao
    abstract fun rothContributionDao(): RothContributionDao
    abstract fun fund529ContributionDao(): Fund529ContributionDao

    companion object {
        @Volatile
        private var INSTANCE: FinancialDatabase? = null

        fun getInstance(context: Context): FinancialDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FinancialDatabase::class.java,
                    "financial.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
