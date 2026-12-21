package com.kclynch.fitness90.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.kclynch.fitness90.MainActivity
import com.kclynch.fitness90.R

class ReminderReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val type = intent.getStringExtra(NotificationScheduler.EXTRA_REMINDER_TYPE) ?: return

        NotificationScheduler.ensureChannel(context)
        showNotification(context, type)
        // setExactAndAllowWhileIdle is one-shot — re-arm tomorrow's firing now.
        NotificationScheduler.scheduleReminder(context, type)
    }

    private fun showNotification(context: Context, type: String) {
        val hasPermission = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ActivityCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
        if (!hasPermission) return

        val (title, text) = when (type) {
            NotificationScheduler.TYPE_WEIGH_IN ->
                "Weigh-in time" to "Log today's weight in 2027 Goals."
            else ->
                "Evening check-in" to "Log your weight, lifts, and golf progress for today."
        }

        val openAppIntent = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, NotificationScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openAppIntent)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        NotificationManagerCompat.from(context).notify(NotificationScheduler.notificationIdFor(type), notification)
    }
}
