package com.example.data.local

import androidx.room.TypeConverter
import com.example.domain.model.Category

class RoomConverters {
    @TypeConverter
    fun fromCategory(category: Category): String {
        return category.name
    }

    @TypeConverter
    fun toCategory(value: String): Category {
        return try {
            Category.valueOf(value)
        } catch (e: Exception) {
            Category.SIGHTS
        }
    }
}
