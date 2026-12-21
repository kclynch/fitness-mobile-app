package com.kclynch.fitness90.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Alarms set via AlarmManager don't survive a reboot — re-arm both daily reminders. */
class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        NotificationScheduler.scheduleAll(context)
    }
}
