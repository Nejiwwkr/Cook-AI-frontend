package com.nejiwwkr.chatwithdeepseek.fork.testing

import com.nejiwwkr.chatwithdeepseek.fork.domain.model.*

/**
 * 测试数据工厂
 * 用于生成各种测试场景下的 Mock 数据
 */
object TestDataFactory {

    /**
     * 创建测试用户
     */
    fun createUser(
        uid: Int = 1,
        nickname: String = "测试用户",
        email: String? = "test@example.com",
        phone: String? = "1234567890",
        avatar: String = "https://example.com/avatar.jpg",
        bio: String = "这是一个测试用户",
        experience: Int = 100,
        level: Int = 1,
        status: Int = 1,
        createdAt: String = "2024-01-01T00:00:00Z"
    ): User {
        return User(
            uid = uid,
            nickname = nickname,
            email = email,
            phone = phone,
            avatar = avatar,
            bio = bio,
            experience = experience,
            level = level,
            status = status,
            createdAt = createdAt
        )
    }

    /**
     * 创建聊天消息列表
     */
    fun createChatMessages(count: Int = 10): List<ChatMessage> {
        return (1..count).map { i ->
            ChatMessage(
                role = if (i % 2 == 0) "assistant" else "user",
                content = "测试消息 $i",
                uid = "msg_$i"
            )
        }
    }

    /**
     * 创建带有工具调用的消息
     */
    fun createMessageWithToolCall(
        toolName: String = "getRecipe",
        toolArgs: String = "{\"recipeName\":\"麻婆豆腐\"}"
    ): ChatMessage {
        return ChatMessage(
            role = "assistant",
            content = "我来帮你查询食谱",
            toolCalls = listOf(
                ToolCall(
                    id = "call_123",
                    type = "function",
                    function = FunctionCall(
                        name = toolName,
                        arguments = toolArgs
                    )
                )
            ),
            uid = "tool_msg_1"
        )
    }

    /**
     * 创建工具响应消息
     */
    fun createToolResponseMessage(
        toolCallId: String = "call_123",
        content: String = "麻婆豆腐的食材：豆腐、牛肉末、豆瓣酱..."
    ): ChatMessage {
        return ChatMessage(
            role = "tool",
            content = content,
            toolCallId = toolCallId,
            uid = "tool_response_1"
        )
    }

    /**
     * 创建操作消息（修改、删除等）
     */
    fun createOperationMessage(
        operationType: String,
        targetUid: String,
        newContent: String? = null,
        uid: String = "op_${System.currentTimeMillis()}"
    ): ChatMessage {
        val content = if (newContent != null) {
            "$operationType,$targetUid,$newContent"
        } else {
            "$operationType,$targetUid"
        }
        
        return ChatMessage(
            role = "operation",
            content = content,
            uid = uid
        )
    }

    /**
     * 创建聊天请求
     */
    fun createChatRequest(
        messages: List<ChatMessage> = createChatMessages(5),
        model: String = "deepseek-chat",
        stream: Boolean = false,
        temperature: Float = 0.9f,
        withTools: Boolean = false
    ): ChatRequest {
        return ChatRequest(
            model = model,
            messages = messages,
            stream = stream,
            temperature = temperature,
            tools = if (withTools) createDefaultTools() else null
        )
    }

