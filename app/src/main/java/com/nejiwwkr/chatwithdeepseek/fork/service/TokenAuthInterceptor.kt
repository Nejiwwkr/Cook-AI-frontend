package com.nejiwwkr.chatwithdeepseek.fork.service

import android.util.Log
import com.nejiwwkr.chatwithdeepseek.fork.utils.SessionManager
import okhttp3.Interceptor
import okhttp3.Response
import okhttp3.internal.notifyAll
import java.io.IOException
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Token 刷新拦截器
 * 
 * 功能：
 * 1. 拦截 401 响应
 * 2. 使用 refresh_token 自动刷新 access_token
 * 3. 重试失败的请求
 */
class TokenAuthInterceptor(
    private val sessionManager: SessionManager,
    private val accountService: AccountService
) : Interceptor {

    @Suppress("PrivatePropertyName")
    private val TAG = "TokenAuthInterceptor"
    
    // 防止并发刷新，使用 AtomicBoolean 保证线程安全
    private val isRefreshing = AtomicBoolean(false)
    
    // 等待刷新的请求队列
    private val waitingRequests = mutableListOf<Pair<okhttp3.Request, (String?) -> Unit>>()
    
    override fun intercept(chain: Interceptor.Chain): Response {
        val originalRequest = chain.request()

        // 如果已经有 Authorization 头，直接放行
//        if (originalRequest.header("Authorization") != null) {
//            return chain.proceed(originalRequest)
//        }

        // 如果是登录、注册或刷新 token 的请求，直接放行
        if (shouldBypassAuthentication(originalRequest)) {
            return chain.proceed(originalRequest)
        }
        
        // 添加 access token 到请求头
        val accessToken = sessionManager.getAccessToken()
        val requestWithToken = if (!accessToken.isNullOrEmpty()) {
            originalRequest.newBuilder()
                .addHeader("Authorization", "Bearer $accessToken")
                .build()
        } else {
            originalRequest
        }
        
        try {
            val response = chain.proceed(requestWithToken)
            
            // 如果返回 401，尝试刷新 token
            if (response.code == 401) {
                response.close() // 关闭旧响应
                
                Log.d(TAG, "检测到 401 错误，尝试刷新 token")
                
                val newToken = synchronized(this) {
                    refreshTokenIfNeeded()
                }

                if (newToken != null) {
                    Log.d(TAG, "Token 刷新成功，重试请求")
                    // 使用新 token 重试请求
                    val newRequest = originalRequest.newBuilder()
                        .removeHeader("Authorization")
                        .addHeader("Authorization", "Bearer $newToken")
                        .build()
                    return chain.proceed(newRequest)
                } else {
                    Log.w(TAG, "Token 刷新失败，清除登录状态")
                    // 刷新失败，清除登录状态
                    sessionManager.clearSession()
                    throw IOException("认证失败：Token 无效且无法刷新")
                }
            }
            
            return response
        } catch (e: Exception) {
            Log.e(TAG, "请求处理异常：${e.message}")
            throw e
        }
    }
    
    /**
     * 判断是否应该绕过认证（登录、注册、刷新 token 等接口）
     */
    private fun shouldBypassAuthentication(request: okhttp3.Request): Boolean {
        val path = request.url.encodedPath
        return path.contains("login") || 
               path.contains("register") || 
               path.contains("refresh")
    }
    
    /**
     * 检查并刷新 token（同步方式，避免并发刷新）
     */
    private fun refreshTokenIfNeeded(): String? {
        // 如果正在刷新，等待刷新完成
        if (isRefreshing.get()) {
            Log.d(TAG, "Token 正在刷新中，等待完成...")
            synchronized(waitingRequests) {
                try {
                    @Suppress("PLATFORM_CLASS_MAPPED_TO_KOTLIN")
                    (this as Object).wait(5000) // 最多等待 5 秒
                } catch (e: InterruptedException) {
                    Thread.currentThread().interrupt()
                    return null
                }
            }
            return sessionManager.getAccessToken()
        }
        
        // 检查 token 是否已过期（可选，根据时间戳判断）
        if (!sessionManager.isTokenExpired()) {
            // token 未过期，但服务器返回 401，可能是其他原因
            // 仍然尝试刷新
            Log.d(TAG, "Token 未过期但收到 401，仍尝试刷新")
        } else {
            Log.d(TAG, "Token 已过期，执行刷新操作")
        }
        
        isRefreshing.set(true)
        
        try {
            val refreshToken = sessionManager.getRefreshToken()
            if (refreshToken.isNullOrEmpty()) {
                Log.e(TAG, "Refresh token 为空，无法刷新")
                return null
            }
            
            // 同步执行刷新请求
            val response = accountService.refreshToken("Bearer $refreshToken").execute()
            
            if (response.isSuccessful && response.body() != null) {
                val apiResponse = response.body()!!
                if (apiResponse.code == 200 && apiResponse.data != null) {
                    val newAccessToken = apiResponse.data.accessToken
                    val newRefreshToken = apiResponse.data.refreshToken
                    
                    // 保存新的 tokens
                    sessionManager.updateTokens(newAccessToken, newRefreshToken)
                    
                    Log.i(TAG, "Token 刷新成功")
                    
                    // 通知等待的请求
                    synchronized(waitingRequests) {
                        isRefreshing.set(false)
                        (this as Any).notifyAll()
                        
                        // 回调通知等待的请求
                        waitingRequests.forEach { it.second(newAccessToken) }
                        waitingRequests.clear()
                    }
                    
                    return newAccessToken
                } else {
                    Log.e(TAG, "Token 刷新失败：${apiResponse.message}")
                    handleRefreshFailure()
                    return null
                }
            } else {
                Log.e(TAG, "Token 刷新请求失败：HTTP ${response.code()}")
                handleRefreshFailure()
                return null
            }
        } catch (e: Exception) {
            Log.e(TAG, "Token 刷新异常：${e.message}")
            handleRefreshFailure()
            return null
        } finally {
            isRefreshing.set(false)
        }
    }
    
    /**
     * 处理刷新失败
     */
    private fun handleRefreshFailure() {
        synchronized(waitingRequests) {
            isRefreshing.set(false)
            (this as Any).notifyAll()
            
            // 通知所有等待的请求刷新失败
            waitingRequests.forEach { it.second(null) }
            waitingRequests.clear()
        }
    }
}
