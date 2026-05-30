package com.example.domain.model

data class Place(
    val id: Int,
    val name: String,
    val description: String,
    val address: String,
    val metro: String,
    val workingHours: String,
    val rating: Double,
    val category: Category,
    val imageUrl: String
)
