package com.example.domain.repository

import com.example.domain.model.Place
import kotlinx.coroutines.flow.Flow

interface PlaceRepository {
    fun getPlaces(): Flow<List<Place>>
    fun getFavorites(): Flow<List<Place>>
    suspend fun toggleFavorite(placeId: Int)
    fun isFavorite(placeId: Int): Flow<Boolean>
    suspend fun syncPlaces() // Network pull to local cache
    suspend fun savePlace(place: Place)
    suspend fun deletePlace(place: Place)
}
