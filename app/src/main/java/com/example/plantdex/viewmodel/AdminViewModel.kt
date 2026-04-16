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
class AdminViewModel @Inject constructor(
    private val repository: PlantRepository
) : ViewModel() {

    val plants: StateFlow<List<Plant>> = repository.observeAllPlants()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    fun savePlant(plant: Plant) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.addOrUpdatePlant(plant)
            _isLoading.value = false
        }
    }

    fun deletePlant(plantId: String) {
        viewModelScope.launch {
            _isLoading.value = true
            repository.deletePlant(plantId)
            _isLoading.value = false
        }
    }
}