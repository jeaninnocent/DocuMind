package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.DocumentCategory
import com.example.data.model.DocumentItem
import com.example.data.repository.DocumentRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

sealed interface AnalysisState {
    data object Idle : AnalysisState
    data class Processing(val stepName: String, val progress: Float) : AnalysisState
    data class Completed(val document: DocumentItem) : AnalysisState
    data class Error(val message: String) : AnalysisState
}

class DocumentViewModel(
    private val documentRepository: DocumentRepository
) : ViewModel() {

    private val _documents = MutableStateFlow<List<DocumentItem>>(emptyList())
    val documents: StateFlow<List<DocumentItem>> = _documents.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<DocumentCategory?>(null)
    val selectedCategoryFilter: StateFlow<DocumentCategory?> = _selectedCategoryFilter.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _analysisState = MutableStateFlow<AnalysisState>(AnalysisState.Idle)
    val analysisState: StateFlow<AnalysisState> = _analysisState.asStateFlow()

    private val _recentlyAnalyzedDoc = MutableStateFlow<DocumentItem?>(null)
    val recentlyAnalyzedDoc: StateFlow<DocumentItem?> = _recentlyAnalyzedDoc.asStateFlow()

    init {
        viewModelScope.launch {
            documentRepository.initializeSeedDataIfNeeded()
            documentRepository.allDocuments.collectLatest { list ->
                _documents.value = list
            }
        }
    }

    fun setCategoryFilter(category: DocumentCategory?) {
        _selectedCategoryFilter.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleFavorite(id: String, currentFavorite: Boolean) {
        viewModelScope.launch {
            documentRepository.toggleFavorite(id, !currentFavorite)
        }
    }

    fun deleteDocument(id: String) {
        viewModelScope.launch {
            documentRepository.deleteDocument(id)
        }
    }

    suspend fun getDocumentById(id: String): DocumentItem? {
        return documentRepository.getDocumentById(id)
    }

    fun startAnalysisProcess(title: String, fileType: String, categoryOverride: DocumentCategory? = null, localUri: String? = null) {
        viewModelScope.launch {
            _analysisState.value = AnalysisState.Processing("Initialisation du téléversement...", 0.1f)
            delay(600)
            _analysisState.value = AnalysisState.Processing("Extraction du texte par OCR & Vision...", 0.35f)
            delay(700)
            _analysisState.value = AnalysisState.Processing("Classification par le modèle IA DocuMind...", 0.65f)
            delay(800)
            _analysisState.value = AnalysisState.Processing("Extraction des métadonnées & Structuration...", 0.90f)
            delay(600)

            val createdDoc = documentRepository.createAndAnalyzeDocument(
                title = title,
                fileType = fileType,
                categoryOverride = categoryOverride,
                localUri = localUri
            )
            _recentlyAnalyzedDoc.value = createdDoc
            _analysisState.value = AnalysisState.Completed(createdDoc)
        }
    }

    fun clearAllData() {
        viewModelScope.launch {
            documentRepository.clearAllData()
        }
    }

    fun resetAnalysisState() {
        _analysisState.value = AnalysisState.Idle
    }
}
