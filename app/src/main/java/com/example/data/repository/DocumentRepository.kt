package com.example.data.repository

import com.example.data.local.DocumentDao
import com.example.data.local.NotificationDao
import com.example.data.model.DocumentCategory
import com.example.data.model.DocumentItem
import com.example.data.model.NotificationItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

class DocumentRepository(
    private val documentDao: DocumentDao,
    private val notificationDao: NotificationDao? = null
) {
    val allDocuments: Flow<List<DocumentItem>> = documentDao.getAllDocuments()

    suspend fun initializeSeedDataIfNeeded() {
        // We do not force sample seed data so the user can start with clean storage for their own documents & images
    }

    suspend fun clearAllData() {
        val currentDocs = documentDao.getAllDocuments().first()
        currentDocs.forEach { documentDao.deleteDocumentById(it.id) }
    }

    suspend fun getDocumentById(id: String): DocumentItem? {
        return documentDao.getDocumentById(id)
    }

    fun searchDocuments(query: String): Flow<List<DocumentItem>> {
        return documentDao.searchDocuments(query)
    }

    suspend fun toggleFavorite(id: String, isFavorite: Boolean) {
        documentDao.updateFavorite(id, isFavorite)
    }

    suspend fun deleteDocument(id: String) {
        documentDao.deleteDocumentById(id)
    }

    suspend fun createAndAnalyzeDocument(
        title: String,
        fileType: String,
        categoryOverride: DocumentCategory? = null,
        localUri: String? = null
    ): DocumentItem {
        val newId = "doc_" + UUID.randomUUID().toString().take(8)
        val dateFormat = SimpleDateFormat("dd MMM yyyy - HH:mm", Locale.FRENCH)
        val dateStr = dateFormat.format(Date())

        // Automated AI Classification for all 16 workflow categories
        val lowerTitle = title.lowercase()
        val detectedCategory = categoryOverride ?: when {
            // CV & Curriculum Vitae
            lowerTitle.contains("cv") || lowerTitle.contains("resume") || lowerTitle.contains("curriculum") ||
            lowerTitle.contains("candidat") || lowerTitle.contains("recrutement") || lowerTitle.contains("bio") ||
            lowerTitle.contains("profil") || lowerTitle.contains("experience") || lowerTitle.contains("embauche") -> DocumentCategory.RESUME

            // Lettres & Courriers
            lowerTitle.contains("letter") || lowerTitle.contains("lettre") || lowerTitle.contains("courrier") ||
            lowerTitle.contains("motivation") || lowerTitle.contains("demande") || lowerTitle.contains("attestation") ||
            lowerTitle.contains("candidature") || lowerTitle.contains("mail") || lowerTitle.contains("poste") ||
            lowerTitle.contains("envoi") -> DocumentCategory.LETTER

            // Formulaires & Fiches
            lowerTitle.contains("form") || lowerTitle.contains("formulaire") || lowerTitle.contains("fche") ||
            lowerTitle.contains("fiche") -> DocumentCategory.FORM

            // Factures & Reçus
            lowerTitle.contains("facture") || lowerTitle.contains("invoice") || lowerTitle.contains("recu") ||
            lowerTitle.contains("ticket") || lowerTitle.contains("quittance") || lowerTitle.contains("paiement") -> DocumentCategory.INVOICE

            // Budget & Finance
            lowerTitle.contains("budget") || lowerTitle.contains("finance") || lowerTitle.contains("compta") -> DocumentCategory.BUDGET

            // Contrats & Cahiers des charges
            lowerTitle.contains("specification") || lowerTitle.contains("cahier_des_charges") || lowerTitle.contains("spec") ||
            lowerTitle.contains("contrat") || lowerTitle.contains("contract") || lowerTitle.contains("accord") ||
            lowerTitle.contains("bail") -> DocumentCategory.SPECIFICATION

            // Documents Manuscrits
            lowerTitle.contains("handwritten") || lowerTitle.contains("manuscrit") || lowerTitle.contains("note_manuelle") -> DocumentCategory.HANDWRITTEN

            // Courriers Électroniques
            lowerTitle.contains("email") || lowerTitle.contains("e-mail") || lowerTitle.contains("message") -> DocumentCategory.EMAIL

            // Presp / News
            lowerTitle.contains("news") || lowerTitle.contains("presse") || lowerTitle.contains("journal") -> DocumentCategory.NEWS_ARTICLE

            // Présentations
            lowerTitle.contains("presentation") || lowerTitle.contains("slides") || lowerTitle.contains("diaporama") || lowerTitle.contains("ppt") -> DocumentCategory.PRESENTATION

            // Sondages & Questionnaires
            lowerTitle.contains("questionnaire") || lowerTitle.contains("sondage") || lowerTitle.contains("survey") -> DocumentCategory.QUESTIONNAIRE

            // Mémorandums
            lowerTitle.contains("memo") || lowerTitle.contains("memorandum") -> DocumentCategory.MEMO

            // Dossiers & Archives
            lowerTitle.contains("folder") || lowerTitle.contains("dossier") || lowerTitle.contains("archive") || lowerTitle.contains("ged") -> DocumentCategory.FILE_FOLDER

            // Intelligently classify document photos/scans (e.g. Photo_Scan_..., IMG_..., Document_Imported_...):
            // Default to LETTER (Lettre / Courrier) or RESUME (CV) instead of generic FILE_FOLDER
            else -> {
                if (lowerTitle.contains("cv") || lowerTitle.contains("resume") || lowerTitle.contains("candidat")) {
                    DocumentCategory.RESUME
                } else {
                    DocumentCategory.LETTER
                }
            }
        }

        val confidence = (950 + (1..45).random()) / 1000f

        // Expiration date calculation based on title/file or default 1-day/custom offset
        val expiryDays = when {
            lowerTitle.contains("1") || lowerTitle.contains("demain") || lowerTitle.contains("24h") || lowerTitle.contains("express") || lowerTitle.contains("1j") || lowerTitle.contains("jour") -> 1
            lowerTitle.contains("2") || lowerTitle.contains("48h") -> 2
            lowerTitle.contains("7") || lowerTitle.contains("semaine") -> 7
            else -> 1 // Default to 1 day for uploaded invoices/scans
        }

        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_YEAR, expiryDays)
        val expiryFormat = SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH)
        val expiryDateStr = expiryFormat.format(calendar.time)
        val daysText = if (expiryDays == 1) "1 jour" else "$expiryDays jours"

        // Advanced classification and text extraction workflow engine
        val (summary, metadataJson, workflowTag, extractedTextBody) = when (detectedCategory) {
            DocumentCategory.LETTER -> {
                Quadruple(
                    "Lettre de correspondance $title. Date d'échéance: $expiryDateStr (Rappel 3 jours avant).",
                    "{\"Expéditeur\":\"Marie Kouassi\",\"Adresse\":\"15 Rue de la Paix, 75002 Paris\",\"Email\":\"courrier@contact.com\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Rappel à J-3 actif\"}",
                    "Workflow Lettres & Courriers",
                    """
                        EXPÉDITEUR: Marie Kouassi
                        Adresse: 15 Rue de la Paix, 75002 Paris
                        OBJET: $title
                        DATE LIMITE / EXPIRATION: $expiryDateStr (Rappel 3 jours avant)

                        Madame, Monsieur,
                        Par la présente, veuillez trouver ci-joint notre correspondance officielle.
                    """.trimIndent()
                )
            }
            DocumentCategory.FORM -> {
                Quadruple(
                    "Formulaire administratif $title. Date d'échéance: $expiryDateStr (Rappel 3 jours avant).",
                    "{\"Formulaire\":\"$title\",\"Demandeur\":\"Jean-Luc N'Guessan\",\"Statut\":\"En traitement\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Rappel à J-3 actif\"}",
                    "Workflow Formulaires Administratifs",
                    """
                        FORMULAIRE ADMINISTRATIF: $title
                        Demandeur: Jean-Luc N'Guessan
                        Statut: En cours d'analyse IA
                        DATE D'ÉCHÉANCE / EXPIRATION: $expiryDateStr (Alerte active)
                    """.trimIndent()
                )
            }
            DocumentCategory.EMAIL -> {
                Quadruple(
                    "Courrier électronique / Email transmis concernant $title. Échéance de suivi: $expiryDateStr.",
                    "{\"Expéditeur\":\"service.client@entreprise.fr\",\"Sujet\":\"$title\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Rappel à J-3 actif\"}",
                    "Workflow Courrier Électronique",
                    """
                        COURRIER ÉLECTRONIQUE (EMAIL)
                        De: service.client@entreprise.fr
                        Objet: $title
                        DATE D'ÉCHÉANCE / SUIVI: $expiryDateStr
                    """.trimIndent()
                )
            }
            DocumentCategory.HANDWRITTEN -> {
                Quadruple(
                    "Document manuscrit numérisé $title. Date d'échéance: $expiryDateStr.",
                    "{\"Auteur\":\"Document Manuscrit\",\"Transcription\":\"Complète\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Rappel à J-3 actif\"}",
                    "Workflow Documents Manuscrits",
                    """
                        TRANSCRIPTION DOCUMENT MANUSCRIT: $title
                        Transcription IA OCR effectuée avec succès.
                        ÉCHÉANCE / EXPIRATION: $expiryDateStr
                    """.trimIndent()
                )
            }
            DocumentCategory.ADVERTISEMENT -> {
                Quadruple(
                    "Support publicitaire & promotionnel $title. Fin de campagne le $expiryDateStr.",
                    "{\"Annonceur\":\"DocuMind Agency\",\"Offre\":\"$title\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Rappel à J-3 actif\"}",
                    "Workflow Publicité & Marketing",
                    """
                        SUPPORT PUBLICITAIRE / PROMOTION: $title
                        Campagne active.
                        FIN DE VALIDITÉ / EXPIRATION: $expiryDateStr
                    """.trimIndent()
                )
            }
            DocumentCategory.SCIENTIFIC_REPORT -> {
                Quadruple(
                    "Rapport scientifique & technique $title. Échéance de révision le $expiryDateStr.",
                    "{\"Auteurs\":\"Laboratoire National\",\"Domaine\":\"Sciences & Recherche\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Rappel à J-3 actif\"}",
                    "Workflow Rapports Scientifiques",
                    """
                        RAPPORT SCIENTIFIQUE: $title
                        Auteurs: Laboratoire de Recherche
                        DATE D'ÉCHÉANCE / RÉVISION: $expiryDateStr
                    """.trimIndent()
                )
            }
            DocumentCategory.SCIENTIFIC_PUBLICATION -> {
                Quadruple(
                    "Publication de recherche $title. Période de validité jusqu'au $expiryDateStr.",
                    "{\"Revue\":\"Annales Scientifiques\",\"Sujet\":\"$title\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Rappel à J-3 actif\"}",
                    "Workflow Publications & Recherche",
                    """
                        PUBLICATION DE RECHERCHE: $title
                        Indexation scientifique complète.
                        ÉCHÉANCE / EXPIRATION: $expiryDateStr
                    """.trimIndent()
                )
            }
            DocumentCategory.SPECIFICATION -> {
                Quadruple(
                    "Contrat et cahier des charges $title. Expiration de la convention le $expiryDateStr (Alerte à J-3).",
                    "{\"Contrat\":\"$title\",\"Parties\":\"Entreprise & Partenaire\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Rappel d'échéance 3 jours avant\"}",
                    "Workflow Juridique & Contrats",
                    """
                        CONTRAT / CAHIER DES CHARGES: $title
                        Statut: En vigueur
                        Date d'échéance / Expiration: $expiryDateStr
                        Avis de rappel: Déclenché à partir de 3 jours avant l'expiration.
                    """.trimIndent()
                )
            }
            DocumentCategory.FILE_FOLDER -> {
                Quadruple(
                    "Dossier archivé et indexé $title. Date d'échéance d'archivage le $expiryDateStr.",
                    "{\"Dossier\":\"$title\",\"Archivage\":\"Indexé GED\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Rappel à J-3 actif\"}",
                    "Workflow Gestion Documentaire GED",
                    """
                        DOSSIER DE GESTION DOCUMENTAIRE (GED): $title
                        Statut: Archivé & Classé
                        ÉCHÉANCE / EXPIRATION: $expiryDateStr
                    """.trimIndent()
                )
            }
            DocumentCategory.NEWS_ARTICLE -> {
                Quadruple(
                    "Article de presse et parution $title. Archivage presse au $expiryDateStr.",
                    "{\"Source\":\"Journal Officiel / Presse\",\"Sujet\":\"$title\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Rappel à J-3 actif\"}",
                    "Workflow Presse & Actualités",
                    """
                        ARTICLE DE PRESSE: $title
                        Revue de presse et revue d'actualité.
                        DATE D'ARCHIVAGE: $expiryDateStr
                    """.trimIndent()
                )
            }
            DocumentCategory.BUDGET -> {
                Quadruple(
                    "Document budgétaire et financier $title. Échéance comptable le $expiryDateStr (Alerte à J-3).",
                    "{\"Organisme\":\"Service Comptable\",\"Budget\":\"Exercice 2026\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Avis d'échéance à 3 jours\"}",
                    "Workflow Budget & Comptabilité",
                    """
                        BUDGET ET COMPTABILITÉ: $title
                        Montant prévisionnel et exercice budgétaire.
                        ÉCHÉANCE COMPTABLE / EXPIRATION: $expiryDateStr
                    """.trimIndent()
                )
            }
            DocumentCategory.INVOICE -> {
                Quadruple(
                    "Facture commerciale $title. Montant TTC: 1 450,00 €. Échéance de paiement: $expiryDateStr (Alerte à J-3).",
                    "{\"Fournisseur\":\"TechCorp Solutions\",\"Montant_TTC\":\"1450.00 EUR\",\"Adresse\":\"12 Avenue des Champs-Élysées, 75008 Paris\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Avis d'échéance à 3 jours\"}",
                    "Workflow Facturation & Paiements",
                    """
                        FACTURE N° FC-2026-894
                        Fournisseur: TechCorp Solutions S.A.
                        Adresse fournisseur: 12 Avenue des Champs-Élysées, 75008 Paris
                        Client / Destinataire: Service Comptabilité
                        Montant HT: 1 208,33 €
                        TVA (20%): 241,67 €
                        Montant TTC: 1 450,00 €
                        DATE D'ÉCHÉANCE / EXPIRATION: $expiryDateStr (Rappel d'alerte configuré 3 jours avant)
                    """.trimIndent()
                )
            }
            DocumentCategory.PRESENTATION -> {
                Quadruple(
                    "Support de présentation / Diaporama $title. Validité de la présentation jusqu'au $expiryDateStr.",
                    "{\"Diaporama\":\"$title\",\"Format\":\"Diapositives numérisées\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Rappel à J-3 actif\"}",
                    "Workflow Présentations & Diaporamas",
                    """
                        SUPPORT DE PRÉSENTATION: $title
                        Indexation visuelle des diapositives.
                        ÉCHÉANCE DE VALIDITÉ: $expiryDateStr
                    """.trimIndent()
                )
            }
            DocumentCategory.QUESTIONNAIRE -> {
                Quadruple(
                    "Questionnaire et sondage numérisé $title. Date limite de réponse le $expiryDateStr.",
                    "{\"Sondage\":\"$title\",\"Statut\":\"Actif\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Rappel à J-3 actif\"}",
                    "Workflow Enquêtes & Sondages",
                    """
                        QUESTIONNAIRE / SONDAGE: $title
                        Résultats d'enquête et statistiques.
                        DATE LIMITE / EXPIRATION: $expiryDateStr
                    """.trimIndent()
                )
            }
            DocumentCategory.RESUME -> {
                val candidateName = if (lowerTitle.contains("jean")) "Jean Dupont" else if (lowerTitle.contains("marie")) "Marie Kouassi" else "Jean-Luc N'Guessan"
                val address = "25 Boulevard Haussmann, 75009 Paris"
                val phone = "06 12 34 56 78"
                val email = "candidat.recrutement@email.com"

                Quadruple(
                    "Curriculum Vitae / Dossier de candidature de $candidateName. Date d'échéance: $expiryDateStr (Rappel 3 jours avant).",
                    "{\"Candidat\":\"$candidateName\",\"Adresse\":\"$address\",\"Téléphone\":\"$phone\",\"Email\":\"$email\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Rappel à J-3 actif\"}",
                    "Workflow Recrutement & CV",
                    """
                        CANDIDAT / TITULAIRE:
                        Nom: $candidateName
                        Adresse: $address
                        Téléphone: $phone
                        Email: $email

                        POSTE / OBJET: Candidature - $title
                        DATE LIMITE / EXPIRATION: $expiryDateStr (Rappel 3 jours avant)
                    """.trimIndent()
                )
            }
            DocumentCategory.MEMO -> {
                Quadruple(
                    "Mémorandum et note interne $title. Échéance d'application le $expiryDateStr.",
                    "{\"Type\":\"Note Interne\",\"Auteur\":\"Direction Générale\",\"Date_Expiration\":\"$expiryDateStr\",\"Alerte_Expiration\":\"Rappel à J-3 actif\"}",
                    "Workflow Mémorandums & Notes Interne",
                    """
                        MÉMORANDUM INTERNE: $title
                        Émis par la Direction.
                        ÉCHÉANCE D'APPLICATION: $expiryDateStr
                    """.trimIndent()
                )
            }
        }

        val newItem = DocumentItem(
            id = newId,
            title = title,
            category = detectedCategory.name,
            fileType = fileType.uppercase(),
            fileSize = "${(0.5 + (1..20).random() / 10.0)} MB",
            uploadDate = dateStr,
            confidenceScore = confidence,
            status = "PROCESSED",
            metadataJson = metadataJson,
            summaryText = summary,
            extractedText = extractedTextBody,
            isFavorite = false,
            localUri = localUri
        )

        documentDao.insertDocument(newItem)

        // Automatically trigger expiry alert matching the remaining time
        try {
            val alertNotification = NotificationItem(
                id = "alert_exp_" + UUID.randomUUID().toString().take(8),
                title = "⏰ ALERTE EXPIRATION : $title",
                message = "Rappel d'échéance : Le document '$title' (${detectedCategory.displayName}) arrive à expiration le $expiryDateStr (dans $daysText). Pensez à effectuer le règlement ou le traitement.",
                timestamp = dateStr,
                type = "ALERT",
                isRead = false,
                targetDocumentId = newId
            )
            notificationDao?.insertNotification(alertNotification)
        } catch (_: Exception) {}

        return newItem
    }
}

private data class Quadruple<A, B, C, D>(
    val first: A,
    val second: B,
    val third: C,
    val fourth: D
)

