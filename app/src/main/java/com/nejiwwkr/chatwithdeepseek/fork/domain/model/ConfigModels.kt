package com.nejiwwkr.chatwithdeepseek.fork.domain.model


data class AppConfig(
    val temperature: Float = 0.9f,
    val backend: String = "",
    val assistantName: String = "",
    val userName: String = "你",
    val language: String = "zh",
    val stream: Boolean = false,
    val delay: Int = 20,
    val disableAlert: Boolean = false,
    val autoContinueAfterTool: Boolean = true,
    val enableTools: Boolean = true,
    val theme: String = "default",
    val enableHeytap: Boolean = false,
)