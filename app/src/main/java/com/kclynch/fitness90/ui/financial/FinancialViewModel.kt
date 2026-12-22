package com.kclynch.fitness90.ui.financial

import android.app.Application
import android.content.Context
import android.content.SharedPreferences
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.kclynch.fitness90.data.FinancialDatabase
import com.kclynch.fitness90.data.FinancialRepository
import com.kclynch.fitness90.data.Goals2027
import com.kclynch.fitness90.widget.WidgetUpdater
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class FinancialUiState(
    val emergencyFundBalance: Float = Goals2027.EMERGENCY_FUND_STARTING_USD,
    val emergencyFundOverTime: List<Pair<LocalDate, Float>> = emptyList(),
    val rothContributed: Float = 0f,
    val rothOverTime: List<Pair<LocalDate, Float>> = emptyList(),
    val fund529Contributed: Float = 0f,
    val fund529OverTime: List<Pair<LocalDate, Float>> = emptyList(),
    val fund529Opened: Boolean = false,
    val fund529OpenedDate: LocalDate? = null,
    val ifThenPlan: String = ""
)

class FinancialViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = FinancialRepository(FinancialDatabase.getInstance(application))

    private val prefs: SharedPreferences =
        application.getSharedPreferences("financial_prefs", Context.MODE_PRIVATE)

    private val ifThenPlan = MutableStateFlow(prefs.getString(KEY_IF_THEN_PLAN, "") ?: "")
    private val fund529OpenedEpochDay = MutableStateFlow(prefs.getLong(KEY_529_OPENED_EPOCH_DAY, -1L))

    init {
        viewModelScope.launch { repository.ensureSeeded() }
    }

    val uiState: StateFlow<FinancialUiState> = combine(
        repository.allEmergencyFundEntries,
        repository.allRothContributions,
        repository.allFund529Contributions,
        ifThenPlan,
        fund529OpenedEpochDay
    ) { emergencyEntries, rothEntries, fund529Entries, plan, openedEpochDay ->
        val sortedEmergency = emergencyEntries.sortedBy { it.epochDay }
        val emergencyOverTime = sortedEmergency.map { LocalDate.ofEpochDay(it.epochDay) to it.balanceUsd }

        var rothRunning = 0f
        val rothOverTime = rothEntries.sortedBy { it.epochDay }.map { entry ->
            rothRunning += entry.amountUsd
            LocalDate.ofEpochDay(entry.epochDay) to rothRunning
        }

        var fund529Running = 0f
        val fund529OverTime = fund529Entries.sortedBy { it.epochDay }.map { entry ->
            fund529Running += entry.amountUsd
            LocalDate.ofEpochDay(entry.epochDay) to fund529Running
        }

        FinancialUiState(
            emergencyFundBalance = sortedEmergency.lastOrNull()?.balanceUsd ?: Goals2027.EMERGENCY_FUND_STARTING_USD,
            emergencyFundOverTime = emergencyOverTime,
            rothContributed = rothRunning,
            rothOverTime = rothOverTime,
            fund529Contributed = fund529Running,
            fund529OverTime = fund529OverTime,
            fund529Opened = openedEpochDay >= 0,
            fund529OpenedDate = openedEpochDay.takeIf { it >= 0 }?.let(LocalDate::ofEpochDay),
            ifThenPlan = plan
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FinancialUiState())

    fun logEmergencyFundBalance(date: LocalDate, balanceUsd: Float) {
        viewModelScope.launch {
            repository.logEmergencyFundBalance(date, balanceUsd)
            WidgetUpdater.refresh(getApplication())
        }
    }

    fun logRothContribution(date: LocalDate, amountUsd: Float) {
        viewModelScope.launch {
            repository.logRothContribution(date, amountUsd)
            WidgetUpdater.refresh(getApplication())
        }
    }

    fun logFund529Contribution(date: LocalDate, amountUsd: Float) {
        viewModelScope.launch {
            repository.logFund529Contribution(date, amountUsd)
            WidgetUpdater.refresh(getApplication())
        }
    }

    fun mark529AsOpened() {
        val today = LocalDate.now().toEpochDay()
        fund529OpenedEpochDay.value = today
        prefs.edit().putLong(KEY_529_OPENED_EPOCH_DAY, today).apply()
    }

    fun setIfThenPlan(plan: String) {
        ifThenPlan.value = plan
        prefs.edit().putString(KEY_IF_THEN_PLAN, plan).apply()
    }

    private companion object {
        const val KEY_IF_THEN_PLAN = "if_then_plan"
        const val KEY_529_OPENED_EPOCH_DAY = "fund_529_opened_epoch_day"
    }
}
