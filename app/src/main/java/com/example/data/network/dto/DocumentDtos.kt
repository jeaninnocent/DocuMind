package com.example.data.network.dto

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class DocumentUploadResponse(
    @Json(name = "document_id") val documentId: String,
    @Json(name = "title") val title: String,
    @Json(name = "status") val status: String,
    @Json(name = "upload_url") val uploadUrl: String?
)

@JsonClass(generateAdapter = true)
data class DocumentClassifyRequest(
    @Json(name = "document_id") val documentId: String
)

@JsonClass(generateAdapter = true)
data class DocumentClassifyResponse(
    @Json(name = "document_id") val documentId: String,
    @Json(name = "category") val category: String,
    @Json(name = "confidence_score") val confidenceScore: Float,
    @Json(name = "summary") val summary: String,
    @Json(name = "extracted_metadata") val metadata: Map<String, String>?
)

@JsonClass(generateAdapter = true)
data class ChatRequest(
    @Json(name = "message") val message: String,
    @Json(name = "document_id") val documentId: String? = null
)

@JsonClass(generateAdapter = true)
data class ChatResponse(
    @Json(name = "reply") val reply: String,
    @Json(name = "timestamp") val timestamp: String,
    @Json(name = "source_documents") val sourceDocuments: List<String>?
)

@JsonClass(generateAdapter = true)
data class SearchRequest(
    @Json(name = "query") val query: String,
    @Json(name = "category") val category: String? = null
)

@JsonClass(generateAdapter = true)
data class StatsResponse(
    @Json(name = "total_analyzed") val totalAnalyzed: Int,
    @Json(name = "ai_accuracy_percent") val aiAccuracyPercent: Float,
    @Json(name = "documents_today") val documentsToday: Int,
    @Json(name = "storage_used_mb") val storageUsedMb: Float
)
