package com.chasposty.app.export

import com.chasposty.app.data.FoodSource
import com.chasposty.app.data.MealEntry
import com.chasposty.app.data.MealStatus
import com.chasposty.app.data.MealType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CsvExporterTest {

    @Test
    fun `buildCsv starts with the documented header row`() {
        val csv = CsvExporter.buildCsv(emptyList())
        assertEquals(
            "date,meal,scheduled_time,logged_time,status,source,description,snoozes",
            csv.lines().first()
        )
    }

    @Test
    fun `buildCsv writes one row per entry with the right meal, status and source`() {
        val entry = MealEntry(
            id = 1,
            mealType = MealType.BREAKFAST,
            scheduledAt = 1_000L,
            loggedAt = 5_000L,
            status = MealStatus.LOGGED,
            foodSource = FoodSource.READY_MADE,
            description = "йогурт і банан",
            snoozeCount = 2
        )

        val row = CsvExporter.buildCsv(listOf(entry)).lines()[1].split(",")

        assertEquals("BREAKFAST", row[1])
        assertEquals("LOGGED", row[4])
        assertEquals("READY_MADE", row[5])
        assertEquals("2", row[7])
        assertTrue(row[2].matches(Regex("\\d{2}:\\d{2}"))) // scheduled_time
        assertTrue(row[3].matches(Regex("\\d{2}:\\d{2}"))) // logged_time
    }

    @Test
    fun `buildCsv leaves scheduled and source columns blank for a missed reminder`() {
        val entry = MealEntry(
            id = 2,
            mealType = MealType.LUNCH,
            scheduledAt = 1_000L,
            loggedAt = null,
            status = MealStatus.MISSED,
            foodSource = null,
            description = null,
            snoozeCount = 0
        )

        val row = CsvExporter.buildCsv(listOf(entry)).lines()[1].split(",")

        assertEquals("MISSED", row[4])
        assertEquals("", row[3]) // logged_time
        assertEquals("", row[5]) // source
        assertEquals("", row[6]) // description
    }

    @Test
    fun `buildCsv quotes a description that contains a comma`() {
        val entry = MealEntry(
            id = 3,
            mealType = MealType.SOS,
            scheduledAt = null,
            loggedAt = 1_000L,
            status = MealStatus.LOGGED,
            foodSource = FoodSource.SELF_COOKED,
            description = "макарони, сир",
            snoozeCount = 0
        )

        val csv = CsvExporter.buildCsv(listOf(entry))

        assertTrue(csv.contains("\"макарони, сир\""))
    }
}
