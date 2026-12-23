package com.kclynch.fitness90.ui.weight

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kclynch.fitness90.data.AppDatabase
import com.kclynch.fitness90.data.CalorieEntry
import com.kclynch.fitness90.data.ChallengeDates
import com.kclynch.fitness90.data.ChallengeRepository
import com.kclynch.fitness90.data.DayCompletionCategory
import com.kclynch.fitness90.data.Goals2027
import com.kclynch.fitness90.data.PowerliftingDatabase
import com.kclynch.fitness90.data.PowerliftingRepository
import com.kclynch.fitness90.data.QuarterMilestone
import com.kclynch.fitness90.data.WeightDatabase
import com.kclynch.fitness90.data.WeightEntry
import com.kclynch.fitness90.data.WeightRepository
import com.kclynch.fitness90.data.completionCategory
import com.kclynch.fitness90.data.quarterlyMilestones
import com.kclynch.fitness90.widget.WidgetUpdater
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class WeightUiState(
    val allEntries: List<WeightEntry> = emptyList(),
    val rangeStart: LocalDate = LocalDate.now().minusDays(29),
    val rangeEnd: LocalDate = LocalDate.now(),
    val entriesInRange: List<WeightEntry> = emptyList(),
    val weightChangeInRange: Float? = null,
    val dayCategoryInRange: Map<LocalDate, DayCompletionCategory> = emptyMap(),
    val milestones: List<QuarterMilestone> = emptyList(),
    val ifThenPlan: String = "",
    val allCalorieEntries: List<CalorieEntry> = emptyList(),
    val calorieEntriesInRange: List<CalorieEntry> = emptyList()
)

class WeightViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = WeightRepository(WeightDatabase.getInstance(application))

    // Read-only reuse of the challenge data, purely to correlate day
    // quality with weight on the graph — this doesn't touch the challenge
    // database's schema, so it carries none of the migration risk that
    // kept weight tracking in its own separate database.
    private val challengeRepository = ChallengeRepository(AppDatabase.getInstance(application))

    // Read-only, purely to check whether protein is also logged for a day
    // before auto-checking "Track macros" — logging only calories or only
    // protein isn't tracking macros yet.
    private val powerliftingRepository = PowerliftingRepository(PowerliftingDatabase.getInstance(application))

    // Plain in-memory state doesn't survive the app's process being killed
    // in the background, which reads as "the range keeps resetting" even
    // though nothing was wrong within a single session. Persisting the two
    // dates to SharedPreferences makes the choice stick until the user
    // actually changes it.
    private val prefs: SharedPreferences =
        application.getSharedPreferences("weight_prefs", Context.MODE_PRIVATE)

    private val rangeStart = MutableStateFlow(
        LocalDate.ofEpochDay(
            prefs.getLong(KEY_RANGE_START, LocalDate.now().minusDays(29).toEpochDay())
        )
    )
    private val rangeEnd = MutableStateFlow(
        LocalDate.ofEpochDay(prefs.getLong(KEY_RANGE_END, LocalDate.now().toEpochDay()))
    )

    private val ifThenPlan = MutableStateFlow(prefs.getString(KEY_IF_THEN_PLAN, "") ?: "")

    private val dayCategoryByDate: Flow<Map<LocalDate, DayCompletionCategory>> = combine(
        challengeRepository.challenge,
        challengeRepository.tasks,
        challengeRepository.allChecks
    ) { challenge, tasks, checks ->
        if (challenge == null) {
            emptyMap()
        } else {
            val status = ChallengeDates.status(challenge)
            val checksByDay = checks.groupBy { it.dayNumber }
            (1 until status.todayDayNumber).mapNotNull { day ->
                val completed = checksByDay[day].orEmpty().count { it.isChecked }
                val category = completionCategory(completed, tasks.size) ?: return@mapNotNull null
                status.startDate.plusDays((day - 1).toLong()) to category
            }.toMap()
        }
    }

    // combine() only has typed overloads up to 5 flows, so the weight and
    // calorie entry flows are paired up first to stay within that.
    private val entriesAndCalories: Flow<Pair<List<WeightEntry>, List<CalorieEntry>>> = combine(
        repository.allEntries,
        repository.allCalorieEntries
    ) { entries, calorieEntries -> entries to calorieEntries }

    val uiState: StateFlow<WeightUiState> = combine(
        entriesAndCalories,
        rangeStart,
        rangeEnd,
        dayCategoryByDate,
        ifThenPlan
    ) { (entries, calorieEntries), start, end, categoryByDate, plan ->
        val sorted = entries.sortedBy { it.epochDay }
        val inRange = sorted.filter {
            val date = LocalDate.ofEpochDay(it.epochDay)
            !date.isBefore(start) && !date.isAfter(end)
        }
        val sortedCalories = calorieEntries.sortedBy { it.epochDay }
        val caloriesInRange = sortedCalories.filter {
            val date = LocalDate.ofEpochDay(it.epochDay)
            !date.isBefore(start) && !date.isAfter(end)
        }
        val change = if (inRange.size >= 2) inRange.last().weightLbs - inRange.first().weightLbs else null
        val categoriesInRange = categoryByDate.filterKeys { !it.isBefore(start) && !it.isAfter(end) }
        val milestones = sorted.firstOrNull()?.let { first ->
            quarterlyMilestones(
                LocalDate.ofEpochDay(first.epochDay),
                first.weightLbs,
                Goals2027.DEADLINE,
                Goals2027.WEIGHT_TARGET_LBS
            )
        }.orEmpty()

        WeightUiState(
            allEntries = sorted,
            rangeStart = start,
            rangeEnd = end,
            entriesInRange = inRange,
            weightChangeInRange = change,
            dayCategoryInRange = categoriesInRange,
            milestones = milestones,
            ifThenPlan = plan,
            allCalorieEntries = sortedCalories,
            calorieEntriesInRange = caloriesInRange
        )
    }.stateIn(
        viewModelScope,
        SharingStarted.WhileSubscribed(5000),
        WeightUiState(rangeStart = rangeStart.value, rangeEnd = rangeEnd.value)
    )

    fun logCalories(date: LocalDate, calories: Int) {
        viewModelScope.launch {
            repository.logCalories(date, calories)
            when {
                date.isAfter(rangeEnd.value) -> setRange(rangeStart.value, date)
                date.isBefore(rangeStart.value) -> setRange(date, rangeEnd.value)
            }
            val proteinAlsoLogged = powerliftingRepository.allProteinEntries.first()
                .any { it.epochDay == date.toEpochDay() }
            if (proteinAlsoLogged) {
                challengeRepository.setCheckedForDate("Track macros", date, true)
            }
        }
    }

    fun logWeight(date: LocalDate, weightLbs: Float) {
        viewModelScope.launch {
            repository.logWeight(date, weightLbs)
            // The saved range is a fixed pair of dates, not a rolling
            // "last 30 days" — so it goes stale as real time passes and a
            // freshly logged entry (today's, most commonly) can land
            // outside it. Widen the range just enough to show it.
            when {
                date.isAfter(rangeEnd.value) -> setRange(rangeStart.value, date)
                date.isBefore(rangeStart.value) -> setRange(date, rangeEnd.value)
            }
            challengeRepository.setCheckedForDate("Log weight", date, true)
            WidgetUpdater.refresh(getApplication())
        }
    }

    fun setRange(start: LocalDate, end: LocalDate) {
        val (newStart, newEnd) = if (start.isAfter(end)) end to start else start to end
        rangeStart.value = newStart
        rangeEnd.value = newEnd
        prefs.edit()
            .putLong(KEY_RANGE_START, newStart.toEpochDay())
            .putLong(KEY_RANGE_END, newEnd.toEpochDay())
            .apply()
    }

    fun setIfThenPlan(plan: String) {
        ifThenPlan.value = plan
        prefs.edit().putString(KEY_IF_THEN_PLAN, plan).apply()
    }

    private companion object {
        const val KEY_RANGE_START = "range_start_epoch_day"
        const val KEY_RANGE_END = "range_end_epoch_day"
        const val KEY_IF_THEN_PLAN = "if_then_plan"
    }
}
