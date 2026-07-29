package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.repository.AuthRepository
import com.example.data.model.UserSession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed interface AuthUiState {
    data object Initial : AuthUiState
    data object Loading : AuthUiState
    data class Success(val userSession: UserSession) : AuthUiState
    data class Error(val message: String) : AuthUiState
}

class AuthViewModel(
    private val authRepository: AuthRepository
) : ViewModel() {

    val userSession = authRepository.userSession

    private val _loginState = MutableStateFlow<AuthUiState>(AuthUiState.Initial)
    val loginState: StateFlow<AuthUiState> = _loginState.asStateFlow()

    private val _registerState = MutableStateFlow<AuthUiState>(AuthUiState.Initial)
    val registerState: StateFlow<AuthUiState> = _registerState.asStateFlow()

    private val _resetPasswordState = MutableStateFlow<String?>(null)
    val resetPasswordState: StateFlow<String?> = _resetPasswordState.asStateFlow()

    fun login(email: String, pass: String) {
        viewModelScope.launch {
            _loginState.value = AuthUiState.Loading
            val result = authRepository.login(email, pass)
            result.fold(
                onSuccess = { session -> _loginState.value = AuthUiState.Success(session) },
                onFailure = { err -> _loginState.value = AuthUiState.Error(err.message ?: "Erreur de connexion") }
            )
        }
    }

    fun register(fullName: String, email: String, pass: String, confirmPass: String) {
        viewModelScope.launch {
            _registerState.value = AuthUiState.Loading
            val result = authRepository.register(fullName, email, pass, confirmPass)
            result.fold(
                onSuccess = { session -> _registerState.value = AuthUiState.Success(session) },
                onFailure = { err -> _registerState.value = AuthUiState.Error(err.message ?: "Erreur d'inscription") }
            )
        }
    }

    fun requestPasswordReset(email: String) {
        viewModelScope.launch {
            if (email.isBlank() || !email.contains("@")) {
                _resetPasswordState.value = "Veuillez entrer une adresse email valide."
            } else {
                _resetPasswordState.value = "Un e-mail de réinitialisation sécurisé a été envoyé à $email."
            }
        }
    }

    fun clearResetMessage() {
        _resetPasswordState.value = null
    }

    fun updateProfile(fullName: String, email: String) {
        viewModelScope.launch {
            authRepository.updateProfile(fullName, email)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
            _loginState.value = AuthUiState.Initial
            _registerState.value = AuthUiState.Initial
        }
    }

    fun resetState() {
        _loginState.value = AuthUiState.Initial
        _registerState.value = AuthUiState.Initial
    }
}
