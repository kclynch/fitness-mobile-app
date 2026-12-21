package com.kclynch.fitness90.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import java.time.LocalDateTime
import java.time.ZoneId

/**
 * Two fixed daily reminders: a 7am weigh-in nudge and a 9pm check-in nudge.
 * Deliberately not user-configurable (no settings screen) since the times
 * were asked for as-is, not as defaults to tweak.
 *
 * AlarmManager.setExactAndAllowWhileIdle is one-shot, so each firing
 * reschedules its own next occurrence from [ReminderReceiver] rather than
 * using a repeating alarm (repeating alarms drift and can't survive exact
 * same-time-tomorrow semantics across DST changes as cleanly).
 */
object NotificationScheduler {
    const val CHANNEL_ID = "daily_reminders"
    const val EXTRA_REMINDER_TYPE = "reminder_type"
    const val TYPE_WEIGH_IN = "weigh_in"
    const val TYPE_CHECK_IN = "check_in"

    fun ensureChannel(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Daily reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Weigh-in and evening check-in reminders for your 2027 goals"
        }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    fun scheduleAll(context: Context) {
        scheduleReminder(context, TYPE_WEIGH_IN)
        scheduleReminder(context, TYPE_CHECK_IN)
    }

    fun scheduleReminder(context: Context, type: String) {
        val (hour, minute) = hourAndMinuteFor(type)
        val triggerAtMillis = nextOccurrenceMillis(hour, minute)

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = "com.kclynch.fitness90.ACTION_REMINDER_$type"
            putExtra(EXTRA_REMINDER_TYPE, type)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            requestCodeFor(type),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val alarmManager = context.getSystemService(AlarmManager::class.java)
        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        } catch (e: SecurityException) {
            // Exact-alarm permission revoked by the user — fall back to an
            // inexact alarm rather than silently dropping the reminder.
            alarmManager.set(AlarmManager.RTC_WAKEUP, triggerAtMillis, pendingIntent)
        }
    }

    fun notificationIdFor(type: String): Int = if (type == TYPE_WEIGH_IN) 2001 else 2002

    private fun requestCodeFor(type: String): Int = if (type == TYPE_WEIGH_IN) 1001 else 1002

    private fun hourAndMinuteFor(type: String): Pair<Int, Int> = when (type) {
        TYPE_WEIGH_IN -> 7 to 0
        else -> 21 to 0
    }

    private fun nextOccurrenceMillis(hour: Int, minute: Int): Long {
        val now = LocalDateTime.now()
        var target = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (!target.isAfter(now)) {
            target = target.plusDays(1)
        }
        return target.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
}
