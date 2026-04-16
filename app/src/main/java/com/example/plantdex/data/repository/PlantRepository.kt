package com.example.plantdex.data.repository

import com.example.plantdex.BuildConfig
import com.example.plantdex.data.api.PlantIdApi
import com.example.plantdex.data.api.PlantIdRequest
import com.example.plantdex.data.model.Plant
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PlantRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val plantIdApi: PlantIdApi
) {
    private val apiKey = BuildConfig.PLANT_ID_API_KEY
    private val _favoriteNames = MutableStateFlow<Set<String>>(emptySet())
    val favoriteNames: StateFlow<Set<String>> = _favoriteNames.asStateFlow()

    fun observeAllPlants(): Flow<List<Plant>> = callbackFlow {
        val subscription = firestore.collection("plants")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    val plants = snapshot.toObjects(Plant::class.java)
                    trySend(if (plants.isEmpty()) getDummyPlants() else plants)
                }
            }
        awaitClose { subscription.remove() }
    }

    // --- Plant Database (Admin) ---
    // --- Plant Database (Admin) ---

    suspend fun getAllPlants(): List<Plant> {
        return try {
            val plants = firestore.collection("plants")
                .get()
                .await()
                .toObjects(Plant::class.java)
            if (plants.isEmpty()) getDummyPlants() else plants
        } catch (e: Exception) {
            getDummyPlants()
        }
    }

    suspend fun getPlantByName(name: String): Plant? {
        return try {
            val snapshot = firestore.collection("plants")
                .whereEqualTo("name", name)
                .get()
                .await()
            
            if (!snapshot.isEmpty) {
                snapshot.documents.first().toObject(Plant::class.java)
            } else {
                getDummyPlants().find { it.name.equals(name, ignoreCase = true) }
            }
        } catch (e: Exception) {
            getDummyPlants().find { it.name.equals(name, ignoreCase = true) }
        }
    }

    suspend fun addOrUpdatePlant(plant: Plant): Boolean {
        return try {
            val id = if (plant.id.isEmpty()) firestore.collection("plants").document().id else plant.id
            val finalPlant = plant.copy(id = id)
            firestore.collection("plants").document(id).set(finalPlant).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun deletePlant(plantId: String): Boolean {
        return try {
            firestore.collection("plants").document(plantId).delete().await()
            true
        } catch (e: Exception) {
            false
        }
    }

    // --- Identification ---

    suspend fun identifyWithFallback(base64Image: String): Plant? {
        return try {
            val request = PlantIdRequest(images = listOf(base64Image))
            val response = plantIdApi.identifyPlant(apiKey, request)
            val topSuggestion = response.result.classification.suggestions.firstOrNull()
            
            if (topSuggestion != null) {
                val existingPlant = getPlantByName(topSuggestion.name)
                existingPlant ?: Plant(
                    name = topSuggestion.name,
                    description = "Information from external API.",
                    source = "Plant.id",
                    confidence = topSuggestion.probability.toFloat()
                )
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    // --- User Collections (Favorites & Library) ---

    suspend fun addToFavorites(plant: Plant): Boolean {
        val userId = try { auth.currentUser?.uid } catch (e: Exception) { null }
        _favoriteNames.value = _favoriteNames.value + plant.name
        
        if (userId == null) return true
        
        return try {
            firestore.collection("users").document(userId)
                .collection("favorites").document(plant.name).set(plant).await()
            true
        } catch (e: Exception) {
            true
        }
    }

    suspend fun removeFromFavorites(plantName: String): Boolean {
        val userId = try { auth.currentUser?.uid } catch (e: Exception) { null }
        _favoriteNames.value = _favoriteNames.value - plantName
        
        if (userId == null) return true

        return try {
            firestore.collection("users").document(userId)
                .collection("favorites").document(plantName).delete().await()
            true
        } catch (e: Exception) {
            true
        }
    }

    suspend fun getFavorites(): List<Plant> {
        val userId = try { auth.currentUser?.uid } catch (e: Exception) { null }
        
        val remoteFavorites = if (userId != null) {
            try {
                firestore.collection("users").document(userId)
                    .collection("favorites").get().await().toObjects(Plant::class.java)
            } catch (e: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }

        // Sync state
        if (remoteFavorites.isNotEmpty()) {
            _favoriteNames.value = _favoriteNames.value + remoteFavorites.map { it.name }.toSet()
        }
        
        return if (remoteFavorites.isNotEmpty()) {
            remoteFavorites 
        } else {
            getDummyPlants().filter { _favoriteNames.value.contains(it.name) }
        }
    }

    suspend fun isFavorite(plantName: String): Boolean {
        if (_favoriteNames.value.contains(plantName)) return true
        
        val userId = try { auth.currentUser?.uid } catch (e: Exception) { null } ?: return false
        return try {
            val doc = firestore.collection("users").document(userId)
                .collection("favorites").document(plantName).get().await()
            if (doc.exists()) {
                _favoriteNames.value = _favoriteNames.value + plantName
                true
            } else {
                false
            }
        } catch (e: Exception) {
            false
        }
    }

    suspend fun addToLibrary(plant: Plant): Boolean {
        val userId = auth.currentUser?.uid ?: return false
        return try {
            firestore.collection("users").document(userId)
                .collection("library").document().set(plant).await()
            true
        } catch (e: Exception) {
            false
        }
    }

    suspend fun getLibrary(): List<Plant> {
        val userId = try { auth.currentUser?.uid } catch (e: Exception) { null }
        if (userId == null) return getDummyPlants()
        return try {
            val library = firestore.collection("users").document(userId)
                .collection("library").get().await().toObjects(Plant::class.java)
            
            if (library.isEmpty()) getDummyPlants() else library
        } catch (e: Exception) {
            getDummyPlants()
        }
    }

    private fun getDummyPlants(): List<Plant> {
        return listOf(
            Plant(
                id = "1",
                name = "Aloe Vera",
                scientificName = "Aloe barbadensis miller",
                description = "A succulent plant species of the genus Aloe. It is widely used in traditional medicine.",
                imageUrl = "https://images.unsplash.com/photo-1596547609652-9cf5d8d76921?q=80&w=500",
                medicalUses = "Skin burns, sunburn, digestive health.",
                usageInstructions = "Apply the gel from the leaf directly to the skin."
            ),
            Plant(
                id = "2",
                name = "Peppermint",
                scientificName = "Mentha × piperita",
                description = "A hybrid mint, a cross between watermint and spearmint.",
                imageUrl = "https://images.unsplash.com/photo-1615485244974-e3663673523d?q=80&w=500",
                medicalUses = "Digestive issues, headaches, common cold.",
                usageInstructions = "Can be consumed as tea or used as essential oil."
            ),
            Plant(
                id = "3",
                name = "Lavender",
                scientificName = "Lavandula angustifolia",
                description = "A flowering plant in the family Lamiaceae, native to the Mediterranean.",
                imageUrl = "https://images.unsplash.com/photo-1595164496096-76865d1d604b?q=80&w=500",
                medicalUses = "Anxiety, insomnia, skin irritations.",
                usageInstructions = "Inhalation or topical application after dilution."
            ),
            Plant(
                id = "4",
                name = "Chamomile",
                scientificName = "Matricaria chamomilla",
                description = "An annual plant of the composite family Asteraceae.",
                imageUrl = "https://images.unsplash.com/photo-1596547610123-956247c41f71?q=80&w=500",
                medicalUses = "Sleep aid, digestive relief, inflammation.",
                usageInstructions = "Brew dried flowers as tea."
            ),
            Plant(
                id = "5",
                name = "Ginger",
                scientificName = "Zingiber officinale",
                description = "A flowering plant whose rhizome, ginger root or ginger, is widely used as a spice and a folk medicine.",
                imageUrl = "https://images.unsplash.com/photo-1615485500704-8e990f3900f7?q=80&w=500",
                medicalUses = "Nausea, motion sickness, anti-inflammatory.",
                usageInstructions = "Consumed fresh, dried, powdered, or as an oil/juice."
            ),
            Plant(
                id = "6",
                name = "Eucalyptus",
                scientificName = "Eucalyptus globulus",
                description = "A genus of over seven hundred species of flowering trees, shrubs or mallees in the myrtle family.",
                imageUrl = "https://images.unsplash.com/photo-1518531933037-91b2f5f229cc?q=80&w=500",
                medicalUses = "Cough, respiratory issues, antiseptic.",
                usageInstructions = "Used in vaporizers or topically as oil."
            ),
            Plant(
                id = "7",
                name = "Rosemary",
                scientificName = "Salvia rosmarinus",
                description = "A woody, perennial herb with fragrant, evergreen, needle-like leaves and white, pink, purple, or blue flowers.",
                imageUrl = "https://images.unsplash.com/photo-1515471209610-dae1c9a581c5?q=80&w=500",
                medicalUses = "Memory enhancement, hair growth, muscle pain.",
                usageInstructions = "Used as a spice or in oil form."
            ),
            Plant(
                id = "8",
                name = "Turmeric",
                scientificName = "Curcuma longa",
                description = "A flowering plant of the ginger family, Zingiberaceae, the rhizomes of which are used in cooking.",
                imageUrl = "https://images.unsplash.com/photo-1585320806297-9794b3e4eeae?q=80&w=500",
                medicalUses = "Arthritis, antioxidant, skin conditions.",
                usageInstructions = "Consumed in food or as a paste."
            ),
            Plant(
                id = "9",
                name = "Holy Basil (Tulsi)",
                scientificName = "Ocimum tenuiflorum",
                description = "An aromatic perennial plant in the family Lamiaceae.",
                imageUrl = "https://images.unsplash.com/photo-1612470724831-29177a3d3148?q=80&w=500",
                medicalUses = "Stress relief, immunity booster, respiratory health.",
                usageInstructions = "Consumed as tea or fresh leaves."
            ),
            Plant(
                id = "10",
                name = "Ginseng",
                scientificName = "Panax ginseng",
                description = "The root of plants in the genus Panax, such as Korean ginseng and South China ginseng.",
                imageUrl = "https://images.unsplash.com/photo-1611080626919-7cf5a9dbab5b?q=80&w=500",
                medicalUses = "Energy booster, blood sugar regulation, immune function.",
                usageInstructions = "Taken as a supplement or tea."
            )
        )
    }
}
