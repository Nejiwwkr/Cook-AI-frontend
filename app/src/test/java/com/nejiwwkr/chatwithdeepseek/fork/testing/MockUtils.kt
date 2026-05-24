package com.nejiwwkr.chatwithdeepseek.fork.testing

import com.nejiwwkr.chatwithdeepseek.fork.data.local.dao.ChatHistoryDao
import com.nejiwwkr.chatwithdeepseek.fork.service.AccountService
import okhttp3.OkHttpClient
import org.mockito.Mockito.atLeastOnce
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.reset
import org.mockito.Mockito.spy
import org.mockito.Mockito.times
import org.mockito.Mockito.verify
import org.mockito.Mockito.`when`
import org.mockito.Mockito.withSettings
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/**
 * Mock 工具类
 * 用于创建各种 Mock 对象和测试辅助功能
 */
object MockUtils {

    /**
     * 创建 Mock 的 AccountService
     */
    fun createMockAccountService(): AccountService {
        return mock(AccountService::class.java)
    }

    /**
     * 创建 Mock 的 ChatHistoryDao
     */
    fun createMockChatHistoryDao(): ChatHistoryDao {
        return mock(ChatHistoryDao::class.java)
    }

    /**
     * 创建测试用的 OkHttpClient
     */
    fun createTestOkHttpClient(
        connectTimeout: Long = 5,
        readTimeout: Long = 10,
        writeTimeout: Long = 10
    ): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(connectTimeout, TimeUnit.SECONDS)
            .readTimeout(readTimeout, TimeUnit.SECONDS)
            .writeTimeout(writeTimeout, TimeUnit.SECONDS)
            .build()
    }

    /**
     * 创建 Mock 的 Retrofit Builder
     */
    fun createMockRetrofitBuilder(): Retrofit.Builder {
        return Retrofit.Builder()
            .baseUrl("http://localhost:8080/")
            .client(createTestOkHttpClient())
    }

    /**
     * 验证方法调用次数
     */
    inline fun <reified T> verifyInvocationCount(mock: T, times: Int, noinline block: T.() -> Unit) {
        verify(mock, times(times)).run(block)
    }

    /**
     * 验证方法从未被调用
     */
    inline fun <reified T> verifyNeverCalled(mock: T, noinline block: T.() -> Unit) {
        verify(mock, never()).run(block)
    }

    /**
     * 验证方法至少调用一次
     */
    inline fun <reified T> verifyAtLeastOnce(mock: T, noinline block: T.() -> Unit) {
        verify(mock, atLeastOnce()).run(block)
    }

    /**
     * 重置 Mock 对象
     */
    fun resetMocks(vararg mocks: Any) {
        reset(*mocks)
    }

    /**
     * 创建带有默认行为的 Mock
     */
    inline fun <reified T> createNiceMock(): T {
        return mock(T::class.java, withSettings().lenient())
    }

    /**
     * 创建 Spy（部分 Mock）
     */
    inline fun <reified T> createSpy(): T {
        return spy(T::class.java)
    }

    /**
     * 创建 Spy（基于实例）
     */
    inline fun <reified T> createSpy(instance: T): T {
        return spy(instance)
    }

    /**
     * 为 Mock 对象设置默认返回值
     */
    inline fun <reified T, R> whenever(mock: T, call: T.() -> R): OngoingStubbing<R> {
        return `when`(mock.run(call))
    }

    /**
     * 断言辅助：在指定时间内等待条件满足
     */
    fun awaitCondition(
        timeoutMillis: Long = 3000,
        pollIntervalMillis: Long = 100,
        condition: () -> Boolean
    ) {
        val startTime = System.currentTimeMillis()
        while (!condition()) {
            if (System.currentTimeMillis() - startTime > timeoutMillis) {
                throw AssertionError("条件在 $timeoutMillis ms 内未满足")
            }
            Thread.sleep(pollIntervalMillis)
        }
    }

    /**
     * 创建测试异常
     */
    fun createTestException(message: String = "Test Exception"): Exception {
        return Exception(message)
    }

    /**
     * 创建运行时测试异常
     */
    fun createTestRuntimeException(message: String = "Test RuntimeException"): RuntimeException {
        return RuntimeException(message)
    }

    /**
     * 验证代码块抛出异常
     */
    inline fun assertThrows(
        exceptionClass: Class<out Throwable>,
        message: String? = null,
        block: () -> Unit
    ) {
        try {
            block()
            throw AssertionError("期望抛出 ${exceptionClass.simpleName}，但未抛出")
        } catch (e: Throwable) {
            if (!exceptionClass.isInstance(e)) {
                throw AssertionError("期望抛出 ${exceptionClass.simpleName}，但抛出了 ${e.javaClass.simpleName}", e)
            }
            if (message != null && e.message != message) {
                throw AssertionError("期望异常消息为 '$message'，但实际为 '${e.message}'")
            }
        }
    }

    /**
     * 忽略特定类型的异常（用于测试中不关心某些异常的场景）
     */
    inline fun ignoreExceptions(block: () -> Unit): Result<Unit> {
        return runCatching {
            block()
        }.onFailure {
            // 忽略异常
        }
    }

    /**
     * 捕获异常并执行回调
     */
    inline fun <reified T : Throwable> catchException(
        exceptionClass: Class<T>,
        block: () -> Unit,
        onException: (T) -> Unit
    ) {
        try {
            block()
        } catch (e: Throwable) {
            if (exceptionClass.isInstance(e)) {
                @Suppress("UNCHECKED_CAST")
                onException(e as T)
            } else {
                throw e
            }
        }
    }

    /**
     * 重试执行直到成功或达到最大重试次数
     */
    inline fun <T> retryUntilSuccess(
        maxRetries: Int = 3,
        delayMillis: Long = 100,
        block: () -> T
    ): T {
        var lastException: Throwable? = null
        repeat(maxRetries) { attempt ->
            try {
                return block()
            } catch (e: Throwable) {
                lastException = e
                if (attempt < maxRetries - 1) {
                    Thread.sleep(delayMillis)
                }
            }
        }
        throw lastException ?: IllegalStateException("未知错误")
    }

    /**
     * 测量代码执行时间
     */
    inline fun measureExecutionTime(block: () -> Unit): Long {
        val startTime = System.nanoTime()
        block()
        val endTime = System.nanoTime()
        return TimeUnit.NANOSECONDS.toMillis(endTime - startTime)
    }

    /**
     * 验证执行时间在指定范围内
     */
    inline fun assertExecutionTimeInRange(
        minMillis: Long,
        maxMillis: Long,
        block: () -> Unit
    ) {
        val executionTime = measureExecutionTime(block)
        if (executionTime < minMillis || executionTime > maxMillis) {
            throw AssertionError(
                "执行时间 ${executionTime}ms 不在范围 [$minMillis, $maxMillis] 内"
            )
        }
    }

    /**
     * 验证执行时间不超过最大值
     */
    inline fun assertExecutionTimeNotExceed(
        maxMillis: Long,
        block: () -> Unit
    ) {
        val executionTime = measureExecutionTime(block)
        if (executionTime > maxMillis) {
            throw AssertionError(
                "执行时间 ${executionTime}ms 超过最大限制 $maxMillis ms"
            )
        }
    }
}

// Mockito OngoingStubbing 类型别名（需要 Mockito 库支持）
// 如果项目未引入 Mockito，可以注释掉相关函数
typealias OngoingStubbing<T> = org.mockito.stubbing.OngoingStubbing<T>
