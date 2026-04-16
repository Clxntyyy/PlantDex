package com.example.plantdex.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantdex.data.model.Plant
import com.example.plantdex.data.repository.PlantRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FavoritesViewModel @Inject constructor(
    private val repository: PlantRepository
) : ViewModel() {

    private val _favorites = MutableStateFlow<List<Plant>>(emptyList())
    val favorites: StateFlow<List<Plant>> = _favorites

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    init {
        // Observe global favorite names to keep list fresh
        viewModelScope.launch {
            repository.favoriteNames.collectLatest {
                fetchFavorites()
            }
        }
    }

    fun fetchFavorites() {
        viewModelScope.launch {
            _isLoading.value = true
            _favorites.value = repository.getFavorites()
            _isLoading.value = false
        }
    }

    fun removeFromFavorites(plantName: String) {
        viewModelScope.launch {
            val success = repository.removeFromFavorites(plantName)
            if (success) fetchFavorites()
        }
    }
}