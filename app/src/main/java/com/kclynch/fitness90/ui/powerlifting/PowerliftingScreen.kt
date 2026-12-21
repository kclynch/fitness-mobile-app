package com.kclynch.fitness90.ui.powerlifting

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kclynch.fitness90.data.Goals2027
import com.kclynch.fitness90.data.Lift
import com.kclynch.fitness90.ui.components.IfThenPlanCard
import com.kclynch.fitness90.ui.components.LogLiftDialog
import com.kclynch.fitness90.ui.components.SimpleTargetLineChart
import java.time.format.DateTimeFormatter

@Composable
fun PowerliftingScreen(viewModel: PowerliftingViewModel) {
    val state by viewModel.uiState.collectAsState()
    var showLogDialog by remember { mutableStateOf(false) }
    var logDialogLift by remember { mutableStateOf(Lift.SQUAT) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }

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
        Text(
            text = "Total: ${state.total.toInt()} / ${Goals2027.POWERLIFTING_TOTAL_TARGET_LBS.toInt()} lbs",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(4.dp))
        val remaining = (Goals2027.POWERLIFTING_TOTAL_TARGET_LBS - state.total).coerceAtLeast(0f)
        Text(
            text = if (remaining <= 0f) "Goal reached!" else "${remaining.toInt()} lbs to go",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        SimpleTargetLineChart(
            points = state.totalOverTime,
            targetValue = Goals2027.POWERLIFTING_TOTAL_TARGET_LBS,
            valueFormatter = { "${it.toInt()}" },
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp)
        )

        if (state.milestones.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text("Quarterly checkpoints", style = MaterialTheme.typography.titleSmall)
            Spacer(modifier = Modifier.height(4.dp))
            state.milestones.forEach { milestone ->
                Text(
                    text = "${milestone.label}: ${milestone.targetValue.toInt()} lbs",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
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
        OutlinedButton(onClick = onLogClick) {
            Text("Log PR")
        }
    }
}
