package com.nejiwwkr.chatwithdeepseek.fork.data.repository

import com.nejiwwkr.chatwithdeepseek.fork.data.local.AppDatabase
import com.nejiwwkr.chatwithdeepseek.fork.data.local.entity.ChatHistory
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ChatMessage
import com.nejiwwkr.chatwithdeepseek.fork.utils.project
import kotlinx.coroutines.flow.Flow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ChatHistoryRepository(database: AppDatabase) {
    private val dao = database.chatHistoryDao()
    private val dateFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())

    fun getAllHistories(): Flow<List<ChatHistory>> = dao.getAllHistories()

    suspend fun getHistoryById(id: Long): ChatHistory? = dao.getHistoryById(id)

    suspend fun saveCurrentChat(messages: List<ChatMessage>, title: String = ""): Long {
        val chatTitle = title.ifEmpty {
            generateTitleFromMessages(messages)
        }

        val preview = messages.takeLast(2)
            .joinToString("\n") { "${it.role}: ${it.content.take(50)}..." }

        val history = ChatHistory(
            title = chatTitle,
            preview = preview,
            messageCount = messages.size,
            createdAt = Date(),
            updatedAt = Date(),
            messages = project(messages)
        )

        return dao.insert(history)
    }

    suspend fun updateHistory(history: ChatHistory) {
        dao.update(history.copy(updatedAt = Date()))
    }

    @Suppress("unused")
    suspend fun deleteHistory(history: ChatHistory) {
        dao.delete(history)
    }

    suspend fun deleteHistories(ids: List<Long>) {
        dao.deleteByIds(ids)
    }

    private fun generateTitleFromMessages(messages: List<ChatMessage>): String {
        val userMessages = messages.filter { it.role == "user" }
        return if (userMessages.isNotEmpty()) {
            userMessages.first().content.take(30) + "..."
        } else {
            "新对话 ${dateFormat.format(Date())}"
        }
    }
}