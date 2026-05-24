package com.nejiwwkr.chatwithdeepseek.fork

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test, which will execute on an Android device.
 *
 * See [documentation](https://developer.android.com/training/testing/instrumented-tests).
 */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.nejiwwkr.chatwithdeepseek.fork", appContext.packageName)
    }

    @Test
    fun testContextNotNull() {
        // 验证测试上下文不为空
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        assertNotNull(context)
    }
}