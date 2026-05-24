package com.nejiwwkr.chatwithdeepseek.fork.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverters
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ChatMessage
import java.util.Date

@Entity(tableName = "chat_histories")
data class ChatHistory(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val preview: String,
    val messageCount: Int,
    @TypeConverters(DateConverter::class)
    val createdAt: Date,
    @TypeConverters(DateConverter::class)
    val updatedAt: Date,
    @TypeConverters(ChatMessageListConverter::class)
    val messages: List<ChatMessage>
)

