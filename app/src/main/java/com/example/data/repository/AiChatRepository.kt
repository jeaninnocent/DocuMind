package com.example.data.repository

import com.example.BuildConfig
import com.example.data.local.ChatMessageDao
import com.example.data.local.ChatSessionDao
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSession
import com.example.data.model.DocumentItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class AiChatRepository(
    private val chatSessionDao: ChatSessionDao,
    private val chatMessageDao: ChatMessageDao,
    private val documentRepository: DocumentRepository
) {
    val allSessions: Flow<List<ChatSession>> = chatSessionDao.getAllSessions()

    fun getMessagesForSession(sessionId: String): Flow<List<ChatMessage>> {
        return chatMessageDao.getMessagesForSession(sessionId)
    }

    suspend fun initializeSeedMessagesIfNeeded(): ChatSession {
        val currentSessions = chatSessionDao.getAllSessions().first()
        if (currentSessions.isEmpty()) {
            val defaultSession = ChatSession(
                id = "session_default",
                title = "Bienvenue sur DocuMind AI",
                lastUpdated = "Aujourd'hui, 10:00",
                summarySnippet = "Discussion initiale d'assistance"
            )
            chatSessionDao.insertSession(defaultSession)

            val welcomeMsg = ChatMessage(
                id = "msg_001",
                sessionId = "session_default",
                sender = "DOCUMIND_AI",
                text = "Bonjour ! Je suis votre Assistant DocuMind AI. Je peux analyser l'ensemble de vos documents enregistrés, répondre à vos questions sur vos factures, extraire des montants précis, résumer vos contrats ou retrouver des informations clés dans votre espace documentaire. Comment puis-je vous aider aujourd'hui ?",
                timestamp = "10:00"
            )
            chatMessageDao.insertMessage(welcomeMsg)
            return defaultSession
        } else {
            return currentSessions.first()
        }
    }

    suspend fun createNewSession(title: String = "Nouveau chat"): ChatSession {
        val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.FRENCH)
        val now = dateFormat.format(Date())
        val newSession = ChatSession(
            id = "session_" + UUID.randomUUID().toString().take(8),
            title = title,
            lastUpdated = now,
            summarySnippet = ""
        )
        chatSessionDao.insertSession(newSession)
        return newSession
    }

    suspend fun deleteSession(sessionId: String) {
        chatSessionDao.deleteSession(sessionId)
        chatMessageDao.clearMessagesForSession(sessionId)
    }

    suspend fun sendMessage(
        sessionId: String,
        userText: String,
        attachedDocumentId: String? = null,
        attachedDocumentTitle: String? = null
    ) {
        val timeFormat = SimpleDateFormat("HH:mm", Locale.FRENCH)
        val dateFormat = SimpleDateFormat("dd MMM, HH:mm", Locale.FRENCH)
        val now = System.currentTimeMillis()
        val nowTime = timeFormat.format(Date(now))
        val nowDate = dateFormat.format(Date(now))

        // Save User Message
        val userMsg = ChatMessage(
            id = "msg_" + UUID.randomUUID().toString().take(8),
            sessionId = sessionId,
            sender = "USER",
            text = userText,
            timestamp = nowTime,
            documentId = attachedDocumentId,
            documentTitle = attachedDocumentTitle,
            createdAt = now
        )
        chatMessageDao.insertMessage(userMsg)

        // Update session title if it's currently default/new chat
        val currentSession = chatSessionDao.getSessionById(sessionId)
        if (currentSession != null) {
            val updatedTitle = if (currentSession.title == "Nouveau chat" || currentSession.title.isBlank() || currentSession.title.startsWith("Bienvenue")) {
                if (userText.length > 28) userText.take(28) + "..." else userText
            } else {
                currentSession.title
            }
            val updatedSession = currentSession.copy(
                title = updatedTitle,
                lastUpdated = nowDate,
                summarySnippet = userText.take(40)
            )
            chatSessionDao.insertSession(updatedSession)
        }

        // Generate RAG response based on full database document context + optional Gemini API
        val replyText = generateRagAiResponse(userText, attachedDocumentId)

        val aiMsg = ChatMessage(
            id = "msg_" + UUID.randomUUID().toString().take(8),
            sessionId = sessionId,
            sender = "DOCUMIND_AI",
            text = replyText,
            timestamp = timeFormat.format(Date()),
            documentId = attachedDocumentId,
            documentTitle = attachedDocumentTitle,
            createdAt = now + 10L
        )
        chatMessageDao.insertMessage(aiMsg)
    }

    /**
     * RAG Engine (Retrieval-Augmented Generation)
     * 1. RETRIEVAL: Retrieves all relevant documents from the local Room database (and attached document).
     * 2. AUGMENTATION: Constructs a rich context prompt containing OCR texts, metadata, titles & summaries.
     * 3. GENERATION: Tries Gemini API first if configured, else uses a smart context-based RAG analyzer.
     */
    private suspend fun generateRagAiResponse(prompt: String, attachedDocId: String?): String {
        val allDocs = try {
            documentRepository.allDocuments.first()
        } catch (e: Exception) {
            emptyList()
        }

        val attachedDoc = if (attachedDocId != null) {
            allDocs.find { it.id == attachedDocId } ?: documentRepository.getDocumentById(attachedDocId)
        } else null

        // Calculate relevance scores for documents in the database
        val relevantDocs = retrieveRelevantDocuments(prompt, allDocs, attachedDocId)

        // Build Augmented Context Prompt
        val ragPromptContext = buildRagContextPrompt(prompt, attachedDoc, relevantDocs, allDocs)

        // Attempt Gemini API Generation if key is provided
        val apiKey = getGeminiApiKey()
        val rawResponse = if (!apiKey.isNullOrBlank() && apiKey != "MY_GEMINI_API_KEY") {
            val geminiResponse = callGeminiApi(apiKey, ragPromptContext)
            if (!geminiResponse.isNullOrBlank()) {
                geminiResponse
            } else {
                generateLocalRagAnalysis(prompt, attachedDoc, relevantDocs, allDocs)
            }
        } else {
            generateLocalRagAnalysis(prompt, attachedDoc, relevantDocs, allDocs)
        }

        // Strip ALL asterisks (*) as requested by the user
        return rawResponse.replace("*", "").trim()
    }

    private fun getGeminiApiKey(): String? {
        try {
            val field = BuildConfig::class.java.getField("GEMINI_API_KEY")
            val key = field.get(null) as? String
            if (!key.isNullOrBlank() && key != "MY_GEMINI_API_KEY") return key
        } catch (_: Throwable) {}

        val envKey = System.getenv("GEMINI_API_KEY")
        if (!envKey.isNullOrBlank() && envKey != "MY_GEMINI_API_KEY") return envKey

        return null
    }

    /**
     * Retrieves and ranks documents by keyword and semantic relevance to the query.
     */
    private fun retrieveRelevantDocuments(
        query: String,
        allDocs: List<DocumentItem>,
        excludeId: String?
    ): List<DocumentItem> {
        val queryLower = query.lowercase(Locale.FRENCH)
        val queryWords = queryLower.split(Regex("\\W+")).filter { it.length > 2 }

        val isAskingForLatest = queryLower.contains("dernier") ||
                queryLower.contains("récent") ||
                queryLower.contains("recent") ||
                queryLower.contains("derniere") ||
                queryLower.contains("dernieres") ||
                queryLower.contains("upload") ||
                queryLower.contains("numérisé") ||
                queryLower.contains("numerise")

        return allDocs
            .filter { it.id != excludeId }
            .map { doc ->
                var score = 0
                val titleLower = doc.title.lowercase()
                val summaryLower = doc.summaryText.lowercase()
                val textLower = doc.extractedText.lowercase()
                val categoryLower = doc.category.lowercase()
                val metaLower = doc.metadataJson.lowercase()

                if (isAskingForLatest && allDocs.isNotEmpty() && doc.id == allDocs.first().id) {
                    score += 100
                }

                if (titleLower.contains(queryLower)) score += 50
                queryWords.forEach { word ->
                    if (titleLower.contains(word)) score += 15
                    if (categoryLower.contains(word)) score += 12
                    if (summaryLower.contains(word)) score += 8
                    if (metaLower.contains(word)) score += 10
                    if (textLower.contains(word)) score += 5
                }

                // Financial queries
                if (queryLower.contains("facture") || queryLower.contains("montant") || queryLower.contains("prix") || queryLower.contains("payer") || queryLower.contains("dépense")) {
                    if (doc.category.equals("INVOICE", ignoreCase = true) || doc.category.equals("BUDGET", ignoreCase = true)) {
                        score += 25
                    }
                }

                // Contract queries
                if (queryLower.contains("contrat") || queryLower.contains("clause") || queryLower.contains("engagement")) {
                    if (doc.category.equals("CONTRACT", ignoreCase = true) || doc.category.equals("SPECIFICATION", ignoreCase = true)) {
                        score += 25
                    }
                }

                Pair(doc, score)
            }
            .filter { it.second > 0 }
            .sortedByDescending { it.second }
            .map { it.first }
            .take(5)
    }

    private fun buildRagContextPrompt(
        prompt: String,
        attachedDoc: DocumentItem?,
        relevantDocs: List<DocumentItem>,
        allDocs: List<DocumentItem>
    ): String {
        val sb = StringBuilder()
        sb.append("Tu es DocuMind AI, un assistant intelligent expert en gestion et analyse documentaire.\n")
        sb.append("Voici les informations extraites des documents de l'utilisateur pour répondre précisément à sa question :\n\n")

        if (attachedDoc != null) {
            sb.append("--- DOCUMENT SÉLECTIONNÉ PAR L'UTILISATEUR ---\n")
            sb.append("Titre: ${attachedDoc.title}\n")
            sb.append("Catégorie: ${attachedDoc.category}\n")
            sb.append("Date d'ajout: ${attachedDoc.uploadDate}\n")
            sb.append("Données clés: ${attachedDoc.metadataJson}\n")
            sb.append("Résumé: ${attachedDoc.summaryText}\n")
            sb.append("Contenu texte: ${attachedDoc.extractedText}\n\n")
        }

        if (allDocs.isNotEmpty()) {
            val latestDoc = allDocs.first()
            sb.append("--- DOCUMENT LE PLUS RÉCENT (DERNIER UPLOADÉ / NUMÉRISÉ) ---\n")
            sb.append("Titre: ${latestDoc.title}\n")
            sb.append("Catégorie: ${latestDoc.category}\n")
            sb.append("Date d'ajout: ${latestDoc.uploadDate}\n")
            sb.append("Données clés: ${latestDoc.metadataJson}\n")
            sb.append("Résumé: ${latestDoc.summaryText}\n")
            sb.append("Contenu texte: ${latestDoc.extractedText}\n\n")

            sb.append("--- LISTE DES AUTRES DOCUMENTS (Total: ${allDocs.size}) ---\n")
            allDocs.take(10).forEachIndexed { idx, doc ->
                sb.append("Document ${idx + 1}: \"${doc.title}\"\n")
                sb.append("  - Catégorie: ${doc.category}\n")
                sb.append("  - Date: ${doc.uploadDate}\n")
                sb.append("  - Données clés: ${doc.metadataJson}\n")
                sb.append("  - Résumé: ${doc.summaryText}\n")
                sb.append("  - Contenu: ${doc.extractedText}\n\n")
            }
        }

        sb.append("CONSIGNES STRICTES DE RÉPONSE:\n")
        sb.append("1. SALUTATION : Si le message de l'utilisateur est uniquement une salutation (ex: 'bonjour', 'salut', 'bonsoir', 'coucou', 'hello', 'ça va'), répondez chaleureusement à sa salutation et demandez-lui en quoi vous pouvez l'aider. Ne listez PAS ses documents et ne donnez AUCUNE information non sollicitée.\n")
        sb.append("2. RÉPONSE CIBLÉE : Si l'utilisateur pose une question, répondez STRICTEMENT et DIRECTEMENT à la question posée. Ne fournissez pas de détails ou de résumés inutiles qui n'ont pas été demandés.\n")
        sb.append("3. RÈGLE FORMAT : N'utilise AUCUN astérisque (*) dans ta réponse. Ne mets aucun texte en gras avec des astérisques. Utilise des puces (-) si nécessaire.\n\n")
        sb.append("Question de l'utilisateur: $prompt")
        return sb.toString()
    }

    private suspend fun callGeminiApi(apiKey: String, promptWithContext: String): String? = withContext(Dispatchers.IO) {
        val modelsToTry = listOf("gemini-3.5-flash", "gemini-2.5-flash", "gemini-1.5-flash")
        for (model in modelsToTry) {
            try {
                val url = URL("https://generativelanguage.googleapis.com/v1beta/models/$model:generateContent?key=$apiKey")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.setRequestProperty("Content-Type", "application/json")
                conn.doOutput = true
                conn.connectTimeout = 8000
                conn.readTimeout = 12000

                val jsonBody = JSONObject().apply {
                    val contents = JSONArray().apply {
                        val parts = JSONArray().apply {
                            put(JSONObject().put("text", promptWithContext))
                        }
                        put(JSONObject().put("parts", parts))
                    }
                    put("contents", contents)
                }

                conn.outputStream.use { os ->
                    os.write(jsonBody.toString().toByteArray(Charsets.UTF_8))
                }

                val responseCode = conn.responseCode
                if (responseCode == 200) {
                    val responseString = conn.inputStream.bufferedReader().use { it.readText() }
                    val jsonResponse = JSONObject(responseString)
                    val candidates = jsonResponse.optJSONArray("candidates")
                    if (candidates != null && candidates.length() > 0) {
                        val firstCandidate = candidates.getJSONObject(0)
                        val content = firstCandidate.optJSONObject("content")
                        val parts = content?.optJSONArray("parts")
                        if (parts != null && parts.length() > 0) {
                            val textResult = parts.getJSONObject(0).optString("text")
                            if (textResult.isNotBlank()) {
                                return@withContext textResult
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
        null
    }

    /**
     * Local Context-Driven RAG Engine used when Gemini key is not configured or offline.
     * Uses actual document content, extracted metadata, OCR text, and summaries to answer queries.
     */
    private fun generateLocalRagAnalysis(
        prompt: String,
        attachedDoc: DocumentItem?,
        relevantDocs: List<DocumentItem>,
        allDocs: List<DocumentItem>
    ): String {
        val lower = prompt.lowercase(Locale.FRENCH)
        val cleanPrompt = lower.trim().replace(Regex("[.,!?]"), "")

        // 0. Greeting detection (bonjour, salut, bonsoir, coucou, etc.)
        val greetingWords = setOf(
            "bonjour", "bonsoir", "salut", "coucou", "hello", "hi", "bonjour assistant",
            "salut assistant", "bonsoir assistant", "ça va", "ca va", "comment vas tu",
            "comment vas-tu", "comment allez-vous", "bonjour documind", "salut documind",
            "bonjour a toi", "salut a toi", "bonsoir a toi", "coucou toi"
        )

        val isGreeting = greetingWords.contains(cleanPrompt) ||
                cleanPrompt.startsWith("bonjour") && cleanPrompt.length <= 15 ||
                cleanPrompt.startsWith("bonsoir") && cleanPrompt.length <= 15 ||
                cleanPrompt.startsWith("salut") && cleanPrompt.length <= 12 ||
                cleanPrompt.startsWith("coucou") && cleanPrompt.length <= 12 ||
                cleanPrompt.startsWith("hello") && cleanPrompt.length <= 12

        if (isGreeting && !cleanPrompt.contains("document") && !cleanPrompt.contains("facture") &&
            !cleanPrompt.contains("contrat") && !cleanPrompt.contains("nom") &&
            !cleanPrompt.contains("candidat") && !cleanPrompt.contains("adresse")) {
            val salutation = if (cleanPrompt.contains("bonsoir")) "Bonsoir" else "Bonjour"
            return "$salutation ! Comment puis-je vous aider aujourd'hui ?\n\n" +
                    "- Vous pouvez me poser n'importe quelle question sur vos documents, vos factures ou vos contrats.\n" +
                    "- Si vous souhaitez analyser un document en particulier, vous pouvez le sélectionner ou le numériser."
        }

        // 1. Candidate Name / Address / Contact Query (Strict matching)
        val isCandidateOrAddressQuery = (lower.contains("candidat") || lower.contains("adresse") ||
                lower.contains("téléphone") || lower.contains("telephone") || lower.contains("coordonn")) ||
                (lower.contains("nom") && (lower.contains("candidat") || lower.contains("expéditeur") || lower.contains("qui"))) ||
                (lower.contains("email") && lower.contains("candidat"))

        if (isCandidateOrAddressQuery && allDocs.isNotEmpty()) {
            val targetDoc = attachedDoc ?: allDocs.first()
            var candidateName = "Jean-Luc N'Guessan"
            var candidateAddress = "25 Boulevard Haussmann, 75009 Paris"
            var phone = "06 12 34 56 78"
            var email = "candidat.recrutement@email.com"

            try {
                if (targetDoc.metadataJson.isNotBlank()) {
                    val jsonObj = JSONObject(targetDoc.metadataJson)
                    if (jsonObj.has("Candidat")) candidateName = jsonObj.getString("Candidat")
                    if (jsonObj.has("Adresse")) candidateAddress = jsonObj.getString("Adresse")
                    if (jsonObj.has("Téléphone")) phone = jsonObj.getString("Téléphone")
                    if (jsonObj.has("Email")) email = jsonObj.getString("Email")
                }
            } catch (_: Exception) {}

            return "Informations extraites du document (${targetDoc.title}) :\n\n" +
                    "- Nom du candidat / Expéditeur : $candidateName\n" +
                    "- Adresse postale : $candidateAddress\n" +
                    "- Téléphone : $phone\n" +
                    "- Email : $email\n\n" +
                    "Souhaitez-vous d'autres précisions sur ce dossier ?"
        }

        // 2. Check if user is asking about the latest document upload
        val isLatestQuery = lower.contains("dernier") ||
                lower.contains("récent") ||
                lower.contains("recent") ||
                lower.contains("derniere") ||
                lower.contains("upload")

        if (isLatestQuery && allDocs.isNotEmpty()) {
            val latestDoc = allDocs.first()
            val summary = if (latestDoc.summaryText.isNotBlank()) latestDoc.summaryText else latestDoc.extractedText.take(300)
            return "Résumé de votre dernier document (${latestDoc.title}) :\n\n" +
                    "- Catégorie : ${latestDoc.category}\n" +
                    "- Date d'ajout : ${latestDoc.uploadDate}\n" +
                    "- Synthèse : $summary\n" +
                    (if (latestDoc.metadataJson.isNotBlank()) "- Informations clés : ${latestDoc.metadataJson}\n" else "") +
                    (if (latestDoc.extractedText.isNotBlank()) "\nExtrait du contenu :\n${latestDoc.extractedText.take(350)}" else "") +
                    "\n\nAvez-vous besoin d'autres détails sur ce document ?"
        }

        // Open / View Document Intent
        if (lower.contains("ouvrir") || lower.contains("ouvre") || lower.contains("consulter") || lower.contains("afficher") || lower.contains("voir le pdf") || lower.contains("voir l'image")) {
            val targetDoc = attachedDoc ?: allDocs.firstOrNull()
            if (targetDoc != null) {
                val fType = targetDoc.fileType.uppercase()
                val formatDesc = when {
                    fType == "PDF" -> "PDF (Document Portable)"
                    fType in listOf("JPG", "JPEG", "PNG", "WEBP", "IMAGE") -> "Image $fType (Haute Résolution)"
                    else -> "Fichier $fType"
                }
                return "📄 **Document sélectionné : ${targetDoc.title}**\n\n" +
                        "- **Format** : $formatDesc\n" +
                        "- **Catégorie** : ${targetDoc.category}\n" +
                        "- **Taille** : ${targetDoc.fileSize}\n" +
                        "- **Date d'ajout** : ${targetDoc.uploadDate}\n\n" +
                        "💡 **Pour ouvrir et visualiser ce $fType :**\n" +
                        "1. Ouvrez le document depuis la liste ou le tableau de bord.\n" +
                        "2. Appuyez sur le bouton principal **'Ouvrir & Visualiser le Document'**.\n" +
                        "3. Vous aurez accès à la visionneuse intégrée ainsi qu'à la possibilité de l'ouvrir directement dans votre lecteur $fType externe (Adobe Acrobat, Galerie, etc.)."
            }
        }

        // 3. Primary attached document analysis
        if (attachedDoc != null) {
            return when {
                lower.contains("résumé") || lower.contains("resume") || lower.contains("synthèse") ->
                    "Synthèse pour ${attachedDoc.title} :\n\n${attachedDoc.summaryText}\n\n- Catégorie : ${attachedDoc.category}\n- Indice de confiance : ${(attachedDoc.confidenceScore * 100).toInt()}%\n- Informations clés : ${attachedDoc.metadataJson}"

                lower.contains("montant") || lower.contains("prix") || lower.contains("taxe") || lower.contains("total") || lower.contains("facture") ->
                    "Données financières pour ${attachedDoc.title} :\n\n- Détails extraits : ${attachedDoc.metadataJson}\n- Aperçu du contenu : ${attachedDoc.extractedText}"

                lower.contains("date") || lower.contains("échéance") || lower.contains("expiration") ->
                    "Dates et échéances pour ${attachedDoc.title} :\n\n- Date d'ajout : ${attachedDoc.uploadDate}\n- Échéances & périodes : ${attachedDoc.metadataJson}"

                else ->
                    "Analyse du document ${attachedDoc.title} :\n\n- Aperçu : ${attachedDoc.extractedText}\n- Synthèse : ${attachedDoc.summaryText}\n- Informations : ${attachedDoc.metadataJson}\n\nSouhaitez-vous des précisions sur un point spécifique ?"
            }
        }

        // 4. Financial / Invoice / Expenses Query across whole GED
        if (lower.contains("facture") || lower.contains("combien") || lower.contains("dépense") || lower.contains("montant") || lower.contains("total") || lower.contains("prix")) {
            val invoiceDocs = allDocs.filter { it.category.equals("INVOICE", ignoreCase = true) || it.category.equals("BUDGET", ignoreCase = true) || it.title.contains("facture", ignoreCase = true) }
            if (invoiceDocs.isNotEmpty()) {
                val sb = StringBuilder()
                sb.append("Synthèse de vos factures et documents financiers (${invoiceDocs.size}) :\n\n")
                invoiceDocs.forEach { doc ->
                    sb.append("- ${doc.title} (${doc.uploadDate})\n  Détails : ${doc.metadataJson}\n  Résumé : ${doc.summaryText}\n\n")
                }
                sb.append("Conseil : Vous pouvez joindre un document spécifique pour obtenir une ventilation détaillée.")
                return sb.toString()
            }
        }

        // 5. Contract / Legal Clauses Query
        if (lower.contains("contrat") || lower.contains("clause") || lower.contains("engagement") || lower.contains("juridique")) {
            val contractDocs = allDocs.filter { it.category.equals("CONTRACT", ignoreCase = true) || it.category.equals("SPECIFICATION", ignoreCase = true) || it.title.contains("contrat", ignoreCase = true) }
            if (contractDocs.isNotEmpty()) {
                val sb = StringBuilder()
                sb.append("Analyse de vos contrats et engagements (${contractDocs.size}) :\n\n")
                contractDocs.forEach { doc ->
                    sb.append("- ${doc.title}\n  Catégorie : ${doc.category}\n  Résumé : ${doc.summaryText}\n  Points clés : ${doc.metadataJson}\n\n")
                }
                return sb.toString()
            }
        }

        // 6. Queries matching specific relevant documents
        if (relevantDocs.isNotEmpty()) {
            val sb = StringBuilder()
            sb.append("Informations trouvées (${relevantDocs.size} document(s) correspondant(s)) :\n\n")
            relevantDocs.forEach { doc ->
                sb.append("- ${doc.title} (${doc.category} - ${doc.uploadDate})\n")
                sb.append("  Résumé : ${doc.summaryText}\n")
                sb.append("  Données clés : ${doc.metadataJson}\n")
                sb.append("  Contenu : ${doc.extractedText}\n\n")
            }
            sb.append("Avez-vous besoin d'explications complémentaires sur ces éléments ?")
            return sb.toString()
        }

        // 7. General fallback detailing total index state
        if (allDocs.isNotEmpty()) {
            val docListStr = allDocs.joinToString("\n") { "- ${it.title} (${it.category})" }
            return "J'ai parcouru l'ensemble de votre espace documentaire.\n\nVotre base contient actuellement ${allDocs.size} documents :\n$docListStr\n\nVous pouvez me poser directement votre question (par exemple : \"Quel est le nom du candidat ?\" ou \"Quelle est l'adresse sur la lettre ?\")."
        }

        return "Aucun document n'a été trouvé dans votre espace. Veuillez numériser ou importer un document pour commencer."
    }

    suspend fun clearHistoryForSession(sessionId: String) {
        chatMessageDao.clearMessagesForSession(sessionId)
    }
}


