package com.kclynch.fitness90.data

import androidx.room.Entity
import androidx.room.Ignore
import androidx.room.PrimaryKey

enum class Lift(val displayName: String) {
    SQUAT("Squat"),
    BENCH("Bench Press"),
    DEADLIFT("Deadlift")
}

/**
 * One logged attempt at a lift. Every attempt is kept (not just the
 * current best) so progress toward the PR can be charted over time.
 *
 * [liftName] stores [Lift.name] as plain text rather than the enum itself,
 * to avoid depending on Room's version-specific native enum support.
 */
@Entity(tableName = "lift_entries")
data class PowerliftingEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val liftName: String,
    val epochDay: Long,
    val weightLbs: Float
) {
    @Ignore
    val lift: Lift = Lift.valueOf(liftName)
}
