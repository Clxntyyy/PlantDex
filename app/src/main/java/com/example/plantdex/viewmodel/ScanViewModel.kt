package com.example.plantdex.viewmodel

import android.graphics.Bitmap
import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.plantdex.data.model.Plant
import com.example.plantdex.data.repository.PlantRepository
import com.example.plantdex.ml.PlantClassifier
import com.google.mlkit.vision.common.InputImage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.ByteArrayOutputStream
import javax.inject.Inject

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val plantClassifier: PlantClassifier,
    private val repository: PlantRepository
) : ViewModel() {

    private val _identificationResult = MutableStateFlow<Plant?>(null)
    val identificationResult: StateFlow<Plant?> = _identificationResult

    private val _isIdentifying = MutableStateFlow(false)
    val isIdentifying: StateFlow<Boolean> = _isIdentifying

    fun classifyImage(
        image: InputImage,
        onIdentificationComplete: (String?) -> Unit
    ) {
        _isIdentifying.value = true
        plantClassifier.classify(
            image,
            onResult = { labels ->
                val topResult = labels.maxByOrNull { it.confidence }
                if (topResult != null && topResult.confidence >= 0.7f) {
                    viewModelScope.launch {
                        val plant = repository.getPlantByName(topResult.text)
                        if (plant != null) {
                            repository.addToLibrary(plant)
                        } else {
                            repository.addToLibrary(Plant(name = topResult.text, description = "Identified via AI"))
                        }
                        onIdentificationComplete(topResult.text)
                        _isIdentifying.value = false
                    }
                } else {
                    // Fallback to Plant.id will go here
                    // For now, we need a way to get the bitmap for Plant.id
                    onIdentificationComplete(null)
                    _isIdentifying.value = false
                }
            },
            onError = {
                onIdentificationComplete(null)
                _isIdentifying.value = false
            }
        )
    }
    
    fun identifyWithFallback(bitmap: Bitmap, onIdentificationComplete: (String?) -> Unit) {
        viewModelScope.launch {
            _isIdentifying.value = true
            val base64 = bitmapToBase64(bitmap)
            val plant = repository.identifyWithFallback(base64)
            if (plant != null) {
                repository.addToLibrary(plant)
                onIdentificationComplete(plant.name)
            } else {
                onIdentificationComplete(null)
            }
            _isIdentifying.value = false
        }
    }

    private fun bitmapToBase64(bitmap: Bitmap): String {
        val byteArrayOutputStream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, 100, byteArrayOutputStream)
        val byteArray = byteArrayOutputStream.toByteArray()
        return Base64.encodeToString(byteArray, Base64.DEFAULT)
    }
}