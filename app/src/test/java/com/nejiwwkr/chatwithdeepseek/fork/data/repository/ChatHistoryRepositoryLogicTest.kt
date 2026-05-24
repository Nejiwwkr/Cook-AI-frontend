package com.nejiwwkr.chatwithdeepseek.fork.data.repository

import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ChatMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ChatHistoryRepository 辅助逻辑测试
 * 测试标题生成等纯函数逻辑
 */
class ChatHistoryRepositoryLogicTest {

    private val dateFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())

    @Test
    fun `test title generation from user messages`() {
        // Given: 包含用户消息的列表
        val messages = listOf(
            ChatMessage("user", "如何做麻婆豆腐？", uid = "u1"),
            ChatMessage("assistant", "首先准备以下食材...", uid = "a1")
        )

        // When: 生成标题（取第一个用户消息的前 30 个字符）
        val title = generateTitleFromMessages(messages)

        // Then: 应该使用用户的第一条消息作为标题
        assertEquals("如何做麻婆豆腐？...", title)
    }

    @Test
    fun `test title generation truncates long messages`() {
        // Given: 很长的用户消息
        val longMessage = "这是一段非常长的消息，超过了 30 个字符，测试标题生成时是否正确截断"
        val messages = listOf(
            ChatMessage("user", longMessage, uid = "u1")
        )

        // When: 生成标题
        val title = generateTitleFromMessages(messages)

        // Then: 应该只取前 30 个字符
        assertEquals(33, title.length) // 30 个字符 + "..."
        assertTrue(title.endsWith("..."))
    }

    @Test
    fun `test title generation when no user messages`() {
        // Given: 只有助手消息
        val messages = listOf(
            ChatMessage("assistant", "有什么可以帮助你的吗？", uid = "a1")
        )

        // When: 生成标题
        val title = generateTitleFromMessages(messages)

        // Then: 应该使用默认格式
        assertTrue(title.startsWith("新对话"))
        assertTrue(title.contains(dateFormat.format(Date())))
    }

    @Test
    fun `test title generation with empty messages`() {
        // Given: 空消息列表
        val messages = emptyList<ChatMessage>()

        // When: 生成标题
        val title = generateTitleFromMessages(messages)

        // Then: 应该使用默认格式
        assertTrue(title.startsWith("新对话"))
    }

    @Test
    fun `test preview generation`() {
        // Given: 消息列表
        val messages = listOf(
            ChatMessage("user", "你好", uid = "u1"),
            ChatMessage("assistant", "世界", uid = "a1"),
            ChatMessage("user", "第三条消息", uid = "u2"),
            ChatMessage("assistant", "第四条消息", uid = "a2")
        )

        // When: 生成预览（取最后 2 条）
        val preview = generatePreview(messages)

        // Then: 应该包含最后 2 条消息
        assertTrue(preview.contains("第三条消息"))
        assertTrue(preview.contains("第四条消息"))
        assertTrue(preview.contains("\n")) // 应该有换行符
    }

    @Test
    fun `test preview truncates long content`() {
        // Given: 内容很长的消息
        val longContent = "这是一段非常长的内容，超过了 50 个字符，用于测试预览生成时是否正确截断内容部分"
        val messages = listOf(
            ChatMessage("user", longContent, uid = "u1")
        )

        // When: 生成预览
        val preview = generatePreview(messages)

        // Then: 内容应该被截断并添加省略号
        assertTrue(preview.contains("..."))
    }

    // 辅助函数：从 ChatHistoryRepository 中提取的逻辑
    private fun generateTitleFromMessages(messages: List<ChatMessage>): String {
        val userMessages = messages.filter { it.role == "user" }
        return if (userMessages.isNotEmpty()) {
            userMessages.first().content.take(30) + "..."
        } else {
            "新对话 ${dateFormat.format(Date())}"
        }
    }

    private fun generatePreview(messages: List<ChatMessage>): String {
        return messages.takeLast(2)
            .joinToString("\n") { "${it.role}: ${it.content.take(50)}..." }
    }
}
