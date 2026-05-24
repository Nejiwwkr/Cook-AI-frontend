package com.nejiwwkr.chatwithdeepseek.fork.ui.viewmodel

import android.util.Log
import android.widget.Toast
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import com.google.gson.JsonSyntaxException
import com.nejiwwkr.chatwithdeepseek.fork.APP_NAME
import com.nejiwwkr.chatwithdeepseek.fork.CookAIApplication
import com.nejiwwkr.chatwithdeepseek.fork.data.repository.ChatHistoryRepository
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.AppConfig
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ChatMessage
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ChatRequest
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.FunctionCall
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.StreamChatResponse
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ToolCall
import com.nejiwwkr.chatwithdeepseek.fork.service.DeepSeekService
import com.nejiwwkr.chatwithdeepseek.fork.ui.activity.MainActivity
import com.nejiwwkr.chatwithdeepseek.fork.utils.ToolManager
import com.nejiwwkr.chatwithdeepseek.fork.utils.getSystemPrompt
import com.nejiwwkr.chatwithdeepseek.fork.utils.project
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import okhttp3.ResponseBody
import java.util.Date
import kotlin.random.Random


class ChatViewModel(
    private val repository: ChatHistoryRepository,
    val context: MainActivity
) : ViewModel() {
    private val _currentHistoryId = MutableStateFlow<Long?>(null)
    val currentHistoryId: StateFlow<Long?> = _currentHistoryId

    private val _chatMessages = MutableStateFlow<List<ChatMessage>>(emptyList())
    val chatMessages: StateFlow<List<ChatMessage>> = _chatMessages

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading

    private val _errorMessage = MutableStateFlow<String?>("")
    val errorMessage: StateFlow<String?> = _errorMessage

    private val _title = MutableStateFlow<String?>(context.APP_NAME)
    val title: StateFlow<String?> = _title

    private lateinit var deepSeekService: DeepSeekService
    private var currentConfig = AppConfig()

    private val _currentStreamingMessage = MutableStateFlow<String?>(null)
    val currentStreamingMessage: StateFlow<String?> = _currentStreamingMessage

    private var toolManager: ToolManager = ToolManager(context)
    private val _toolCalls = MutableStateFlow<List<ToolCall>>(emptyList())

    private val gson = Gson()
    private val random: Random = Random.Default

    fun initialize() {
        try {
            deepSeekService = DeepSeekService.create(CookAIApplication.sessionManager.getAccessToken() ?: "",currentConfig.backend)
        } catch (e: Exception) {
            // 防止错误的配置
            Toast.makeText(context,"SOMETHING WRONG ${e.message}", Toast.LENGTH_SHORT).show()
        }
    }


    fun updateConfig(config: AppConfig) {
        val systemPromptChanged = currentConfig.language != config.language
        currentConfig = config

        if (systemPromptChanged) clearChatHistory()
    }

    private fun clearChatHistory() {
        _chatMessages.value = mutableListOf(ChatMessage("system", getSystemPrompt(currentConfig.language)))
    }


    private suspend fun processStreamResponse(request: ChatRequest) {
        withContext(Dispatchers.IO) {
            try {
                val r = ChatRequest(request.model, project(request.messages),request.stream,request.temperature,request.tools)
                val responseBody = deepSeekService.streamChatCompletion(r)
                processStream(responseBody)
            } catch (e: Exception) {
                withContext(Dispatchers.Main) { removeLastAssistantMessage() }
                throw e
            }
        }
    }

    private fun updateCurrentAssistantMessage(content: String) {
        _chatMessages.value = _chatMessages.value.mapIndexed { index, msg ->
            if (index == _chatMessages.value.lastIndex && msg.role == "assistant")
                ChatMessage("assistant", content, uid = msg.uid)
            else
                msg
        }
    }

    private fun updateAssistantMessageWithUid(uid: String, content: String) {
        _chatMessages.value = _chatMessages.value.map { msg ->
            if (msg.uid == uid && msg.role == "assistant") {
                msg.copy(content = content)
            } else {
                msg
            }
        }
    }

    private fun removeLastAssistantMessage() {
        val currentMessages = _chatMessages.value.toMutableList()
        if (currentMessages.isNotEmpty() && currentMessages.last().role == "assistant") {
            currentMessages.removeAt(currentMessages.size - 1)
            _chatMessages.value = currentMessages
        }
    }
    private fun buildApiMessages(currentMessages: List<ChatMessage>): List<ChatMessage> {
        val apiMessages = mutableListOf<ChatMessage>()

        if (currentMessages.none { it.role == "system" }) {
            apiMessages.add(ChatMessage("system", getSystemPrompt(currentConfig.language)))
        }
        apiMessages.addAll(currentMessages)
        return apiMessages
    }

    fun clearError() {
        _errorMessage.value = null
    }

    suspend fun saveCurrentChat(title: String = ""): Long {
        val messages = _chatMessages.value
        return repository.saveCurrentChat(messages, title).also {
            _currentHistoryId.value = it
        }
    }

    suspend fun loadChatHistory(historyId: Long) {
        saveCurrentIfNeeded()
        repository.getHistoryById(historyId)?.let { history ->
            _chatMessages.value = history.messages
            _currentHistoryId.value = historyId
        }
    }

    suspend fun updateCurrentHistory() {
        _currentHistoryId.value?.let { id ->
            repository.getHistoryById(id)?.let { history ->
                val updatedHistory = history.copy(
                    messages = project(_chatMessages.value),
                    updatedAt = Date(),
                    messageCount = _chatMessages.value.size
                )
                repository.updateHistory(updatedHistory)
            }
        }
    }

    fun createNewChat() {
        viewModelScope.launch {
            saveCurrentIfNeeded()
            _title.value = ""
            _chatMessages.value =
                listOf(ChatMessage("system", getSystemPrompt(currentConfig.language)))
            _currentHistoryId.value = null
        }
    }


    private suspend fun saveCurrentIfNeeded() {
        val currentMessages = _chatMessages.value
        if (currentMessages.isNotEmpty() &&
            currentMessages.any { it.role == "user" || it.role == "assistant" }) {

            if (_currentHistoryId.value != null) {
                updateCurrentHistory()
            } else {
                saveCurrentChat()
            }
        }
    }

    fun sendMessage(userMessage: String) {
        if (userMessage.isBlank()) return

        viewModelScope.launch {
            _isLoading.value = true
            _errorMessage.value = null

            try {
                val updatedMessages = _chatMessages.value.toMutableList().apply {
                    add(ChatMessage("user", userMessage))
                }
                val apiMessages = buildApiMessages(updatedMessages)

                _chatMessages.value = apiMessages

                val request = ChatRequest(
                    messages = apiMessages,
                    stream = currentConfig.stream,
                    temperature = if (currentConfig.temperature != 0.7f) currentConfig.temperature else null,
                    tools = if (currentConfig.enableTools) toolManager.getAvailableTools(currentConfig) else null //toolManager.getAvailableTools() else null
                )

                if (currentConfig.stream) {
                    processStreamResponse(request)
                } else {
                    processNonStreamResponse(request)
                }
            } catch (e: Exception) {
                e.printStackTrace()
                _errorMessage.value = "fail to send with internal error: ${e.message}"
            } finally {
                _isLoading.value = false
            }
        }
    }

    private suspend fun processStream(responseBody: ResponseBody) {
        val source = responseBody.source()
        val buffer = okio.Buffer()
        val accumulatedContent = StringBuilder()
        var firstChunk = true
        var assistantMessageUid: String? = null // 保存 assistant 消息的 uid

        // 按index存储tool call片段
        val toolCallFragments = mutableMapOf<Int, MutableList<ToolCall>>()
        val toolCallIdMap = mutableMapOf<Int, String>()  // 存储每个index对应的ID

        while (!source.exhausted()) {
            val read = source.read(buffer, 8192)
            if (read == -1L) break

            while (true) {
                val line = buffer.readUtf8Line() ?: break
                if (!line.startsWith("data: ")) continue
                val data = line.substring(6)

                if (data == "[DONE]") {
                    // 关键修复：检查 accumulatedContent 是否为空
                    if (accumulatedContent.isNotEmpty() || toolCallFragments.isNotEmpty()) {
                        // 处理所有收集到的tool call片段
                        val completeToolCalls = buildCompleteToolCalls(toolCallFragments, toolCallIdMap)

                        // 找到现有的 assistant 消息（如果有的话）
                        val existingAssistant = _chatMessages.value.lastOrNull { it.role == "assistant" }

                        if (completeToolCalls.isNotEmpty()) {
                            // 创建包含工具调用的 assistant 消息
                            val finalAssistantMessage = ChatMessage(
                                role = "assistant",
                                content = accumulatedContent.toString(),
                                toolCalls = completeToolCalls,
                                uid = existingAssistant?.uid ?: ChatMessage("assistant", "").uid // 保持原有 uid
                            )

                            // 更新消息列表
                            val updatedMessages = _chatMessages.value.toMutableList().apply {
                                val last = lastOrNull()
                                if (last?.role == "assistant") {
                                    removeLastOrNull()
                                }
                                add(finalAssistantMessage)
                            }
                            _chatMessages.value = updatedMessages

                            // 处理工具调用结果
                            handleToolCalls(completeToolCalls)
                        } else if (accumulatedContent.isNotEmpty()) {
                            // 只有内容，没有工具调用
                            if (existingAssistant != null) {
                                // 更新现有的 assistant 消息
                                val updatedMessages = _chatMessages.value.map { msg ->
                                    if (msg.uid == existingAssistant.uid) {
                                        msg.copy(content = accumulatedContent.toString())
                                    } else {
                                        msg
                                    }
                                }
                                _chatMessages.value = updatedMessages
                            } else {
                                // 添加新的 assistant 消息
                                val finalAssistantMessage = ChatMessage(
                                    role = "assistant",
                                    content = accumulatedContent.toString()
                                )
                                _chatMessages.value += finalAssistantMessage
                            }
                        }
                    }
                    return
                }

                try {
                    val chunk = gson.fromJson(data, StreamChatResponse::class.java)
                    chunk.choices.firstOrNull()?.let { choice ->
                        // 处理内容
                        choice.delta.content?.takeIf { it.isNotEmpty() }?.let { txt ->
                            accumulatedContent.append(txt)

                            withContext(Dispatchers.Main) {
                                if (firstChunk) {
                                    if (accumulatedContent.isNotEmpty()) {
                                        val last = _chatMessages.value.lastOrNull()
                                        if (last?.role != "assistant") {
                                            // 创建新的 assistant 消息
                                            val newMessage = ChatMessage(
                                                "assistant",
                                                accumulatedContent.toString()
                                            )
                                            assistantMessageUid = newMessage.uid // 保存 uid

                                            _chatMessages.value += newMessage
                                        } else {
                                            // 已有 assistant，直接更新内容
                                            updateCurrentAssistantMessage(accumulatedContent.toString())
                                        }
                                        firstChunk = false
                                    }
                                } else {
                                    if (assistantMessageUid != null) {
                                        updateAssistantMessageWithUid(assistantMessageUid!!, accumulatedContent.toString())
                                    } else {
                                        updateCurrentAssistantMessage(accumulatedContent.toString())
                                    }
                                }
                                if (currentConfig.delay != 0) {
                                    kotlinx.coroutines.delay(
                                        (currentConfig.delay * random.nextDouble(0.9, 1.1)).toLong()
                                    )
                                }
                            }
                        }

                        // 处理工具调用片段
                        choice.delta.toolCalls?.let { toolCalls ->
                            toolCalls.forEach { toolCall ->
                                val index = toolCall.index ?: 0

                                // 如果是第一个chunk，保存ID
                                toolCall.id?.let { id ->
                                    toolCallIdMap[index] = id
                                }

                                // 保存tool call片段
                                if (!toolCallFragments.containsKey(index)) {
                                    toolCallFragments[index] = mutableListOf()
                                }
                                toolCallFragments[index]?.add(toolCall)

                                Log.d("NEJIWWKR",
                                    "ToolCall fragment - index: $index, " +
                                            "id: ${toolCall.id?.take(8)}, " +
                                            "name: ${toolCall.function?.name}, " +
                                            "args: '${toolCall.function?.arguments}'"
                                )

                                // 关键修复：如果有工具调用但没内容，也需要添加 assistant 消息
                                if (accumulatedContent.isEmpty() && firstChunk) {
                                    withContext(Dispatchers.Main) {
                                        val last = _chatMessages.value.lastOrNull()
                                        if (last?.role != "assistant") {
                                            // 添加一个空的 assistant 消息来承载工具调用
                                            _chatMessages.value += ChatMessage("assistant", "")
                                        }
                                        firstChunk = false
                                    }
                                }
                            }
                        }
                    }
                } catch (ignore: JsonSyntaxException) {
                    Log.e("NEJIWWKR", "JSON parse error: $data", ignore)
                }
            }
        }
    }

    private fun buildCompleteToolCalls(
        fragments: Map<Int, List<ToolCall>>,
        idMap: Map<Int, String>
    ): List<ToolCall> {
        val completeToolCalls = mutableListOf<ToolCall>()

        fragments.forEach { (index, toolCalls) ->
            if (toolCalls.isNotEmpty()) {
                val functionName = toolCalls.firstNotNullOfOrNull { it.function?.name } ?: ""

                val argumentsBuilder = StringBuilder()
                toolCalls.forEach { call ->
                    call.function?.arguments?.let { args ->
                        argumentsBuilder.append(args)
                    }
                }
                val arguments = argumentsBuilder.toString()

                val function = FunctionCall(
                    name = functionName,
                    arguments = arguments
                )

                completeToolCalls.add(
                    ToolCall(
                        id = idMap[index],
                        type = "function",
                        function = function,
                        index = index
                    )
                )
            }
        }

        return completeToolCalls
    }

    private suspend fun handleToolCalls(toolCalls: List<ToolCall>) {
        if (toolCalls.isNotEmpty()) {
            // 在执行工具调用前，先清理可能存在的空assistant消息
            val lastMessage = _chatMessages.value.lastOrNull()
            if (lastMessage?.role == "assistant" && lastMessage.content.isEmpty() && lastMessage.toolCalls.isNullOrEmpty()) {
                val cleanedMessages = _chatMessages.value.toMutableList().apply {
                    removeLastOrNull()
                }
                _chatMessages.value = cleanedMessages
            }

            executeToolCalls(toolCalls)
        }
    }

    private suspend fun processNonStreamResponse(request: ChatRequest) {
        val r = ChatRequest(request.model, project(request.messages),request.stream,request.temperature,request.tools)
        val response = deepSeekService.chatCompletion(r)

        response.choices.firstOrNull()?.message?.let { assistantMessage ->
            // 关键修复：检查是否有内容或工具调用
            if (assistantMessage.content.isEmpty() && assistantMessage.toolCalls.isNullOrEmpty()) {
                // 如果都是空的，不添加消息
                return@let
            }

            if (assistantMessage.toolCalls.isNullOrEmpty()) {
                val finalMessages = _chatMessages.value.toMutableList().apply {
                    add(assistantMessage)
                }
                _chatMessages.value = finalMessages
            } else {
                _toolCalls.value = assistantMessage.toolCalls

                // 确保content不为null
                val toolCallMessage = ChatMessage(
                    role = "assistant",
                    content = assistantMessage.content,
                    toolCalls = assistantMessage.toolCalls
                )

                val messagesWithToolCall = _chatMessages.value.toMutableList().apply {
                    add(toolCallMessage)
                }
                _chatMessages.value = messagesWithToolCall

                executeToolCalls(assistantMessage.toolCalls)
            }
        } ?: run {
            _errorMessage.value = "Empty Response"
        }

        _isLoading.value = false
    }

    private suspend fun executeToolCalls(toolCalls: List<ToolCall>) {
        for (toolCall in toolCalls) {
            toolCall.function?.let { functionCall ->
                val result = toolManager.executeToolCall(functionCall)

                val toolResultMessage = ChatMessage(
                    role = "tool",
                    content = result,
                    toolCallId = toolCall.id
                )

                val updatedMessages = _chatMessages.value.toMutableList().apply {
                    add(toolResultMessage)
                }
                _chatMessages.value = updatedMessages

                if (currentConfig.autoContinueAfterTool) {
                    sendMessageForToolResult()
                }
            }
        }
    }

    private suspend fun sendMessageForToolResult() {
        val request = ChatRequest(
            messages = _chatMessages.value,
            stream = currentConfig.stream,
            temperature = if (currentConfig.temperature != 0.7f) currentConfig.temperature else null,
            tools = if (currentConfig.enableTools) toolManager.getAvailableTools(currentConfig) else null
        )

        if (currentConfig.stream) {
            processStreamResponse(request)
        } else {
            processNonStreamResponse(request)
        }
    }

    fun deleteMessage(uid: String) {
        _chatMessages.value += ChatMessage("operation","delete,$uid")
    }

    fun modifyMessage(uid: String, content: String) {
        _chatMessages.value += ChatMessage("operation","modify,$uid,$content")
    }

    fun undoOperation(uid: String) {
        _chatMessages.value += ChatMessage("operation","undo,$uid")
    }

    fun uidToContent(uid: String): String {
        return _chatMessages.value.find { it.uid == uid }?.content ?: ""
    }
}