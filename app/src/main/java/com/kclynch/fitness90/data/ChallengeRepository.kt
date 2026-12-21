package com.kclynch.fitness90.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class ChallengeRepository(private val db: AppDatabase) {

    val challenge: Flow<Challenge?> = db.challengeDao().observeChallenge()
    val tasks: Flow<List<ChecklistTask>> = db.taskDao().observeTasks()
    val allChecks: Flow<List<DayCheck>> = db.dayCheckDao().observeAllChecks()

    fun checksForDay(dayNumber: Int): Flow<List<DayCheck>> =
        db.dayCheckDao().observeChecksForDay(dayNumber)

    suspend fun startChallenge(startDate: LocalDate, totalDays: Int = totalDaysThrough2027(startDate)) {
        db.challengeDao().upsert(Challenge(startEpochDay = startDate.toEpochDay(), totalDays = totalDays))
        if (db.taskDao().observeTasks().first().isEmpty()) {
            DEFAULT_TASKS.forEachIndexed { index, title ->
                db.taskDao().insert(ChecklistTask(title = title, sortOrder = index))
            }
        }
    }

    suspend fun updateStartDate(startDate: LocalDate) {
        db.challengeDao().upsert(
            Challenge(startEpochDay = startDate.toEpochDay(), totalDays = totalDaysThrough2027(startDate))
        )
    }

    /**
     * Habit tracking originally ran for a fixed 90-day challenge; it's now
     * meant to run through the end of 2027. Rather than migrate or discard
     * an already-started challenge's history, this just corrects its stored
     * totalDays in place the next time it's loaded, preserving every
     * existing day's check-in data.
     */
    suspend fun ensureTotalDaysMatchesDeadline() {
        val current = db.challengeDao().observeChallenge().first() ?: return
        val correctTotalDays = totalDaysThrough2027(LocalDate.ofEpochDay(current.startEpochDay))
        if (current.totalDays != correctTotalDays) {
            db.challengeDao().upsert(current.copy(totalDays = correctTotalDays))
        }
    }

    private fun totalDaysThrough2027(startDate: LocalDate): Int =
        (ChronoUnit.DAYS.between(startDate, Goals2027.DEADLINE).toInt() + 1).coerceAtLeast(1)

    /**
     * This checklist used to be a general set of daily habits; it's now
     * scoped specifically to the Weight goal, with exactly two items. If the
     * stored list doesn't match, replace it once — there's no meaningful way
     * to "migrate" five arbitrary habit titles into these two.
     */
    suspend fun ensureWeightHabitTasks() {
        val current = db.taskDao().observeTasks().first()
        if (current.map { it.title } == DEFAULT_TASKS) return
        current.forEach { db.taskDao().delete(it) }
        DEFAULT_TASKS.forEachIndexed { index, title ->
            db.taskDao().insert(ChecklistTask(title = title, sortOrder = index))
        }
    }

    suspend fun addTask(title: String) {
        val trimmed = title.trim()
        if (trimmed.isEmpty()) return
        val nextOrder = db.taskDao().maxSortOrder() + 1
        db.taskDao().insert(ChecklistTask(title = trimmed, sortOrder = nextOrder))
    }

    suspend fun renameTask(task: ChecklistTask, newTitle: String) {
        val trimmed = newTitle.trim()
        if (trimmed.isEmpty()) return
        db.taskDao().update(task.copy(title = trimmed))
    }

    suspend fun deleteTask(task: ChecklistTask) {
        db.taskDao().delete(task)
    }

    suspend fun setChecked(taskId: Long, dayNumber: Int, checked: Boolean) {
        db.dayCheckDao().upsert(DayCheck(taskId = taskId, dayNumber = dayNumber, isChecked = checked))
    }

    suspend fun isDayComplete(dayNumber: Int): Boolean {
        val totalTasks = db.taskDao().observeTasks().first().size
        if (totalTasks == 0) return false
        val checkedCount = db.dayCheckDao().observeChecksForDay(dayNumber).first().count { it.isChecked }
        return checkedCount >= totalTasks
    }

    /**
     * Flips whatever is currently in the database, rather than trusting a
     * checked/unchecked value computed earlier (e.g. by the widget, which
     * can only render a snapshot and may be toggled before it's refreshed).
     */
    suspend fun toggleChecked(taskId: Long, dayNumber: Int) {
        val current = db.dayCheckDao().find(taskId, dayNumber)?.isChecked ?: false
        db.dayCheckDao().upsert(DayCheck(taskId = taskId, dayNumber = dayNumber, isChecked = !current))
    }

    companion object {
        val DEFAULT_TASKS = listOf(
            "Log weight",
            "Track macros"
        )
    }
}
