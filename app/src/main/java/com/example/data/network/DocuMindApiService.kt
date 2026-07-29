package com.example.data.network

import com.example.data.network.dto.*
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.*

interface DocuMindApiService {

    // Auth Endpoints
    @POST("api/auth/register/")
    suspend fun register(@Body request: RegisterRequest): Response<AuthResponse>

    @POST("api/auth/login/")
    suspend fun login(@Body request: LoginRequest): Response<AuthResponse>

    @POST("api/auth/logout/")
    suspend fun logout(): Response<Unit>

    @POST("api/auth/refresh/")
    suspend fun refreshToken(@Body request: RefreshTokenRequest): Response<AuthResponse>

    @GET("api/auth/profile/")
    suspend fun getProfile(): Response<UserDto>

    @PUT("api/auth/profile/")
    suspend fun updateProfile(@Body request: ProfileUpdateRequest): Response<UserDto>

    @POST("api/auth/forgot-password/")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): Response<ApiResponse<Unit>>

    @POST("api/auth/reset-password/")
    suspend fun resetPassword(@Body request: ResetPasswordRequest): Response<ApiResponse<Unit>>

    // Document AI Endpoints (Prepared for backend integration)
    @Multipart
    @POST("api/documents/upload/")
    suspend fun uploadDocument(@Part file: MultipartBody.Part): Response<DocumentUploadResponse>

    @POST("api/documents/classify/")
    suspend fun classifyDocument(@Body request: DocumentClassifyRequest): Response<DocumentClassifyResponse>

    @POST("api/chat/")
    suspend fun chatWithAi(@Body request: ChatRequest): Response<ChatResponse>

    @POST("api/search/")
    suspend fun searchDocuments(@Body request: SearchRequest): Response<List<DocumentClassifyResponse>>

    @GET("api/history/")
    suspend fun getHistory(): Response<List<DocumentClassifyResponse>>

    @GET("api/statistics/")
    suspend fun getStatistics(): Response<StatsResponse>
}
