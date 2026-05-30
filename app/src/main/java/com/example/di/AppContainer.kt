package com.example.di

import android.content.Context
import androidx.room.Room
import com.example.data.local.AppDatabase
import com.example.data.local.SessionManager
import com.example.data.remote.KtorMoscowGuideApi
import com.example.data.repository.AuthRepositoryImpl
import com.example.data.repository.PlaceRepositoryImpl
import com.example.domain.repository.AuthRepository
import com.example.domain.repository.PlaceRepository
import com.example.domain.usecase.*
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import java.util.concurrent.TimeUnit

class AppContainer(private val context: Context) {

    // 1. Local Database & Cache
    private val database: AppDatabase by lazy {
        Room.databaseBuilder(
            context.applicationContext,
            AppDatabase::class.java,
            "moscow_guide_db"
        )
        .fallbackToDestructiveMigration()
        .build()
    }

    private val sessionManager by lazy {
        SessionManager(context.applicationContext)
    }

    // 2. Network Client (Retrofit)
    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(5, TimeUnit.SECONDS)
            .readTimeout(5, TimeUnit.SECONDS)
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY
            })
            .build()
    }

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.moscowguide.app/") // Real Ktor URL placeholder
            .addConverterFactory(MoshiConverterFactory.create())
            .client(okHttpClient)
            .build()
    }

    private val api: KtorMoscowGuideApi by lazy {
        retrofit.create(KtorMoscowGuideApi::class.java)
    }

    // 3. Repositories
    val placeRepository: PlaceRepository by lazy {
        PlaceRepositoryImpl(api, database.placeDao)
    }

    val authRepository: AuthRepository by lazy {
        AuthRepositoryImpl(sessionManager)
    }

    // 4. Use Cases
    val getPlacesUseCase by lazy { GetPlacesUseCase(placeRepository) }
    val searchPlacesUseCase by lazy { SearchPlacesUseCase(placeRepository) }
    val getFavoritesUseCase by lazy { GetFavoritesUseCase(placeRepository) }
    val toggleFavoriteUseCase by lazy { ToggleFavoriteUseCase(placeRepository) }
    val isFavoriteUseCase by lazy { IsFavoriteUseCase(placeRepository) }
    
    val loginUseCase by lazy { LoginUseCase(authRepository) }
    val registerUseCase by lazy { RegisterUseCase(authRepository) }
    val logoutUseCase by lazy { LogoutUseCase(authRepository) }
    val getCurrentUserUseCase by lazy { GetCurrentUserUseCase(authRepository) }
}
