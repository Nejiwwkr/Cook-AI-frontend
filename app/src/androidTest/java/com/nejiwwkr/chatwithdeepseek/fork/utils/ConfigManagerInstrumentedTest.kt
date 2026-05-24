package com.nejiwwkr.chatwithdeepseek.fork.utils

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nejiwwkr.chatwithdeepseek.fork.DEFAULT_USER_NAME
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.AppConfig
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * ConfigManager 仪器测试
 * 测试 SharedPreferences 相关的配置管理功能
 */
@RunWith(AndroidJUnit4::class)
class ConfigManagerInstrumentedTest {

    private lateinit var configManager: ConfigManager
    private lateinit var context: Context

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        configManager = ConfigManager(context)
        // 清理之前的测试数据
        configManager.clearConfig()
    }

    @After
    fun tearDown() {
        // 清理测试数据
        configManager.clearConfig()
    }

    @Test
    fun testSaveAndGetConfig() {
        // Given: 自定义配置
        val config = AppConfig(
            temperature = 0.7f,
            backend = "custom-backend",
            assistantName = "小爱同学",
            userName = "主人",
            language = "en",
            stream = true,
            delay = 30,
            disableAlert = true,
            autoContinueAfterTool = false,
            enableTools = false,
            theme = "dark"
        )

        // When: 保存配置
        configManager.saveConfig(config)

        // Then: 获取的配置应该与保存的一致
        val retrievedConfig = configManager.getConfig()
        assertEquals(config.temperature, retrievedConfig.temperature, 0.01f)
        assertEquals(config.backend, retrievedConfig.backend)
        assertEquals(config.assistantName, retrievedConfig.assistantName)
        assertEquals(config.userName, retrievedConfig.userName)
        assertEquals(config.language, retrievedConfig.language)
        assertEquals(config.stream, retrievedConfig.stream)
        assertEquals(config.delay, retrievedConfig.delay)
        assertEquals(config.disableAlert, retrievedConfig.disableAlert)
        assertEquals(config.autoContinueAfterTool, retrievedConfig.autoContinueAfterTool)
        assertEquals(config.enableTools, retrievedConfig.enableTools)
        assertEquals(config.theme, retrievedConfig.theme)
    }

    @Test
    fun testGetDefaultConfigWhenNotSaved() {
        // Given: 未保存任何配置
        configManager.clearConfig()

        // When: 获取配置
        val config = configManager.getConfig()

        // Then: 应该返回默认配置
        assertEquals(0.9f, config.temperature, 0.01f)
        assertEquals("", config.backend)
        assertEquals("CookAI", config.assistantName)
        assertEquals(context.DEFAULT_USER_NAME, config.userName)
        assertEquals("zh", config.language)
        assertEquals(false, config.stream)
        assertEquals(20, config.delay)
        assertEquals(false, config.disableAlert)
        assertEquals(true, config.autoContinueAfterTool)
        assertEquals(true, config.enableTools)
        assertEquals("default", config.theme)
    }

    @Test
    fun testUpdateConfig() {
        // Given: 已保存的配置
        val initialConfig = AppConfig(temperature = 0.5f, language = "ja")
        configManager.saveConfig(initialConfig)

        // When: 更新配置
        val updatedConfig = AppConfig(temperature = 0.8f, language = "ko", theme = "light")
        configManager.saveConfig(updatedConfig)

        // Then: 应该获取到更新后的配置
        val retrievedConfig = configManager.getConfig()
        assertEquals(0.8f, retrievedConfig.temperature, 0.01f)
        assertEquals("ko", retrievedConfig.language)
        assertEquals("light", retrievedConfig.theme)
    }

    @Test
    fun testClearConfig() {
        // Given: 已保存的配置
        val config = AppConfig(temperature = 0.6f, backend = "test")
        configManager.saveConfig(config)

        // When: 清除配置
        configManager.clearConfig()

        // Then: 再次获取配置时应该返回默认值
        val retrievedConfig = configManager.getConfig()
        assertEquals(0.9f, retrievedConfig.temperature, 0.01f)
        assertEquals("", retrievedConfig.backend)
    }

    @Test
    fun testConfigPersistence() {
        // Given: 保存配置
        val config = AppConfig(
            assistantName = "持久化测试",
            userName = "测试用户",
            theme = "custom"
        )
        configManager.saveConfig(config)

        // When: 创建新的 ConfigManager 实例（模拟应用重启）
        val newConfigManager = ConfigManager(context)

        // Then: 配置应该仍然存在
        val retrievedConfig = newConfigManager.getConfig()
        assertEquals("持久化测试", retrievedConfig.assistantName)
        assertEquals("测试用户", retrievedConfig.userName)
        assertEquals("custom", retrievedConfig.theme)
    }

    @Test
    fun testMultipleSaveOperations() {
        // Given: 多次保存不同配置
        val config1 = AppConfig(temperature = 0.3f, language = "zh")
        val config2 = AppConfig(temperature = 0.5f, language = "en")
        val config3 = AppConfig(temperature = 0.7f, language = "ja")

        configManager.saveConfig(config1)
        configManager.saveConfig(config2)
        configManager.saveConfig(config3)

        // Then: 应该只保留最后一次保存的配置
        val retrievedConfig = configManager.getConfig()
        assertEquals(0.7f, retrievedConfig.temperature, 0.01f)
        assertEquals("ja", retrievedConfig.language)
    }

    @Test
    fun testPartialConfigUpdate() {
        // Given: 完整配置
        val fullConfig = AppConfig(
            temperature = 0.5f,
            assistantName = "原始名称",
            userName = "原始用户",
            theme = "original"
        )
        configManager.saveConfig(fullConfig)

        // When: 只更新部分字段
        val partialUpdate = AppConfig(
            temperature = 0.8f,
            assistantName = "新名称"
            // 其他字段使用默认值
        )
        configManager.saveConfig(partialUpdate)

        // Then: 所有字段都应该被替换为新配置的值
        val retrievedConfig = configManager.getConfig()
        assertEquals(0.8f, retrievedConfig.temperature, 0.01f)
        assertEquals("新名称", retrievedConfig.assistantName)
        assertEquals("你", retrievedConfig.userName) // 默认值
        assertEquals("default", retrievedConfig.theme) // 默认值
    }
}
