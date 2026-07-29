package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.NotificationItem
import com.example.data.repository.NotificationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class NotificationViewModel(
    private val notificationRepository: NotificationRepository
) : ViewModel() {

    private val _notifications = MutableStateFlow<List<NotificationItem>>(emptyList())
    val notifications: StateFlow<List<NotificationItem>> = _notifications.asStateFlow()

    private val _selectedFilter = MutableStateFlow<String?>("ALL")
    val selectedFilter: StateFlow<String?> = _selectedFilter.asStateFlow()

    init {
        viewModelScope.launch {
            notificationRepository.initializeSeedNotificationsIfNeeded()
            notificationRepository.allNotifications.collectLatest { list ->
                _notifications.value = list
            }
        }
    }

    fun setFilter(type: String?) {
        _selectedFilter.value = type
    }

    fun markAsRead(id: String) {
        viewModelScope.launch {
            notificationRepository.markAsRead(id)
        }
    }

    fun markAllAsRead() {
        viewModelScope.launch {
            notificationRepository.markAllAsRead()
        }
    }

    fun addTestAlert() {
        viewModelScope.launch {
            val id = "alert_${System.currentTimeMillis()}"
            val testItem = NotificationItem(
                id = id,
                title = "Alerte de Démonstration IA",
                message = "Modèle connecté avec succès. Détection active des échéances et montants anormaux.",
                timestamp = "À l'instant",
                type = "ALERT",
                isRead = false
            )
            notificationRepository.addNotification(testItem)
        }
    }

    fun deleteNotification(id: String) {
        viewModelScope.launch {
            notificationRepository.deleteNotification(id)
        }
    }
}
