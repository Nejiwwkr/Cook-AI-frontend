package com.nejiwwkr.chatwithdeepseek.fork.utils

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.gson.Gson
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.User
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * SessionManager 仪器测试
 * 测试 SharedPreferences 相关的登录会话管理功能
 */
@RunWith(AndroidJUnit4::class)
class SessionManagerInstrumentedTest {

    private lateinit var sessionManager: SessionManager
    private lateinit var context: Context
    private val gson = Gson()

    private val testUser = User(
        uid = 123,
        nickname = "测试用户",
        email = "test@example.com",
        phone = "1234567890",
        avatar = "https://example.com/avatar.jpg",
        bio = "这是一个测试用户",
        experience = 100,
        level = 5,
        status = 1,
        createdAt = "2024-01-01T00:00:00Z"
    )

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        sessionManager = SessionManager(context)
        // 清理之前的测试数据
        sessionManager.clearSession()
    }

    @After
    fun tearDown() {
        // 清理测试数据
        sessionManager.clearSession()
    }

    @Test
    fun testSaveLoginSession() {
        // Given: 用户登录信息
        val accessToken = "test_access_token_123"
        val refreshToken = "test_refresh_token_456"
        val password = "test_password"

        // When: 保存登录会话
        sessionManager.saveLoginSession(testUser, accessToken, refreshToken, password)

        // Then: 验证登录状态
        assertTrue(sessionManager.isLoggedIn())
        assertEquals(testUser, sessionManager.getCurrentUser())
        assertEquals(accessToken, sessionManager.getAccessToken())
        assertEquals(refreshToken, sessionManager.getRefreshToken())
    }

    @Test
    fun testGetLastLoginCredentials() {
        // Given: 已保存的登录信息
        val password = "my_secure_password"
        sessionManager.saveLoginSession(testUser, "access", "refresh", password)

        // When: 获取上次登录的凭证
        val lastNickname = sessionManager.getLastLoginNickname()
        val lastPassword = sessionManager.getLastLoginPassword()

        // Then: 验证凭证正确性
        assertEquals(testUser.nickname, lastNickname)
        assertEquals(password, lastPassword)
    }

    @Test
    fun testUpdateUser() {
        // Given: 已登录的用户
        sessionManager.saveLoginSession(testUser, "access", "refresh", "password")

        // When: 更新用户信息
        val updatedUser = testUser.copy(nickname = "新昵称", bio = "新的个人简介")
        sessionManager.updateUser(updatedUser)

        // Then: 验证用户信息已更新
        assertEquals(updatedUser, sessionManager.getCurrentUser())
        assertEquals("新昵称", sessionManager.getCurrentUser()?.nickname)
    }

    @Test
    fun testUpdateTokens() {
        // Given: 已保存的 Token
        sessionManager.saveLoginSession(testUser, "old_access", "old_refresh", "password")

        // When: 更新 Token
        val newAccessToken = "new_access_token_xyz"
        val newRefreshToken = "new_refresh_token_abc"
        sessionManager.updateTokens(newAccessToken, newRefreshToken)

        // Then: 验证 Token 已更新
        assertEquals(newAccessToken, sessionManager.getAccessToken())
        assertEquals(newRefreshToken, sessionManager.getRefreshToken())
    }

    @Test
    fun testClearSession() {
        // Given: 已登录状态
        sessionManager.saveLoginSession(testUser, "access", "refresh", "password")
        assertTrue(sessionManager.isLoggedIn())

        // When: 清除会话
        sessionManager.clearSession()

        // Then: 验证已登出
        assertFalse(sessionManager.isLoggedIn())
        assertNull(sessionManager.getCurrentUser())
        assertNull(sessionManager.getAccessToken())
        assertNull(sessionManager.getRefreshToken())
        assertNull(sessionManager.getLastLoginNickname())
        assertNull(sessionManager.getLastLoginPassword())
    }

    @Test
    fun testIsLoggedIn_falseWhenNotLoggedIn() {
        // Given: 未登录状态
        sessionManager.clearSession()

        // Then: 应该返回 false
        assertFalse(sessionManager.isLoggedIn())
    }

    @Test
    fun testGetCurrentUser_nullWhenNotLoggedIn() {
        // Given: 未登录状态
        sessionManager.clearSession()

        // Then: 应该返回 null
        assertNull(sessionManager.getCurrentUser())
    }

    @Test
    fun testMultipleSaveOperations() {
        // Given: 多次保存不同的用户
        val user1 = testUser.copy(uid = 1, nickname = "用户 1")
        val user2 = testUser.copy(uid = 2, nickname = "用户 2")

        sessionManager.saveLoginSession(user1, "token1", "refresh1", "pass1")
        sessionManager.saveLoginSession(user2, "token2", "refresh2", "pass2")

        // Then: 应该只保留最后一次登录的信息
        assertEquals(user2.nickname, sessionManager.getCurrentUser()?.nickname)
        assertEquals("token2", sessionManager.getAccessToken())
        assertEquals("pass2", sessionManager.getLastLoginPassword())
    }

    @Test
    fun testLoginTimestamp() {
        // Given: 登录时间戳
        val beforeLoginTime = System.currentTimeMillis()

        // When: 保存登录会话
        sessionManager.saveLoginSession(testUser, "access", "refresh", "password")
        val afterLoginTime = System.currentTimeMillis()

        // Then: 登录时间戳应该在合理范围内
        // 注意：由于 SessionManager 没有公开获取 login timestamp 的方法，
        // 这里通过 isTokenExpired 间接验证
        assertFalse(sessionManager.isTokenExpired())
    }
}
