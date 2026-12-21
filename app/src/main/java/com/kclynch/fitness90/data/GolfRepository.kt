package com.kclynch.fitness90.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class GolfRepository(private val db: GolfDatabase) {

    val allRounds: Flow<List<GolfRoundEntry>> = db.golfDao().observeAll()
    val allHandicapEntries: Flow<List<GolfHandicapEntry>> = db.golfHandicapDao().observeAll()

    suspend fun logHandicap(date: LocalDate, handicap: Float) {
        val existing = db.golfHandicapDao().findByDate(date.toEpochDay())
        db.golfHandicapDao().upsert(
            GolfHandicapEntry(id = existing?.id ?: 0, epochDay = date.toEpochDay(), handicap = handicap)
        )
    }

    suspend fun logRound(
        date: LocalDate,
        score: Int,
        fairwaysHit: Int? = null,
        fairwaysTotal: Int? = null,
        greensInRegulationHit: Int? = null,
        greensInRegulationTotal: Int? = null,
        puttsPerHole: List<Int?>? = null
    ) {
        db.golfDao().insert(
            GolfRoundEntry(
                epochDay = date.toEpochDay(),
                score = score,
                fairwaysHit = fairwaysHit,
                fairwaysTotal = fairwaysTotal,
                greensInRegulationHit = greensInRegulationHit,
                greensInRegulationTotal = greensInRegulationTotal,
                puttsPerHole = puttsPerHole
                    ?.takeIf { it.any { hole -> hole != null } }
                    ?.let { GolfRoundEntry.encodePutts(it) }
            )
        )
    }
}
