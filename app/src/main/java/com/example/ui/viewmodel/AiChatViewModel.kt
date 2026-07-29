package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSession
import com.example.data.repository.AiChatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class AiChatViewModel(
    private val aiChatRepository: AiChatRepository
) : ViewModel() {

    private val _sessions = MutableStateFlow<List<ChatSession>>(emptyList())
    val sessions: StateFlow<List<ChatSession>> = _sessions.asStateFlow()

    private val _currentSessionId = MutableStateFlow<String>("session_default")
    val currentSessionId: StateFlow<String> = _currentSessionId.asStateFlow()

    private val _messages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val messages: StateFlow<List<ChatMessage>> = _messages.asStateFlow()

    private val _isRecordingVoice = MutableStateFlow(false)
    val isRecordingVoice: StateFlow<Boolean> = _isRecordingVoice.asStateFlow()

    private val _selectedDocId = MutableStateFlow<String?>(null)
    val selectedDocId: StateFlow<String?> = _selectedDocId.asStateFlow()

    private val _selectedDocTitle = MutableStateFlow<String?>(null)
    val selectedDocTitle: StateFlow<String?> = _selectedDocTitle.asStateFlow()

    private var messagesCollectJob: Job? = null

    init {
        viewModelScope.launch {
            val initialSession = aiChatRepository.initializeSeedMessagesIfNeeded()
            _currentSessionId.value = initialSession.id

            launch {
                aiChatRepository.allSessions.collectLatest { sessionList ->
                    _sessions.value = sessionList
                }
            }

            observeSessionMessages(initialSession.id)
        }
    }

    private fun observeSessionMessages(sessionId: String) {
        messagesCollectJob?.cancel()
        messagesCollectJob = viewModelScope.launch {
            aiChatRepository.getMessagesForSession(sessionId).collectLatest { list ->
                _messages.value = list
            }
        }
    }

    fun selectSession(sessionId: String) {
        _currentSessionId.value = sessionId
        observeSessionMessages(sessionId)
    }

    fun startNewChat() {
        viewModelScope.launch {
            val newSession = aiChatRepository.createNewSession("Nouveau chat")
            _currentSessionId.value = newSession.id
            _selectedDocId.value = null
            _selectedDocTitle.value = null
            observeSessionMessages(newSession.id)
        }
    }

    fun deleteSession(sessionId: String) {
        viewModelScope.launch {
            aiChatRepository.deleteSession(sessionId)
            val remaining = _sessions.value.filter { it.id != sessionId }
            if (remaining.isNotEmpty()) {
                selectSession(remaining.first().id)
            } else {
                startNewChat()
            }
        }
    }

    fun attachDocument(id: String?, title: String?) {
        _selectedDocId.value = id
        _selectedDocTitle.value = title
    }

    fun sendMessage(userText: String) {
        if (userText.isBlank()) return
        val activeSessionId = _currentSessionId.value
        viewModelScope.launch {
            aiChatRepository.sendMessage(
                sessionId = activeSessionId,
                userText = userText,
                attachedDocumentId = _selectedDocId.value,
                attachedDocumentTitle = _selectedDocTitle.value
            )
        }
    }

    fun toggleVoiceRecording() {
        _isRecordingVoice.value = !_isRecordingVoice.value
    }

    fun clearChat() {
        viewModelScope.launch {
            aiChatRepository.clearHistoryForSession(_currentSessionId.value)
        }
    }
}

