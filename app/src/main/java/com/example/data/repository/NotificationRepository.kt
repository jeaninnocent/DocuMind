package com.example.data.repository

import com.example.data.local.NotificationDao
import com.example.data.model.NotificationItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Locale

class NotificationRepository(
    private val notificationDao: NotificationDao
) {
    val allNotifications: Flow<List<NotificationItem>> = notificationDao.getAllNotifications()

    suspend fun initializeSeedNotificationsIfNeeded() {
        val current = notificationDao.getAllNotifications().first()
        if (current.isEmpty()) {
            val calendar = java.util.Calendar.getInstance()
            calendar.add(java.util.Calendar.DAY_OF_YEAR, 1)
            val expiryFormat = SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH)
            val expiryDateStr = expiryFormat.format(calendar.time)

            val sampleAlert = NotificationItem(
                id = "alert_seed_1",
                title = "⏰ ALERTE EXPIRATION : Facture TechCorp",
                message = "Rappel d'échéance : La facture 'Facture TechCorp' arrive à expiration le $expiryDateStr (dans 1 jour). Montant TTC: 1 450,00 €.",
                timestamp = "Aujourd'hui - 08:30",
                type = "ALERT",
                isRead = false
            )
            notificationDao.insertNotification(sampleAlert)
        }
    }

    suspend fun markAsRead(id: String) {
        notificationDao.markAsRead(id)
    }

    suspend fun markAllAsRead() {
        notificationDao.markAllAsRead()
    }

    suspend fun addNotification(item: NotificationItem) {
        notificationDao.insertNotifications(listOf(item))
    }

    suspend fun deleteNotification(id: String) {
        notificationDao.deleteNotification(id)
    }
}