    /**
     * 创建默认工具定义
     */
    fun createDefaultTools(): List<Tool> {
        return listOf(
            Tool(
                type = "function",
                function = ToolFunction(
                    name = "getRecipe",
                    description = "获取指定食谱的详细信息",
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
            ),
            Tool(
                type = "function",
                function = ToolFunction(
                    name = "searchIngredients",
                    description = "搜索食材信息",
                    parameters = Parameters(
                        type = "object",
                        properties = mapOf(
                            "ingredient" to PropertyDetail(
                                type = "string",
                                description = "食材名称",
                                enumCandidates = null
                            )
                        ),
                        required = listOf("ingredient")
                    )
                )
            )
        )
    }

    /**
     * 创建流式响应选择
     */
    fun createStreamChoice(
        content: String = "正在生成回复...",
        role: String = "assistant",
        finishReason: String? = null
    ): StreamChoice {
        return StreamChoice(
            delta = StreamDelta(
                role = role,
                content = content,
                toolCalls = null
            ),
            finishReason = finishReason,
            index = 0
        )
    }

    /**
     * 创建完整聊天响应
     */
    fun createChatResponse(
        content: String = "这是助手的回复",
        role: String = "assistant",
        finishReason: String? = "stop",
        promptTokens: Int = 100,
        completionTokens: Int = 50
    ): ChatResponse {
        return ChatResponse(
            choices = listOf(
                Choice(
                    message = ChatMessage(role = role, content = content),
                    finishReason = finishReason
                )
            ),
            usage = Usage(
                promptTokens = promptTokens,
                completionTokens = completionTokens,
                totalTokens = promptTokens + completionTokens
            )
        )
    }

    /**
     * 创建应用配置
     */
    fun createAppConfig(
        temperature: Float = 0.9f,
        backend: String = "",
        assistantName: String = "",
        userName: String = "你",
        language: String = "zh",
        stream: Boolean = false,
        delay: Int = 20,
        disableAlert: Boolean = false,
        autoContinueAfterTool: Boolean = true,
        enableTools: Boolean = true,
        theme: String = "default"
    ): AppConfig {
        return AppConfig(
            temperature = temperature,
            backend = backend,
            assistantName = assistantName,
            userName = userName,
            language = language,
            stream = stream,
            delay = delay,
            disableAlert = disableAlert,
            autoContinueAfterTool = autoContinueAfterTool,
            enableTools = enableTools,
            theme = theme
        )
    }

    /**
     * 创建登录响应
     */
    fun createLoginResponse(
        code: Int = 200,
        message: String = "success",
        user: User = createUser(),
        accessToken: String = "access_token_123",
        refreshToken: String = "refresh_token_456"
    ): LoginResponse {
        return LoginResponse(
            code = code,
            message = message,
            data = LoginData(
                user = user,
                accessToken = accessToken,
                refreshToken = refreshToken
            )
        )
    }

    /**
     * 创建 API 响应
     */
    inline fun <reified T> createApiResponse(
        code: Int = 200,
        message: String = "success",
        data: T? = null
    ): ApiResponse<T> {
        return ApiResponse(code = code, message = message, data = data)
    }

    /**
     * 创建余额响应
     */
    fun createBalanceResponse(
        balance: Double = 50.0,
        currency: String = "CNY"
    ): BalanceResponse {
        return BalanceResponse(balance = balance, currency = currency)
    }

    /**
     * 创建复杂的多轮对话场景
     */
    fun createMultiTurnConversation(): List<ChatMessage> {
        return listOf(
            ChatMessage("user", "你好，我想学做麻婆豆腐", uid = "conv_1"),
            ChatMessage("assistant", "好的，麻婆豆腐是一道经典的川菜。让我来教你怎么做。", uid = "conv_2"),
            ChatMessage("user", "需要哪些食材？", uid = "conv_3"),
            ChatMessage(
                "assistant",
                "需要准备：嫩豆腐、牛肉末、豆瓣酱、花椒、辣椒等",
                uid = "conv_4"
            ),
            ChatMessage("user", "具体步骤是什么？", uid = "conv_5"),
            ChatMessage(
                "assistant",
                "第一步：豆腐切块焯水。第二步：炒香牛肉末。第三步：加入豆瓣酱炒出红油...",
                uid = "conv_6"
            )
        )
    }

    /**
     * 创建包含错误处理的对话场景
     */
    fun createConversationWithError(): List<ChatMessage> {
        return listOf(
            ChatMessage("user", "查询不存在的食谱", uid = "err_1"),
            ChatMessage(
                "assistant",
                "抱歉，没有找到这个食谱的信息",
                uid = "err_2",
                toolCalls = listOf(
                    ToolCall(
                        id = "call_err",
                        function = FunctionCall(
                            name = "getRecipe",
                            arguments = "{\"error\":\"not_found\"}"
                        )
                    )
                )
            )
        )
    }
}
