@file:Suppress("unused")

package com.nejiwwkr.chatwithdeepseek.fork.service

import com.nejiwwkr.chatwithdeepseek.fork.domain.model.CreateResponse
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.FuzzyRecipeRequest
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.HealthResponse
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.Ingredient
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.IngredientSearchParams
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.Recipe
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface RecipeApi {

    // 健康检查
    @GET("api/v1/health")
    suspend fun healthCheck(): Response<HealthResponse>

    // 食材相关接口
    @GET("api/v1/ingredients")
    suspend fun searchIngredients(
        @Query("name") name: String? = null,
        @Query("category") category: String? = null,
        @Query("flavor") flavor: String? = null,
        @Query("texture") texture: String? = null,
        @Query("seasonality") seasonality: String? = null,
        @Query("tags") tags: String? = null,
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): Response<List<Ingredient>>

    @POST("api/v1/ingredients")
    suspend fun createIngredient(@Body ingredient: Ingredient): Response<CreateResponse>

    @POST("api/v1/ingredients/search")
    suspend fun searchIngredientsByParams(@Body params: IngredientSearchParams): Response<List<Ingredient>>

    @POST("api/v1/ingredients/fulltext")
    suspend fun fullTextSearchIngredients(@Body request: Map<String, String>): Response<List<Ingredient>>

    @GET("api/v1/ingredients/{id}")
    suspend fun getIngredientById(@Path("id") id: Int): Response<Ingredient>

    // 食谱相关接口
    @GET("api/v1/recipes")
    suspend fun searchRecipes(
        @Query("title") title: String? = null,
        @Query("cuisine") cuisine: String? = null,
        @Query("difficulty") difficulty: String? = null,
        @Query("maxTime") maxTime: Int? = null,
        @Query("limit") limit: Int = 20,
        @Query("offset") offset: Int = 0
    ): Response<List<Recipe>>

    @POST("api/v1/recipes")
    suspend fun createRecipe(@Body recipe: Recipe): Response<CreateResponse>

    @POST("api/v1/recipes/fuzzy-search")
    suspend fun fuzzySearchRecipes(@Body request: FuzzyRecipeRequest): Response<List<Recipe>>

    @GET("api/v1/recipes/by-ingredient/{ingredientName}")
    suspend fun getRecipesByIngredient(@Path("ingredientName") ingredientName: String): Response<List<Recipe>>

    @POST("api/v1/recipes/recommend")
    suspend fun recommendRecipesByTags(@Body request: Map<String, List<String>>): Response<List<Recipe>>

    @GET("api/v1/recipes/{id}")
    suspend fun getRecipeById(@Path("id") id: Int): Response<Recipe>
}