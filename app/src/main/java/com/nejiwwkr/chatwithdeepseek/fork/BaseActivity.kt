package com.nejiwwkr.chatwithdeepseek.fork

import android.content.Context
import androidx.appcompat.app.AppCompatActivity
import com.nejiwwkr.chatwithdeepseek.fork.utils.ConfigManager
import com.nejiwwkr.chatwithdeepseek.fork.utils.LanguageUtils

open class BaseActivity : AppCompatActivity() {
    override fun attachBaseContext(newBase: Context) {
        val configManager = ConfigManager(newBase)
        val config = configManager.getConfig()
        super.attachBaseContext(LanguageUtils.setAppLanguage(newBase, config.language))
    }

    protected fun updateLanguage() {
        val configManager = ConfigManager(this)
        val config = configManager.getConfig()
        val context = LanguageUtils.setAppLanguage(this, config.language)
        resources.updateConfiguration(context.resources.configuration, resources.displayMetrics)
    }
}