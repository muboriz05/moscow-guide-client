package com.example.domain.usecase

import com.example.domain.repository.PlaceRepository

class ToggleFavoriteUseCase(private val repository: PlaceRepository) {
    suspend operator fun invoke(placeId: Int) {
        repository.toggleFavorite(placeId)
    }
}
