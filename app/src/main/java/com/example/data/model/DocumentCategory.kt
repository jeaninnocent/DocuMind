package com.example.data.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Newspaper
import androidx.compose.material.icons.filled.NoteAlt
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Receipt
import androidx.compose.material.icons.filled.Rule
import androidx.compose.material.icons.filled.Slideshow
import androidx.compose.material.icons.filled.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class DocumentCategory(
    val displayName: String,
    val iconName: String,
    val colorHex: Long
) {
    LETTER("Lettre & Courrier", "Mail", 0xFF2563EB),
    FORM("Formulaire Administratif", "AssignmentTurnedIn", 0xFF0284C7),
    EMAIL("Courrier Électronique / Email", "Email", 0xFF0D9488),
    HANDWRITTEN("Document Manuscrit", "Draw", 0xFFD97706),
    ADVERTISEMENT("Publicité & Support Com", "Campaign", 0xFFE11D48),
    SCIENTIFIC_REPORT("Rapport Scientifique", "Analytics", 0xFF7C3AED),
    SCIENTIFIC_PUBLICATION("Publication & Recherche", "MenuBook", 0xFF4F46E5),
    SPECIFICATION("Cahier des Charges & Contrat", "Rule", 0xFF059669),
    FILE_FOLDER("Dossier & GED", "Folder", 0xFF64748B),
    NEWS_ARTICLE("Article de Presse", "Newspaper", 0xFF0891B2),
    BUDGET("Budget & Comptabilité", "AccountBalanceWallet", 0xFF16A34A),
    INVOICE("Facture & Reçu", "Receipt", 0xFF2563EB),
    PRESENTATION("Présentation & Diaporama", "Slideshow", 0xFFC026D3),
    QUESTIONNAIRE("Questionnaire & Sondage", "Quiz", 0xFFEA580C),
    RESUME("CV & Candidature", "Work", 0xFF2563EB),
    MEMO("Mémorandum Interne", "NoteAlt", 0xFF475569);

    fun getIcon(): ImageVector = when (this) {
        LETTER -> Icons.Default.Mail
        FORM -> Icons.Default.AssignmentTurnedIn
        EMAIL -> Icons.Default.Email
        HANDWRITTEN -> Icons.Default.Draw
        ADVERTISEMENT -> Icons.Default.Campaign
        SCIENTIFIC_REPORT -> Icons.Default.Analytics
        SCIENTIFIC_PUBLICATION -> Icons.Default.MenuBook
        SPECIFICATION -> Icons.Default.Rule
        FILE_FOLDER -> Icons.Default.Folder
        NEWS_ARTICLE -> Icons.Default.Newspaper
        BUDGET -> Icons.Default.AccountBalanceWallet
        INVOICE -> Icons.Default.Receipt
        PRESENTATION -> Icons.Default.Slideshow
        QUESTIONNAIRE -> Icons.Default.Quiz
        RESUME -> Icons.Default.Work
        MEMO -> Icons.Default.NoteAlt
    }

    fun getColor(): Color = Color(colorHex)
}

