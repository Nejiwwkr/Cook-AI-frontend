package com.nejiwwkr.chatwithdeepseek.fork.service

import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ChatRequest
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ChatResponse
import okhttp3.OkHttpClient
import okhttp3.ResponseBody
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Streaming
import java.util.concurrent.TimeUnit

interface DeepSeekService {
    @POST("api/user/proxy/deepseek/chat")
//    @POST("chat/completions")
    suspend fun chatCompletion(@Body request: ChatRequest): ChatResponse

    @Streaming
    @POST("api/user/proxy/deepseek/chat")
//    @POST("chat/completions")
    suspend fun streamChatCompletion(@Body request: ChatRequest): ResponseBody

    companion object {
        fun create(jsonWebToken: String, backendUrl: String): DeepSeekService {
            val client = OkHttpClient.Builder()
                .readTimeout(0, TimeUnit.SECONDS)
                .connectTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .addInterceptor { chain ->
                    val request = chain.request().newBuilder()
                        .addHeader("Authorization", "Bearer $jsonWebToken")
//                        .addHeader("Authorization", "Bearer sk-0cd6358684c54ab3a5f4e731e7f6a425")
                        .addHeader("Content-Type", "application/json")
                        .addHeader("Accept", "text/event-stream")
                        .build()
                    val response = chain.proceed(request)
                    response.newBuilder()
                        .body(response.body)
                        .build()
                }
                .build()

            return Retrofit.Builder()
                .baseUrl(backendUrl)
//                .baseUrl("https://dashscope.aliyuncs.com/compatible-mode/v1/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(DeepSeekService::class.java)
        }
    }
}
