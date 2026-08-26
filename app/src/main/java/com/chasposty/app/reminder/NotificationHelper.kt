package com.chasposty.app.reminder

import android.Manifest
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.chasposty.app.ChasPoistyApp
import com.chasposty.app.R
import com.chasposty.app.ReminderActivity
import com.chasposty.app.data.MealType

object NotificationHelper {

    const val EXTRA_OPEN_LOG_FORM = "open_log_form"

    fun showMealPrompt(context: Context, entryId: Long, mealType: MealType) {
        val fullScreenIntent = Intent(context, ReminderActivity::class.java).apply {
            putExtra(ReminderScheduler.EXTRA_ENTRY_ID, entryId)
            putExtra(ReminderScheduler.EXTRA_MEAL_TYPE, mealType.name)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val fullScreenPendingIntent = PendingIntent.getActivity(
            context, entryId.toInt(), fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val logIntent = Intent(context, ReminderActivity::class.java).apply {
            putExtra(ReminderScheduler.EXTRA_ENTRY_ID, entryId)
            putExtra(ReminderScheduler.EXTRA_MEAL_TYPE, mealType.name)
            putExtra(EXTRA_OPEN_LOG_FORM, true)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
        }
        val logPendingIntent = PendingIntent.getActivity(
            context, entryId.toInt() + 500_000, logIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val snoozeIntent = Intent(context, MealAlarmReceiver::class.java).apply {
            action = ReminderScheduler.ACTION_SNOOZE_TAPPED
            putExtra(ReminderScheduler.EXTRA_ENTRY_ID, entryId)
            putExtra(ReminderScheduler.EXTRA_MEAL_TYPE, mealType.name)
        }
        val snoozePendingIntent = PendingIntent.getBroadcast(
            context, entryId.toInt() + 1_000_000, snoozeIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, ChasPoistyApp.NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(context.getString(R.string.reminder_title))
            .setContentText(context.getString(mealType.labelRes))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPendingIntent, true)
            .setContentIntent(fullScreenPendingIntent)
            .addAction(0, context.getString(R.string.action_i_ate), logPendingIntent)
            .addAction(0, context.getString(R.string.action_snooze), snoozePendingIntent)
            .build()

        if (hasNotificationPermission(context)) {
            NotificationManagerCompat.from(context).notify(entryId.toInt(), notification)
        }
    }

    fun dismiss(context: Context, entryId: Long) {
        NotificationManagerCompat.from(context).cancel(entryId.toInt())
    }

    private fun hasNotificationPermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
            PackageManager.PERMISSION_GRANTED
}
