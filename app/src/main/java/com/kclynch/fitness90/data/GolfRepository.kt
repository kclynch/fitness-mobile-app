package com.kclynch.fitness90.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate

class GolfRepository(private val db: GolfDatabase) {

    val allRounds: Flow<List<GolfRoundEntry>> = db.golfDao().observeAll()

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
