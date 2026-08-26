package com.chasposty.app.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.chasposty.app.ChasPoistyApp
import com.chasposty.app.data.MealType
import com.chasposty.app.util.MISSED_TIMEOUT_MINUTES
import com.chasposty.app.util.SNOOZE_INTERVAL_MINUTES
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class MealAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val app = context.applicationContext as ChasPoistyApp
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                handle(context, app, intent)
            } finally {
                pendingResult.finish()
            }
        }
    }

    private suspend fun handle(context: Context, app: ChasPoistyApp, intent: Intent) {
        when (intent.action) {
            ReminderScheduler.ACTION_INITIAL_ALARM -> onInitialAlarm(context, app, intent)
            ReminderScheduler.ACTION_SNOOZE_REFIRE -> onSnoozeRefire(context, intent)
            ReminderScheduler.ACTION_SNOOZE_TAPPED -> onSnoozeTapped(context, app, intent)
            ReminderScheduler.ACTION_MISSED_CHECK -> onMissedCheck(context, app, intent)
        }
    }

    private suspend fun onInitialAlarm(context: Context, app: ChasPoistyApp, intent: Intent) {
        val mealType = MealType.valueOf(intent.getStringExtra(ReminderScheduler.EXTRA_MEAL_TYPE)!!)
        val now = System.currentTimeMillis()
        val entryId = app.repository.createPending(mealType, now)

        NotificationHelper.showMealPrompt(context, entryId, mealType)
        ReminderScheduler.scheduleMissedCheck(
            context, entryId, now + TimeUnit.MINUTES.toMillis(MISSED_TIMEOUT_MINUTES)
        )
        ReminderScheduler.scheduleNextInitialAlarm(context, mealType)
    }

    private fun onSnoozeRefire(context: Context, intent: Intent) {
        val entryId = intent.getLongExtra(ReminderScheduler.EXTRA_ENTRY_ID, -1L)
        val mealType = MealType.valueOf(intent.getStringExtra(ReminderScheduler.EXTRA_MEAL_TYPE)!!)
        if (entryId == -1L) return
        NotificationHelper.showMealPrompt(context, entryId, mealType)
    }

    private suspend fun onSnoozeTapped(context: Context, app: ChasPoistyApp, intent: Intent) {
        val entryId = intent.getLongExtra(ReminderScheduler.EXTRA_ENTRY_ID, -1L)
        val mealType = MealType.valueOf(intent.getStringExtra(ReminderScheduler.EXTRA_MEAL_TYPE)!!)
        if (entryId == -1L) return

        app.repository.incrementSnooze(entryId)
        NotificationManagerCompat.from(context).cancel(entryId.toInt())
        val refireAt = System.currentTimeMillis() + TimeUnit.MINUTES.toMillis(SNOOZE_INTERVAL_MINUTES)
        ReminderScheduler.scheduleSnoozeRefire(context, entryId, mealType, refireAt)
    }

    private suspend fun onMissedCheck(context: Context, app: ChasPoistyApp, intent: Intent) {
        val entryId = intent.getLongExtra(ReminderScheduler.EXTRA_ENTRY_ID, -1L)
        if (entryId == -1L) return
        app.repository.markMissedIfStillPending(entryId)
        ReminderScheduler.cancelSnoozeRefire(context, entryId)
        NotificationManagerCompat.from(context).cancel(entryId.toInt())
    }
}
