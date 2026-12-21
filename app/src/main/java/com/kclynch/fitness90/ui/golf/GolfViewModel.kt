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
    val ifThenPlan: String = ""
)

class GolfViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = GolfRepository(GolfDatabase.getInstance(application))

    private val prefs: SharedPreferences =
        application.getSharedPreferences("golf_prefs", Context.MODE_PRIVATE)

    private val ifThenPlan = MutableStateFlow(prefs.getString(KEY_IF_THEN_PLAN, "") ?: "")

    val uiState: StateFlow<GolfUiState> = combine(
        repository.allRounds,
        ifThenPlan
    ) { rounds, plan ->
        val sorted = rounds.sortedBy { it.epochDay }
        val scoreOverTime = sorted.map { LocalDate.ofEpochDay(it.epochDay) to it.score.toFloat() }

        val milestones = scoreOverTime.firstOrNull()?.let { (firstDate, firstScore) ->
            quarterlyMilestones(firstDate, firstScore, Goals2027.DEADLINE, Goals2027.GOLF_SCORE_TARGET.toFloat())
        }.orEmpty()

        GolfUiState(
            bestScore = sorted.minOfOrNull { it.score },
            latestScore = sorted.lastOrNull()?.score,
            roundsPlayed = sorted.size,
            scoreOverTime = scoreOverTime,
            milestones = milestones,
            ifThenPlan = plan
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), GolfUiState())

    fun logRound(date: LocalDate, score: Int) {
        viewModelScope.launch { repository.logRound(date, score) }
    }

    fun setIfThenPlan(plan: String) {
        ifThenPlan.value = plan
        prefs.edit().putString(KEY_IF_THEN_PLAN, plan).apply()
    }

    private companion object {
        const val KEY_IF_THEN_PLAN = "if_then_plan"
    }
}
