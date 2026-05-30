package com.example.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.Category
import com.example.domain.model.Place

@Entity(tableName = "places")
data class PlaceEntity(
    @PrimaryKey val id: Int,
    val name: String,
    val description: String,
    val address: String,
    val metro: String,
    val workingHours: String,
    val rating: Double,
    val category: Category,
    val imageUrl: String
) {
    fun toDomain(): Place {
        return Place(
            id = id,
            name = name,
            description = description,
            address = address,
            metro = metro,
            workingHours = workingHours,
            rating = rating,
            category = category,
            imageUrl = imageUrl
        )
    }

    companion object {
        fun fromDomain(place: Place): PlaceEntity {
            return PlaceEntity(
                id = place.id,
                name = place.name,
                description = place.description,
                address = place.address,
                metro = metroPlaceholder(place.metro),
                workingHours = place.workingHours,
                rating = place.rating,
                category = place.category,
                imageUrl = place.imageUrl
            )
        }
        
        private fun metroPlaceholder(metro: String): String = if (metro.isBlank()) "—" else metro
    }
}
