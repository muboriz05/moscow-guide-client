package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.domain.model.Category
import com.example.domain.model.Place
import com.example.domain.repository.PlaceRepository
import com.example.domain.usecase.SearchPlacesUseCase
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    // Custom Fake repository to test UseCase and satisfy Clean Architecture tests without third-party mocking dependency constraints
    class FakePlaceRepository : PlaceRepository {
        private val list = listOf(
            Place(1, "Красная Площадь", "Кремлевская площадь поблизости", "Адрес", "Охотный ряд", "24ч", 5.0, Category.SIGHTS, ""),
            Place(2, "Парк Горького", "Набережный парк отдыха", "Адрес", "Парк Культуры", "24ч", 4.8, Category.PARKS, "")
        )

        override fun getPlaces(): Flow<List<Place>> {
            return flowOf(list)
        }

        override fun getFavorites(): Flow<List<Place>> {
            return flowOf(emptyList())
        }

        override suspend fun toggleFavorite(placeId: Int) {}

        override fun isFavorite(placeId: Int): Flow<Boolean> {
            return flowOf(false)
        }

        override suspend fun syncPlaces() {}
        override suspend fun savePlace(place: Place) {
            TODO("Not yet implemented")
        }

        override suspend fun deletePlace(place: Place) {
            TODO("Not yet implemented")
        }
    }

    @Test
    fun `read string from context validates updated app name`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Городской гид Москвы", appName)
    }

    @Test
    fun `search places usecase filters results exactly`() = runTest {
        val fakeRepo = FakePlaceRepository()
        val useCase = SearchPlacesUseCase(fakeRepo)
        
        // 1. Filter by Query only
        val queryResults = useCase("Красная", null).first()
        assertEquals(1, queryResults.size)
        assertEquals("Красная Площадь", queryResults[0].name)
        
        // 2. Filter by Category Sights
        val sightsResults = useCase("", Category.SIGHTS).first()
        assertEquals(1, sightsResults.size)
        assertEquals(Category.SIGHTS, sightsResults[0].category)

        // 3. Filter by Category Parks
        val parksResults = useCase("", Category.PARKS).first()
        assertEquals(1, parksResults.size)
        assertEquals("Парк Горького", parksResults[0].name)
    }
}
