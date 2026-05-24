package com.nejiwwkr.chatwithdeepseek.fork.domain.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * AppConfig 配置模型测试
 */
class AppConfigTest {

    @Test
    fun `test AppConfig default values`() {
        // When: 创建默认配置
        val config = AppConfig()

        // Then: 验证默认值
        assertEquals(0.9f, config.temperature, 0.01f)
        assertEquals("", config.backend)
        assertEquals("", config.assistantName)
        assertEquals("你", config.userName)
        assertEquals("zh", config.language)
        assertEquals(false, config.stream)
        assertEquals(20, config.delay)
        assertEquals(false, config.disableAlert)
        assertEquals(true, config.autoContinueAfterTool)
        assertEquals(true, config.enableTools)
        assertEquals("default", config.theme)
    }

    @Test
    fun `test AppConfig with custom values`() {
        // When: 创建自定义配置
        val config = AppConfig(
            temperature = 0.5f,
            backend = "custom-backend",
            assistantName = "小爱",
            userName = "用户",
            language = "en",
            stream = true,
            delay = 30,
            disableAlert = true,
            autoContinueAfterTool = false,
            enableTools = false,
            theme = "dark"
        )

        // Then: 验证自定义值
        assertEquals(0.5f, config.temperature, 0.01f)
        assertEquals("custom-backend", config.backend)
        assertEquals("小爱", config.assistantName)
        assertEquals("用户", config.userName)
        assertEquals("en", config.language)
        assertEquals(true, config.stream)
        assertEquals(30, config.delay)
        assertEquals(true, config.disableAlert)
        assertEquals(false, config.autoContinueAfterTool)
        assertEquals(false, config.enableTools)
        assertEquals("dark", config.theme)
    }

    @Test
    fun `test AppConfig copy functionality`() {
        // Given: 原始配置
        val originalConfig = AppConfig(temperature = 0.9f, language = "zh")

        // When: 复制并修改部分属性
        val modifiedConfig = originalConfig.copy(temperature = 0.7f, language = "en")

        // Then: 验证修改的属性和保持不变的属性
        assertEquals(0.7f, modifiedConfig.temperature, 0.01f)
        assertEquals("en", modifiedConfig.language)
        assertEquals("你", modifiedConfig.userName) // 保持不变
        assertEquals(false, modifiedConfig.stream) // 保持不变
    }

    @Test
    fun `test AppConfig data class equality`() {
        // Given: 两个相同的配置
        val config1 = AppConfig(temperature = 0.8f, language = "ja")
        val config2 = AppConfig(temperature = 0.8f, language = "ja")

        // Then: 应该相等
        assertTrue(config1 == config2)
        assertEquals(config1.hashCode(), config2.hashCode())
    }

    @Test
    fun `test AppConfig inequality`() {
        // Given: 两个不同的配置
        val config1 = AppConfig(temperature = 0.8f)
        val config2 = AppConfig(temperature = 0.9f)

        // Then: 不应该相等
        assertFalse(config1 == config2)
        assertFalse(config1.hashCode() == config2.hashCode())
    }
}
