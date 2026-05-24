package com.nejiwwkr.chatwithdeepseek.fork

import com.nejiwwkr.chatwithdeepseek.fork.testing.TestDataFactory
import com.nejiwwkr.chatwithdeepseek.fork.utils.project
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 单元测试示例 - 展示如何使用 TestDataFactory
 */
class ExampleUnitTest {
    
    @Test
    fun `test modify with factory data`() {
        // Given: 使用工厂创建测试数据
        val messages = TestDataFactory.createChatMessages(3)
        val operationMessage = TestDataFactory.createOperationMessage(
            operationType = "modify",
            targetUid = "msg_1",
            newContent = "修改后的内容"
        )
        val allMessages = messages + operationMessage

        // When: 执行投影
        val result = project(allMessages)

        // Then: 验证结果
        assertEquals(3, result.size)
        val modifiedMessage = result.find { it.uid == "msg_1" }
        assertEquals("修改后的内容", modifiedMessage?.content)
    }

    @Test
    fun `test conversation with factory helper`() {
        // Given: 使用工厂创建多轮对话
        val conversation = TestDataFactory.createMultiTurnConversation()

        // When: 执行投影（无操作）
        val result = project(conversation)

        // Then: 应该保持所有消息
        assertEquals(conversation.size, result.size)
        assertTrue(result.any { it.content.contains("麻婆豆腐") })
    }
}