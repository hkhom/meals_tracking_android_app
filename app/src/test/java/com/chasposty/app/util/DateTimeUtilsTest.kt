package com.chasposty.app.util

import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DateTimeUtilsTest {

    private val zone = ZoneId.of("UTC")

    @Test
    fun `nextOccurrenceMillis returns today when the target time is still ahead`() {
        val from = ZonedDateTime.of(2026, 8, 26, 8, 0, 0, 0, zone)
        val result = nextOccurrenceMillis(LocalTime.of(9, 0), from)

        val expected = ZonedDateTime.of(2026, 8, 26, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(expected, result)
    }

    @Test
    fun `nextOccurrenceMillis rolls to tomorrow when the target time already passed`() {
        val from = ZonedDateTime.of(2026, 8, 26, 13, 30, 0, 0, zone)
        val result = nextOccurrenceMillis(LocalTime.of(9, 0), from)

        val expected = ZonedDateTime.of(2026, 8, 27, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(expected, result)
    }

    @Test
    fun `nextOccurrenceMillis rolls to tomorrow when now exactly equals the target time`() {
        // This is what makes the daily alarm chain in ReminderScheduler self-perpetuate: the
        // alarm that just fired at 09:00 must reschedule for 09:00 *tomorrow*, not fire again now.
        val from = ZonedDateTime.of(2026, 8, 26, 9, 0, 0, 0, zone)
        val result = nextOccurrenceMillis(LocalTime.of(9, 0), from)

        val expected = ZonedDateTime.of(2026, 8, 27, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(expected, result)
    }

    @Test
    fun `startOfDayMillis for yesterday precedes startOfDayMillis for today`() {
        assertTrue(startOfDayMillis(1) < startOfDayMillis(0))
    }

    @Test
    fun `endOfTodayMillis is one day minus one millisecond after startOfDayMillis`() {
        val spanMillis = endOfTodayMillis() - startOfDayMillis(0)
        val oneDayMillis = 24L * 60 * 60 * 1000
        assertEquals(oneDayMillis - 1, spanMillis)
    }
}
