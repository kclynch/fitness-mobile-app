package com.kclynch.fitness90.ui.golf

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kclynch.fitness90.data.GolfDatabase
import com.kclynch.fitness90.data.GolfRepository
import com.kclynch.fitness90.data.Goals2027
import com.kclynch.fitness90.data.QuarterMilestone
import com.kclynch.fitness90.data.quarterlyMilestones
import com.kclynch.fitness90.widget.WidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class GolfUiState(
    val bestScore: Int? = null,
    val latestScore: Int? = null,
    val roundsPlayed: Int = 0,
    val scoreOverTime: List<Pair<LocalDate, Float>> = emptyList(),
    val milestones: List<QuarterMilestone> = emptyList(),
    val ifThenPlan: String = "",
    val fairwayHitPercent: Float? = null,
    val greensInRegulationPercent: Float? = null,
    val averagePutts: Float? = null,
    val currentHandicap: Float? = null,
    val handicapOverTime: List<Pair<LocalDate, Float>> = emptyList()
)

class GolfViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GolfRepository(GolfDatabase.getInstance(application))

    private val prefs: SharedPreferences =
        application.getSharedPreferences("golf_prefs", Context.MODE_PRIVATE)

    private val ifThenPlan = MutableStateFlow(prefs.getString(KEY_IF_THEN_PLAN, "") ?: "")

    val uiState: StateFlow<GolfUiState> = combine(
        repository.allRounds,
        ifThenPlan,
        repository.allHandicapEntries
    ) { rounds, plan, handicapEntries ->
        val sorted = rounds.sortedBy { it.epochDay }
        val scoreOverTime = sorted.map { LocalDate.ofEpochDay(it.epochDay) to it.score.toFloat() }

        val fairwayRounds = sorted.filter { it.fairwaysHit != null && it.fairwaysTotal != null }
        val fairwayPercent = fairwayRounds.takeIf { it.isNotEmpty() }?.let { rounds ->
            val hit = rounds.sumOf { it.fairwaysHit ?: 0 }
            val total = rounds.sumOf { it.fairwaysTotal ?: 0 }
            if (total > 0) 100f * hit / total else null
        }

        val girRounds = sorted.filter { it.greensInRegulationHit != null && it.greensInRegulationTotal != null }
        val girPercent = girRounds.takeIf { it.isNotEmpty() }?.let { rounds ->
            val hit = rounds.sumOf { it.greensInRegulationHit ?: 0 }
            val total = rounds.sumOf { it.greensInRegulationTotal ?: 0 }
            if (total > 0) 100f * hit / total else null
        }

        val puttsRounds = sorted.mapNotNull { it.totalPutts }
        val averagePutts = puttsRounds.takeIf { it.isNotEmpty() }?.average()?.toFloat()

        val sortedHandicap = handicapEntries.sortedBy { it.epochDay }
        val handicapOverTime = sortedHandicap.map { LocalDate.ofEpochDay(it.epochDay) to it.handicap }

        // Handicap milestones anchor off the first logged entry once there is
        // one, same as every other goal's quarterly checkpoints — until then
        // they fall back to today and the fixed 2027 starting handicap.
        val (milestoneFromDate, milestoneFromValue) = handicapOverTime.firstOrNull()
            ?: (LocalDate.now() to Goals2027.GOLF_HANDICAP_STARTING)
        val milestones = quarterlyMilestones(
            milestoneFromDate,
            milestoneFromValue,
            Goals2027.DEADLINE,
            Goals2027.GOLF_HANDICAP_TARGET
        )

        GolfUiState(
            bestScore = sorted.minOfOrNull { it.score },
            latestScore = sorted.lastOrNull()?.score,
            roundsPlayed = sorted.size,
            scoreOverTime = scoreOverTime,
            milestones = milestones,
            ifThenPlan = plan,
            fairwayHitPercent = fairwayPercent,
            greensInRegulationPercent = girPercent,
            averagePutts = averagePutts,
            currentHandicap = sortedHandicap.lastOrNull()?.handicap,
            handicapOverTime = handicapOverTime
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GolfUiState())

    fun logRound(
        date: LocalDate,
        score: Int,
        fairwaysHit: Int? = null,
        fairwaysTotal: Int? = null,
        girHit: Int? = null,
        girTotal: Int? = null,
        puttsPerHole: List<Int?>? = null
    ) {
        viewModelScope.launch {
            repository.logRound(date, score, fairwaysHit, fairwaysTotal, girHit, girTotal, puttsPerHole)
        }
    }

    fun logHandicap(date: LocalDate, handicap: Float) {
        viewModelScope.launch {
            repository.logHandicap(date, handicap)
            WidgetUpdater.refresh(getApplication())
        }
    }

    fun setIfThenPlan(plan: String) {
        ifThenPlan.value = plan
        prefs.edit().putString(KEY_IF_THEN_PLAN, plan).apply()
    }

    private companion object {
        const val KEY_IF_THEN_PLAN = "if_then_plan"
    }
}
