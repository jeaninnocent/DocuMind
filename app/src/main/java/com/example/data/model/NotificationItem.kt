package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notifications")
data class NotificationItem(
    @PrimaryKey val id: String,
    val title: String,
    val message: String,
    val timestamp: String,
    val type: String, // "DOCUMENT", "ALERT", "ERROR", "REMINDER"
    val isRead: Boolean = false,
    val targetDocumentId: String? = null
)
