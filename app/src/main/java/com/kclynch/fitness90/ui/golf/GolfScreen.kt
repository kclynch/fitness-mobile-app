package com.kclynch.fitness90.ui.golf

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
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kclynch.fitness90.data.Goals2027
import com.kclynch.fitness90.ui.components.IfThenPlanCard
import com.kclynch.fitness90.ui.components.LogGolfRoundDialog
import com.kclynch.fitness90.ui.components.LogHandicapDialog
import com.kclynch.fitness90.ui.components.SimpleTargetLineChart
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun GolfScreen(viewModel: GolfViewModel) {
    val state by viewModel.uiState.collectAsState()
    var showLogRoundDialog by remember { mutableStateOf(false) }
    var showLogHandicapDialog by remember { mutableStateOf(false) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Golf", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Goal: ${"%.1f".format(Goals2027.GOLF_HANDICAP_TARGET)} handicap by " +
                Goals2027.DEADLINE.format(dateFormatter),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        val currentHandicap = state.currentHandicap ?: Goals2027.GOLF_HANDICAP_STARTING
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "%.1f".format(currentHandicap),
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Handicap",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            state.bestScore?.let {
                Column {
                    Text(
                        text = it.toString(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Best round logged",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        val toGo = (currentHandicap - Goals2027.GOLF_HANDICAP_TARGET).coerceAtLeast(0f)
        Text(
            text = if (toGo <= 0f) "Goal reached!" else "%.1f to go".format(toGo),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(onClick = { showLogRoundDialog = true }, modifier = Modifier.weight(1f)) {
                Text("Log a Round")
            }
            OutlinedButton(onClick = { showLogHandicapDialog = true }, modifier = Modifier.weight(1f)) {
                Text("Log Handicap")
            }
        }

        if (state.fairwayHitPercent != null || state.greensInRegulationPercent != null || state.averagePutts != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GolfStat("Fairways", state.fairwayHitPercent?.let { "%.0f%%".format(it) } ?: "—")
                GolfStat("GIR", state.greensInRegulationPercent?.let { "%.0f%%".format(it) } ?: "—")
                GolfStat("Avg putts", state.averagePutts?.let { "%.1f".format(it) } ?: "—")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SimpleTargetLineChart(
            points = state.handicapOverTime,
            targetValue = Goals2027.GOLF_HANDICAP_TARGET,
            valueFormatter = { "%.1f".format(it) },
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
                    text = "${milestone.label}: %.1f".format(milestone.targetValue),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        IfThenPlanCard(plan = state.ifThenPlan, onSave = viewModel::setIfThenPlan)

        Spacer(modifier = Modifier.height(80.dp))
    }

    if (showLogRoundDialog) {
        LogGolfRoundDialog(
            onDismiss = { showLogRoundDialog = false },
            onConfirm = { date, score, fairwaysHit, fairwaysTotal, girHit, girTotal, puttsPerHole ->
                viewModel.logRound(date, score, fairwaysHit, fairwaysTotal, girHit, girTotal, puttsPerHole)
                showLogRoundDialog = false
            }
        )
    }

    if (showLogHandicapDialog) {
        val handicapByDate = remember(state.handicapOverTime) {
            state.handicapOverTime.associate { (date, value) -> date to value }
        }
        LogHandicapDialog(
            initialDate = LocalDate.now(),
            existingHandicapLookup = { date -> handicapByDate[date] },
            onDismiss = { showLogHandicapDialog = false },
            onConfirm = { date, handicap ->
                viewModel.logHandicap(date, handicap)
                showLogHandicapDialog = false
            }
        )
    }
}

@Composable
private fun GolfStat(label: String, value: String) {
    Column {
        Text(text = value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
