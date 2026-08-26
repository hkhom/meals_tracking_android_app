package com.chasposty.app.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

/** In-memory [MealDao] for repository unit tests — no Room, no Android framework. */
class FakeMealDao : MealDao {
    private val entries = mutableMapOf<Long, MealEntry>()
    private var nextId = 1L

    override suspend fun insert(entry: MealEntry): Long {
        val id = nextId++
        entries[id] = entry.copy(id = id)
        return id
    }

    override suspend fun update(entry: MealEntry) {
        entries[entry.id] = entry
    }

    override suspend fun getById(id: Long): MealEntry? = entries[id]

    override fun entriesInRange(startMillis: Long, endMillis: Long): Flow<List<MealEntry>> {
        val filtered = entries.values.filter { entry ->
            val timestamp = entry.loggedAt ?: entry.scheduledAt ?: 0L
            timestamp in startMillis..endMillis
        }
        return flowOf(filtered)
    }
}
