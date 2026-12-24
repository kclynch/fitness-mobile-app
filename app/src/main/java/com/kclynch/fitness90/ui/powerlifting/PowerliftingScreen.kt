package com.kclynch.fitness90.ui.powerlifting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kclynch.fitness90.data.Goals2027
import com.kclynch.fitness90.data.Lift
import com.kclynch.fitness90.ui.components.AppCard
import com.kclynch.fitness90.ui.components.AppOutlinedButton
import com.kclynch.fitness90.ui.components.AppTonalButton
import com.kclynch.fitness90.ui.components.CheckpointRow
import com.kclynch.fitness90.ui.components.DayPickerRow
import com.kclynch.fitness90.ui.components.IfThenPlanCard
import com.kclynch.fitness90.ui.components.LogLiftDialog
import com.kclynch.fitness90.ui.components.LogProteinDialog
import com.kclynch.fitness90.ui.components.LogWorkoutDialog
import com.kclynch.fitness90.ui.components.SimpleTargetLineChart
import com.kclynch.fitness90.ui.theme.ProgressTrackColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun PowerliftingScreen(viewModel: PowerliftingViewModel) {
    val state by viewModel.uiState.collectAsState()
    var showLogDialog by remember { mutableStateOf(false) }
    var logDialogLift by remember { mutableStateOf(Lift.SQUAT) }
    var showLogWorkoutDialog by remember { mutableStateOf(false) }
    var showLogProteinDialog by remember { mutableStateOf(false) }
    var showProteinOnGraph by remember { mutableStateOf(false) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val dayHeaderFormatter = remember { DateTimeFormatter.ofPattern("EEEE, MMM d") }

    // The workout log browses a rolling 90-day window ending today — unlike
    // the habit checklist's fixed challenge span, there's no natural "start
    // date" for an open-ended set log, and workouts are never logged ahead
    // of time, so the window only looks backward from today.
    val workoutWindowDays = 90
    val workoutStartDate = remember { LocalDate.now().minusDays((workoutWindowDays - 1).toLong()) }
    val workoutTodayDayNumber = workoutWindowDays
    var selectedWorkoutDay by remember { mutableIntStateOf(workoutTodayDayNumber) }
    val selectedWorkoutDate = remember(selectedWorkoutDay) {
        workoutStartDate.plusDays((selectedWorkoutDay - 1).toLong())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Powerlifting", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Goal: ${Goals2027.POWERLIFTING_TOTAL_TARGET_LBS.toInt()} lb total by " +
                Goals2027.DEADLINE.format(dateFormatter),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Lift.entries.forEach { lift ->
            LiftRow(
                lift = lift,
                currentBest = state.bestByLift[lift],
                onLogClick = {
                    logDialogLift = lift
                    showLogDialog = true
                }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(8.dp))

        val progress = (state.total / Goals2027.POWERLIFTING_TOTAL_TARGET_LBS).coerceIn(0f, 1f)
        val remaining = (Goals2027.POWERLIFTING_TOTAL_TARGET_LBS - state.total).coerceAtLeast(0f)
        AppCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = "Total: ${state.total.toInt()} / ${Goals2027.POWERLIFTING_TOTAL_TARGET_LBS.toInt()} lbs",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { progress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .background(ProgressTrackColor, RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = Color.Transparent,
                    strokeCap = StrokeCap.Round
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = if (remaining <= 0f) "Goal reached!" else "${remaining.toInt()} lbs to go",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        AppOutlinedButton(
            onClick = { showLogProteinDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Log Protein")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Show protein on graph", style = MaterialTheme.typography.bodyMedium)
            Switch(checked = showProteinOnGraph, onCheckedChange = { showProteinOnGraph = it })
        }

        Spacer(modifier = Modifier.height(8.dp))

        AppCard(modifier = Modifier.fillMaxWidth()) {
            SimpleTargetLineChart(
                points = state.totalOverTime,
                targetValue = Goals2027.POWERLIFTING_TOTAL_TARGET_LBS,
                valueFormatter = { "${it.toInt()}" },
                primaryLabel = if (showProteinOnGraph) "Total lbs" else null,
                secondarySeries = if (showProteinOnGraph) state.proteinOverTime else emptyList(),
                secondaryTargetValue = Goals2027.DAILY_PROTEIN_TARGET_G.toFloat(),
                secondaryLabel = "Protein (target ${Goals2027.DAILY_PROTEIN_TARGET_G}g)",
                secondaryValueFormatter = { "${it.toInt()}g" },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .padding(16.dp)
            )
        }

        if (state.milestones.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Quarterly checkpoints", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                state.milestones.forEach { milestone ->
                    CheckpointRow(label = milestone.label, value = "${milestone.targetValue.toInt()} lbs")
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Workout log", style = MaterialTheme.typography.titleMedium)
            AppTonalButton(onClick = { showLogWorkoutDialog = true }) {
                Text("Log a Workout")
            }
        }
        Spacer(modifier = Modifier.height(8.dp))

        DayPickerRow(
            startDate = workoutStartDate,
            totalDays = workoutWindowDays,
            selectedDay = selectedWorkoutDay,
            todayDayNumber = workoutTodayDayNumber,
            dayProgress = emptyMap(),
            onDaySelected = { selectedWorkoutDay = it }
        )

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = selectedWorkoutDate.format(dayHeaderFormatter),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (selectedWorkoutDay != workoutTodayDayNumber) {
                TextButton(onClick = { selectedWorkoutDay = workoutTodayDayNumber }) {
                    Text("Today")
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val groupedSets = remember(state.workoutSets, selectedWorkoutDate) {
            state.workoutSets
                .filter { it.epochDay == selectedWorkoutDate.toEpochDay() }
                .groupBy { Triple(it.exerciseName, it.weightLbs, it.reps) }
                .map { (key, sets) ->
                    GroupedWorkoutSet(exerciseName = key.first, weightLbs = key.second, reps = key.third, setCount = sets.size)
                }
        }
        if (groupedSets.isEmpty()) {
            Text(
                text = "No workouts logged this day.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        } else {
            AppCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(12.dp)) {
                    groupedSets.forEachIndexed { index, grouped ->
                        WorkoutSetRow(grouped = grouped)
                        if (index != groupedSets.lastIndex) {
                            Spacer(modifier = Modifier.height(6.dp))
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        IfThenPlanCard(plan = state.ifThenPlan, onSave = viewModel::setIfThenPlan)

        Spacer(modifier = Modifier.height(80.dp))
    }

    if (showLogDialog) {
        LogLiftDialog(
            initialLift = logDialogLift,
            onDismiss = { showLogDialog = false },
            onConfirm = { lift, date, weight ->
                viewModel.logLift(lift, date, weight)
                showLogDialog = false
            }
        )
    }

    if (showLogWorkoutDialog) {
        LogWorkoutDialog(
            suggestions = state.exerciseSuggestions,
            initialDate = selectedWorkoutDate,
            onDismiss = { showLogWorkoutDialog = false },
            onConfirm = { exerciseName, date, weight, reps ->
                viewModel.logWorkoutSet(exerciseName, date, weight, reps)
                showLogWorkoutDialog = false
            }
        )
    }

    if (showLogProteinDialog) {
        val proteinByDate = remember(state.proteinEntries) {
            state.proteinEntries.associateBy { LocalDate.ofEpochDay(it.epochDay) }
        }
        LogProteinDialog(
            initialDate = LocalDate.now(),
            existingProteinLookup = { date -> proteinByDate[date]?.grams },
            onDismiss = { showLogProteinDialog = false },
            onConfirm = { date, grams ->
                viewModel.logProtein(date, grams)
                showLogProteinDialog = false
            }
        )
    }
}

/** Same exercise logged at the same weight and reps multiple times in a day, collapsed into one row with a set count. */
private data class GroupedWorkoutSet(val exerciseName: String, val weightLbs: Float, val reps: Int, val setCount: Int)

@Composable
private fun WorkoutSetRow(grouped: GroupedWorkoutSet) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = grouped.exerciseName,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "${grouped.weightLbs.toInt()} lbs × ${grouped.reps} reps × ${grouped.setCount} set${if (grouped.setCount != 1) "s" else ""}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LiftRow(lift: Lift, currentBest: Float?, onLogClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = lift.displayName, style = MaterialTheme.typography.titleMedium)
            Text(
                text = currentBest?.let { "${it.toInt()} lbs" } ?: "Not logged yet",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        AppTonalButton(onClick = onLogClick) {
            Text("Log PR")
        }
    }
}
