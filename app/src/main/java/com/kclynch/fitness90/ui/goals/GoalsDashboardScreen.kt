package com.kclynch.fitness90.ui.goals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kclynch.fitness90.data.DataExporter
import com.kclynch.fitness90.data.Goals2027
import com.kclynch.fitness90.ui.golf.GolfViewModel
import com.kclynch.fitness90.ui.powerlifting.PowerliftingViewModel
import com.kclynch.fitness90.ui.weight.WeightViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Composable
fun GoalsDashboardScreen(
    weightViewModel: WeightViewModel,
    powerliftingViewModel: PowerliftingViewModel,
    golfViewModel: GolfViewModel,
    onNavigateToWeight: () -> Unit,
    onNavigateToPowerlifting: () -> Unit,
    onNavigateToGolf: () -> Unit
) {
    val weightState by weightViewModel.uiState.collectAsState()
    val powerliftingState by powerliftingViewModel.uiState.collectAsState()
    val golfState by golfViewModel.uiState.collectAsState()

    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }
    val daysLeft = remember { ChronoUnit.DAYS.between(LocalDate.now(), Goals2027.DEADLINE).toInt().coerceAtLeast(0) }

    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("2027 Goals", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "$daysLeft days left until ${Goals2027.DEADLINE.format(dateFormatter)}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = {
                coroutineScope.launch {
                    DataExporter.exportAndShare(context)
                }
            }) {
                Icon(Icons.Filled.Share, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export My Data")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val currentWeight = weightState.allEntries.lastOrNull()?.weightLbs
        GoalSummaryCard(
            title = "Weight",
            progressText = currentWeight?.let {
                "%.1f / %.0f lbs".format(it, Goals2027.WEIGHT_TARGET_LBS)
            } ?: "Not logged yet",
            progress = currentWeight?.let {
                if (it <= Goals2027.WEIGHT_TARGET_LBS) 1f else (Goals2027.WEIGHT_TARGET_LBS / it).coerceIn(0f, 1f)
            } ?: 0f,
            onClick = onNavigateToWeight
        )

        Spacer(modifier = Modifier.height(12.dp))

        GoalSummaryCard(
            title = "Powerlifting",
            progressText = "${powerliftingState.total.toInt()} / ${Goals2027.POWERLIFTING_TOTAL_TARGET_LBS.toInt()} lbs",
            progress = (powerliftingState.total / Goals2027.POWERLIFTING_TOTAL_TARGET_LBS).coerceIn(0f, 1f),
            onClick = onNavigateToPowerlifting
        )

        Spacer(modifier = Modifier.height(12.dp))

        GoalSummaryCard(
            title = "Golf",
            progressText = golfState.bestScore?.let {
                "Best: $it (target ${Goals2027.GOLF_SCORE_TARGET})"
            } ?: "Not logged yet",
            progress = golfState.bestScore?.let {
                if (it <= Goals2027.GOLF_SCORE_TARGET) 1f else (Goals2027.GOLF_SCORE_TARGET.toFloat() / it).coerceIn(0f, 1f)
            } ?: 0f,
            onClick = onNavigateToGolf
        )
    }
}

@Composable
private fun GoalSummaryCard(title: String, progressText: String, progress: Float, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = progressText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth())
        }
    }
}
