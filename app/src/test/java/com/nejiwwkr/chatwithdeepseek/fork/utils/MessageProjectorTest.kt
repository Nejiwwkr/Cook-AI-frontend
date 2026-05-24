package com.nejiwwkr.chatwithdeepseek.fork.utils

import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ChatMessage
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * MessageProjector 单元测试
 * 测试聊天消息投影逻辑，确保操作（修改、删除、撤销）正确应用
 */
class MessageProjectorTest {

    @Test
    fun `test basic message projection without operations`() {
        // Given: 原始消息列表，无操作
        val messages = listOf(
            ChatMessage("user", "你好", uid = "m1"),
            ChatMessage("assistant", "有什么可以帮助你的吗？", uid = "m2")
        )

        // When: 执行投影
        val result = project(messages)

        // Then: 应该返回原始消息
        assertEquals(2, result.size)
        assertEquals("你好", result[0].content)
        assertEquals("assistant", result[1].role)
    }

    @Test
    fun `test modify operation`() {
        // Given: 包含修改操作的消息列表
        val messages = listOf(
            ChatMessage("user", "原始内容", uid = "u1"),
            ChatMessage("assistant", "hello", uid = "a1"),
            ChatMessage("operation", "modify,u1,修改后的内容", uid = "o1")
        )

        // When: 执行投影
        val result = project(messages)

        // Then: u1 的内容应该被修改
        assertEquals(2, result.size)
        val modifiedUserMessage = result.find { it.uid == "u1" }
        assertEquals("修改后的内容", modifiedUserMessage?.content)
    }

    @Test
    fun `test delete operation`() {
        // Given: 包含删除操作的消息列表
        val messages = listOf(
            ChatMessage("user", "要删除的消息", uid = "u1"),
            ChatMessage("assistant", "保留的消息", uid = "a1"),
            ChatMessage("operation", "delete,u1", uid = "o1")
        )

        // When: 执行投影
        val result = project(messages)

        // Then: u1 应该被删除
        assertEquals(1, result.size)
        assertTrue(result.none { it.uid == "u1" })
        assertEquals("a1", result[0].uid)
    }

    @Test
    fun `test undo operation`() {
        // Given: 包含撤销操作的消息列表
        val messages = listOf(
            ChatMessage("user", "原始消息", uid = "u1"),
            ChatMessage("operation", "delete,u1", uid = "o1"),  // 删除操作
            ChatMessage("operation", "undo,o1", uid = "o2")     // 撤销删除
        )

        // When: 执行投影
        val result = project(messages)

        // Then: u1 应该存在（删除被撤销）
        assertEquals(1, result.size)
        assertEquals("u1", result[0].uid)
    }

    @Test
    fun `test multiple operations in sequence`() {
        // Given: 复杂的多操作场景
        val messages = listOf(
            ChatMessage("user", "消息 1", uid = "u1"),
            ChatMessage("assistant", "消息 2", uid = "a1"),
            ChatMessage("user", "消息 3", uid = "u2"),
            ChatMessage("operation", "modify,u1,修改后的消息 1", uid = "o1"),
            ChatMessage("operation", "delete,u2", uid = "o2")
        )

        // When: 执行投影
        val result = project(messages)

        // Then: u1 被修改，u2 被删除，a1 保持不变
        assertEquals(2, result.size)
        val modifiedU1 = result.find { it.uid == "u1" }
        assertEquals("修改后的消息 1", modifiedU1?.content)
        assertTrue(result.none { it.uid == "u2" })
        assertEquals("a1", result.find { it.role == "assistant" }?.uid)
    }

    @Test
    fun `test order preservation after projection`() {
        // Given: 消息列表
        val messages = listOf(
            ChatMessage("user", "第一条", uid = "u1"),
            ChatMessage("assistant", "第二条", uid = "a1"),
            ChatMessage("user", "第三条", uid = "u2"),
            ChatMessage("operation", "modify,u1,修改第一条", uid = "o1")
        )

        // When: 执行投影
        val result = project(messages)

        // Then: 消息顺序应该保持原始顺序
        assertEquals(3, result.size)
        assertEquals("u1", result[0].uid)
        assertEquals("a1", result[1].uid)
        assertEquals("u2", result[2].uid)
    }

    @Test
    fun `test empty message list`() {
        // Given: 空消息列表
        val messages = emptyList<ChatMessage>()

        // When: 执行投影
        val result = project(messages)

        // Then: 应该返回空列表
        assertTrue(result.isEmpty())
    }

    @Test
    fun `test only operation messages`() {
        // Given: 只有操作消息，没有实际消息
        val messages = listOf(
            ChatMessage("operation", "delete,nonexistent", uid = "o1")
        )

        // When: 执行投影
        val result = project(messages)

        // Then: 应该返回空列表（因为没有可操作的消息）
        assertTrue(result.isEmpty())
    }
}
