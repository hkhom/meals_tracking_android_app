package com.chasposty.app.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {
    @Insert
    suspend fun insert(entry: MealEntry): Long

    @Update
    suspend fun update(entry: MealEntry)

    @Query("SELECT * FROM meal_entries WHERE id = :id")
    suspend fun getById(id: Long): MealEntry?

    @Query(
        "SELECT * FROM meal_entries " +
            "WHERE COALESCE(loggedAt, scheduledAt) BETWEEN :startMillis AND :endMillis " +
            "ORDER BY COALESCE(loggedAt, scheduledAt) DESC"
    )
    fun entriesInRange(startMillis: Long, endMillis: Long): Flow<List<MealEntry>>
}
