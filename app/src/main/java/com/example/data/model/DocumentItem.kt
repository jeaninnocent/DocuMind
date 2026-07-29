package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "documents")
data class DocumentItem(
    @PrimaryKey val id: String,
    val title: String,
    val category: String, // String representation of DocumentCategory
    val fileType: String, // PDF, JPG, PNG
    val fileSize: String,
    val uploadDate: String,
    val confidenceScore: Float, // e.g., 0.98f = 98%
    val status: String, // "PROCESSED", "ANALYZING", "FAILED"
    val metadataJson: String, // JSON string or key-value summary
    val summaryText: String,
    val extractedText: String,
    val isFavorite: Boolean = false,
    val localUri: String? = null
)
