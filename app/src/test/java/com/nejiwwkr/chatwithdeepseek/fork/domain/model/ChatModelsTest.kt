package com.nejiwwkr.chatwithdeepseek.fork.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

/**
 * ChatModels 数据类单元测试
 * 测试各种数据模型的创建和序列化特性
 */
class ChatModelsTest {

    @Test
    fun `test ChatMessage creation with default values`() {
        // When: 创建基础 ChatMessage
        val message = ChatMessage(role = "user", content = "测试内容")

        // Then: 验证默认值
        assertEquals("user", message.role)
        assertEquals("测试内容", message.content)
        assertNull(message.toolCalls)
        assertNull(message.toolCallId)
        assertNotNull(message.uid) // UID 应该自动生成
    }

    @Test
    fun `test ChatMessage with custom uid`() {
        // Given: 自定义 UID
        val customUid = "custom-uid-123"

        // When: 创建带有自定义 UID 的消息
        val message = ChatMessage(
            role = "assistant",
            content = "回复内容",
            uid = customUid
        )

        // Then: UID 应该是自定义值
        assertEquals(customUid, message.uid)
    }

    @Test
    fun `test ChatRequest with default values`() {
        // When: 创建基础 ChatRequest
        val request = ChatRequest(
            messages = listOf(
                ChatMessage("user", "你好")
            )
        )

        // Then: 验证默认值
        assertEquals("deepseek-chat", request.model)
        assertEquals(false, request.stream)
        assertNull(request.temperature)
        assertNull(request.tools)
    }

    @Test
    fun `test ChatRequest with custom parameters`() {
        // When: 创建自定义参数的请求
        val request = ChatRequest(
            model = "custom-model",
            messages = listOf(ChatMessage("user", "测试")),
            stream = true,
            temperature = 0.7f,
            tools = emptyList()
        )

        // Then: 验证自定义参数
        assertEquals("custom-model", request.model)
        assertEquals(true, request.stream)
        assertEquals(0.7f, request.temperature)
        assertEquals(emptyList<Tool>(), request.tools)
    }

    @Test
    fun `test Tool creation`() {
        // Given: 工具定义
        val tool = Tool(
            type = "function",
            function = ToolFunction(
                name = "getRecipe",
                description = "获取食谱信息",
                parameters = Parameters(
                    type = "object",
                    properties = mapOf(
                        "recipeName" to PropertyDetail(
                            type = "string",
                            description = "食谱名称",
                            enumCandidates = null
                        )
                    ),
                    required = listOf("recipeName")
                )
            )
        )

        // Then: 验证工具结构
        assertEquals("function", tool.type)
        assertEquals("getRecipe", tool.function.name)
        assertEquals(1, tool.function.parameters.properties.size)
        assertEquals(listOf("recipeName"), tool.function.parameters.required)
    }

    @Test
    fun `test PropertyDetail with enum values`() {
        // Given: 带枚举值的属性
        val property = PropertyDetail(
            type = "string",
            description = "语言选择",
            enumCandidates = listOf("zh", "en", "ja"),
            items = null
        )

        // Then: 验证枚举值
        assertEquals(3, property.enumCandidates?.size)
        assertEquals("en", property.enumCandidates?.get(1))
    }

    @Test
    fun `test StreamChoice and StreamDelta`() {
        // Given: 流式响应数据
        val delta = StreamDelta(
            role = "assistant",
            content = "正在生成",
            toolCalls = null
        )

        val choice = StreamChoice(
            delta = delta,
            finishReason = null,
            index = 0
        )

        // Then: 验证流式数据结构
        assertEquals("assistant", choice.delta.role)
        assertEquals("正在生成", choice.delta.content)
        assertNull(choice.finishReason)
    }

    @Test
    fun `test ChatResponse with usage statistics`() {
        // Given: 完整响应
        val usage = Usage(
            promptTokens = 100,
            completionTokens = 50,
            totalTokens = 150
        )

        val response = ChatResponse(
            choices = listOf(
                Choice(
                    message = ChatMessage("assistant", "回复"),
                    finishReason = "stop"
                )
            ),
            usage = usage
        )

        // Then: 验证使用统计
        assertEquals(100, response.usage?.promptTokens)
        assertEquals(50, response.usage?.completionTokens)
        assertEquals(150, response.usage?.totalTokens)
        assertEquals(1, response.choices.size)
        assertEquals("stop", response.choices[0].finishReason)
    }

    @Test
    fun `test ToolCall serialization structure`() {
        // Given: 工具调用
        val toolCall = ToolCall(
            id = "call_123",
            type = "function",
            function = FunctionCall(
                name = "searchRecipe",
                arguments = "{\"recipeName\":\"麻婆豆腐\"}"
            ),
            index = 0
        )

        // Then: 验证工具调用结构
        assertEquals("call_123", toolCall.id)
        assertEquals("function", toolCall.type)
        assertEquals("searchRecipe", toolCall.function?.name)
        assertEquals("{\"recipeName\":\"麻婆豆腐\"}", toolCall.function?.arguments)
    }

    @Test
    fun `test BalanceResponse`() {
        // Given: 余额响应
        val balance = BalanceResponse(
            balance = 50.5,
            currency = "CNY"
        )

        // Then: 验证余额数据
        assertEquals(50.5, balance.balance, 0.01)
        assertEquals("CNY", balance.currency)
    }

    @Test
    fun `test nested PropertyDetail for array types`() {
        // Given: 数组类型的属性
        val arrayProperty = PropertyDetail(
            type = "array",
            description = "食材列表",
            enumCandidates = null,
            items = PropertyDetail(
                type = "string",
                description = "单个食材",
                enumCandidates = null,
                items = null
            )
        )

        // Then: 验证嵌套结构
        assertEquals("array", arrayProperty.type)
        assertNotNull(arrayProperty.items)
        assertEquals("string", arrayProperty.items?.type)
    }
}
