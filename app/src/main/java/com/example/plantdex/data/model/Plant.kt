package com.example.plantdex.data.model

data class Plant(
    val id: String = "",
    val name: String = "",
    val scientificName: String = "",
    val description: String = "",
    val imageUrl: String = "",
    val medicalUses: String = "",
    val usageInstructions: String = "",
    val confidence: Float? = null,
    val source: String? = null
)