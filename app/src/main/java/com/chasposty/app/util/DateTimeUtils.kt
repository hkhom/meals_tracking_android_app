package com.chasposty.app.util

import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.util.Locale

fun nextOccurrenceMillis(time: LocalTime, from: ZonedDateTime = ZonedDateTime.now()): Long {
    var candidate = from.toLocalDate().atTime(time).atZone(from.zone)
    if (!candidate.isAfter(from)) {
        candidate = candidate.plusDays(1)
    }
    return candidate.toInstant().toEpochMilli()
}

fun startOfDayMillis(daysAgo: Long = 0): Long =
    LocalDate.now().minusDays(daysAgo).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()

fun endOfTodayMillis(): Long =
    LocalDate.now().plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli() - 1

fun formatDate(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(millis)

fun formatTime(millis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(millis)
