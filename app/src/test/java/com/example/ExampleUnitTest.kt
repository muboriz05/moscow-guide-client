package com.example

import com.example.domain.model.Category
import com.example.data.remote.model.PlaceDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun categoryTranslation_isCorrect() {
        // Verify Categories have standard Cyrillic names
        assertEquals("Достопримечательности", Category.SIGHTS.displayName)
        assertEquals("Музеи", Category.MUSEUMS.displayName)
        assertEquals("Парки", Category.PARKS.displayName)
        assertEquals("Исторические места", Category.HISTORICAL.displayName)
    }

    @Test
    fun placeDtoMapping_transformsToDomainExactly() {
        val dto = PlaceDto(
            id = 7,
            name = "Зарядье",
            description = "Парк XXI века в центре Москвы",
            address = "Варварка, 6",
            metro = "Китай-город",
            workingHours = "Круглосуточно",
            rating = 4.8,
            category = "parks",
            imageUrl = "https://example.com/park.jpg"
        )

        val domain = dto.toDomain()

        assertEquals(7, domain.id)
        assertEquals("Зарядье", domain.name)
        assertEquals(Category.PARKS, domain.category)
        assertEquals("Китай-город", domain.metro)
        assertEquals(4.8, domain.rating, 0.0)
    }

    @Test
    fun placeDtoFallback_onBadCategoryString() {
        val dto = PlaceDto(
            id = 99,
            name = "Неизвестное место",
            description = "Тестовое описание",
            address = "Тестовый адрес",
            metro = "Тестовое метро",
            workingHours = "Круглосуточно",
            rating = 4.0,
            category = "alien-category-name",
            imageUrl = ""
        )

        val domain = dto.toDomain()
        
        // Assert falls back to Category.SIGHTS gracefully
        assertEquals(Category.SIGHTS, domain.category)
    }
}
