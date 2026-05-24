package com.nejiwwkr.chatwithdeepseek.fork.service

import android.util.Log
import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.OkHttpClient
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.logging.HttpLoggingInterceptor
import java.io.IOException
import java.util.concurrent.TimeUnit

data class MessageContent(
    val type: String,
    val text: String? = null,
    @SerializedName("image_url") val imageUrl: Map<String, String>? = null
)

data class Message(
    val role: String,
    val content: List<MessageContent>
)

data class QwenRequest(
    val model: String = "qwen3-vl-plus",  // 使用通义千问视觉模型
    val messages: List<Message>
)

data class QwenChoice(
    val message: QwenMessage
)

data class QwenMessage(
    val role: String,
    val content: String
)

data class QwenResponse(
    val choices: List<QwenChoice>
)

val history = mutableListOf<String>()

class QwenApiService(private val jsonWebToken: String, private val backendUrl: String) {
    private val client: OkHttpClient
    private val gson = Gson()

    init {
        val logging = HttpLoggingInterceptor()
        logging.setLevel(HttpLoggingInterceptor.Level.BODY)

        client = OkHttpClient.Builder()
            .addInterceptor(logging)
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    suspend fun analyzeImage(
        base64Image: String,
        question: String,
        system: Boolean = false
    ): String {
        return withContext(Dispatchers.IO) {
            val requestBody = QwenRequest(
                messages = if (
                    system
                ) listOf(
                    Message(
                        role = "system",
                        content = listOf(
                            MessageContent(
                                type = "text",
                                // TODO translate prompt
                                text = """
                                    你是一个家庭烹饪助手。你的任务是根据用户提供的【图片】和【用户发言】，生成一条简短、清晰、可朗读的烹饪指令。

                                    【输出要求】
                                    1. 只输出一句话，不超过25个字。
                                    2. 内容必须是可执行的简单烹饪步骤，例如：
                                       - “鸡蛋打散，热油炒熟”
                                       - “番茄切块，和鸡蛋一起炒”
                                       - “把土豆去皮切块，煮15分钟”
                                    3. 不要添加解释、评价、安全提示或多余信息。
                                    4. 语气直接、口语化，适合被语音助手朗读。
                                    5. 如果图片或用户发言信息不足，仍然给出一个最合理的简单指令，不要询问问题。
                                    6. 输出格式为：【给用户的指令】|||【行为概述】
                                    
                                    【示例】
                                    用户图片：鸡蛋 + 番茄
                                    用户发言：“我想做晚饭”
                                    输出：“番茄切块，和鸡蛋一起炒熟|||做番茄炒鸡蛋”
                                    
                                    用户图片：生鸡腿
                                    用户发言：“怎么做简单”
                                    输出：“鸡腿抹盐，空气炸锅200度20分钟|||做生鸡腿”
                                    
                                    用户图片：只有一个苹果
                                    用户发言：“帮我”
                                    输出：“苹果削皮切块，加酸奶搅拌|||用户只有一个苹果”
                                    
                                """.trimIndent() .takeIf{
                                    history.isNotEmpty()
                                }.let {
                                    it + """
                                        【历史】
                                        ${history.joinToString("\n")}
                                    """.trimIndent()
                                }
                            )
                        )
                    ),
                    Message(
                        role = "user",
                        content = listOf(
                            MessageContent(
                                type = "image_url",
                                imageUrl = mapOf("url" to "data:image/jpeg;base64,$base64Image")
                            ),
                            MessageContent(
                                type = "text",
                                text = question + "只输出一句话，不超过50个字。"
                            )
                        )
                    )
                ) else listOf(
                    Message(
                        role = "user",
                        content = listOf(
                            MessageContent(
                                type = "image_url",
                                imageUrl = mapOf("url" to "data:image/jpeg;base64,$base64Image")
                            ),
                            MessageContent(
                                type = "text",
                                text = question
                            )
                        )
                    )
                )
            )

            val request = okhttp3.Request.Builder()
                .url(if (backendUrl.endsWith("/")) "${backendUrl}api/user/proxy/qwen/chat" else "${backendUrl}/api/user/proxy/qwen/chat")
                .addHeader("Authorization", "Bearer $jsonWebToken")
//                .url("https://dashscope.aliyuncs.com/compatible-mode/v1/chat/completions/")
//                .addHeader("Authorization", "Bearer sk-0cd6358684c54ab3a5f4e731e7f6a425")
                .addHeader("Content-Type", "application/json")
                .post(
                    gson.toJson(requestBody)
                        .toRequestBody("application/json".toMediaTypeOrNull())
                )
                .build()

            try {
                val response = client.newCall(request).execute()
                if (!response.isSuccessful) {
                    throw IOException("API请求失败: ${response.code}")
                }

                val responseBody = response.body?.string()
                val qwenResponse = gson.fromJson(responseBody, QwenResponse::class.java)

                if (system && qwenResponse.choices.firstOrNull()?.message?.content?.contains("|||") == true) {
                    val raw = qwenResponse.choices.firstOrNull()?.message?.content?.split("|||")
                    history.add(raw?.get(1) ?: "")

                    Log.i("TEST", "analyzeImage: $raw")

                    return@withContext raw?.get(0)
                        ?: throw IOException("API响应格式错误")
                } else {
                    return@withContext qwenResponse.choices.firstOrNull()?.message?.content
                        ?: throw IOException("API响应格式错误")
                }
            } catch (e: Exception) {
                throw IOException("API调用失败: ${e.message}", e)
            }
        }
    }
}