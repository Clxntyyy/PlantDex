package com.example.plantdex.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

@HiltViewModel
class AuthViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState = _authState.asStateFlow()

    val currentUser get() = auth.currentUser

    fun login(email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading
            
            val trimmedEmail = email.trim()
            val trimmedPassword = password.trim()

            // Hardcoded test accounts for development
            if (trimmedEmail == "admin@plantdex.com" && trimmedPassword == "admin123") {
                _authState.value = AuthState.Success(isAdmin = true)
                return@launch
            }
            if (trimmedEmail == "user@plantdex.com" && trimmedPassword == "user123") {
                _authState.value = AuthState.Success(isAdmin = false)
                return@launch
            }

            try {
                auth.signInWithEmailAndPassword(trimmedEmail, trimmedPassword).await()
                if (email == "admin@plantdex.com") {
                    _authState.value = AuthState.Success(isAdmin = true)
                } else {
                    _authState.value = AuthState.Success(isAdmin = false)
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Login failed")
            }
        }
    }

    fun logout() {
        auth.signOut()
        _authState.value = AuthState.Idle
    }

    fun register(name: String, email: String, password: String) {
        viewModelScope.launch {
            _authState.value = AuthState.Loading

            val trimmedEmail = email.trim()

            // Hardcoded test accounts for development bypass
            if (trimmedEmail == "admin@plantdex.com" || trimmedEmail == "user@plantdex.com") {
                _authState.value = AuthState.Success(isAdmin = trimmedEmail == "admin@plantdex.com")
                return@launch
            }

            try {
                val result = auth.createUserWithEmailAndPassword(email, password).await()
                val user = result.user
                if (user != null) {
                    val userData = mapOf(
                        "name" to name,
                        "email" to email,
                        "uid" to user.uid
                    )
                    firestore.collection("users").document(user.uid).set(userData).await()
                    _authState.value = AuthState.Success(isAdmin = false)
                }
            } catch (e: Exception) {
                _authState.value = AuthState.Error(e.message ?: "Registration failed")
            }
        }
    }

    fun resetState() {
        _authState.value = AuthState.Idle
    }

    sealed class AuthState {
        object Idle : AuthState()
        object Loading : AuthState()
        data class Success(val isAdmin: Boolean) : AuthState()
        data class Error(val message: String) : AuthState()
    }
}