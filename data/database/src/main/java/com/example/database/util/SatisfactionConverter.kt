package com.example.database.util

import androidx.room.TypeConverter
import com.example.model.Satisfaction

internal class SatisfactionConverter {
    @TypeConverter
    fun intToSatisfaction(value:Int): Satisfaction =
        Satisfaction.entries.firstOrNull { it.value == value } ?: Satisfaction.NORMAL

    @TypeConverter
    fun satisfactionToInt(satisfaction: Satisfaction): Int =
        satisfaction.value
}
