package com.example.data.network.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class RegisterRequest(
    @Json(name = "full_name") val fullName: String,
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String,
    @Json(name = "confirm_password") val confirmPassword: String
)

@JsonClass(generateAdapter = true)
data class LoginRequest(
    @Json(name = "email") val email: String,
    @Json(name = "password") val password: String
)

@JsonClass(generateAdapter = true)
data class AuthResponse(
    @Json(name = "access") val access: String?,
    @Json(name = "refresh") val refresh: String?,
    @Json(name = "user") val user: UserDto?
)

@JsonClass(generateAdapter = true)
data class UserDto(
    @Json(name = "id") val id: String?,
    @Json(name = "email") val email: String,
    @Json(name = "full_name") val fullName: String?,
    @Json(name = "avatar") val avatar: String?
)

@JsonClass(generateAdapter = true)
data class RefreshTokenRequest(
    @Json(name = "refresh") val refresh: String
)

@JsonClass(generateAdapter = true)
data class ProfileUpdateRequest(
    @Json(name = "full_name") val fullName: String?,
    @Json(name = "email") val email: String?
)

@JsonClass(generateAdapter = true)
data class ForgotPasswordRequest(
    @Json(name = "email") val email: String
)

@JsonClass(generateAdapter = true)
data class ResetPasswordRequest(
    @Json(name = "token") val token: String,
    @Json(name = "new_password") val newPassword: String
)

@JsonClass(generateAdapter = true)
data class ApiResponse<T>(
    @Json(name = "status") val status: String,
    @Json(name = "message") val message: String?,
    @Json(name = "data") val data: T?
)
