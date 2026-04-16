package com.example.plantdex.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantdex.data.model.Plant
import com.example.plantdex.data.repository.PlantRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LibraryViewModel @Inject constructor(
    private val repository: PlantRepository
) : ViewModel() {

    val library: StateFlow<List<Plant>> = repository.observeAllPlants()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val favorites: StateFlow<Set<String>> = repository.favoriteNames

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        // Ensure favorites are synced from remote on start
        viewModelScope.launch {
            repository.getFavorites()
        }
    }

    fun toggleFavorite(plant: Plant) {
        viewModelScope.launch {
            if (favorites.value.contains(plant.name)) {
                repository.removeFromFavorites(plant.name)
            } else {
                repository.addToFavorites(plant)
            }
        }
    }
}