package com.example.data.remote.model

import com.example.domain.model.Category
import com.example.domain.model.Place
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class PlaceDto(
    val id: Int,
    val name: String,
    val description: String,
    val address: String,
    val metro: String,
    val workingHours: String,
    val rating: Double,
    val category: String,
    val imageUrl: String
) {
    fun toDomain(): Place {
        // Find category by dynamic name or display fallback
        val domainCategory = Category.values().firstOrNull { 
            it.name.equals(category, ignoreCase = true) || 
            it.displayName.equals(category, ignoreCase = true) 
        } ?: Category.SIGHTS

        return Place(
            id = id,
            name = name,
            description = description,
            address = address,
            metro = metro,
            workingHours = workingHours,
            rating = rating,
            category = domainCategory,
            imageUrl = imageUrl
        )
    }
}
