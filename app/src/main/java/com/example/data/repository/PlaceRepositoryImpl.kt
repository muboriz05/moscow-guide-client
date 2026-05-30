package com.example.data.repository

import com.example.data.local.dao.PlaceDao
import com.example.data.local.entity.FavoriteEntity
import com.example.data.local.entity.PlaceEntity
import com.example.data.remote.KtorMoscowGuideApi
import com.example.data.remote.model.PlaceDto
import com.example.domain.model.Category
import com.example.domain.model.Place
import com.example.domain.repository.PlaceRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map

class PlaceRepositoryImpl(
    private val api: KtorMoscowGuideApi,
    private val dao: PlaceDao
) : PlaceRepository {

    override fun getPlaces(): Flow<List<Place>> = flow {
        emitAll(dao.getPlacesFlow().map { list -> list.map { it.toDomain() } })
    }

    override fun getFavorites(): Flow<List<Place>> {
        return dao.getFavoritesFlow().map { list -> list.map { it.toDomain() } }
    }

    override suspend fun toggleFavorite(placeId: Int) {
        val exists = dao.isFavoriteFlow(placeId).first()
        if (exists) {
            dao.deleteFavorite(placeId)
        } else {
            dao.insertFavorite(FavoriteEntity(placeId = placeId))
        }
    }

    override fun isFavorite(placeId: Int): Flow<Boolean> {
        return dao.isFavoriteFlow(placeId)
    }

    override suspend fun savePlace(place: Place) {
        dao.insertPlace(PlaceEntity.fromDomain(place))
    }

    override suspend fun deletePlace(place: Place) {
        dao.deletePlace(PlaceEntity.fromDomain(place))
    }

    override suspend fun syncPlaces() {
        try {
            android.util.Log.d("MOSCOW_GUIDE", "Syncing places...")
            val remoteDtos = api.getPlaces()
            if (remoteDtos.isNotEmpty()) {
                val entities = remoteDtos.map { dto ->
                    PlaceEntity(
                        id = dto.id,
                        name = dto.name,
                        description = dto.description,
                        address = dto.address,
                        metro = dto.metro,
                        workingHours = dto.workingHours,
                        rating = dto.rating,
                        category = try {
                            Category.valueOf(dto.category.uppercase())
                        } catch (e: Exception) {
                            Category.SIGHTS
                        },
                        imageUrl = dto.imageUrl
                    )
                }
                dao.insertPlaces(entities)
                android.util.Log.d("MOSCOW_GUIDE", "Synced ${entities.size} places from remote")
            }
        } catch (e: Exception) {
            android.util.Log.e("MOSCOW_GUIDE", "Sync failed: ${e.message}. Loading mock data if local is empty.")
            if (dao.getPlacesFlow().first().isEmpty()) {
                loadMockDataToLocal()
            }
        }
    }

    private suspend fun loadMockDataToLocal() {
        android.util.Log.d("MOSCOW_GUIDE", "Loading mock data into local database")
        val mockPlaces = listOf(
            PlaceEntity(
                id = 1,
                name = "Красная площадь",
                description = "Главная и самая известная площадь Москвы, сердце столицы. Здесь расположены Храм Василия Блаженного, Кремль, ГУМ и Государственный исторический музей.",
                address = "Красная площадь, Москва, 109012",
                metro = "Охотный ряд / Площадь Революции",
                workingHours = "Круглосуточно",
                rating = 5.0,
                category = Category.SIGHTS,
                imageUrl = "red_square"
            ),
            PlaceEntity(
                id = 2,
                name = "Большой театр",
                description = "Один из величайших театров оперы и балета в мире. Шедевр русского классицизма, известный своими грандиозными историческими постановками.",
                address = "Театральная площадь, д. 1",
                metro = "Театральная",
                workingHours = "11:00 – 20:00",
                rating = 4.9,
                category = Category.THEATRES,
                imageUrl = "bolshoi_theatre"
            ),
            PlaceEntity(
                id = 3,
                name = "Парк Горького",
                description = "Центральный парк культуры и отдыха. Современное общественное пространство с набережными, прокатом велосипедов, спортивными площадками и летними кинотеатрами.",
                address = "ул. Крымский Вал, д. 9",
                metro = "Парк Культуры / Октябрьская",
                workingHours = "Круглосуточно",
                rating = 4.8,
                category = Category.PARKS,
                imageUrl = "gorky_park"
            ),
            PlaceEntity(
                id = 4,
                name = "Третьяковская галерея",
                description = "Всемирно известный художественный музей, хранящий богатейшую коллекцию русского изобразительного искусства от древних икон до русского авангарда.",
                address = "Лаврушинский переулок, д. 10",
                metro = "Третьяковская",
                workingHours = "10:00 – 18:00 (Пн - выходной)",
                rating = 4.9,
                category = Category.MUSEUMS,
                imageUrl = "tretyakov_gallery"
            ),
            PlaceEntity(
                id = 5,
                name = "Кафе Пушкинъ",
                description = "Легендарный ресторан русской дворянской кухни с атмосферой старинной усадьбы XIX века. Великолепный сервис, библиотека и изысканное меню.",
                address = "Тверской бульвар, д. 26А",
                metro = "Тверская / Пушкинская",
                workingHours = "Круглосуточно",
                rating = 4.7,
                category = Category.RESTAURANTS,
                imageUrl = "cafe_pushkin"
            ),
            PlaceEntity(
                id = 6,
                name = "ГУМ",
                description = "Культовый торговый пассаж со стеклянными сводами архитектора Шухова. Историческое место шопинга прямо напротив Кремля, знаменитый ГУМовский пломбир.",
                address = "Красная площадь, д. 3",
                metro = "Площадь Революции",
                workingHours = "10:00 – 22:00",
                rating = 4.8,
                category = Category.MALLS,
                imageUrl = "gum"
            ),
            PlaceEntity(
                id = 7,
                name = "Зарядье",
                description = "Уникальный природно-ландшафтный парк XXI века. Визитная карточка парка — Парящий мост над Москвой-рекой с панорамным обзором на Кремль.",
                address = "ул. Варварка, домовладение 6, стр. 1",
                metro = "Китай-город",
                workingHours = "Круглосуточно (Павильоны 10:00 – 20:00)",
                rating = 4.8,
                category = Category.PARKS,
                imageUrl = "zaryadye"
            ),
            PlaceEntity(
                id = 8,
                name = "Музей космонавтики",
                description = "Один из крупнейших научно-технических музеев мира, расположенный в стилобате монумента «Покорителям космоса». Экспонаты космических кораблей, скафандры и метеориты.",
                address = "проспект Мира, д. 111",
                metro = "ВДНХ",
                workingHours = "10:00 – 19:00",
                rating = 4.7,
                category = Category.MUSEUMS,
                imageUrl = "cosmonautics_museum"
            ),
            PlaceEntity(
                id = 9,
                name = "Кафе «Булошная»",
                description = "Уютная историческая кондитерская в старомодном стиле с люстрами из цветного стекла, старинным пианино и ароматом свежего хлеба и десертов.",
                address = "Лялин переулок, д. 7/2, стр. 1",
                metro = "Курская",
                workingHours = "08:00 – 23:00",
                rating = 4.6,
                category = Category.CAFES,
                imageUrl = "buloshnaya"
            ),
            PlaceEntity(
                id = 10,
                name = "Царицыно",
                description = "Дворцово-парковый ансамбль Екатерины II, построенный в неоготическом стиле. Огромная парковая лесная зона, пруды и светодинамический музыкальный фонтан.",
                address = "ул. Дольская, д. 1",
                metro = "Царицыно",
                workingHours = "06:00 – 24:00 (Дворцы до 18:00)",
                rating = 4.9,
                category = Category.HISTORICAL,
                imageUrl = "tsaritsyno"
            )
        )
        dao.insertPlaces(mockPlaces)
    }
}
