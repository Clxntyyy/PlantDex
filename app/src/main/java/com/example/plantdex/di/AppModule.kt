package com.example.plantdex.di

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideFirebaseApp(@ApplicationContext context: Context): FirebaseApp {
        val existingApps = FirebaseApp.getApps(context)
        if (existingApps.isNotEmpty()) {
            return existingApps.first()
        }

        val options = try {
            FirebaseOptions.fromResource(context)
        } catch (e: Exception) {
            null
        } ?: FirebaseOptions.Builder()
            .setApiKey("AIzaSyDummyKey_1234567890abcdefghijklm")
            .setApplicationId("1:123456789012:android:abcdef1234567890")
            .setProjectId("plantdex-dummy")
            .setStorageBucket("plantdex-dummy.appspot.com")
            .build()

        return try {
            FirebaseApp.initializeApp(context, options)
        } catch (e: Exception) {
            // Fallback for extreme cases (e.g. app already initialized but not in list)
            FirebaseApp.getInstance()
        }
    }

    @Provides
    @Singleton
    fun provideFirebaseAuth(app: FirebaseApp): FirebaseAuth {
        return try {
            FirebaseAuth.getInstance(app)
        } catch (e: Exception) {
            // If explicit app instance fails, try the default singleton as last resort
            FirebaseAuth.getInstance()
        }
    }

    @Provides
    @Singleton
    fun provideFirebaseFirestore(app: FirebaseApp): FirebaseFirestore {
        return try {
            FirebaseFirestore.getInstance(app)
        } catch (e: Exception) {
            // If explicit app instance fails, try the default singleton as last resort
            FirebaseFirestore.getInstance()
        }
    }

    @Provides
    @Singleton
    fun provideContext(@ApplicationContext context: Context): Context = context
}