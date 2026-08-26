package com.chasposty.app.data

import androidx.room.TypeConverter

class Converters {
    @TypeConverter
    fun fromMealType(value: MealType): String = value.name

    @TypeConverter
    fun toMealType(value: String): MealType = MealType.valueOf(value)

    @TypeConverter
    fun fromMealStatus(value: MealStatus): String = value.name

    @TypeConverter
    fun toMealStatus(value: String): MealStatus = MealStatus.valueOf(value)

    @TypeConverter
    fun fromFoodSource(value: FoodSource?): String? = value?.name

    @TypeConverter
    fun toFoodSource(value: String?): FoodSource? = value?.let { FoodSource.valueOf(it) }
}
