package com.nejiwwkr.chatwithdeepseek.fork.utils

import com.nejiwwkr.chatwithdeepseek.fork.testing.TestDataFactory
import junit.framework.Assert.assertNotNull
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * 使用 TestDataFactory 的 MessageProjector 集成测试示例
 */
class MessageProjectorIntegrationTest {

    @Test
    fun `test projection with factory created messages`() {
        // Given: 使用工厂创建的消息列表
        val messages = TestDataFactory.createChatMessages(6)

        // When: 执行投影（无操作）
        val result = project(messages)

        // Then: 应该保持所有消息
        assertEquals(messages.size, result.size)
        assertEquals(messages.map { it.uid }, result.map { it.uid })
    }

    @Test
    fun `test modify operation with factory message`() {
        // Given: 工厂创建的消息 + 操作消息
        val baseMessages = TestDataFactory.createChatMessages(3)
        val operationMessage = TestDataFactory.createOperationMessage(
            operationType = "modify",
            targetUid = "msg_1",
            newContent = "修改后的内容"
        )
        
        val allMessages = baseMessages + operationMessage

        // When: 执行投影
        val result = project(allMessages)

        // Then: msg_1 应该被修改
        val modifiedMessage = result.find { it.uid == "msg_1" }
        assertEquals("修改后的内容", modifiedMessage?.content)
    }

    @Test
    fun `test delete operation with factory message`() {
        // Given: 工厂创建的消息 + 删除操作
        val baseMessages = TestDataFactory.createChatMessages(5)
        val deleteOperation = TestDataFactory.createOperationMessage(
            operationType = "delete",
            targetUid = "msg_3"
        )
        
        val allMessages = baseMessages + deleteOperation

        // When: 执行投影
        val result = project(allMessages)

        // Then: msg_3 应该被删除
        assertEquals(4, result.size)
        assertTrue(result.none { it.uid == "msg_3" })
    }

    @Test
    fun `test complex scenario with multiple operations`() {
        // Given: 复杂场景 - 多轮对话 + 多个操作
        val conversation = TestDataFactory.createMultiTurnConversation()
        
        val operations = listOf(
            TestDataFactory.createOperationMessage("modify", "conv_1", "你好，我想学习川菜"),
            TestDataFactory.createOperationMessage("delete", "conv_3"), // 删除第二个用户问题
            TestDataFactory.createOperationMessage("modify", "conv_5", "请告诉我详细步骤")
        )
        
        val allMessages = conversation + operations

        // When: 执行投影
        val result = project(allMessages)

        // Then: 验证所有操作都被正确应用
        assertEquals(5, result.size) // 原始 6 条 - 删除 1 条 = 5 条
        
        val modifiedFirstMsg = result.find { it.uid == "conv_1" }
        assertEquals("你好，我想学习川菜", modifiedFirstMsg?.content)
        
        assertTrue(result.none { it.uid == "conv_3" }) // 已删除
        
        val modifiedFifthMsg = result.find { it.uid == "conv_5" }
        assertEquals("请告诉我详细步骤", modifiedFifthMsg?.content)
    }

    @Test
    fun `test undo with factory created operations`() {
        // Given: 删除操作 + 撤销操作
        val baseMessages = TestDataFactory.createChatMessages(2)
        val deleteOp = TestDataFactory.createOperationMessage("delete", "msg_1")
        val undoOp = TestDataFactory.createOperationMessage("undo", deleteOp.uid)
        
        val allMessages = baseMessages + deleteOp + undoOp

        // When: 执行投影
        val result = project(allMessages)

        // Then: msg_1 应该存在（删除被撤销）
        assertEquals(2, result.size)
        assertEquals("msg_1", result[0].uid)
    }

    @Test
    fun `test order preservation with factory messages`() {
        // Given: 工厂创建的有序消息
        val messages = TestDataFactory.createChatMessages(10)
        val modifyOp = TestDataFactory.createOperationMessage("modify", "msg_5", "修改第 5 条")
        
        val allMessages = messages + modifyOp

        // When: 执行投影
        val result = project(allMessages)

        // Then: 消息顺序应该保持不变
        assertEquals(messages.size, result.size)
        assertEquals(messages.map { it.uid }, result.map { it.uid })
    }

    @Test
    fun `test with tool call messages`() {
        // Given: 包含工具调用的对话
        val messages = listOf(
            TestDataFactory.createChatMessages(1)[0], // 用户消息
            TestDataFactory.createMessageWithToolCall(), // 助手调用工具
            TestDataFactory.createToolResponseMessage() // 工具响应
        )
        
        val modifyOp = TestDataFactory.createOperationMessage(
            "modify",
            "tool_msg_1",
            "我来帮你查询麻婆豆腐的食谱"
        )
        
        val allMessages = messages + modifyOp

        // When: 执行投影
        val result = project(allMessages)

        // Then: 工具调用消息应该被修改
        val modifiedToolMsg = result.find { it.uid == "tool_msg_1" }
        assertEquals("我来帮你查询麻婆豆腐的食谱", modifiedToolMsg?.content)
        
        // 工具响应消息应该保持不变
        val toolResponse = result.find { it.uid == "tool_response_1" }
        assertNotNull(toolResponse)
    }

    @Test
    fun `test large scale conversation with operations`() {
        // Given: 大规模对话（50 条消息）+ 多个操作
        val largeConversation = TestDataFactory.createChatMessages(50)
        
        val operations = listOf(
            TestDataFactory.createOperationMessage("modify", "msg_10", "修改第 10 条"),
            TestDataFactory.createOperationMessage("delete", "msg_20"),
            TestDataFactory.createOperationMessage("modify", "msg_30", "修改第 30 条"),
            TestDataFactory.createOperationMessage("delete", "msg_40"),
            TestDataFactory.createOperationMessage("modify", "msg_50", "修改最后一条")
        )
        
        val allMessages = largeConversation + operations

        // When: 执行投影
        val result = project(allMessages)

        // Then: 验证结果
        assertEquals(48, result.size) // 50 - 2 删除 = 48
        
        // 验证修改
        println(result.toString())
        assertEquals("修改第 10 条", result.find { it.uid == "msg_10" }?.content)
        assertEquals("修改第 30 条", result.find { it.uid == "msg_30" }?.content)
        assertEquals("修改最后一条", result.find { it.uid == "msg_50" }?.content)
        // 验证删除
        assertTrue(result.none { it.uid == "msg_20" })
        assertTrue(result.none { it.uid == "msg_40" })
    }
}
