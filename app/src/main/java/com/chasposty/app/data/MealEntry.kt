package com.chasposty.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meal_entries")
data class MealEntry(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val mealType: MealType,
    val scheduledAt: Long?,
    val loggedAt: Long? = null,
    val status: MealStatus,
    val foodSource: FoodSource? = null,
    val description: String? = null,
    val snoozeCount: Int = 0
)
