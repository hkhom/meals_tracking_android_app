package com.chasposty.app.data

import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

class MealRepositoryTest {

    private lateinit var dao: FakeMealDao
    private lateinit var repository: MealRepository

    @Before
    fun setup() {
        dao = FakeMealDao()
        repository = MealRepository(dao)
    }

    @Test
    fun `createPending stores a PENDING entry with no food source yet`() = runTest {
        val id = repository.createPending(MealType.LUNCH, scheduledAt = 1_000L)

        val entry = repository.getById(id)
        assertEquals(MealStatus.PENDING, entry?.status)
        assertEquals(MealType.LUNCH, entry?.mealType)
        assertNull(entry?.foodSource)
    }

    @Test
    fun `logMeal transitions a pending entry to LOGGED with the chosen source and note`() = runTest {
        val id = repository.createPending(MealType.BREAKFAST, scheduledAt = 1_000L)

        repository.logMeal(id, FoodSource.READY_MADE, "йогурт і банан", loggedAt = 5_000L)

        val entry = repository.getById(id)
        assertEquals(MealStatus.LOGGED, entry?.status)
        assertEquals(FoodSource.READY_MADE, entry?.foodSource)
        assertEquals("йогурт і банан", entry?.description)
        assertEquals(5_000L, entry?.loggedAt)
    }

    @Test
    fun `markMissedIfStillPending flips a pending entry to MISSED`() = runTest {
        val id = repository.createPending(MealType.DINNER, scheduledAt = 1_000L)

        repository.markMissedIfStillPending(id)

        assertEquals(MealStatus.MISSED, repository.getById(id)?.status)
    }

    @Test
    fun `markMissedIfStillPending does not downgrade an already-logged entry`() = runTest {
        // Guards the race in FRD section 06: the 90-minute missed check can fire in the same
        // window the child taps "Я поїв" in. Logging must win.
        val id = repository.createPending(MealType.DINNER, scheduledAt = 1_000L)
        repository.logMeal(id, FoodSource.SELF_COOKED, "яєчня", loggedAt = 2_000L)

        repository.markMissedIfStillPending(id)

        assertEquals(MealStatus.LOGGED, repository.getById(id)?.status)
    }

    @Test
    fun `incrementSnooze accumulates across repeated snoozes`() = runTest {
        val id = repository.createPending(MealType.LUNCH, scheduledAt = 1_000L)

        repository.incrementSnooze(id)
        repository.incrementSnooze(id)
        repository.incrementSnooze(id)

        assertEquals(3, repository.getById(id)?.snoozeCount)
    }

    @Test
    fun `createSosLog writes a logged SOS entry with no scheduled time`() = runTest {
        val id = repository.createSosLog(FoodSource.SELF_COOKED, "омлет", loggedAt = 9_000L)

        val entry = repository.getById(id)
        assertEquals(MealType.SOS, entry?.mealType)
        assertEquals(MealStatus.LOGGED, entry?.status)
        assertNull(entry?.scheduledAt)
    }
}
