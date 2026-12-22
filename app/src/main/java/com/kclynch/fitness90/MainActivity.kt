package com.kclynch.fitness90

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Home
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.kclynch.fitness90.ui.financial.FinancialScreen
import com.kclynch.fitness90.ui.financial.FinancialViewModel
import com.kclynch.fitness90.ui.goals.GoalsDashboardScreen
import com.kclynch.fitness90.ui.golf.GolfScreen
import com.kclynch.fitness90.notifications.NotificationScheduler
import com.kclynch.fitness90.ui.golf.GolfViewModel
import com.kclynch.fitness90.ui.home.ChallengeUiState
import com.kclynch.fitness90.ui.home.ChallengeViewModel
import com.kclynch.fitness90.ui.powerlifting.PowerliftingScreen
import com.kclynch.fitness90.ui.powerlifting.PowerliftingViewModel
import com.kclynch.fitness90.ui.setup.SetupScreen
import com.kclynch.fitness90.ui.theme.Fitness90Theme
import com.kclynch.fitness90.ui.theme.FinanceAccent
import com.kclynch.fitness90.ui.theme.GoalAccentTheme
import com.kclynch.fitness90.ui.theme.GolfAccent
import com.kclynch.fitness90.ui.theme.LiftsAccent
import com.kclynch.fitness90.ui.theme.WeightAccent
import com.kclynch.fitness90.ui.weight.WeightScreen
import com.kclynch.fitness90.ui.weight.WeightViewModel

class MainActivity : ComponentActivity() {

    private val challengeViewModel: ChallengeViewModel by viewModels()
    private val weightViewModel: WeightViewModel by viewModels()
    private val powerliftingViewModel: PowerliftingViewModel by viewModels()
    private val financialViewModel: FinancialViewModel by viewModels()
    private val golfViewModel: GolfViewModel by viewModels()

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { /* no-op */ }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        NotificationScheduler.ensureChannel(this)
        NotificationScheduler.scheduleAll(this)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            Fitness90Theme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    Fitness90App(
                        challengeViewModel,
                        weightViewModel,
                        powerliftingViewModel,
                        financialViewModel,
                        golfViewModel
                    )
                }
            }
        }
    }
}

private enum class AppTab { Goals, Weight, Lifts, Financial, Golf }

@Composable
fun Fitness90App(
    challengeViewModel: ChallengeViewModel,
    weightViewModel: WeightViewModel,
    powerliftingViewModel: PowerliftingViewModel,
    financialViewModel: FinancialViewModel,
    golfViewModel: GolfViewModel
) {
    val state by challengeViewModel.uiState.collectAsState()

    when (val current = state) {
        is ChallengeUiState.Loading -> {
            // Brief moment while the first Room emission arrives; nothing to show yet.
        }
        is ChallengeUiState.NotStarted -> {
            SetupScreen(onStartChallenge = challengeViewModel::startChallenge)
        }
        is ChallengeUiState.Active -> {
            var selectedTab by remember { mutableStateOf(AppTab.Goals) }

            Scaffold(
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = selectedTab == AppTab.Goals,
                            onClick = { selectedTab = AppTab.Goals },
                            icon = { Icon(Icons.Filled.Home, contentDescription = null) },
                            label = { Text("Goals") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == AppTab.Weight,
                            onClick = { selectedTab = AppTab.Weight },
                            icon = { Icon(Icons.Filled.ArrowDownward, contentDescription = null) },
                            label = { Text("Weight") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == AppTab.Lifts,
                            onClick = { selectedTab = AppTab.Lifts },
                            icon = { Icon(Icons.Filled.FitnessCenter, contentDescription = null) },
                            label = { Text("Lifts") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == AppTab.Financial,
                            onClick = { selectedTab = AppTab.Financial },
                            icon = { Icon(Icons.Filled.AccountBalance, contentDescription = null) },
                            label = { Text("Financial") }
                        )
                        NavigationBarItem(
                            selected = selectedTab == AppTab.Golf,
                            onClick = { selectedTab = AppTab.Golf },
                            icon = { Icon(Icons.Filled.Flag, contentDescription = null) },
                            label = { Text("Golf") }
                        )
                    }
                }
            ) { padding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                ) {
                    when (selectedTab) {
                        AppTab.Goals -> GoalsDashboardScreen(
                            weightViewModel = weightViewModel,
                            powerliftingViewModel = powerliftingViewModel,
                            financialViewModel = financialViewModel,
                            golfViewModel = golfViewModel,
                            onNavigateToWeight = { selectedTab = AppTab.Weight },
                            onNavigateToPowerlifting = { selectedTab = AppTab.Lifts },
                            onNavigateToFinancial = { selectedTab = AppTab.Financial },
                            onNavigateToGolf = { selectedTab = AppTab.Golf }
                        )
                        AppTab.Weight -> GoalAccentTheme(WeightAccent) {
                            WeightScreen(
                                viewModel = weightViewModel,
                                challengeState = current,
                                challengeViewModel = challengeViewModel
                            )
                        }
                        AppTab.Lifts -> GoalAccentTheme(LiftsAccent) {
                            PowerliftingScreen(viewModel = powerliftingViewModel)
                        }
                        AppTab.Financial -> GoalAccentTheme(FinanceAccent) {
                            FinancialScreen(viewModel = financialViewModel)
                        }
                        AppTab.Golf -> GoalAccentTheme(GolfAccent) {
                            GolfScreen(viewModel = golfViewModel)
                        }
                    }
                }
            }
        }
    }
}
