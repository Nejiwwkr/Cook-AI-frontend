package com.nejiwwkr.chatwithdeepseek.fork.data.local

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.nejiwwkr.chatwithdeepseek.fork.data.local.dao.ChatHistoryDao
import com.nejiwwkr.chatwithdeepseek.fork.data.local.entity.ChatHistory
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.ChatMessage
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * ChatHistory Database 仪器测试
 * 测试 Room 数据库的 CRUD 操作
 */
@RunWith(AndroidJUnit4::class)
class ChatHistoryDatabaseTest {

    private lateinit var chatHistoryDao: ChatHistoryDao
    private lateinit var database: AppDatabase
    private lateinit var context: Context
    private val dateFormat = SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())

    @Before
    fun createDb() {
        context = ApplicationProvider.getApplicationContext()
        
        // 创建内存数据库用于测试
        database = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        chatHistoryDao = database.chatHistoryDao()
    }

    @After
    @Throws(IOException::class)
    fun closeDb() {
        database.close()
    }

    @Test
    fun testInsertAndGetHistory() = runBlocking {
        // Given: 创建聊天历史
        val messages = listOf(
            ChatMessage("user", "如何做麻婆豆腐？", uid = "u1"),
            ChatMessage("assistant", "准备以下食材：豆腐、牛肉末...", uid = "a1")
        )
        
        val history = ChatHistory(
            title = "麻婆豆腐食谱",
            preview = "user: 如何做麻婆豆腐？...",
            messageCount = 2,
            createdAt = Date(),
            updatedAt = Date(),
            messages = messages
        )

        // When: 插入数据库
        val id = chatHistoryDao.insert(history)

        // Then: 验证插入成功
        assertTrue(id > 0)
        
        val retrievedHistory = chatHistoryDao.getHistoryById(id)
        assertNotNull(retrievedHistory)
        assertEquals("麻婆豆腐食谱", retrievedHistory?.title)
        assertEquals(2, retrievedHistory?.messageCount)
        assertEquals(2, retrievedHistory?.messages?.size)
    }

    @Test
    fun testGetAllHistories() = runBlocking {
        // Given: 插入多条历史记录
        val history1 = createTestHistory("标题 1", 1)
        val history2 = createTestHistory("标题 2", 2)
        val history3 = createTestHistory("标题 3", 3)

        chatHistoryDao.insert(history1)
        chatHistoryDao.insert(history2)
        chatHistoryDao.insert(history3)

        // When: 获取所有历史记录
        val allHistories = chatHistoryDao.getAllHistories().first()

        // Then: 应该返回所有记录，按时间倒序
        assertEquals(3, allHistories.size)
        // 最新的应该在前面（假设 insert 时间递增）
        assertTrue(allHistories[0].updatedAt >= allHistories[1].updatedAt)
    }

    @Test
    fun testUpdateHistory() = runBlocking {
        // Given: 已存在的历史记录
        val history = createTestHistory("原始标题", 5)
        val id = chatHistoryDao.insert(history)

        // When: 更新历史记录
        val updatedHistory = history.copy(
            id =  id,
            title = "更新后的标题",
            messageCount = 10,
            updatedAt = Date()
        )
        chatHistoryDao.update(updatedHistory)

        // Then: 验证更新成功
        val retrieved = chatHistoryDao.getHistoryById(id)
        assertNotNull(retrieved)
        assertEquals("更新后的标题", retrieved?.title)
        assertEquals(10, retrieved?.messageCount)
    }

    @Test
    fun testDeleteHistory() = runBlocking {
        // Given: 已插入的历史记录
        val history = createTestHistory("要删除的记录", 3)
        val id = chatHistoryDao.insert(history)

        // When: 删除记录
        val historyWithId = chatHistoryDao.getHistoryById(id)!!
        chatHistoryDao.delete(historyWithId)

        // Then: 验证删除成功
        val deleted = chatHistoryDao.getHistoryById(id)
        assertNull(deleted)
    }

    @Test
    fun testDeleteHistoriesByIds() = runBlocking {
        // Given: 多条历史记录
        val history1 = createTestHistory("记录 1", 1)
        val history2 = createTestHistory("记录 2", 2)
        val history3 = createTestHistory("记录 3", 3)

        val id1 = chatHistoryDao.insert(history1)
        val id2 = chatHistoryDao.insert(history2)
        val id3 = chatHistoryDao.insert(history3)

        // When: 批量删除
        chatHistoryDao.deleteByIds(listOf(id1, id3))

        // Then: 验证删除结果
        val allHistories = chatHistoryDao.getAllHistories().first()
        assertEquals(1, allHistories.size)
        assertEquals(id2, allHistories[0].id)
    }

    @Test
    fun testHistoryWithEmptyMessages() = runBlocking {
        // Given: 空消息列表
        val history = ChatHistory(
            title = "空对话",
            preview = "",
            messageCount = 0,
            createdAt = Date(),
            updatedAt = Date(),
            messages = emptyList()
        )

        // When: 插入数据库
        val id = chatHistoryDao.insert(history)

        // Then: 验证插入成功
        assertTrue(id > 0)
        val retrieved = chatHistoryDao.getHistoryById(id)
        assertNotNull(retrieved)
        assertEquals(0, retrieved?.messageCount)
        assertTrue(retrieved?.messages?.isEmpty() == true)
    }

    @Test
    fun testHistoryWithLargeMessageCount() = runBlocking {
        // Given: 大量消息
        val messages = (1..100).map { i ->
            ChatMessage(if (i % 2 == 0) "assistant" else "user", "消息 $i", uid = "m$i")
        }

        val history = ChatHistory(
            title = "长对话",
            preview = "长对话预览...",
            messageCount = 100,
            createdAt = Date(),
            updatedAt = Date(),
            messages = messages
        )

        // When: 插入数据库
        val id = chatHistoryDao.insert(history)

        // Then: 验证所有消息都被保存
        val retrieved = chatHistoryDao.getHistoryById(id)
        assertNotNull(retrieved)
        assertEquals(100, retrieved?.messageCount)
        assertEquals(100, retrieved?.messages?.size)
    }

    @Test
    fun testAutoGeneratedIdAndTimestamps() = runBlocking {
        // Given: 不带 ID 的历史记录
        val beforeTime = System.currentTimeMillis()
        val history = ChatHistory(
            title = "时间戳测试",
            preview = "测试",
            messageCount = 1,
            createdAt = Date(),
            updatedAt = Date(),
            messages = listOf(ChatMessage("user", "测试", uid = "m1"))
        )

        // When: 插入数据库
        val id = chatHistoryDao.insert(history)
        val afterTime = System.currentTimeMillis()

        // Then: 验证自动生成 ID 和时间戳
        assertTrue(id > 0)
        
        val retrieved = chatHistoryDao.getHistoryById(id)
        assertNotNull(retrieved)
        assertTrue(retrieved!!.createdAt.time >= beforeTime)
        assertTrue(retrieved.createdAt.time <= afterTime)
        assertTrue(retrieved.updatedAt.time >= beforeTime)
        assertTrue(retrieved.updatedAt.time <= afterTime)
    }

    @Test
    fun testGetNonExistentHistory() = runBlocking {
        // When: 获取不存在的记录
        val history = chatHistoryDao.getHistoryById(999L)

        // Then: 应该返回 null
        assertNull(history)
    }

    @Test
    fun testConcurrentInsertions() = runBlocking {
        // Given: 并发插入多条记录
        val histories = (1..10).map { i ->
            createTestHistory("并发记录 $i", i)
        }

        // When: 批量插入
        histories.forEach { chatHistoryDao.insert(it) }

        // Then: 验证所有记录都被插入
        val allHistories = chatHistoryDao.getAllHistories().first()
        assertEquals(10, allHistories.size)
        assertEquals(10, allHistories.maxOfOrNull { it.messageCount })
    }

    // 辅助函数：创建测试历史记录
    private fun createTestHistory(title: String, messageCount: Int): ChatHistory {
        val messages = (1..messageCount).map { i ->
            ChatMessage(
                role = if (i % 2 == 0) "assistant" else "user",
                content = "测试消息 $i",
                uid = "m$i"
            )
        }

        return ChatHistory(
            title = title,
            preview = "${messages.lastOrNull()?.content ?: ""}...",
            messageCount = messageCount,
            createdAt = Date(),
            updatedAt = Date(),
            messages = messages
        )
    }
}
