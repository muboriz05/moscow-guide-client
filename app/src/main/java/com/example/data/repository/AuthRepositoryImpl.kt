package com.example.data.repository

import com.example.data.local.SessionManager
import com.example.domain.model.User
import com.example.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AuthRepositoryImpl(
    private val sessionManager: SessionManager
) : AuthRepository {

    private val firebaseAuth = FirebaseAuth.getInstance()
    private val _currentUser = MutableStateFlow<User?>(null)
    override val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        // Observe firebase auth state changes
        firebaseAuth.addAuthStateListener { auth ->
            val firebaseUser = auth.currentUser
            if (firebaseUser != null) {
                val user = User(
                    email = firebaseUser.email ?: "",
                    displayName = firebaseUser.displayName ?: "Пользователь",
                    registrationDate = "" // Firebase doesn't expose registration date easily here
                )
                _currentUser.value = user
                sessionManager.saveSession(user)
            } else {
                _currentUser.value = null
                sessionManager.clearSession()
            }
        }
    }

    override suspend fun login(email: String, password: String): Result<User> {
        return try {
            if (email.isBlank() || password.isBlank()) {
                return Result.failure(Exception("Пожалуйста, заполните все поля"))
            }

            // Hardcoded Admin Bypass
            if (email == "admin@moscowguide.ru" && password == "admin123") {
                val adminUser = User(
                    email = email,
                    displayName = "Администратор",
                    registrationDate = "01.01.2024"
                )
                _currentUser.value = adminUser
                sessionManager.saveSession(adminUser)
                return Result.success(adminUser)
            }

            val result = firebaseAuth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: return Result.failure(Exception("Ошибка входа"))
            
            val user = User(
                email = firebaseUser.email ?: "",
                displayName = firebaseUser.displayName ?: "Пользователь",
                registrationDate = currentDateString()
            )
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun register(email: String, password: String, displayName: String): Result<User> {
        return try {
            if (email.isBlank() || password.isBlank() || displayName.isBlank()) {
                return Result.failure(Exception("Пожалуйста, заполните все поля"))
            }

            val result = firebaseAuth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = result.user ?: return Result.failure(Exception("Ошибка регистрации"))

            // Update display name
            val profileUpdates = UserProfileChangeRequest.Builder()
                .setDisplayName(displayName)
                .build()
            firebaseUser.updateProfile(profileUpdates).await()

            val user = User(
                email = email,
                displayName = displayName,
                registrationDate = currentDateString()
            )
            Result.success(user)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun logout(): Result<Unit> {
        return try {
            firebaseAuth.signOut()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun getSessionUser(): User? {
        val firebaseUser = firebaseAuth.currentUser
        return if (firebaseUser != null) {
            User(
                email = firebaseUser.email ?: "",
                displayName = firebaseUser.displayName ?: "Пользователь",
                registrationDate = ""
            )
        } else {
            sessionManager.getSession()
        }
    }

    private fun currentDateString(): String {
        return SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
    }
}
