package com.kclynch.fitness90.ui.weight

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.kclynch.fitness90.data.Goals2027
import com.kclynch.fitness90.ui.components.AppCard
import com.kclynch.fitness90.ui.components.AppFilledButton
import com.kclynch.fitness90.ui.components.AppOutlinedButton
import com.kclynch.fitness90.ui.components.CheckpointRow
import com.kclynch.fitness90.ui.components.DayCompleteCelebration
import com.kclynch.fitness90.ui.components.IfThenPlanCard
import com.kclynch.fitness90.ui.components.LogCaloriesDialog
import com.kclynch.fitness90.ui.components.LogWeightDialog
import com.kclynch.fitness90.ui.components.WeightLineChart
import com.kclynch.fitness90.ui.home.ChallengeUiState
import com.kclynch.fitness90.ui.home.ChallengeViewModel
import com.kclynch.fitness90.ui.home.DailyHabitsSection
import kotlinx.coroutines.delay
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeightScreen(
    viewModel: WeightViewModel,
    challengeState: ChallengeUiState.Active,
    challengeViewModel: ChallengeViewModel
) {
    val state by viewModel.uiState.collectAsState()

    var showLogDialog by remember { mutableStateOf(false) }
    var logDialogInitialDate by remember { mutableStateOf(LocalDate.now()) }
    var showLogCaloriesDialog by remember { mutableStateOf(false) }
    var showStartPicker by remember { mutableStateOf(false) }
    var showEndPicker by remember { mutableStateOf(false) }
    var showDayQuality by remember { mutableStateOf(false) }
    var showCalories by remember { mutableStateOf(false) }
    var showCelebration by remember { mutableStateOf(false) }
    var celebrationKey by remember { mutableIntStateOf(0) }

    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val entriesByDate = remember(state.allEntries) {
        state.allEntries.associateBy { LocalDate.ofEpochDay(it.epochDay) }
    }
    val calorieEntriesByDate = remember(state.allCalorieEntries) {
        state.allCalorieEntries.associateBy { LocalDate.ofEpochDay(it.epochDay) }
    }

    LaunchedEffect(challengeViewModel) {
        challengeViewModel.dayCompletedEvents.collect {
            celebrationKey++
            showCelebration = true
        }
    }

    LaunchedEffect(showCelebration) {
        if (showCelebration) {
            delay(2000)
            showCelebration = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Weight", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Goal: under ${Goals2027.WEIGHT_TARGET_LBS.toInt()} lbs by " +
                Goals2027.DEADLINE.format(dateFormatter),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(12.dp))

        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "To go",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                state.allEntries.lastOrNull()?.let { latest ->
                    val toGo = latest.weightLbs - Goals2027.WEIGHT_TARGET_LBS
                    Text(
                        text = if (toGo <= 0f) "Goal reached!" else "%.1f lbs".format(toGo),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppFilledButton(
                onClick = {
                    logDialogInitialDate = LocalDate.now()
                    showLogDialog = true
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Log Today", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
            AppOutlinedButton(
                onClick = {
                    logDialogInitialDate = LocalDate.now()
                    showLogDialog = true
                },
                modifier = Modifier.weight(1f)
            ) {
                Text("Edit a Date", maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        AppOutlinedButton(
            onClick = { showLogCaloriesDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Log Calories", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }

        Spacer(modifier = Modifier.height(20.dp))

        DailyHabitsSection(state = challengeState, viewModel = challengeViewModel, modifier = Modifier.fillMaxWidth())

        Spacer(modifier = Modifier.height(20.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(20.dp))

        Text("Date range", style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(4.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AppOutlinedButton(onClick = { showStartPicker = true }) {
                Text("From: ${state.rangeStart.format(dateFormatter)}")
            }
            AppOutlinedButton(onClick = { showEndPicker = true }) {
                Text("To: ${state.rangeEnd.format(dateFormatter)}")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            AssistChip(
                onClick = { viewModel.setRange(LocalDate.now().minusDays(6), LocalDate.now()) },
                label = { Text("7D") }
            )
            AssistChip(
                onClick = { viewModel.setRange(LocalDate.now().minusDays(29), LocalDate.now()) },
                label = { Text("30D") }
            )
            AssistChip(
                onClick = { viewModel.setRange(LocalDate.now().minusDays(89), LocalDate.now()) },
                label = { Text("90D") }
            )
            AssistChip(
                onClick = {
                    val earliest = state.allEntries.minOfOrNull { LocalDate.ofEpochDay(it.epochDay) } ?: LocalDate.now()
                    viewModel.setRange(earliest, LocalDate.now())
                },
                label = { Text("All") }
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        val changeText = state.weightChangeInRange?.let { change ->
            val sign = if (change > 0) "+" else ""
            "$sign%.1f lbs".format(change)
        } ?: "Not enough data in range"
        Text(
            text = "Change over range: $changeText",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Show day quality on graph", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = showDayQuality, onCheckedChange = { showDayQuality = it })
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Show calories on graph", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = showCalories, onCheckedChange = { showCalories = it })
        }

        Spacer(modifier = Modifier.height(4.dp))

        WeightLineChart(
            entries = state.entriesInRange,
            rangeStart = state.rangeStart,
            rangeEnd = state.rangeEnd,
            dayCategoryInRange = state.dayCategoryInRange,
            showDayQuality = showDayQuality,
            targetWeight = Goals2027.WEIGHT_TARGET_LBS,
            calorieEntries = state.calorieEntriesInRange,
            showCalories = showCalories,
            calorieTarget = Goals2027.DAILY_CALORIE_TARGET_KCAL.toFloat(),
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
        )

        if (state.milestones.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Quarterly checkpoints", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.milestones.forEach { milestone ->
                    CheckpointRow(label = milestone.label, value = "%.1f lbs".format(milestone.targetValue))
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        IfThenPlanCard(plan = state.ifThenPlan, onSave = viewModel::setIfThenPlan)

        Spacer(modifier = Modifier.height(80.dp))
    }

        DayCompleteCelebration(
            visible = showCelebration,
            key = celebrationKey,
            modifier = Modifier.fillMaxSize()
        )
    }

    if (showLogDialog) {
        LogWeightDialog(
            initialDate = logDialogInitialDate,
            existingWeightLookup = { date -> entriesByDate[date]?.weightLbs },
            onDismiss = { showLogDialog = false },
            onConfirm = { date, weight ->
                viewModel.logWeight(date, weight)
                showLogDialog = false
            }
        )
    }

    if (showLogCaloriesDialog) {
        LogCaloriesDialog(
            initialDate = LocalDate.now(),
            existingCaloriesLookup = { date -> calorieEntriesByDate[date]?.calories },
            onDismiss = { showLogCaloriesDialog = false },
            onConfirm = { date, calories ->
                viewModel.logCalories(date, calories)
                showLogCaloriesDialog = false
            }
        )
    }

    if (showStartPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.rangeStart.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showStartPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val newStart = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        viewModel.setRange(newStart, state.rangeEnd)
                    }
                    showStartPicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showStartPicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showEndPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = state.rangeEnd.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showEndPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val newEnd = Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate()
                        viewModel.setRange(state.rangeStart, newEnd)
                    }
                    showEndPicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEndPicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
