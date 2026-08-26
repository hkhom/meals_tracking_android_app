package com.chasposty.app.util

import com.chasposty.app.data.MealType
import java.time.LocalTime

object ReminderTimes {
    val TIMES: Map<MealType, LocalTime> = mapOf(
        MealType.BREAKFAST to LocalTime.of(9, 0),
        MealType.LUNCH to LocalTime.of(13, 0),
        MealType.DINNER to LocalTime.of(18, 0)
    )
}

const val SNOOZE_INTERVAL_MINUTES = 10L
const val MISSED_TIMEOUT_MINUTES = 90L
