package com.chasposty.app.data

import kotlinx.coroutines.flow.Flow

class MealRepository(private val dao: MealDao) {

    suspend fun createPending(mealType: MealType, scheduledAt: Long): Long =
        dao.insert(MealEntry(mealType = mealType, scheduledAt = scheduledAt, status = MealStatus.PENDING))

    suspend fun createSosLog(foodSource: FoodSource, description: String?, loggedAt: Long): Long =
        dao.insert(
            MealEntry(
                mealType = MealType.SOS,
                scheduledAt = null,
                loggedAt = loggedAt,
                status = MealStatus.LOGGED,
                foodSource = foodSource,
                description = description
            )
        )

    suspend fun getById(id: Long): MealEntry? = dao.getById(id)

    suspend fun logMeal(id: Long, foodSource: FoodSource, description: String?, loggedAt: Long) {
        val entry = dao.getById(id) ?: return
        dao.update(
            entry.copy(
                status = MealStatus.LOGGED,
                foodSource = foodSource,
                description = description,
                loggedAt = loggedAt
            )
        )
    }

    suspend fun markMissedIfStillPending(id: Long) {
        val entry = dao.getById(id) ?: return
        if (entry.status == MealStatus.PENDING) {
            dao.update(entry.copy(status = MealStatus.MISSED))
        }
    }

    suspend fun incrementSnooze(id: Long) {
        val entry = dao.getById(id) ?: return
        dao.update(entry.copy(snoozeCount = entry.snoozeCount + 1))
    }

    fun entriesInRange(startMillis: Long, endMillis: Long): Flow<List<MealEntry>> =
        dao.entriesInRange(startMillis, endMillis)
}
