package com.kclynch.fitness90.ui.powerlifting

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kclynch.fitness90.data.AppDatabase
import com.kclynch.fitness90.data.ChallengeRepository
import com.kclynch.fitness90.data.Goals2027
import com.kclynch.fitness90.data.Lift
import com.kclynch.fitness90.data.PowerliftingDatabase
import com.kclynch.fitness90.data.PowerliftingRepository
import com.kclynch.fitness90.data.ProteinEntry
import com.kclynch.fitness90.data.QuarterMilestone
import com.kclynch.fitness90.data.WeightDatabase
import com.kclynch.fitness90.data.WeightRepository
import com.kclynch.fitness90.data.WorkoutSetEntry
import com.kclynch.fitness90.data.quarterlyMilestones
import com.kclynch.fitness90.widget.WidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class PowerliftingUiState(
    val bestByLift: Map<Lift, Float> = emptyMap(),
    val total: Float = 0f,
    val totalOverTime: List<Pair<LocalDate, Float>> = emptyList(),
    val milestones: List<QuarterMilestone> = emptyList(),
    val ifThenPlan: String = "",
    val workoutSets: List<WorkoutSetEntry> = emptyList(),
    val exerciseSuggestions: List<String> = WorkoutSetEntry.COMMON_EXERCISES,
    val proteinEntries: List<ProteinEntry> = emptyList(),
    val proteinOverTime: List<Pair<LocalDate, Float>> = emptyList()
)

class PowerliftingViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = PowerliftingRepository(PowerliftingDatabase.getInstance(application))

    private val challengeRepository = ChallengeRepository(AppDatabase.getInstance(application))

    // Read-only, purely to check whether calories are also logged for a day
    // before auto-checking "Track macros" — logging only protein isn't
    // tracking macros yet.
    private val weightRepository = WeightRepository(WeightDatabase.getInstance(application))

    private val prefs: SharedPreferences =
        application.getSharedPreferences("powerlifting_prefs", Context.MODE_PRIVATE)

    private val ifThenPlan = MutableStateFlow(prefs.getString(KEY_IF_THEN_PLAN, "") ?: "")

    init {
        viewModelScope.launch { repository.ensureSeeded() }
    }

    val uiState: StateFlow<PowerliftingUiState> = combine(
        repository.allEntries,
        ifThenPlan,
        repository.allWorkoutSets,
        repository.loggedExerciseNames,
        repository.allProteinEntries
    ) { entries, plan, workoutSets, loggedNames, proteinEntries ->
        val sorted = entries.sortedBy { it.epochDay }

        val bestByLift = mutableMapOf<Lift, Float>()
        val totalOverTime = mutableListOf<Pair<LocalDate, Float>>()
        sorted.groupBy { it.epochDay }.forEach { (epochDay, dayEntries) ->
            dayEntries.forEach { entry ->
                val currentBest = bestByLift.getOrDefault(entry.lift, 0f)
                if (entry.weightLbs > currentBest) {
                    bestByLift[entry.lift] = entry.weightLbs
                }
            }
            // One point per day — its end-of-day cumulative total — not one per logged set.
            totalOverTime.add(LocalDate.ofEpochDay(epochDay) to bestByLift.values.sum())
        }

        val milestones = totalOverTime.firstOrNull()?.let { (firstDate, firstTotal) ->
            quarterlyMilestones(firstDate, firstTotal, Goals2027.DEADLINE, Goals2027.POWERLIFTING_TOTAL_TARGET_LBS)
        }.orEmpty()

        val suggestions = (WorkoutSetEntry.COMMON_EXERCISES + loggedNames).distinct()

        val sortedProtein = proteinEntries.sortedBy { it.epochDay }
        val proteinOverTime = sortedProtein.map { LocalDate.ofEpochDay(it.epochDay) to it.grams.toFloat() }

        PowerliftingUiState(
            bestByLift = bestByLift,
            total = bestByLift.values.sum(),
            totalOverTime = totalOverTime,
            milestones = milestones,
            ifThenPlan = plan,
            workoutSets = workoutSets,
            exerciseSuggestions = suggestions,
            proteinEntries = sortedProtein,
            proteinOverTime = proteinOverTime
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PowerliftingUiState())

    fun logLift(lift: Lift, date: LocalDate, weightLbs: Float) {
        viewModelScope.launch {
            repository.logLift(lift, date, weightLbs)
            WidgetUpdater.refresh(getApplication())
        }
    }

    fun logWorkoutSet(exerciseName: String, date: LocalDate, weightLbs: Float, reps: Int) {
        viewModelScope.launch { repository.logWorkoutSet(exerciseName, date, weightLbs, reps) }
    }

    fun logProtein(date: LocalDate, grams: Int) {
        viewModelScope.launch {
            repository.logProtein(date, grams)
            val caloriesAlsoLogged = weightRepository.allCalorieEntries.first()
                .any { it.epochDay == date.toEpochDay() }
            if (caloriesAlsoLogged) {
                challengeRepository.setCheckedForDate("Track macros", date, true)
            }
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
