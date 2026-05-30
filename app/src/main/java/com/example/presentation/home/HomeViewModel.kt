package com.example.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.domain.model.Category
import com.example.domain.model.Place
import com.example.domain.usecase.GetPlacesUseCase
import com.example.domain.usecase.ToggleFavoriteUseCase
import com.example.domain.repository.PlaceRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getPlacesUseCase: GetPlacesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val repository: PlaceRepository
) : ViewModel() {

    private val _selectedCategory = MutableStateFlow<Category?>(null)
    val selectedCategory: StateFlow<Category?> = _selectedCategory.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        // Sync cache on launch (loads mock data if offline/no remote server)
        viewModelScope.launch {
            _isLoading.value = true
            repository.syncPlaces()
            _isLoading.value = false
        }
    }

    // Combine places list with category selection filter
    val filteredPlaces: StateFlow<List<Place>> = getPlacesUseCase()
        .combine(selectedCategory) { places, category ->
            if (category == null) places else places.filter { it.category == category }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun selectCategory(category: Category?) {
        _selectedCategory.value = category
    }

    fun toggleFavorite(placeId: Int) {
        viewModelScope.launch {
            toggleFavoriteUseCase(placeId)
        }
    }
}
