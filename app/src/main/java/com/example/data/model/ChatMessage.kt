package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "chat_messages")
data class ChatMessage(
    @PrimaryKey val id: String,
    val sessionId: String = "session_default",
    val sender: String, // "USER" or "DOCUMIND_AI"
    val text: String,
    val timestamp: String,
    val documentId: String? = null,
    val documentTitle: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)

