package com.chasposty.app.data

import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class MealDaoTest {

    private lateinit var db: AppDatabase
    private lateinit var dao: MealDao

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<android.content.Context>()
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        dao = db.mealDao()
    }

    @After
    fun teardown() {
        db.close()
    }

    @Test
    fun insertAssignsAnIdAndGetByIdReturnsTheSameEntry() = runTest {
        val id = dao.insert(
            MealEntry(mealType = MealType.BREAKFAST, scheduledAt = 1_000L, status = MealStatus.PENDING)
        )

        val loaded = dao.getById(id)

        assertEquals(MealType.BREAKFAST, loaded?.mealType)
        assertEquals(MealStatus.PENDING, loaded?.status)
    }

    @Test
    fun entriesInRangeExcludesEntriesOutsideTheWindow() = runTest {
        dao.insert(MealEntry(mealType = MealType.BREAKFAST, scheduledAt = 500L, status = MealStatus.MISSED))
        dao.insert(MealEntry(mealType = MealType.LUNCH, scheduledAt = 1_500L, status = MealStatus.MISSED))
        dao.insert(MealEntry(mealType = MealType.DINNER, scheduledAt = 5_000L, status = MealStatus.MISSED))

        val inRange = dao.entriesInRange(1_000L, 2_000L).first()

        assertEquals(1, inRange.size)
        assertEquals(MealType.LUNCH, inRange.first().mealType)
    }

    @Test
    fun entriesInRangeOrdersMostRecentFirstAndPrefersLoggedTimeOverScheduledTime() = runTest {
        val earlyId = dao.insert(
            MealEntry(mealType = MealType.BREAKFAST, scheduledAt = 1_000L, status = MealStatus.MISSED)
        )
        // Logged well after its scheduled time — entriesInRange should sort/filter on loggedAt,
        // not scheduledAt, once a meal has actually been logged.
        val lateLoggedId = dao.insert(
            MealEntry(mealType = MealType.LUNCH, scheduledAt = 1_200L, status = MealStatus.PENDING)
        )
        dao.update(
            dao.getById(lateLoggedId)!!.copy(status = MealStatus.LOGGED, loggedAt = 9_000L, foodSource = FoodSource.READY_MADE)
        )

        val results = dao.entriesInRange(900L, 9_500L).first()

        assertEquals(listOf(lateLoggedId, earlyId), results.map { it.id })
    }

    @Test
    fun updatePersistsStatusAndFoodSourceChanges() = runTest {
        val id = dao.insert(
            MealEntry(mealType = MealType.DINNER, scheduledAt = 1_000L, status = MealStatus.PENDING)
        )

        dao.update(
            dao.getById(id)!!.copy(
                status = MealStatus.LOGGED,
                foodSource = FoodSource.SELF_COOKED,
                description = "гречка + яйце",
                loggedAt = 2_000L
            )
        )

        val updated = dao.getById(id)
        assertEquals(MealStatus.LOGGED, updated?.status)
        assertEquals(FoodSource.SELF_COOKED, updated?.foodSource)
        assertEquals("гречка + яйце", updated?.description)
    }
}
