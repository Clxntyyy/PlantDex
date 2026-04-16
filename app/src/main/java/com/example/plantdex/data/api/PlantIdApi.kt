package com.example.plantdex.data.api

import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface PlantIdApi {
    @POST("v3/identification")
    suspend fun identifyPlant(
        @Header("Api-Key") apiKey: String,
        @Body request: PlantIdRequest
    ): PlantIdResponse
}

data class PlantIdRequest(
    val images: List<String>, // Base64 strings
    val latitude: Double? = null,
    val longitude: Double? = null
)

data class PlantIdResponse(
    val result: PlantIdResult
)

data class PlantIdResult(
    val classification: PlantIdClassification
)

data class PlantIdClassification(
    val suggestions: List<PlantIdSuggestion>
)

data class PlantIdSuggestion(
    val name: String,
    val probability: Double
)