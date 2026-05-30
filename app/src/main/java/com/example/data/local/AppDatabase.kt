package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.data.local.dao.PlaceDao
import com.example.data.local.entity.FavoriteEntity
import com.example.data.local.entity.PlaceEntity

@Database(
    entities = [PlaceEntity::class, FavoriteEntity::class],
    version = 2,
    exportSchema = false
)
@TypeConverters(RoomConverters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract val placeDao: PlaceDao
}
