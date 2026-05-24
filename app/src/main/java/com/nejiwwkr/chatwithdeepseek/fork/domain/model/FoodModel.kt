package com.nejiwwkr.chatwithdeepseek.fork.domain.model

data class Ingredient(
    val id: Int? = null,
    val name: String,
    val chineseName: String? = null,
    val category: String? = null,
    val flavorProfile: String? = null,
    val texture: String? = null,
    val nutritionalValue: String? = null,
    val seasonality: String? = null,
    val storageMethod: String? = null,
    val cookingMethods: String? = null,
    val pairings: String? = null,
    val tags: List<Tag> = emptyList(),
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class Recipe(
    val id: Int? = null,
    val title: String,
    val chineseTitle: String? = null,
    val description: String? = null,
    val cuisineType: String? = null,
    val difficulty: String? = null,
    val prepTime: Int? = null,
    val cookTime: Int? = null,
    val servings: Int? = null,
    val instructions: String,
    val tips: String? = null,
    val ingredients: List<RecipeIngredient> = emptyList(),
    val tags: List<Tag> = emptyList(),
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class Tag(
    val id: Int? = null,
    val name: String,
    val tagType: String? = null,
    val weight: Double? = null
)

data class RecipeIngredient(
    val id: Int? = null,
    val recipeId: Int,
    val ingredientId: Int,
    val quantity: String? = null,
    val unit: String? = null,
    val preparation: String? = null,
    val optional: Boolean = false,
    val ingredient: Ingredient? = null
)

data class IngredientSearchParams(
    val name: String? = null,
    val category: String? = null,
    val flavor: String? = null,
    val texture: String? = null,
    val seasonality: String? = null,
    val tags: List<String> = emptyList(),
    val limit: Int = 20,
    val offset: Int = 0
)

data class RecipeSearchParams(
    val title: String? = null,
    val ingredients: List<String> = emptyList(),
    val cuisineType: String? = null,
    val difficulty: String? = null,
    val maxTime: Int? = null,
    val tags: List<String> = emptyList(),
    val fuzzySearch: Boolean = true,
    val limit: Int = 20,
    val offset: Int = 0
)

data class FuzzyRecipeRequest(
    val description: String,
    val availableIngredients: List<String> = emptyList(),
    val cuisinePreference: String? = null,
    val maxCookingTime: Int? = null,
    val limit: Int = 10
)

data class CreateResponse(
    val id: Int
)

data class HealthResponse(
    val status: String
)