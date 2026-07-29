package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.data.local.DocuMindDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.repository.AiChatRepository
import com.example.data.repository.AuthRepository
import com.example.data.repository.DocumentRepository
import com.example.data.repository.NotificationRepository
import com.example.ui.navigation.DocuMindNavGraph
import com.example.ui.theme.DocuMindTheme
import com.example.ui.viewmodel.AiChatViewModel
import com.example.ui.viewmodel.AuthViewModel
import com.example.ui.viewmodel.DocumentViewModel
import com.example.ui.viewmodel.NotificationViewModel

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Dependencies initialization
        val db = DocuMindDatabase.getDatabase(this)
        val userPreferences = UserPreferencesRepository(this)

        val authRepository = AuthRepository(userPreferences)
        val documentRepository = DocumentRepository(db.documentDao(), db.notificationDao())
        val aiChatRepository = AiChatRepository(db.chatSessionDao(), db.chatMessageDao(), documentRepository)
        val notificationRepository = NotificationRepository(db.notificationDao())

        val authViewModel = AuthViewModel(authRepository)
        val documentViewModel = DocumentViewModel(documentRepository)
        val aiChatViewModel = AiChatViewModel(aiChatRepository)
        val notificationViewModel = NotificationViewModel(notificationRepository)

        setContent {
            DocuMindTheme {
                DocuMindNavGraph(
                    authViewModel = authViewModel,
                    documentViewModel = documentViewModel,
                    aiChatViewModel = aiChatViewModel,
                    notificationViewModel = notificationViewModel
                )
            }
        }
    }
}

