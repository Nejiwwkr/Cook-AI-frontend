package com.nejiwwkr.chatwithdeepseek.fork.service

import android.util.Log
import com.nejiwwkr.chatwithdeepseek.fork.utils.SessionManager
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

class RetrofitClient private constructor() {
    private lateinit var tokenAuthInterceptor: TokenAuthInterceptor
    
    companion object {
        private const val BASE_URL = "https://knightly-soloistic-xzavier.ngrok-free.dev/"
        private var instance: RetrofitClient? = null
        private lateinit var sessionManager: SessionManager

        fun getInstance(): RetrofitClient {
            if (instance == null) {
                instance = RetrofitClient()
            }
            return instance!!
        }

        fun init(sessionManager: SessionManager) {
            this.sessionManager = sessionManager
            // 先创建 instance
            getInstance()
            // 先初始化 tokenAuthInterceptor，再使用它构建其他组件
            instance!!.tokenAuthInterceptor = TokenAuthInterceptor(sessionManager, RetrofitClient().run { 
                // 创建一个临时实例来获取 AccountService（避免循环依赖）
                val tempLoggingInterceptor = HttpLoggingInterceptor().apply {
                    level = HttpLoggingInterceptor.Level.BODY
                }
                val tempOkHttpClient = OkHttpClient.Builder()
                    .addInterceptor(tempLoggingInterceptor)
                    .connectTimeout(30, TimeUnit.SECONDS)
                    .readTimeout(30, TimeUnit.SECONDS)
                    .writeTimeout(30, TimeUnit.SECONDS)
                    .build()
                val tempRetrofit = Retrofit.Builder()
                    .baseUrl(BASE_URL)
                    .client(tempOkHttpClient)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build()
                tempRetrofit.create(AccountService::class.java)
            })
        }
    }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .addInterceptor(tokenAuthInterceptor) // 使用新的 token 刷新拦截器
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    private val retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    val accountService: AccountService by lazy {
        retrofit.create(AccountService::class.java)
    }
}