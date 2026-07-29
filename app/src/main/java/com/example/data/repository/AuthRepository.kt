package com.example.data.repository

import com.example.data.local.UserPreferencesRepository
import com.example.data.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

class AuthRepository(
    private val userPreferences: UserPreferencesRepository
) {
    val userSession: Flow<UserSession> = userPreferences.userSessionFlow

    suspend fun login(email: String, password: String): Result<UserSession> {
        // Validation check
        if (email.isBlank() || !email.contains("@")) {
            return Result.failure(IllegalArgumentException("Veuillez saisir une adresse email valide."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères."))
        }

        val nameFromEmail = email.substringBefore("@").replace(".", " ")
            .replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
        
        userPreferences.saveUserSession(
            fullName = nameFromEmail.ifBlank { "Jean-Innocent Gnienly" },
            email = email,
            token = "jwt_access_" + System.currentTimeMillis(),
            refreshToken = "jwt_refresh_" + System.currentTimeMillis()
        )
        return Result.success(userPreferences.userSessionFlow.first())
    }

    suspend fun register(fullName: String, email: String, password: String, confirmPass: String): Result<UserSession> {
        if (fullName.isBlank()) {
            return Result.failure(IllegalArgumentException("Veuillez saisir votre nom complet."))
        }
        if (email.isBlank() || !email.contains("@")) {
            return Result.failure(IllegalArgumentException("Veuillez saisir un email valide."))
        }
        if (password.length < 6) {
            return Result.failure(IllegalArgumentException("Le mot de passe doit contenir au moins 6 caractères."))
        }
        if (password != confirmPass) {
            return Result.failure(IllegalArgumentException("Les mots de passe ne correspondent pas."))
        }

        userPreferences.saveUserSession(
            fullName = fullName,
            email = email,
            token = "jwt_access_" + System.currentTimeMillis(),
            refreshToken = "jwt_refresh_" + System.currentTimeMillis()
        )
        return Result.success(userPreferences.userSessionFlow.first())
    }

    suspend fun updateProfile(fullName: String, email: String): Result<Unit> {
        userPreferences.updateProfile(fullName, email)
        return Result.success(Unit)
    }

    suspend fun logout() {
        userPreferences.clearSession()
    }
}
