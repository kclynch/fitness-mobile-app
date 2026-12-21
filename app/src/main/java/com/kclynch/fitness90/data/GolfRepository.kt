package com.kclynch.fitness90.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class GolfRepository(private val db: GolfDatabase) {

    val allRounds: Flow<List<GolfRoundEntry>> = db.golfDao().observeAll()

    suspend fun logRound(date: LocalDate, score: Int) {
        db.golfDao().insert(GolfRoundEntry(epochDay = date.toEpochDay(), score = score))
    }
}
