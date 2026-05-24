package com.nejiwwkr.chatwithdeepseek.fork.utils

import android.content.Context
import android.content.SharedPreferences
import com.google.gson.Gson
import com.nejiwwkr.chatwithdeepseek.fork.DEFAULT_ASSIST_NAME
import com.nejiwwkr.chatwithdeepseek.fork.DEFAULT_USER_NAME
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.AppConfig

class ConfigManager(private val context: Context) {
    private val sharedPreferences: SharedPreferences = context.getSharedPreferences("chat_config", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveConfig(config: AppConfig) {
        val json = gson.toJson(config)
        sharedPreferences.edit().putString("app_config", json).apply()
    }

    fun getConfig(): AppConfig {
        val json = sharedPreferences.getString("app_config", null)
        return if (json != null) {
            gson.fromJson(json, AppConfig::class.java)
        } else {
            AppConfig(
                assistantName = context.DEFAULT_ASSIST_NAME,
                userName = context.DEFAULT_USER_NAME
            )
        }
    }

    @Suppress("unused")
    fun clearConfig() {
        sharedPreferences.edit().clear().apply()
    }
}