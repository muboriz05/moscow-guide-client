package com.example.domain.usecase

import com.example.domain.model.Place
import com.example.domain.repository.PlaceRepository
import kotlinx.coroutines.flow.Flow

class GetFavoritesUseCase(private val repository: PlaceRepository) {
    operator fun invoke(): Flow<List<Place>> {
        return repository.getFavorites()
    }
}
