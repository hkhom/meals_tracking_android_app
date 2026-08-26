package com.chasposty.app

import android.os.Build
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.lifecycleScope
import com.chasposty.app.data.MealType
import com.chasposty.app.reminder.NotificationHelper
import com.chasposty.app.reminder.ReminderScheduler
import com.chasposty.app.ui.screens.LogMealScreen
import com.chasposty.app.ui.screens.ReminderPromptScreen
import com.chasposty.app.ui.theme.ChasPoistyTheme
import com.chasposty.app.util.SNOOZE_INTERVAL_MINUTES
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class ReminderActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showOverLockScreen()

        val entryId = intent.getLongExtra(ReminderScheduler.EXTRA_ENTRY_ID, -1L)
        val mealType = MealType.valueOf(intent.getStringExtra(ReminderScheduler.EXTRA_MEAL_TYPE)!!)
        val openLogForm = intent.getBooleanExtra(NotificationHelper.EXTRA_OPEN_LOG_FORM, false)
        val app = application as ChasPoistyApp

        setContent {
            ChasPoistyTheme {
                var showLogForm by remember { mutableStateOf(openLogForm) }

                if (showLogForm) {
                    LogMealScreen(
                        onSave = { source, description ->
                            lifecycleScope.launch {
                                app.repository.logMeal(entryId, source, description, System.currentTimeMillis())
                                ReminderScheduler.cancelMissedCheck(this@ReminderActivity, entryId)
                                ReminderScheduler.cancelSnoozeRefire(this@ReminderActivity, entryId)
                                NotificationHelper.dismiss(this@ReminderActivity, entryId)
                                finish()
                            }
                        },
                        onCancel = { finish() }
                    )
                } else {
                    ReminderPromptScreen(
                        mealType = mealType,
                        onIAte = { showLogForm = true },
                        onSnooze = {
                            lifecycleScope.launch {
                                app.repository.incrementSnooze(entryId)
                                NotificationHelper.dismiss(this@ReminderActivity, entryId)
                                val refireAt = System.currentTimeMillis() +
                                    TimeUnit.MINUTES.toMillis(SNOOZE_INTERVAL_MINUTES)
                                ReminderScheduler.scheduleSnoozeRefire(this@ReminderActivity, entryId, mealType, refireAt)
                                finish()
                            }
                        }
                    )
                }
            }
        }
    }

    private fun showOverLockScreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        } else {
            @Suppress("DEPRECATION")
            window.addFlags(
                WindowManager.LayoutParams.FLAG_SHOW_WHEN_LOCKED or
                    WindowManager.LayoutParams.FLAG_TURN_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_DISMISS_KEYGUARD
            )
        }
    }
}
