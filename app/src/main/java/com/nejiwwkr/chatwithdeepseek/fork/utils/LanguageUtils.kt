package com.nejiwwkr.chatwithdeepseek.fork.utils

import android.content.Context
import android.content.res.Configuration
import java.util.Locale

object LanguageUtils {
    val map = { languageCode: String ->
        when (languageCode) {
            "zh" -> Locale.CHINESE
            "en" -> Locale.ENGLISH
            "ja" -> Locale.JAPANESE
            "es" -> Locale.forLanguageTag("es-ES")
            "fr" -> Locale.FRANCE
            "ar" -> Locale.forLanguageTag("ar")
            "ru" -> Locale.forLanguageTag("ru")
            "ko" -> Locale.KOREAN
            else -> Locale.getDefault()
        }
    }
    fun setAppLanguage(context: Context, languageCode: String): Context {
        val locale = map(languageCode)
        val resources = context.resources
        val configuration = Configuration(resources.configuration)

        configuration.setLocale(locale)
        return context.createConfigurationContext(configuration)
    }

    fun getCurrentLanguage(context: Context): Locale {
        val config = context.resources.configuration
        return map(config.locales[0].language)
    }
}