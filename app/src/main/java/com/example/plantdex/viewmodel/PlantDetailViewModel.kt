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
class PlantDetailViewModel @Inject constructor(
    private val repository: PlantRepository
) : ViewModel() {

    private val _plant = MutableStateFlow<Plant?>(null)
    val plant: StateFlow<Plant?> = _plant

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite

    init {
        viewModelScope.launch {
            repository.favoriteNames.collectLatest { favoriteSet ->
                val currentName = _plant.value?.name ?: return@collectLatest
                _isFavorite.value = favoriteSet.contains(currentName)
            }
        }
    }

    fun fetchPlantDetails(plantName: String) {
        viewModelScope.launch {
            _isLoading.value = true
            _isFavorite.value = repository.isFavorite(plantName)
            val result = repository.getPlantByName(plantName)
            if (result != null) {
                _plant.value = result
            } else {
                _plant.value = Plant(name = plantName, description = "Details not found in local database.")
            }
            _isLoading.value = false
        }
    }

    fun toggleFavorite() {
        viewModelScope.launch {
            val currentPlant = _plant.value ?: return@launch
            if (_isFavorite.value) {
                if (repository.removeFromFavorites(currentPlant.name)) {
                    _isFavorite.value = false
                }
            } else {
                if (repository.addToFavorites(currentPlant)) {
                    _isFavorite.value = true
                }
            }
        }
    }
}