package com.example.plantdex

import android.app.Application
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class PlantDexApp : Application() {
    override fun onCreate() {
        super.onCreate()
        // Firebase initialization is now handled in AppModule to ensure consistent DI
    }
}