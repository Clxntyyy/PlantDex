package com.example.plantdex.ml

import android.content.Context
import com.google.mlkit.common.model.LocalModel
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.label.ImageLabeler
import com.google.mlkit.vision.label.ImageLabeling
import com.google.mlkit.vision.label.custom.CustomImageLabelerOptions
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlantClassifier @Inject constructor(private val context: Context) {
    private var labeler: ImageLabeler? = null

    private fun getLabeler(): ImageLabeler {
        if (labeler == null) {
            val options = try {
                val modelExists = try {
                    context.assets.list("")?.contains("plant_model.tflite") == true
                } catch (e: Exception) {
                    false
                }
                if (modelExists) {
                    try {
                        // Just checking if we can open it
                        context.assets.open("plant_model.tflite").use { }
                        
                        val localModel = LocalModel.Builder()
                            .setAssetFilePath("plant_model.tflite")
                            .build()
                        com.google.mlkit.vision.label.custom.CustomImageLabelerOptions.Builder(localModel)
                            .setConfidenceThreshold(0.4f)
                            .setMaxResultCount(3)
                            .build()
                    } catch (e: Exception) {
                        // Log locally if needed, but return default options to avoid crash/noise
                        com.google.mlkit.vision.label.defaults.ImageLabelerOptions.DEFAULT_OPTIONS
                    }
                } else {
                    com.google.mlkit.vision.label.defaults.ImageLabelerOptions.DEFAULT_OPTIONS
                }
            } catch (e: Exception) {
                com.google.mlkit.vision.label.defaults.ImageLabelerOptions.DEFAULT_OPTIONS
            }
            labeler = ImageLabeling.getClient(options)
        }
        return labeler!!
    }

    fun classify(
        image: InputImage,
        onResult: (List<PlantLabel>) -> Unit,
        onError: (Exception) -> Unit
    ) {
        getLabeler().process(image)
            .addOnSuccessListener { labels ->
                val results = labels.map { 
                    PlantLabel(it.text, it.confidence)
                }
                onResult(results)
            }
            .addOnFailureListener { e ->
                onError(e)
            }
    }

    data class PlantLabel(
        val text: String,
        val confidence: Float
    )
}