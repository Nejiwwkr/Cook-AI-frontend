package com.nejiwwkr.chatwithdeepseek.fork

import android.annotation.SuppressLint
import android.app.Application
import com.nejiwwkr.chatwithdeepseek.fork.data.repository.AccountRepository
import com.nejiwwkr.chatwithdeepseek.fork.service.RetrofitClient
import com.nejiwwkr.chatwithdeepseek.fork.utils.SessionManager

class CookAIApplication: Application() {
    companion object {
        lateinit var sessionManager: SessionManager
        //正确的写法
        //Application Context 本身不会泄露，静态持有是安全的
        @SuppressLint("StaticFieldLeak")
        lateinit var accountRepository: AccountRepository
    }

    override fun onCreate() {
        super.onCreate()

        // 初始化 SessionManager
        sessionManager = SessionManager(this)

        // 初始化 RetrofitClient
        RetrofitClient.init(sessionManager)

        // 初始化 Repository
        val service = RetrofitClient.getInstance().accountService
        accountRepository = AccountRepository(
            service,
            sessionManager,
            this
        )
    }
}