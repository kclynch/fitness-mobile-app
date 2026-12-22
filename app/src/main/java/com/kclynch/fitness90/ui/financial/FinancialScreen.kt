package com.kclynch.fitness90.ui.financial

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.kclynch.fitness90.data.Goals2027
import com.kclynch.fitness90.ui.components.AppCard
import com.kclynch.fitness90.ui.components.AppFilledButton
import com.kclynch.fitness90.ui.components.AppOutlinedButton
import com.kclynch.fitness90.ui.components.IfThenPlanCard
import com.kclynch.fitness90.ui.components.LogBalanceDialog
import com.kclynch.fitness90.ui.components.LogContributionDialog
import com.kclynch.fitness90.ui.components.SimpleTargetLineChart
import com.kclynch.fitness90.ui.theme.ProgressTrackColor
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun FinancialScreen(viewModel: FinancialViewModel) {
    val state by viewModel.uiState.collectAsState()
    var showLogBalanceDialog by remember { mutableStateOf(false) }
    var showLogRothDialog by remember { mutableStateOf(false) }
    var showLog529Dialog by remember { mutableStateOf(false) }
    val dateFormatter = remember { DateTimeFormatter.ofPattern("MMM d, yyyy") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {
        Text("Financial", style = MaterialTheme.typography.titleLarge)
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Goal: $20,000 emergency fund, $7,500 Roth contributions, and a 529 plan by " +
                Goals2027.DEADLINE.format(dateFormatter),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        val emergencyToGo = (Goals2027.EMERGENCY_FUND_TARGET_USD - state.emergencyFundBalance).coerceAtLeast(0f)
        val emergencyProgress = ((state.emergencyFundBalance - Goals2027.EMERGENCY_FUND_STARTING_USD) /
            (Goals2027.EMERGENCY_FUND_TARGET_USD - Goals2027.EMERGENCY_FUND_STARTING_USD)).coerceIn(0f, 1f)
        FinancialGoalCard(
            label = "Emergency Fund",
            valueText = "$%,.0f".format(state.emergencyFundBalance),
            captionText = "Target: $%,.0f by %s%s".format(
                Goals2027.EMERGENCY_FUND_TARGET_USD,
                Goals2027.DEADLINE.format(dateFormatter),
                if (emergencyToGo <= 0f) " · Goal reached!" else " · $%,.0f to go".format(emergencyToGo)
            ),
            progress = emergencyProgress
        ) {
            AppFilledButton(onClick = { showLogBalanceDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Log Balance")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        AppCard(modifier = Modifier.fillMaxWidth()) {
            SimpleTargetLineChart(
                points = state.emergencyFundOverTime,
                targetValue = Goals2027.EMERGENCY_FUND_TARGET_USD,
                valueFormatter = { "$%,.0f".format(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        val rothToGo = (Goals2027.ROTH_CONTRIBUTION_TARGET_USD - state.rothContributed).coerceAtLeast(0f)
        val rothProgress = (state.rothContributed / Goals2027.ROTH_CONTRIBUTION_TARGET_USD).coerceIn(0f, 1f)
        FinancialGoalCard(
            label = "Roth IRA Contributions",
            valueText = "$%,.0f".format(state.rothContributed),
            captionText = "Target: $%,.0f by %s%s".format(
                Goals2027.ROTH_CONTRIBUTION_TARGET_USD,
                Goals2027.DEADLINE.format(dateFormatter),
                if (rothToGo <= 0f) " · Goal reached!" else " · $%,.0f to go".format(rothToGo)
            ),
            progress = rothProgress
        ) {
            AppFilledButton(onClick = { showLogRothDialog = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Log Contribution")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        AppCard(modifier = Modifier.fillMaxWidth()) {
            SimpleTargetLineChart(
                points = state.rothOverTime,
                targetValue = Goals2027.ROTH_CONTRIBUTION_TARGET_USD,
                valueFormatter = { "$%,.0f".format(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        val fund529ToGo = (Goals2027.FUND_529_CONTRIBUTION_TARGET_USD - state.fund529Contributed).coerceAtLeast(0f)
        val fund529Progress = (state.fund529Contributed / Goals2027.FUND_529_CONTRIBUTION_TARGET_USD).coerceIn(0f, 1f)
        FinancialGoalCard(
            label = "529 Plan",
            valueText = "$%,.0f".format(state.fund529Contributed),
            captionText = (
                if (state.fund529Opened) {
                    "Opened %s".format(state.fund529OpenedDate?.format(dateFormatter))
                } else {
                    "Not opened yet"
                }
            ) + " · Target: $%,.0f%s".format(
                Goals2027.FUND_529_CONTRIBUTION_TARGET_USD,
                if (fund529ToGo <= 0f) " · Goal reached!" else " · $%,.0f to go".format(fund529ToGo)
            ),
            progress = fund529Progress
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!state.fund529Opened) {
                    AppFilledButton(onClick = viewModel::mark529AsOpened, modifier = Modifier.weight(1f)) {
                        Text("Mark as Opened")
                    }
                }
                AppOutlinedButton(
                    onClick = { showLog529Dialog = true },
                    enabled = state.fund529Opened,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Log Contribution")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        AppCard(modifier = Modifier.fillMaxWidth()) {
            SimpleTargetLineChart(
                points = state.fund529OverTime,
                targetValue = Goals2027.FUND_529_CONTRIBUTION_TARGET_USD,
                valueFormatter = { "$%,.0f".format(it) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .padding(16.dp)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        IfThenPlanCard(plan = state.ifThenPlan, onSave = viewModel::setIfThenPlan)

        Spacer(modifier = Modifier.height(80.dp))
    }

    if (showLogBalanceDialog) {
        val balanceByDate = remember(state.emergencyFundOverTime) {
            state.emergencyFundOverTime.associate { (date, value) -> date to value }
        }
        LogBalanceDialog(
            title = "Log emergency fund balance",
            label = "Balance (USD)",
            initialDate = LocalDate.now(),
            existingBalanceLookup = { date -> balanceByDate[date] },
            onDismiss = { showLogBalanceDialog = false },
            onConfirm = { date, amount ->
                viewModel.logEmergencyFundBalance(date, amount)
                showLogBalanceDialog = false
            }
        )
    }

    if (showLogRothDialog) {
        LogContributionDialog(
            title = "Log Roth contribution",
            label = "Amount (USD)",
            onDismiss = { showLogRothDialog = false },
            onConfirm = { date, amount ->
                viewModel.logRothContribution(date, amount)
                showLogRothDialog = false
            }
        )
    }

    if (showLog529Dialog) {
        LogContributionDialog(
            title = "Log 529 contribution",
            label = "Amount (USD)",
            onDismiss = { showLog529Dialog = false },
            onConfirm = { date, amount ->
                viewModel.logFund529Contribution(date, amount)
                showLog529Dialog = false
            }
        )
    }
}

@Composable
private fun FinancialGoalCard(
    label: String,
    valueText: String,
    captionText: String,
    progress: Float,
    buttons: @Composable () -> Unit
) {
    AppCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = captionText,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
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
            Spacer(modifier = Modifier.height(12.dp))
            buttons()
        }
    }
}
