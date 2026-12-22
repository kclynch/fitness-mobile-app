package com.kclynch.fitness90.ui.goals

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Upload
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kclynch.fitness90.data.DataExporter
import com.kclynch.fitness90.data.Goals2027
import com.kclynch.fitness90.ui.components.AppCard
import com.kclynch.fitness90.ui.financial.FinancialViewModel
import com.kclynch.fitness90.ui.golf.GolfViewModel
import com.kclynch.fitness90.ui.powerlifting.PowerliftingViewModel
import com.kclynch.fitness90.ui.theme.FinanceAccent
import com.kclynch.fitness90.ui.theme.GolfAccent
import com.kclynch.fitness90.ui.theme.LiftsAccent
import com.kclynch.fitness90.ui.theme.ProgressTrackColor
import com.kclynch.fitness90.ui.theme.WeightAccent
import com.kclynch.fitness90.ui.weight.WeightViewModel
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit

@Composable
fun GoalsDashboardScreen(
    weightViewModel: WeightViewModel,
    powerliftingViewModel: PowerliftingViewModel,
    financialViewModel: FinancialViewModel,
    golfViewModel: GolfViewModel,
    onNavigateToWeight: () -> Unit,
    onNavigateToPowerlifting: () -> Unit,
    onNavigateToFinancial: () -> Unit,
    onNavigateToGolf: () -> Unit
) {
    val weightState by weightViewModel.uiState.collectAsState()
    val powerliftingState by powerliftingViewModel.uiState.collectAsState()
    val financialState by financialViewModel.uiState.collectAsState()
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
                Icon(Icons.Filled.Upload, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Export My Data")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        val currentWeight = weightState.allEntries.lastOrNull()?.weightLbs ?: Goals2027.WEIGHT_STARTING_LBS
        val weightLost = (Goals2027.WEIGHT_STARTING_LBS - currentWeight).coerceAtLeast(0f)
        val weightTotalToLose = Goals2027.WEIGHT_STARTING_LBS - Goals2027.WEIGHT_TARGET_LBS
        val weightToGo = (currentWeight - Goals2027.WEIGHT_TARGET_LBS).coerceAtLeast(0f)
        GoalSummaryCard(
            title = "Weight",
            icon = Icons.Filled.ArrowDownward,
            accentColor = WeightAccent,
            progressText = "%.0f lbs · %.0f of %.0f lbs lost".format(currentWeight, weightLost, weightTotalToLose),
            captionText = "Started at %.0f lbs · %.0f lbs to go · by %s".format(
                Goals2027.WEIGHT_STARTING_LBS, weightToGo, Goals2027.DEADLINE.format(dateFormatter)
            ),
            progress = (weightLost / weightTotalToLose).coerceIn(0f, 1f),
            onClick = onNavigateToWeight
        )

        Spacer(modifier = Modifier.height(12.dp))

        val liftingTotal = powerliftingState.total
        val liftingGained = (liftingTotal - Goals2027.POWERLIFTING_STARTING_TOTAL_LBS).coerceAtLeast(0f)
        val liftingTotalToGain = Goals2027.POWERLIFTING_TOTAL_TARGET_LBS - Goals2027.POWERLIFTING_STARTING_TOTAL_LBS
        val liftingToGo = (Goals2027.POWERLIFTING_TOTAL_TARGET_LBS - liftingTotal).coerceAtLeast(0f)
        GoalSummaryCard(
            title = "Powerlifting",
            icon = Icons.Filled.FitnessCenter,
            accentColor = LiftsAccent,
            progressText = "%.0f lbs total · %.0f of %.0f lbs gained".format(liftingTotal, liftingGained, liftingTotalToGain),
            captionText = "Starting from %.0f lbs · %.0f lbs to go · by %s".format(
                Goals2027.POWERLIFTING_STARTING_TOTAL_LBS, liftingToGo, Goals2027.DEADLINE.format(dateFormatter)
            ),
            progress = (liftingGained / liftingTotalToGain).coerceIn(0f, 1f),
            onClick = onNavigateToPowerlifting
        )

        Spacer(modifier = Modifier.height(12.dp))

        val emergencyProgressDollars = (financialState.emergencyFundBalance - Goals2027.EMERGENCY_FUND_STARTING_USD)
            .coerceAtLeast(0f)
        val emergencyTargetDollars = Goals2027.EMERGENCY_FUND_TARGET_USD - Goals2027.EMERGENCY_FUND_STARTING_USD
        val rothProgressDollars = financialState.rothContributed.coerceAtMost(Goals2027.ROTH_CONTRIBUTION_TARGET_USD)
        val fund529ProgressDollars = financialState.fund529Contributed.coerceAtMost(Goals2027.FUND_529_CONTRIBUTION_TARGET_USD)
        val financialProgressDollars = emergencyProgressDollars + rothProgressDollars + fund529ProgressDollars
        val financialTargetDollars = emergencyTargetDollars +
            Goals2027.ROTH_CONTRIBUTION_TARGET_USD +
            Goals2027.FUND_529_CONTRIBUTION_TARGET_USD
        GoalSummaryCard(
            title = "Financial",
            icon = Icons.Filled.AccountBalance,
            accentColor = FinanceAccent,
            progressText = "$%,.0f of $%,.0f total progress".format(financialProgressDollars, financialTargetDollars),
            captionText = "Emergency fund, Roth IRA, and 529 plan · by %s".format(Goals2027.DEADLINE.format(dateFormatter)),
            progress = (financialProgressDollars / financialTargetDollars).coerceIn(0f, 1f),
            onClick = onNavigateToFinancial
        )

        Spacer(modifier = Modifier.height(12.dp))

        val currentHandicap = golfState.currentHandicap ?: Goals2027.GOLF_HANDICAP_STARTING
        val handicapLowered = (Goals2027.GOLF_HANDICAP_STARTING - currentHandicap).coerceAtLeast(0f)
        val handicapTotalToLower = Goals2027.GOLF_HANDICAP_STARTING - Goals2027.GOLF_HANDICAP_TARGET
        val handicapToGo = (currentHandicap - Goals2027.GOLF_HANDICAP_TARGET).coerceAtLeast(0f)
        GoalSummaryCard(
            title = "Golf",
            icon = Icons.Filled.Flag,
            accentColor = GolfAccent,
            progressText = "%.1f handicap · %.1f of %.1f lowered".format(currentHandicap, handicapLowered, handicapTotalToLower),
            captionText = "Starting from %.1f · %.1f to go · by %s".format(
                Goals2027.GOLF_HANDICAP_STARTING, handicapToGo, Goals2027.DEADLINE.format(dateFormatter)
            ),
            progress = (handicapLowered / handicapTotalToLower).coerceIn(0f, 1f),
            onClick = onNavigateToGolf
        )
    }
}

@Composable
private fun GoalSummaryCard(
    title: String,
    icon: ImageVector,
    accentColor: Color,
    progressText: String,
    captionText: String,
    progress: Float,
    onClick: () -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .background(accentColor.copy(alpha = 0.12f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(18.dp))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(text = title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                }
                Text(
                    text = "${(progress * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = accentColor
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = progressText,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .background(ProgressTrackColor, RoundedCornerShape(4.dp)),
                color = accentColor,
                trackColor = Color.Transparent,
                strokeCap = StrokeCap.Round
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = captionText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
