package com.nejiwwkr.chatwithdeepseek.fork.domain.model

import com.fasterxml.jackson.annotation.JsonIgnore
import com.fasterxml.jackson.annotation.JsonInclude
import com.google.gson.annotations.SerializedName
import java.util.UUID

data class ChatRequest(
    val model: String = "qwen3-8b-977173591aeb",
    val messages: List<ChatMessage>,
    val stream: Boolean = false,
    val temperature: Float? = null,
    val tools: List<Tool>? = null
)

data class Tool(
    val type: String = "function",
    val function: ToolFunction
)

data class ToolFunction(
    val name: String,
    val description: String,
    val parameters: Parameters
)

data class Parameters(
    val type: String = "object",
    val properties: Map<String, PropertyDetail>,
    val required: List<String> = emptyList()
)

@JsonInclude(JsonInclude.Include.NON_NULL)
data class PropertyDetail(
    val type: String,
    val description: String,
    @SerializedName("enum") val enumCandidates: List<String>? = null,
    val items: PropertyDetail? = null
)


data class StreamChatResponse(
    val choices: List<StreamChoice>,
    val created: Long? = null
)

data class StreamChoice(
    val delta: StreamDelta,
    @SerializedName("finish_reason") val finishReason: String?,
    val index: Int? = null
)

data class StreamDelta(
    val role: String? = null,
    val content: String? = null,
    @SerializedName("tool_calls") val toolCalls: List<ToolCall>? = null
)

data class ChatResponse(
    val choices: List<Choice>,
    val usage: Usage? = null
)

data class Choice(
    val message: ChatMessage,
    @SerializedName("finish_reason") val finishReason: String? = null
)

data class ToolCall(
    val id: String? = null,
    val type: String? = "function",
    val function: FunctionCall? = null,
    val index: Int? = null
)

data class FunctionCall(
    val name: String? = null,
    val arguments: String? = null
)

data class Usage(
    @SerializedName("prompt_tokens") val promptTokens: Int,
    @SerializedName("completion_tokens") val completionTokens: Int,
    @SerializedName("total_tokens") val totalTokens: Int
)


data class ChatMessage(
    val role: String,
    val content: String,
    @SerializedName("tool_calls") val toolCalls: List<ToolCall>? = null,
    @SerializedName("tool_call_id") val toolCallId: String? = null,
    @JsonIgnore val uid: String = UUID.randomUUID().toString()
)

data class BalanceResponse(
    @SerializedName("balance") val balance: Double,
    @SerializedName("currency") val currency: String = "CNY"
)