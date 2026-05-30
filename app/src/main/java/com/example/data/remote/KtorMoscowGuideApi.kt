package com.example.data.remote

import com.example.data.remote.model.PlaceDto
import retrofit2.http.GET

interface KtorMoscowGuideApi {
    @GET("api/places")
    suspend fun getPlaces(): List<PlaceDto>
}
