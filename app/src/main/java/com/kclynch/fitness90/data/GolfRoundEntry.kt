package com.kclynch.fitness90.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One round of golf: the date, final score, and optional detailed stats.
 * The detailed fields are all nullable since they were added after rounds
 * could already be logged with just a score, and entering them is optional
 * going forward too.
 *
 * [puttsPerHole] is stored as a comma-separated string of up to 18 values
 * (an unset hole is an empty segment, e.g. "4,3,,5") rather than a child
 * table — it's always read and written as a whole round, never queried
 * hole-by-hole, so a child table would add a join for no benefit.
 */
@Entity(tableName = "golf_rounds")
data class GolfRoundEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val epochDay: Long,
    val score: Int,
    val fairwaysHit: Int? = null,
    val fairwaysTotal: Int? = null,
    val greensInRegulationHit: Int? = null,
    val greensInRegulationTotal: Int? = null,
    val puttsPerHole: String? = null
) {
    /** Parses [puttsPerHole] back into per-hole values; null entries are unset holes. */
    fun puttsList(): List<Int?> =
        puttsPerHole?.split(",")?.map { it.trim().toIntOrNull() } ?: emptyList()

    /** Total putts across holes that actually have a value logged, or null if none do. */
    val totalPutts: Int?
        get() = puttsList().filterNotNull().let { if (it.isEmpty()) null else it.sum() }

    companion object {
        const val HOLE_COUNT = 18

        fun encodePutts(perHole: List<Int?>): String =
            perHole.joinToString(",") { it?.toString() ?: "" }
    }
}
