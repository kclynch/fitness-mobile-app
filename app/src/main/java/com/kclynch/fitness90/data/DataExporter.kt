package com.kclynch.fitness90.data

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import java.io.File
import java.time.LocalDate
import java.time.format.DateTimeFormatter

/**
 * Builds a plain-text snapshot of everything logged across all four goals,
 * for the user to hand to someone (or an AI assistant) for a progress
 * review — there's no in-app AI feedback feature, so this is the bridge to
 * get the data out. Reads straight from each repository rather than
 * through the screens' ViewModels, since it needs the full, unfiltered
 * history rather than whatever range a screen currently has selected.
 */
object DataExporter {
    private val dateFormatter = DateTimeFormatter.ofPattern("MMM d, yyyy")

    suspend fun buildReport(context: Context): String {
        val challengeRepo = ChallengeRepository(AppDatabase.getInstance(context))
        val weightRepo = WeightRepository(WeightDatabase.getInstance(context))
        val liftingRepo = PowerliftingRepository(PowerliftingDatabase.getInstance(context))
        val financialRepo = FinancialRepository(FinancialDatabase.getInstance(context))
        val golfRepo = GolfRepository(GolfDatabase.getInstance(context))

        val challenge = challengeRepo.challenge.first()
        val tasks = challengeRepo.tasks.first()
        val checks = challengeRepo.allChecks.first()
        val weightEntries = weightRepo.allEntries.first().sortedBy { it.epochDay }
        val calorieEntries = weightRepo.allCalorieEntries.first().sortedBy { it.epochDay }
        val liftEntries = liftingRepo.allEntries.first().sortedBy { it.epochDay }
        val workoutSets = liftingRepo.allWorkoutSets.first().sortedBy { it.epochDay }
        val proteinEntries = liftingRepo.allProteinEntries.first().sortedBy { it.epochDay }
        val emergencyFundEntries = financialRepo.allEmergencyFundEntries.first().sortedBy { it.epochDay }
        val rothContributions = financialRepo.allRothContributions.first().sortedBy { it.epochDay }
        val fund529Contributions = financialRepo.allFund529Contributions.first().sortedBy { it.epochDay }
        val fund529OpenedEpochDay = context
            .getSharedPreferences("financial_prefs", Context.MODE_PRIVATE)
            .getLong("fund_529_opened_epoch_day", -1L)
        val golfRounds = golfRepo.allRounds.first().sortedBy { it.epochDay }
        val handicapEntries = golfRepo.allHandicapEntries.first().sortedBy { it.epochDay }

        val sb = StringBuilder()
        sb.appendLine("2027 Goals \u2014 Data Export")
        sb.appendLine("Generated: ${LocalDate.now().format(dateFormatter)}")
        sb.appendLine()

        sb.appendLine("== WEIGHT ==")
        sb.appendLine("Goal: under ${Goals2027.WEIGHT_TARGET_LBS.toInt()} lbs by ${Goals2027.DEADLINE.format(dateFormatter)}")
        sb.appendLine("Weigh-ins (${weightEntries.size}):")
        if (weightEntries.isEmpty()) sb.appendLine("  (none logged)")
        weightEntries.forEach {
            sb.appendLine("  ${LocalDate.ofEpochDay(it.epochDay).format(dateFormatter)}: ${it.weightLbs} lbs")
        }
        sb.appendLine("Calories logged (${calorieEntries.size}), daily target ${Goals2027.DAILY_CALORIE_TARGET_KCAL} kcal:")
        if (calorieEntries.isEmpty()) sb.appendLine("  (none logged)")
        calorieEntries.forEach {
            sb.appendLine("  ${LocalDate.ofEpochDay(it.epochDay).format(dateFormatter)}: ${it.calories} kcal")
        }
        sb.appendLine()

        sb.appendLine("== POWERLIFTING ==")
        sb.appendLine(
            "Goal: ${Goals2027.POWERLIFTING_TOTAL_TARGET_LBS.toInt()} lb total " +
                "(squat + bench + deadlift) by ${Goals2027.DEADLINE.format(dateFormatter)}"
        )
        sb.appendLine("PR log (${liftEntries.size} entries):")
        if (liftEntries.isEmpty()) sb.appendLine("  (none logged)")
        liftEntries.forEach {
            sb.appendLine("  ${LocalDate.ofEpochDay(it.epochDay).format(dateFormatter)} ${it.lift.displayName}: ${it.weightLbs.toInt()} lbs")
        }
        sb.appendLine("Workout log (${workoutSets.size} sets):")
        if (workoutSets.isEmpty()) sb.appendLine("  (none logged)")
        workoutSets.forEach {
            sb.appendLine(
                "  ${LocalDate.ofEpochDay(it.epochDay).format(dateFormatter)} ${it.exerciseName}: " +
                    "${it.weightLbs.toInt()} lbs x ${it.reps}"
            )
        }
        sb.appendLine("Protein logged (${proteinEntries.size}), daily target ${Goals2027.DAILY_PROTEIN_TARGET_G}g:")
        if (proteinEntries.isEmpty()) sb.appendLine("  (none logged)")
        proteinEntries.forEach {
            sb.appendLine("  ${LocalDate.ofEpochDay(it.epochDay).format(dateFormatter)}: ${it.grams}g")
        }
        sb.appendLine()

        sb.appendLine("== FINANCIAL ==")
        sb.appendLine(
            "Goal: \$${Goals2027.EMERGENCY_FUND_TARGET_USD.toInt()} emergency fund, " +
                "\$${Goals2027.ROTH_CONTRIBUTION_TARGET_USD.toInt()} Roth contributions, " +
                "529 opened + \$${Goals2027.FUND_529_CONTRIBUTION_TARGET_USD.toInt()} contributed, " +
                "by ${Goals2027.DEADLINE.format(dateFormatter)}"
        )
        sb.appendLine("Emergency fund balance log (${emergencyFundEntries.size}):")
        if (emergencyFundEntries.isEmpty()) sb.appendLine("  (none logged)")
        emergencyFundEntries.forEach {
            sb.appendLine("  ${LocalDate.ofEpochDay(it.epochDay).format(dateFormatter)}: \$%,.2f".format(it.balanceUsd))
        }
        val rothTotal = rothContributions.sumOf { it.amountUsd.toDouble() }
        sb.appendLine(
            "Roth contributions logged (${rothContributions.size}), total \$%,.2f of \$${Goals2027.ROTH_CONTRIBUTION_TARGET_USD.toInt()} target:"
                .format(rothTotal)
        )
        if (rothContributions.isEmpty()) sb.appendLine("  (none logged)")
        rothContributions.forEach {
            sb.appendLine("  ${LocalDate.ofEpochDay(it.epochDay).format(dateFormatter)}: \$%,.2f".format(it.amountUsd))
        }
        if (fund529OpenedEpochDay >= 0) {
            sb.appendLine("529 plan: opened ${LocalDate.ofEpochDay(fund529OpenedEpochDay).format(dateFormatter)}")
        } else {
            sb.appendLine("529 plan: not yet opened")
        }
        val fund529Total = fund529Contributions.sumOf { it.amountUsd.toDouble() }
        sb.appendLine(
            "529 contributions logged (${fund529Contributions.size}), total \$%,.2f of \$${Goals2027.FUND_529_CONTRIBUTION_TARGET_USD.toInt()} target:"
                .format(fund529Total)
        )
        if (fund529Contributions.isEmpty()) sb.appendLine("  (none logged)")
        fund529Contributions.forEach {
            sb.appendLine("  ${LocalDate.ofEpochDay(it.epochDay).format(dateFormatter)}: \$%,.2f".format(it.amountUsd))
        }
        sb.appendLine()

        sb.appendLine("== GOLF ==")
        sb.appendLine(
            "Goal: %.1f handicap by %s".format(Goals2027.GOLF_HANDICAP_TARGET, Goals2027.DEADLINE.format(dateFormatter))
        )
        sb.appendLine("Handicap log (${handicapEntries.size}):")
        if (handicapEntries.isEmpty()) sb.appendLine("  (none logged)")
        handicapEntries.forEach {
            sb.appendLine("  ${LocalDate.ofEpochDay(it.epochDay).format(dateFormatter)}: %.1f".format(it.handicap))
        }
        sb.appendLine("Rounds (${golfRounds.size}):")
        if (golfRounds.isEmpty()) sb.appendLine("  (none logged)")
        golfRounds.forEach { round ->
            val details = buildList {
                if (round.fairwaysHit != null && round.fairwaysTotal != null) {
                    add("Fairways ${round.fairwaysHit}/${round.fairwaysTotal}")
                }
                if (round.greensInRegulationHit != null && round.greensInRegulationTotal != null) {
                    add("GIR ${round.greensInRegulationHit}/${round.greensInRegulationTotal}")
                }
                round.totalPutts?.let { add("Putts $it") }
            }
            val suffix = if (details.isNotEmpty()) " (${details.joinToString(", ")})" else ""
            sb.appendLine("  ${LocalDate.ofEpochDay(round.epochDay).format(dateFormatter)}: Score ${round.score}$suffix")
        }
        sb.appendLine()

        sb.appendLine("== DAILY HABITS ==")
        if (challenge == null || tasks.isEmpty()) {
            sb.appendLine("  (not started)")
        } else {
            val status = ChallengeDates.status(challenge)
            sb.appendLine("Tasks: ${tasks.joinToString(", ") { it.title }}")
            sb.appendLine("Started: ${status.startDate.format(dateFormatter)}")
            val checksByDay = checks.groupBy { it.dayNumber }
            var anyLogged = false
            (1 until status.todayDayNumber).forEach { day ->
                val checkedIds = checksByDay[day].orEmpty().filter { it.isChecked }.map { it.taskId }.toSet()
                if (checkedIds.isNotEmpty()) {
                    anyLogged = true
                    val date = status.startDate.plusDays((day - 1).toLong())
                    val summary = tasks.joinToString(", ") { task ->
                        "${task.title}: ${if (checkedIds.contains(task.id)) "done" else "missed"}"
                    }
                    sb.appendLine("  Day $day (${date.format(dateFormatter)}): $summary")
                }
            }
            if (!anyLogged) sb.appendLine("  (no days logged yet)")
        }

        return sb.toString()
    }

    /** Writes the report to a cache file and opens the system share sheet for it. */
    suspend fun exportAndShare(context: Context) {
        val report = buildReport(context)
        val uri = withContext(Dispatchers.IO) {
            val exportsDir = File(context.cacheDir, "exports").apply { mkdirs() }
            val file = File(exportsDir, "2027-goals-export.txt")
            file.writeText(report)
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "2027 Goals \u2014 Data Export")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(Intent.createChooser(intent, "Share your data export"))
    }
}
