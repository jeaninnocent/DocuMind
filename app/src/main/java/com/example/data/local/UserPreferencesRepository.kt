package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.UserSession
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferencesRepository(private val context: Context) {

    private object PreferencesKeys {
        val USER_ID = stringPreferencesKey("user_id")
        val FULL_NAME = stringPreferencesKey("full_name")
        val EMAIL = stringPreferencesKey("email")
        val TOKEN = stringPreferencesKey("token")
        val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        val IS_LOGGED_IN = booleanPreferencesKey("is_logged_in")
        val BIOMETRIC_ENABLED = booleanPreferencesKey("biometric_enabled")
        val AVATAR_URL = stringPreferencesKey("avatar_url")
    }

    val userSessionFlow: Flow<UserSession> = context.dataStore.data.map { prefs ->
        UserSession(
            id = prefs[PreferencesKeys.USER_ID] ?: "usr_1001",
            fullName = prefs[PreferencesKeys.FULL_NAME] ?: "Jean-Innocent Gnienly",
            email = prefs[PreferencesKeys.EMAIL] ?: "jean.innocent@documind.ai",
            token = prefs[PreferencesKeys.TOKEN] ?: "jwt_sample_access_token_documind",
            refreshToken = prefs[PreferencesKeys.REFRESH_TOKEN] ?: "jwt_sample_refresh_token",
            isLoggedIn = prefs[PreferencesKeys.IS_LOGGED_IN] ?: true,
            avatarUrl = prefs[PreferencesKeys.AVATAR_URL]
        )
    }

    val biometricEnabledFlow: Flow<Boolean> = context.dataStore.data.map { prefs ->
        prefs[PreferencesKeys.BIOMETRIC_ENABLED] ?: true
    }

    suspend fun saveUserSession(
        fullName: String,
        email: String,
        token: String = "jwt_mock_token_12345",
        refreshToken: String = "jwt_mock_refresh_12345"
    ) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.FULL_NAME] = fullName
            prefs[PreferencesKeys.EMAIL] = email
            prefs[PreferencesKeys.TOKEN] = token
            prefs[PreferencesKeys.REFRESH_TOKEN] = refreshToken
            prefs[PreferencesKeys.IS_LOGGED_IN] = true
        }
    }

    suspend fun updateProfile(fullName: String, email: String) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.FULL_NAME] = fullName
            prefs[PreferencesKeys.EMAIL] = email
        }
    }

    suspend fun setBiometricEnabled(enabled: Boolean) {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.BIOMETRIC_ENABLED] = enabled
        }
    }

    suspend fun clearSession() {
        context.dataStore.edit { prefs ->
            prefs[PreferencesKeys.IS_LOGGED_IN] = false
            prefs[PreferencesKeys.TOKEN] = ""
            prefs[PreferencesKeys.REFRESH_TOKEN] = ""
        }
    }
}
