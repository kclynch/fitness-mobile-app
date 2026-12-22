package com.kclynch.fitness90.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate

class FinancialRepository(private val db: FinancialDatabase) {

    val allEmergencyFundEntries: Flow<List<EmergencyFundEntry>> = db.emergencyFundDao().observeAll()
    val allRothContributions: Flow<List<RothContributionEntry>> = db.rothContributionDao().observeAll()
    val allFund529Contributions: Flow<List<Fund529ContributionEntry>> = db.fund529ContributionDao().observeAll()

    suspend fun logEmergencyFundBalance(date: LocalDate, balanceUsd: Float) {
        val existing = db.emergencyFundDao().findByDate(date.toEpochDay())
        db.emergencyFundDao().upsert(
            EmergencyFundEntry(id = existing?.id ?: 0, epochDay = date.toEpochDay(), balanceUsd = balanceUsd)
        )
    }

    suspend fun logRothContribution(date: LocalDate, amountUsd: Float) {
        db.rothContributionDao().insert(RothContributionEntry(epochDay = date.toEpochDay(), amountUsd = amountUsd))
    }

    suspend fun logFund529Contribution(date: LocalDate, amountUsd: Float) {
        db.fund529ContributionDao().insert(Fund529ContributionEntry(epochDay = date.toEpochDay(), amountUsd = amountUsd))
    }

    /** Seeds the starting emergency-fund balance exactly once, the first time this screen is ever opened. */
    suspend fun ensureSeeded() {
        if (db.emergencyFundDao().observeAll().first().isNotEmpty()) return
        logEmergencyFundBalance(LocalDate.now(), Goals2027.EMERGENCY_FUND_STARTING_USD)
    }
}
