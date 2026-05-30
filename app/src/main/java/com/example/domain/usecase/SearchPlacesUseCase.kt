package com.example.domain.usecase

import com.example.domain.model.Category
import com.example.domain.model.Place
import com.example.domain.repository.PlaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SearchPlacesUseCase(private val repository: PlaceRepository) {
    operator fun invoke(query: String, selectedCategory: Category?): Flow<List<Place>> {
        return repository.getPlaces().map { places ->
            places.filter { place ->
                val matchesQuery = query.isBlank() || 
                        place.name.contains(query, ignoreCase = true) || 
                        place.description.contains(query, ignoreCase = true)
                val matchesCategory = selectedCategory == null || place.category == selectedCategory
                matchesQuery && matchesCategory
            }
        }
    }
}
