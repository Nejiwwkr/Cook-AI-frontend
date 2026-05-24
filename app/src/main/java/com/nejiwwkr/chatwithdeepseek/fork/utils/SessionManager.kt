package com.nejiwwkr.chatwithdeepseek.fork.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.User

class SessionManager(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("user_session", Context.MODE_PRIVATE)
    private val gson = Gson()

    companion object {
        private const val KEY_USER = "user"
        private const val KEY_ACCESS_TOKEN = "access_token"
        private const val KEY_REFRESH_TOKEN = "refresh_token"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_LAST_LOGIN_NICKNAME = "last_login_nickname"
        private const val KEY_LAST_LOGIN_PASSWORD = "last_login_password"
        private const val KEY_LOGIN_TIMESTAMP = "login_timestamp"
    }

    // 保存登录状态
    fun saveLoginSession(user: User, accessToken: String, refreshToken: String, password: String) {
        val editor = prefs.edit()
        editor.putString(KEY_USER, gson.toJson(user))
        editor.putString(KEY_ACCESS_TOKEN, accessToken)
        editor.putString(KEY_REFRESH_TOKEN, refreshToken)
        editor.putBoolean(KEY_IS_LOGGED_IN, true)
        editor.putString(KEY_LAST_LOGIN_NICKNAME, user.nickname)
        editor.putString(KEY_LAST_LOGIN_PASSWORD, password) // 保存密码用于自动登录
        editor.putLong(KEY_LOGIN_TIMESTAMP, System.currentTimeMillis())
        editor.apply()
    }

    // 更新用户信息
    fun updateUser(user: User) {
        prefs.edit().putString(KEY_USER, gson.toJson(user)).apply()
    }

    // 更新 Token
    fun updateTokens(accessToken: String, refreshToken: String) {
        prefs.edit()
            .putString(KEY_ACCESS_TOKEN, accessToken)
            .putString(KEY_REFRESH_TOKEN, refreshToken)
            .putLong(KEY_LOGIN_TIMESTAMP, System.currentTimeMillis())
            .apply()
    }

    // 获取当前用户
    fun getCurrentUser(): User? {
        val userJson = prefs.getString(KEY_USER, null) ?: return null
        return try {
            gson.fromJson(userJson, User::class.java)
        } catch (e: Exception) {
            null
        }
    }

    // 获取 Access Token
    fun getAccessToken(): String? = prefs.getString(KEY_ACCESS_TOKEN, null)

    // 获取 Refresh Token
    fun getRefreshToken(): String? = prefs.getString(KEY_REFRESH_TOKEN, null)

    // 获取上次登录的昵称
    fun getLastLoginNickname(): String? = prefs.getString(KEY_LAST_LOGIN_NICKNAME, null)

    // 获取上次登录的密码
    fun getLastLoginPassword(): String? = prefs.getString(KEY_LAST_LOGIN_PASSWORD, null)

    // 检查是否已登录
    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    // 检查 Token 是否过期（可选，根据实际需求）
    fun isTokenExpired(): Boolean {
        val loginTime = prefs.getLong(KEY_LOGIN_TIMESTAMP, 0)
        val currentTime = System.currentTimeMillis()
        // 假设 token 有效期是 1 小时（3600 秒）
        return (currentTime - loginTime) > 3600 * 1000
    }

    // 清除登录状态（登出）
    fun clearSession() {
        prefs.edit().clear().apply()
    }
}