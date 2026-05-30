package com.example.domain.usecase

import com.example.domain.repository.PlaceRepository
import kotlinx.coroutines.flow.Flow

class IsFavoriteUseCase(private val repository: PlaceRepository) {
    operator fun invoke(placeId: Int): Flow<Boolean> {
        return repository.isFavorite(placeId)
    }
}
