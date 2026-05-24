@file:Suppress("unused", "MemberVisibilityCanBePrivate")

package com.nejiwwkr.chatwithdeepseek.fork.service

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.CreateResponse
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.FuzzyRecipeRequest
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.HealthResponse
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.Ingredient
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.IngredientSearchParams
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.Recipe
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.RecipeSearchParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.cancel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

sealed class ApiResult<out T> {
    data class Success<out T>(val data: T) : ApiResult<T>()
    data class Error(val message: String, val code: Int? = null) : ApiResult<Nothing>()
    data object Loading : ApiResult<Nothing>()
}

class IngredientRecipeService(
    private val context: Context,
    private val baseUrl: String
) {
    private var apiService: RecipeApi? = null
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())

    init {
        initializeRetrofit()
    }

    private fun initializeRetrofit() {
        // 创建日志拦截器
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        // 创建 OkHttpClient
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(loggingInterceptor)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .addHeader("Content-Type", "application/json")
                    .addHeader("Accept", "application/json")
                    .build()
                chain.proceed(request)
            }
            .build()

        // 创建 Retrofit 实例
        val retrofit = Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

        apiService = retrofit.create(RecipeApi::class.java)
    }

    /**
     * 检查网络连接
     */
    fun isNetworkAvailable(): Boolean {
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = connectivityManager.activeNetwork ?: return false
        val capabilities = connectivityManager.getNetworkCapabilities(network) ?: return false

        return when {
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) -> true
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) -> true
            capabilities.hasTransport(NetworkCapabilities.TRANSPORT_ETHERNET) -> true
            else -> false
        }
    }

    /**
     * 通用 API 调用包装器
     */
    private suspend fun <T> safeApiCall(
        apiCall: suspend () -> Response<T>
    ): ApiResult<T> {
        return try {
            // 检查网络连接
            if (!isNetworkAvailable()) {
                return ApiResult.Error("网络不可用，请检查网络连接")
            }

            val response = apiCall()

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    ApiResult.Success(body)
                } else {
                    ApiResult.Error("响应体为空")
                }
            } else {
                val errorMessage = response.errorBody()?.string() ?: "未知错误"
                ApiResult.Error("请求失败: $errorMessage", response.code())
            }
        } catch (e: Exception) {
            e.printStackTrace()
            ApiResult.Error("网络请求异常: ${e.message ?: "未知错误"}")
        }
    }

    // ========== 健康检查 ==========
    suspend fun checkHealth(): ApiResult<HealthResponse> {
        return safeApiCall { apiService!!.healthCheck() }
    }

    // ========== 食材相关操作 ==========
    /**
     * 搜索食材
     */
    suspend fun searchIngredients(params: IngredientSearchParams): ApiResult<List<Ingredient>> {
        return safeApiCall { apiService!!.searchIngredientsByParams(params) }
    }

    /**
     * 获取食材详情
     */
    suspend fun getIngredientDetail(id: Int): ApiResult<Ingredient> {
        return safeApiCall { apiService!!.getIngredientById(id) }
    }

    /**
     * 创建食材
     */
    suspend fun createIngredient(ingredient: Ingredient): ApiResult<CreateResponse> {
        return safeApiCall { apiService!!.createIngredient(ingredient) }
    }

    /**
     * 全文搜索食材
     */
    suspend fun fullTextSearchIngredients(query: String): ApiResult<List<Ingredient>> {
        val request = mapOf("query" to query)
        return safeApiCall { apiService!!.fullTextSearchIngredients(request) }
    }

    /**
     * 搜索食谱
     */
    suspend fun searchRecipes(params: RecipeSearchParams): ApiResult<List<Recipe>> {
        return safeApiCall {
            apiService!!.searchRecipes(
                title = params.title,
                cuisine = params.cuisineType,
                difficulty = params.difficulty,
                maxTime = params.maxTime,
                limit = params.limit,
                offset = params.offset
            )
        }
    }

    /**
     * 获取食谱详情
     */
    suspend fun getRecipeDetail(id: Int): ApiResult<Recipe> {
        return safeApiCall { apiService!!.getRecipeById(id) }
    }

    /**
     * 创建食谱
     */
    suspend fun createRecipe(recipe: Recipe): ApiResult<CreateResponse> {
        return safeApiCall { apiService!!.createRecipe(recipe) }
    }

    /**
     * 模糊搜索食谱（核心功能）
     */
    suspend fun fuzzySearchRecipes(request: FuzzyRecipeRequest): ApiResult<List<Recipe>> {
        return safeApiCall { apiService!!.fuzzySearchRecipes(request) }
    }

    /**
     * 根据食材获取食谱
     */
    suspend fun getRecipesByIngredient(ingredientName: String): ApiResult<List<Recipe>> {
        return safeApiCall { apiService!!.getRecipesByIngredient(ingredientName) }
    }

    /**
     * 根据标签推荐食谱
     */
    suspend fun recommendRecipesByTags(tags: List<String>): ApiResult<List<Recipe>> {
        val request = mapOf("tags" to tags)
        return safeApiCall { apiService!!.recommendRecipesByTags(request) }
    }

    /**
     * 简单的食材智能推荐
     * 基于用户已有的食材推荐可做的食谱
     */
    fun smartRecipeRecommendation(
        availableIngredients: List<String>,
        maxCookingTime: Int? = null,
        cuisinePreference: String? = null,
        limit: Int = 10
    ): Flow<ApiResult<List<Recipe>>> = flow {
        emit(ApiResult.Loading)

        try {
            // 使用 coroutineScope 来创建 async 任务
            val results = coroutineScope {
                availableIngredients.map { ingredient ->
                    async {
                        getRecipesByIngredient(ingredient)
                    }
                }.awaitAll()
            }

            // 合并所有食谱，按匹配度排序
            val allRecipes = results
                .filterIsInstance<ApiResult.Success<List<Recipe>>>()
                .flatMap { it.data }
                .distinctBy { it.id }

            // 过滤条件
            val filteredRecipes = allRecipes.filter { recipe ->
                // 烹饪时间过滤
                val totalTime = (recipe.prepTime ?: 0) + (recipe.cookTime ?: 0)
                val timeOk = maxCookingTime == null || totalTime <= maxCookingTime

                // 菜系过滤
                val cuisineOk = cuisinePreference == null ||
                        recipe.cuisineType?.equals(cuisinePreference, ignoreCase = true) == true

                timeOk && cuisineOk
            }.take(limit)

            emit(ApiResult.Success(filteredRecipes))
        } catch (e: Exception) {
            emit(ApiResult.Error("智能推荐失败: ${e.message ?: "未知错误"}"))
        }
    }.flowOn(Dispatchers.IO)

    /**
     * 更新服务器地址
     */
    fun updateBaseUrl() {
        initializeRetrofit()
    }

    /**
     * 清理资源
     */
    fun cleanup() {
        coroutineScope.cancel()
    }
}