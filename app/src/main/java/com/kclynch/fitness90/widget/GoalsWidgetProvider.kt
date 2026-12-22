package com.kclynch.fitness90.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.kclynch.fitness90.MainActivity
import com.kclynch.fitness90.R
import com.kclynch.fitness90.data.FinancialDatabase
import com.kclynch.fitness90.data.FinancialRepository
import com.kclynch.fitness90.data.Goals2027
import com.kclynch.fitness90.data.GolfDatabase
import com.kclynch.fitness90.data.GolfRepository
import com.kclynch.fitness90.data.PowerliftingDatabase
import com.kclynch.fitness90.data.PowerliftingRepository
import com.kclynch.fitness90.data.WeightDatabase
import com.kclynch.fitness90.data.WeightRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * A plain AppWidgetProvider + hand-built RemoteViews mirroring the three
 * GoalSummaryCards on the Goals dashboard tab — same progress-from-start
 * math, just rendered with RemoteViews instead of Compose.
 */
class GoalsWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                pushUpdate(context)
            } finally {
                pendingResult.finish()
            }
        }
    }

    companion object {
        suspend fun pushUpdate(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, GoalsWidgetProvider::class.java))
            if (ids.isEmpty()) return
            val views = buildRemoteViews(context)
            manager.updateAppWidget(ids, views)
        }

        private suspend fun buildRemoteViews(context: Context): RemoteViews {
            val weightRepository = WeightRepository(WeightDatabase.getInstance(context))
            val liftingRepository = PowerliftingRepository(PowerliftingDatabase.getInstance(context))
            val financialRepository = FinancialRepository(FinancialDatabase.getInstance(context))
            val golfRepository = GolfRepository(GolfDatabase.getInstance(context))

            val views = RemoteViews(context.packageName, R.layout.widget_goals)

            val openAppIntent = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.widget_goals_root, openAppIntent)

            val daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), Goals2027.DEADLINE).toInt().coerceAtLeast(0)
            views.setTextViewText(R.id.widget_subtitle, "$daysLeft days left until ${Goals2027.DEADLINE.year}")

            val currentWeight = weightRepository.allEntries.first().lastOrNull()?.weightLbs
                ?: Goals2027.WEIGHT_STARTING_LBS
            val weightLost = (Goals2027.WEIGHT_STARTING_LBS - currentWeight).coerceAtLeast(0f)
            val weightTotalToLose = Goals2027.WEIGHT_STARTING_LBS - Goals2027.WEIGHT_TARGET_LBS
            val weightProgress = (weightLost / weightTotalToLose).coerceIn(0f, 1f)
            views.setTextViewText(R.id.widget_weight_percent, "${(weightProgress * 100).toInt()}%")
            views.setProgressBar(R.id.widget_weight_progress, 100, (weightProgress * 100).toInt(), false)
            views.setTextViewText(
                R.id.widget_weight_caption,
                "%.0f of %.0f lbs lost".format(weightLost, weightTotalToLose)
            )

            val bestByLift = mutableMapOf<String, Float>()
            liftingRepository.allEntries.first().forEach { entry ->
                val currentBest = bestByLift.getOrDefault(entry.liftName, 0f)
                if (entry.weightLbs > currentBest) {
                    bestByLift[entry.liftName] = entry.weightLbs
                }
            }
            val liftingTotal = bestByLift.values.sum()
            val liftingGained = (liftingTotal - Goals2027.POWERLIFTING_STARTING_TOTAL_LBS).coerceAtLeast(0f)
            val liftingTotalToGain = Goals2027.POWERLIFTING_TOTAL_TARGET_LBS - Goals2027.POWERLIFTING_STARTING_TOTAL_LBS
            val liftingProgress = (liftingGained / liftingTotalToGain).coerceIn(0f, 1f)
            views.setTextViewText(R.id.widget_lifts_percent, "${(liftingProgress * 100).toInt()}%")
            views.setProgressBar(R.id.widget_lifts_progress, 100, (liftingProgress * 100).toInt(), false)
            views.setTextViewText(
                R.id.widget_lifts_caption,
                "%.0f of %.0f lbs gained".format(liftingGained, liftingTotalToGain)
            )

            val emergencyBalance = financialRepository.allEmergencyFundEntries.first()
                .sortedBy { it.epochDay }
                .lastOrNull()?.balanceUsd
                ?: Goals2027.EMERGENCY_FUND_STARTING_USD
            val emergencyProgressDollars = (emergencyBalance - Goals2027.EMERGENCY_FUND_STARTING_USD).coerceAtLeast(0f)
            val emergencyTargetDollars = Goals2027.EMERGENCY_FUND_TARGET_USD - Goals2027.EMERGENCY_FUND_STARTING_USD

            val rothTotal = financialRepository.allRothContributions.first()
                .sumOf { it.amountUsd.toDouble() }
                .toFloat()
                .coerceAtMost(Goals2027.ROTH_CONTRIBUTION_TARGET_USD)

            val fund529Total = financialRepository.allFund529Contributions.first()
                .sumOf { it.amountUsd.toDouble() }
                .toFloat()
                .coerceAtMost(Goals2027.FUND_529_CONTRIBUTION_TARGET_USD)

            val financialProgressDollars = emergencyProgressDollars + rothTotal + fund529Total
            val financialTargetDollars = emergencyTargetDollars +
                Goals2027.ROTH_CONTRIBUTION_TARGET_USD +
                Goals2027.FUND_529_CONTRIBUTION_TARGET_USD
            val financialProgress = (financialProgressDollars / financialTargetDollars).coerceIn(0f, 1f)
            views.setTextViewText(R.id.widget_financial_percent, "${(financialProgress * 100).toInt()}%")
            views.setProgressBar(R.id.widget_financial_progress, 100, (financialProgress * 100).toInt(), false)
            views.setTextViewText(
                R.id.widget_financial_caption,
                "$%,.0f of $%,.0f progressed".format(financialProgressDollars, financialTargetDollars)
            )

            val currentHandicap = golfRepository.allHandicapEntries.first()
                .sortedBy { it.epochDay }
                .lastOrNull()?.handicap
                ?: Goals2027.GOLF_HANDICAP_STARTING
            val handicapLowered = (Goals2027.GOLF_HANDICAP_STARTING - currentHandicap).coerceAtLeast(0f)
            val handicapTotalToLower = Goals2027.GOLF_HANDICAP_STARTING - Goals2027.GOLF_HANDICAP_TARGET
            val golfProgress = (handicapLowered / handicapTotalToLower).coerceIn(0f, 1f)
            views.setTextViewText(R.id.widget_golf_percent, "${(golfProgress * 100).toInt()}%")
            views.setProgressBar(R.id.widget_golf_progress, 100, (golfProgress * 100).toInt(), false)
            views.setTextViewText(
                R.id.widget_golf_caption,
                "%.1f of %.1f lowered".format(handicapLowered, handicapTotalToLower)
            )

            return views
        }
    }
}
