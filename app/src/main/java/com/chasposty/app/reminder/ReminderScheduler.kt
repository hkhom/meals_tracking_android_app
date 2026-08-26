package com.chasposty.app.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.chasposty.app.data.MealType
import com.chasposty.app.util.ReminderTimes
import com.chasposty.app.util.nextOccurrenceMillis
import java.time.ZonedDateTime

object ReminderScheduler {

    const val ACTION_INITIAL_ALARM = "com.chasposty.app.action.INITIAL_ALARM"
    const val ACTION_SNOOZE_REFIRE = "com.chasposty.app.action.SNOOZE_REFIRE"
    const val ACTION_SNOOZE_TAPPED = "com.chasposty.app.action.SNOOZE_TAPPED"
    const val ACTION_MISSED_CHECK = "com.chasposty.app.action.MISSED_CHECK"

    const val EXTRA_MEAL_TYPE = "meal_type"
    const val EXTRA_ENTRY_ID = "entry_id"

    fun scheduleAllDailyReminders(context: Context) {
        ReminderTimes.TIMES.keys.forEach { scheduleNextInitialAlarm(context, it) }
    }

    fun scheduleNextInitialAlarm(context: Context, mealType: MealType) {
        val time = ReminderTimes.TIMES.getValue(mealType)
        val triggerAt = nextOccurrenceMillis(time, ZonedDateTime.now())
        val intent = Intent(context, MealAlarmReceiver::class.java).apply {
            action = ACTION_INITIAL_ALARM
            putExtra(EXTRA_MEAL_TYPE, mealType.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, requestCode(mealType), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setExact(context, triggerAt, pendingIntent)
    }

    fun scheduleSnoozeRefire(context: Context, entryId: Long, mealType: MealType, triggerAt: Long) {
        val intent = Intent(context, MealAlarmReceiver::class.java).apply {
            action = ACTION_SNOOZE_REFIRE
            putExtra(EXTRA_ENTRY_ID, entryId)
            putExtra(EXTRA_MEAL_TYPE, mealType.name)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, refireRequestCode(entryId), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setExact(context, triggerAt, pendingIntent)
    }

    fun cancelSnoozeRefire(context: Context, entryId: Long) {
        val intent = Intent(context, MealAlarmReceiver::class.java).apply { action = ACTION_SNOOZE_REFIRE }
        val pendingIntent = PendingIntent.getBroadcast(
            context, refireRequestCode(entryId), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        context.getSystemService(AlarmManager::class.java).cancel(pendingIntent)
    }

    fun scheduleMissedCheck(context: Context, entryId: Long, triggerAt: Long) {
        val intent = Intent(context, MealAlarmReceiver::class.java).apply {
            action = ACTION_MISSED_CHECK
            putExtra(EXTRA_ENTRY_ID, entryId)
        }
        val pendingIntent = PendingIntent.getBroadcast(
            context, missedRequestCode(entryId), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        setExact(context, triggerAt, pendingIntent)
    }

    fun cancelMissedCheck(context: Context, entryId: Long) {
        val intent = Intent(context, MealAlarmReceiver::class.java).apply { action = ACTION_MISSED_CHECK }
        val pendingIntent = PendingIntent.getBroadcast(
            context, missedRequestCode(entryId), intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        context.getSystemService(AlarmManager::class.java).cancel(pendingIntent)
    }

    private fun setExact(context: Context, triggerAt: Long, pendingIntent: PendingIntent) {
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        } else {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
        }
    }

    private fun requestCode(mealType: MealType) = 1000 + mealType.ordinal
    private fun refireRequestCode(entryId: Long) = (2_000_000 + entryId).toInt()
    private fun missedRequestCode(entryId: Long) = (3_000_000 + entryId).toInt()
}
