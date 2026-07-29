package com.example.data.model

data class UserSession(
    val id: String = "",
    val fullName: String = "",
    val email: String = "",
    val token: String = "",
    val refreshToken: String = "",
    val isLoggedIn: Boolean = false,
    val avatarUrl: String? = null
)
