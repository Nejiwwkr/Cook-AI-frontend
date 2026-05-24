package com.nejiwwkr.chatwithdeepseek.fork.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.nejiwwkr.chatwithdeepseek.fork.data.local.dao.ChatHistoryDao
import com.nejiwwkr.chatwithdeepseek.fork.data.local.entity.ChatHistory
import com.nejiwwkr.chatwithdeepseek.fork.data.local.entity.ChatMessageListConverter
import com.nejiwwkr.chatwithdeepseek.fork.data.local.entity.DateConverter

@Database(
    entities = [ChatHistory::class, com.nejiwwkr.chatwithdeepseek.fork.data.local.entity.ChatMessageEntity::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(
    DateConverter::class,
    ChatMessageListConverter::class
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun chatHistoryDao(): ChatHistoryDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "chat_database"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}