package com.nejiwwkr.chatwithdeepseek.fork.utils

import android.content.Context
import com.nejiwwkr.chatwithdeepseek.fork.service.IngredientRecipeService

class ServiceManager(private val context: Context) {
    private var currentBackendUrl: String = ""
    private var _recipeService: IngredientRecipeService? = null

    val recipeService: IngredientRecipeService
        get() {
            val backendUrl = ConfigManager(context).getConfig().backend

            if (backendUrl.isBlank()) {
                throw IllegalArgumentException("Backend URL is not configured")
            }

            if (backendUrl != currentBackendUrl || _recipeService == null) {
                _recipeService = IngredientRecipeService(context, backendUrl)
                currentBackendUrl = backendUrl
            }

            return _recipeService!!
        }
}