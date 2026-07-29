package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.data.model.ChatMessage
import com.example.data.model.ChatSession
import com.example.data.model.DocumentItem
import com.example.data.model.NotificationItem

@Database(
    entities = [DocumentItem::class, ChatMessage::class, NotificationItem::class, ChatSession::class],
    version = 3,
    exportSchema = false
)
abstract class DocuMindDatabase : RoomDatabase() {

    abstract fun documentDao(): DocumentDao
    abstract fun chatMessageDao(): ChatMessageDao
    abstract fun notificationDao(): NotificationDao
    abstract fun chatSessionDao(): ChatSessionDao

    companion object {
        @Volatile
        private var INSTANCE: DocuMindDatabase? = null

        fun getDatabase(context: Context): DocuMindDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    DocuMindDatabase::class.java,
                    "documind_db"
                ).fallbackToDestructiveMigration().build()
                INSTANCE = instance
                instance
            }
        }
    }
}

