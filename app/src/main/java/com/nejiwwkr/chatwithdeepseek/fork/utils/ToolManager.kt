package com.nejiwwkr.chatwithdeepseek.fork.utils

import android.app.AlertDialog
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.annotation.StringRes
import com.google.gson.Gson
import com.google.gson.GsonBuilder
import com.nejiwwkr.chatwithdeepseek.fork.R
import com.nejiwwkr.chatwithdeepseek.fork.TOOL_ERROR_CALL
import com.nejiwwkr.chatwithdeepseek.fork.TOOL_SUCCESS_ALERTDIALOG_SELECTED
import com.nejiwwkr.chatwithdeepseek.fork.TOOL_SUCCESS_CURRENT_TIME
import com.nejiwwkr.chatwithdeepseek.fork.TOOL_SUCCESS_RANDOM
import com.nejiwwkr.chatwithdeepseek.fork.TOOL_SUCCESS_TOAST_SHOWED
import com.nejiwwkr.chatwithdeepseek.fork.TOOL_UNKNOWN_CALL
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.AppConfig
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.FunctionCall
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.FuzzyRecipeRequest
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.IParameters
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.IPropertyDetail
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.IToolFunction
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.IngredientSearchParams
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.RecipeSearchParams
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.Tool
import com.nejiwwkr.chatwithdeepseek.fork.domain.model.toToolFunction
import com.nejiwwkr.chatwithdeepseek.fork.service.ApiResult
import com.nejiwwkr.chatwithdeepseek.fork.service.IngredientRecipeService
import com.nejiwwkr.chatwithdeepseek.fork.ui.activity.MainActivity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import kotlin.coroutines.resume
import kotlin.random.Random


class ToolManager(private val context: MainActivity) {
    private val serviceManager = ServiceManager(context)

    // 提供只读属性
    private val recipeService: IngredientRecipeService
        get() = serviceManager.recipeService

    private val gson: Gson = GsonBuilder()
        .setPrettyPrinting()        // 格式化输出
        .serializeNulls()           // 序列化 null 值
        .disableHtmlEscaping()      // 禁用 HTML 转义
        .create()
    suspend fun executeToolCall(functionCall: FunctionCall): String {
        return try {
            when (functionCall.name) {
                // 原有的工具函数
                "get_current_time" -> getCurrentTime()
                "show_toast" -> showToast(functionCall.arguments ?: "")
                "show_alertdialog" -> showAlertDialog(functionCall.arguments ?: "")
                "generate_random" -> generateRandom(functionCall.arguments ?: "")

                // 新的食谱相关工具函数
                "search_ingredients" -> searchIngredients(functionCall.arguments ?: "")
                "search_recipes" -> searchRecipes(functionCall.arguments ?: "")
                "get_recipes_by_ingredient" -> getRecipesByIngredient(functionCall.arguments ?: "")
                "fuzzy_search_recipes" -> fuzzySearchRecipes(functionCall.arguments ?: "")
                "smart_recipe_recommendation" -> smartRecipeRecommendation(functionCall.arguments ?: "")
                "get_recipe_detail" -> getRecipeDetail(functionCall.arguments ?: "")
                "get_ingredient_detail" -> getIngredientDetail(functionCall.arguments ?: "")
                "go_for_preparation" -> goForPreparation(functionCall.arguments ?: "")

                "get_sports_data" -> getSport(functionCall.arguments ?: "")
                "get_weight_data" -> getWeight(functionCall.arguments ?: "")
                "get_strength_trainings" -> getStrength(functionCall.arguments ?: "")

                else -> context.TOOL_UNKNOWN_CALL.format(functionCall.name)
            }
        } catch (e: Exception) {
            context.TOOL_ERROR_CALL.format(e.message)
        }
    }

    private fun getCurrentTime(): String {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss EEEE", LanguageUtils.getCurrentLanguage(context))
        return context.TOOL_SUCCESS_CURRENT_TIME.format(dateFormat.format(Date()))
    }

    /**
     * This might be confusing, but just see ```ChatAdapter``` , I'm sure that you'll understand it. - Nejiwwkr
     * @see com.nejiwwkr.chatwithdeepseek.fork.ui.adapter.ChatAdapter
     */
    private fun goForPreparation(arguments: String): String = "[INTENT ${context.photoUrl}]$arguments[/INTENT]"

    private suspend fun showToast(arguments: String): String {
        return try {
            val json = JSONObject(arguments)
            val toastMessage = json.getString("message")
            val length = json.getString("length")

            withContext(Dispatchers.Main) {
                Toast.makeText(context, toastMessage, if (length == "short") Toast.LENGTH_SHORT else Toast.LENGTH_LONG).show()
            }

            context.TOOL_SUCCESS_TOAST_SHOWED.format(toastMessage)
        } catch (e: Exception) {
            context.TOOL_ERROR_CALL.format(e.message)
        }
    }

    //TODO Localization
    private suspend fun getWeight(arguments: String): String {
        return try {
            val json = JSONObject(arguments)
            val days = json.getInt("days")

            // 使用 suspendCancellableCoroutine 等待异步结果
            val result = suspendCancellableCoroutine<String> { continuation ->
                getWeightData(days,
                    { weightData ->
                        // 使用 Handler 切换到主线程恢复
                        Handler(Looper.getMainLooper()).post {
                            continuation.resume(gson.toJson(weightData))
                        }
                    },
                    { errorCode ->
                        Handler(Looper.getMainLooper()).post {
                            continuation.resume(context.TOOL_ERROR_CALL.format("获取体重数据失败: $errorCode"))
                        }
                    }
                )
            }
            result
        } catch (e: Exception) {
            context.TOOL_ERROR_CALL.format(e.message)
        }
    }

    private suspend fun getSport(arguments: String): String {
        return try {
            val json = JSONObject(arguments)
            val days = json.getInt("days")

            // 使用 suspendCancellableCoroutine 等待异步结果
            val result = suspendCancellableCoroutine<String> { continuation ->
                getSportRecords(days,
                    { weightData ->
                        // 使用 Handler 切换到主线程恢复
                        Handler(Looper.getMainLooper()).post {
                            continuation.resume(gson.toJson(weightData))
                        }
                    },
                    { errorCode ->
                        Handler(Looper.getMainLooper()).post {
                            continuation.resume(context.TOOL_ERROR_CALL.format("获取体重数据失败: $errorCode"))
                        }
                    }
                )
            }
            result
        } catch (e: Exception) {
            context.TOOL_ERROR_CALL.format(e.message)
        }
    }

    private suspend fun getStrength(arguments: String): String {
        return try {
            val json = JSONObject(arguments)
            val days = json.getInt("days")

            // 使用 suspendCancellableCoroutine 等待异步结果
            val result = suspendCancellableCoroutine<String> { continuation ->
                getStrengthTrainings(days,
                    { weightData ->
                        // 使用 Handler 切换到主线程恢复
                        Handler(Looper.getMainLooper()).post {
                            continuation.resume(gson.toJson(weightData))
                        }
                    },
                    { errorCode ->
                        Handler(Looper.getMainLooper()).post {
                            continuation.resume(context.TOOL_ERROR_CALL.format("获取体重数据失败: $errorCode"))
                        }
                    }
                )
            }
            result
        } catch (e: Exception) {
            context.TOOL_ERROR_CALL.format(e.message)
        }
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    private suspend fun showAlertDialog(arguments: String): String {
        return try {
            val json = JSONObject(arguments)
            val title = json.getString("title")
            val message = json.getString("message")

            // 使用 optString 避免字段缺失时报错
            val positive = json.optString("positive", "")
            val negative = json.optString("negative", "")
            val neutral = json.optString("neutral", "")

            val result = withContext(Dispatchers.Main) {
                suspendCancellableCoroutine { continuation ->
                    val dialog = AlertDialog.Builder(context)
                        .setTitle(title)
                        .setMessage(message.replace("\\n","\n"))
                        .setCancelable((positive.isNotEmpty() || negative.isNotEmpty() || neutral.isNotEmpty()))

                    if (neutral.isNotEmpty()) {
                        dialog.setNeutralButton(neutral) { _, _ ->
                            continuation.resume(neutral){}
                        }
                    }

                    if (positive.isNotEmpty()) {
                        dialog.setPositiveButton(positive) { _, _ ->
                            continuation.resume(positive){}
                        }
                    }

                    if (negative.isNotEmpty()) {
                        dialog.setNegativeButton(negative) { _, _ ->
                            continuation.resume(negative){}
                        }
                    }

                    dialog.show()

                    continuation.invokeOnCancellation {
                        dialog.create().dismiss()
                    }
                }
            }

            context.TOOL_SUCCESS_ALERTDIALOG_SELECTED.format(result)
        } catch (e: Exception) {
            context.TOOL_ERROR_CALL.format(e.message)
        }
    }

    private fun generateRandom(arguments: String): String {
        return try {
            val json = JSONObject(arguments)
            val min = json.getDouble("min")
            val max = json.getDouble("max")
            val count = json.optInt("count",1)
            val kind = json.optString("kind","double")

            var res = "["
            for (i in 1..count) {
                res += if (kind == "double") "%.4f".format(Random.nextDouble() * (max - min) + min) else (Random.nextInt((max-min+1).toInt()) + min).toString()
                res += ", "
            }
            res = res.removeSuffix(", ")
            res += "]"
            context.TOOL_SUCCESS_RANDOM.format(res)
        } catch (e: Exception) {
            context.TOOL_ERROR_CALL.format(e.message)
        }
    }


    private suspend fun searchIngredients(arguments: String): String {
        return try {
            val json = JSONObject(arguments)
            val params = IngredientSearchParams(
                name = json.optString("name", ""),
                category = json.optString("category", ""),
                flavor = json.optString("flavor", ""),
                texture = json.optString("texture", ""),
                seasonality = json.optString("seasonality", ""),
                tags = json.optString("tags", "").split(",").map { it.trim() },
                limit = json.optInt("limit", 20)
            )

            when (val result = recipeService.searchIngredients(params)) {
                is ApiResult.Success -> {
                    val ingredients = result.data
                    if (ingredients.isEmpty()) {
                        "未找到符合条件的食材"
                    } else {
                        buildString {
                            append("找到 ${ingredients.size} 个食材：\n\n")
                            ingredients.forEachIndexed { index, ingredient ->
                                append("${index + 1}. ${ingredient.name}")
                                ingredient.chineseName?.let { append(" ($it)") }
                                ingredient.category?.let { append(" - $it") }
                                append("\n")

                                // 显示关键信息
                                val details = mutableListOf<String>()
                                ingredient.flavorProfile?.takeIf { it.isNotBlank() }?.let { details.add("风味: $it") }
                                ingredient.texture?.takeIf { it.isNotBlank() }?.let { details.add("口感: $it") }
                                ingredient.seasonality?.takeIf { it.isNotBlank() }?.let { details.add("季节: $it") }

                                if (details.isNotEmpty()) {
                                    append("   ${details.joinToString(" | ")}\n")
                                }
                            }
                        }
                    }
                }
                is ApiResult.Error -> "搜索食材失败: ${result.message}"
                ApiResult.Loading -> "正在搜索..."
            }
        } catch (e: Exception) {
            "搜索食材时出错: ${e.message}"
        }
    }

    private suspend fun searchRecipes(arguments: String): String {
        return try {
            val json = JSONObject(arguments)
            val params = RecipeSearchParams(
                title = json.optString("title").takeIf { it.isNotBlank() },
                cuisineType = json.optString("cuisine_type").takeIf { it.isNotBlank() },
                difficulty = json.optString("difficulty").takeIf { it.isNotBlank() },
                maxTime = json.optInt("max_time").takeIf { it > 0 },
                limit = json.optInt("limit", 20)
            )

            when (val result = recipeService.searchRecipes(params)) {
                is ApiResult.Success -> {
                    val recipes = result.data
                    if (recipes.isEmpty()) {
                        "未找到符合条件的食谱"
                    } else {
                        buildString {
                            append("找到 ${recipes.size} 个食谱：\n\n")
                            recipes.forEachIndexed { _, recipe ->
                                append("${recipe.id}. ${recipe.title}")
                                recipe.chineseTitle?.let { append(" ($it)") }
                                append("\n")

                                val details = mutableListOf<String>()
                                recipe.cuisineType?.takeIf { it.isNotBlank() }?.let { details.add("菜系: $it") }
                                recipe.difficulty?.takeIf { it.isNotBlank() }?.let { details.add("难度: $it") }

                                val totalTime = (recipe.prepTime ?: 0) + (recipe.cookTime ?: 0)
                                if (totalTime > 0) {
                                    details.add("时间: ${totalTime}分钟")
                                }

                                if (details.isNotEmpty()) {
                                    append("   ${details.joinToString(" | ")}\n")
                                }

                                recipe.description?.takeIf { it.isNotBlank() }?.let {
                                    append("   描述: ${it.take(50)}...\n")
                                }
                            }
                        }
                    }
                }
                is ApiResult.Error -> "搜索食谱失败: ${result.message}"
                ApiResult.Loading -> "正在搜索..."
            }
        } catch (e: Exception) {
            "搜索食谱时出错: ${e.message}"
        }
    }

    private suspend fun getRecipesByIngredient(arguments: String): String {
        return try {
            val json = JSONObject(arguments)
            val ingredientName = json.getString("ingredient_name")

            when (val result = recipeService.getRecipesByIngredient(ingredientName)) {
                is ApiResult.Success -> {
                    val recipes = result.data
                    if (recipes.isEmpty()) {
                        "没有找到使用 '$ingredientName' 的食谱"
                    } else {
                        buildString {
                            append("找到 ${recipes.size} 个使用 '$ingredientName' 的食谱：\n\n")
                            recipes.forEachIndexed { _, recipe ->
                                append("${recipe.id}. ${recipe.title}")
                                recipe.chineseTitle?.let { append(" ($it)") }
                                append("\n")

                                recipe.description?.takeIf { it.isNotBlank() }?.let {
                                    append("   描述: ${it.take(80)}...\n")
                                }
                            }
                        }
                    }
                }
                is ApiResult.Error -> "根据食材搜索食谱失败: ${result.message}"
                ApiResult.Loading -> "正在搜索..."
            }
        } catch (e: Exception) {
            "根据食材搜索食谱时出错: ${e.message}"
        }
    }

    private suspend fun fuzzySearchRecipes(arguments: String): String {
        return try {
            val json = JSONObject(arguments)
            val description = json.getString("description")
            val availableIngredients = json.optJSONArray("available_ingredients")
                ?.let { (0 until it.length()).map { idx -> it.getString(idx) } }
                ?: emptyList()

            val request = FuzzyRecipeRequest(
                description = description,
                availableIngredients = availableIngredients,
                cuisinePreference = json.optString("cuisine_preference", ""),
                maxCookingTime = json.optInt("max_cooking_time").takeIf { it > 0 }
            )

            when (val result = recipeService.fuzzySearchRecipes(request)) {
                is ApiResult.Success -> {
                    val recipes = result.data
                    if (recipes.isEmpty()) {
                        "根据您的描述，没有找到合适的食谱。\n描述: $description"
                    } else {
                        buildString {
                            append("根据您的描述找到 ${recipes.size} 个食谱：\n")
                            append("描述关键词: $description\n\n")

                            recipes.forEachIndexed { _, recipe ->
                                append("${recipe.id}. ${recipe.title}")
                                recipe.chineseTitle?.let { append(" ($it)") }
                                append("\n")

                                // 匹配度提示
                                val matchIndicators = mutableListOf<String>()
                                if (recipe.title.contains(description, ignoreCase = true)) {
                                    matchIndicators.add("标题匹配")
                                }
                                recipe.description?.takeIf {
                                    it.contains(description, ignoreCase = true)
                                }?.let { matchIndicators.add("描述匹配") }

                                if (matchIndicators.isNotEmpty()) {
                                    append("   [${matchIndicators.joinToString(", ")}]\n")
                                }

                                recipe.description?.takeIf { it.isNotBlank() }?.let {
                                    append("   描述: ${it.take(60)}...\n")
                                }
                            }
                        }
                    }
                }
                is ApiResult.Error -> "模糊搜索失败: ${result.message}"
                ApiResult.Loading -> "正在模糊搜索..."
            }
        } catch (e: Exception) {
            "模糊搜索食谱时出错: ${e.message}"
        }
    }

    // TODO impl by RecipeService
    private fun smartRecipeRecommendation(arguments: String): String {
        return try {
            val json = JSONObject(arguments)
            val availableIngredients = json.getJSONArray("available_ingredients")
                .let { (0 until it.length()).map { idx -> it.getString(idx) } }

            val maxCookingTime = json.optInt("max_cooking_time").takeIf { it > 0 }
            val cuisinePreference = json.optString("cuisine_preference", "")

            return buildString {
                append("正在根据您的食材为您推荐食谱...\n")
                append("可用食材: ${availableIngredients.joinToString(", ")}\n")

                if (maxCookingTime != null) {
                    append("最大烹饪时间: ${maxCookingTime}分钟\n")
                }
                append("菜系偏好: $cuisinePreference\n")

                append("\n")
            }

        } catch (e: Exception) {
            "智能推荐时出错: ${e.message}"
        }
    }

    private suspend fun getRecipeDetail(arguments: String): String {
        return try {
            val json = JSONObject(arguments)
            val recipeId = json.getInt("recipe_id")

            when (val result = recipeService.getRecipeDetail(recipeId)) {
                is ApiResult.Success -> {
                    val recipe = result.data
                    buildString {
                        append("食谱详情\n")
                        append("=".repeat(30) + "\n")
                        append("${recipe.title}\n")
                        recipe.chineseTitle?.let { append("   ($it)\n") }
                        append("\n")

                        // 基本信息
                        val infoLines = mutableListOf<String>()
                        recipe.cuisineType?.let { infoLines.add("菜系: $it") }
                        recipe.difficulty?.let { infoLines.add("难度: $it") }
                        recipe.prepTime?.let { infoLines.add("准备: ${it}分钟") }
                        recipe.cookTime?.let { infoLines.add("烹饪: ${it}分钟") }
                        recipe.servings?.let { infoLines.add("份量: ${it}人份") }

                        if (infoLines.isNotEmpty()) {
                            append("${infoLines.joinToString(" | ")}\n\n")
                        }

                        // 描述
                        recipe.description?.takeIf { it.isNotBlank() }?.let {
                            append("描述:\n$it\n\n")
                        }

                        // 食材
                        if (recipe.ingredients.isNotEmpty()) {
                            append("食材清单:\n")
                            recipe.ingredients.forEach { ri ->
                                append("  • ${ri.ingredient?.name ?: "未知食材"}")
                                ri.quantity?.let { quantity ->
                                    ri.unit?.let { unit ->
                                        append(": $quantity $unit")
                                    } ?: append(": $quantity")
                                }
                                ri.preparation?.let { prep ->
                                    if (prep.isNotBlank()) append(" ($prep)")
                                }
                                if (ri.optional) append(" [可选]")
                                append("\n")
                            }
                            append("\n")
                        }

                        // 制作步骤
                        append("制作步骤:\n")
                        recipe.instructions.split("\n").forEachIndexed { index, step ->
                            if (step.trim().isNotBlank()) {
                                append("  ${index + 1}. ${step.trim()}\n")
                            }
                        }

                        // 小贴士
                        recipe.tips?.takeIf { it.isNotBlank() }?.let {
                            append("\n小贴士:\n$it\n")
                        }
                    }
                }
                is ApiResult.Error -> "获取食谱详情失败: ${result.message}"
                ApiResult.Loading -> "正在获取食谱详情..."
            }
        } catch (e: Exception) {
            "获取食谱详情时出错: ${e.message}"
        }
    }

    private suspend fun getIngredientDetail(arguments: String): String {
        return try {
            val json = JSONObject(arguments)
            val ingredientId = json.getInt("ingredient_id")

            when (val result = recipeService.getIngredientDetail(ingredientId)) {
                is ApiResult.Success -> {
                    val ingredient = result.data
                    buildString {
                        append("食材详情\n")
                        append("=".repeat(30) + "\n")
                        append("${ingredient.name}\n")
                        ingredient.chineseName?.let { append("   ($it)\n") }
                        append("\n")

                        // 基本信息
                        val infoLines = mutableListOf<String>()
                        ingredient.category?.let { infoLines.add("类别: $it") }
                        ingredient.seasonality?.let { infoLines.add("季节: $it") }

                        if (infoLines.isNotEmpty()) {
                            append("${infoLines.joinToString(" | ")}\n\n")
                        }

                        // 特征
                        val features = mutableListOf<String>()
                        ingredient.flavorProfile?.takeIf { it.isNotBlank() }?.let { features.add("风味: $it") }
                        ingredient.texture?.takeIf { it.isNotBlank() }?.let { features.add("口感: $it") }

                        if (features.isNotEmpty()) {
                            append("特征:\n  ${features.joinToString("\n  ")}\n\n")
                        }

                        // 营养信息
                        ingredient.nutritionalValue?.takeIf { it.isNotBlank() }?.let {
                            append("营养价值:\n  ${it.replace("; ", "\n  ")}\n\n")
                        }

                        // 烹饪方法
                        ingredient.cookingMethods?.takeIf { it.isNotBlank() }?.let {
                            append("烹饪方法:\n  ${it.replace(", ", "\n  ")}\n\n")
                        }

                        // 搭配建议
                        ingredient.pairings?.takeIf { it.isNotBlank() }?.let {
                            append("搭配建议:\n  ${it.replace(", ", "\n  ")}\n\n")
                        }

                        // 储存方法
                        ingredient.storageMethod?.takeIf { it.isNotBlank() }?.let {
                            append("储存方法: $it")
                        }
                    }
                }
                is ApiResult.Error -> "获取食材详情失败: ${result.message}"
                ApiResult.Loading -> "正在获取食材详情..."
            }
        } catch (e: Exception) {
            "获取食材详情时出错: ${e.message}"
        }
    }

    fun getAvailableTools(appConfig: AppConfig): List<Tool> {
        val set = if (appConfig.enableHeytap) {
            Tools.entries.toMutableSet()
        } else {
            Tools.entries.toMutableSet() - mutableSetOf(Tools.GET_SPORTS, Tools.GET_WEIGHT, Tools.GET_STRENGTH)
        }
        return set.map { Tool("function", it.toolFunction.toToolFunction(context)) }
    }
}

enum class Tools(@StringRes val descriptionForUser: Int, val toolFunction: IToolFunction) {
    CURRENT_TIME(
        R.string.tool_desc_for_user_time,
        IToolFunction(
            name = "get_current_time",
            description = R.string.tool_desc_time,
            parameters = IParameters(
                properties = emptyMap(),
                required = emptyList()
            )
        )
    ),
    TOAST(
        R.string.tool_desc_for_user_toast,
        IToolFunction(
            name = "show_toast",
            description = R.string.tool_desc_toast,
            parameters = IParameters(
                properties = mapOf(
                    "message" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_toast
                    ),
                    "length" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_length_toast,
                        enumCandidates = listOf("short","long")
                    )
                ),
                required = listOf("message")
            )
        )
    ),
    ALERTDIALOG(
        R.string.tool_desc_for_user_alert,
        IToolFunction(
            name = "show_alertdialog",
            description = R.string.tool_desc_alert,
            parameters = IParameters(
                properties = mapOf(
                    "title" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_title_alert
                    ),
                    "message" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_message_alert
                    ),
                    "positive" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_positive_alert
                    ),
                    "negative" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_negative_alert
                    ),
                    "neutral" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_neutral_alert
                    ),
                ),
                required = listOf("title", "message")
            )
        )
    ),
    RANDOM(
        R.string.tool_desc_for_user_random,
        IToolFunction(
            name = "generate_random",
            description = R.string.tool_desc_random,
            parameters = IParameters(
                properties = mapOf(
                    "min" to IPropertyDetail(
                        type = "number",
                        description = R.string.tool_param_min_random
                    ),
                    "max" to IPropertyDetail(
                        type = "number",
                        description = R.string.tool_param_max_random
                    ),
                    "count" to IPropertyDetail(
                        type = "integer",
                        description = R.string.tool_param_count_random
                    ),
                    "kind" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_kind_random,
                        enumCandidates = listOf("integer", "double")
                    )
                ),
                required = listOf("min", "max")
            )
        )
    ),
    SEARCH_INGREDIENTS(
        R.string.tool_desc_for_user_search_ingredients,
        IToolFunction(
            name = "search_ingredients",
            description = R.string.tool_desc_search_ingredients,
            parameters = IParameters(
                properties = mapOf(
                    "name" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_name_ingredients
                    ),
                    "category" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_category_ingredients
                    ),
                    "flavor" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_flavor_ingredients
                    ),
                    "texture" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_texture_ingredients
                    ),
                    "seasonality" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_seasonality_ingredients
                    ),
                    "tags" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_tags_ingredients
                    ),
                    "limit" to IPropertyDetail(
                        type = "integer",
                        description = R.string.tool_param_limit_ingredients
                    )
                ),
                required = emptyList()  // 所有参数都是可选的
            )
        )
    ),

    SEARCH_RECIPES(
        R.string.tool_desc_for_user_search_recipes,
        IToolFunction(
            name = "search_recipes",
            description = R.string.tool_desc_search_recipes,
            parameters = IParameters(
                properties = mapOf(
                    "title" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_title_recipes
                    ),
                    "cuisine_type" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_cuisine_recipes
                    ),
                    "difficulty" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_difficulty_recipes
                    ),
                    "max_time" to IPropertyDetail(
                        type = "integer",
                        description = R.string.tool_param_max_time_recipes
                    ),
                    "limit" to IPropertyDetail(
                        type = "integer",
                        description = R.string.tool_param_limit_recipes
                    )
                ),
                required = emptyList()
            )
        )
    ),

    GET_RECIPE_BY_INGREDIENT(
        R.string.tool_desc_for_user_recipe_by_ingredient,
        IToolFunction(
            name = "get_recipes_by_ingredient",
            description = R.string.tool_desc_recipe_by_ingredient,
            parameters = IParameters(
                properties = mapOf(
                    "ingredient_name" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_ingredient_name
                    )
                ),
                required = listOf("ingredient_name")
            )
        )
    ),

    FUZZY_SEARCH_RECIPES(
        R.string.tool_desc_for_user_fuzzy_search,
        IToolFunction(
            name = "fuzzy_search_recipes",
            description = R.string.tool_desc_fuzzy_search,
            parameters = IParameters(
                properties = mapOf(
                    "description" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_description_fuzzy
                    ),
                    "available_ingredients" to IPropertyDetail(
                        type = "array",
                        items = IPropertyDetail(
                            type = "string",
                            description = R.string.tool_param_available_ingredients_fuzzy_item
                        ),
                        description = R.string.tool_param_available_ingredients
                    ),
                    "cuisine_preference" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_cuisine_preference
                    ),
                    "max_cooking_time" to IPropertyDetail(
                        type = "integer",
                        description = R.string.tool_param_max_cooking_time
                    )
                ),
                required = listOf("description")
            )
        )
    ),

    // TODO actually use it
    SMART_RECOMMENDATION(
        R.string.tool_desc_for_user_smart_recommendation,
        IToolFunction(
            name = "smart_recipe_recommendation",
            description = R.string.tool_desc_smart_recommendation,
            parameters = IParameters(
                properties = mapOf(
                    "available_ingredients" to IPropertyDetail(
                        type = "array",
                        items = IPropertyDetail(
                            type = "string",
                            description = R.string.tool_param_available_ingredients_fuzzy_item
                        ),
                        description = R.string.tool_param_available_ingredients_smart
                    ),
                    "max_cooking_time" to IPropertyDetail(
                        type = "integer",
                        description = R.string.tool_param_max_cooking_time_smart
                    ),
                    "cuisine_preference" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_cuisine_preference_smart
                    )
                ),
                required = listOf("available_ingredients")
            )
        )
    ),

    GET_RECIPE_DETAIL(
        R.string.tool_desc_for_user_recipe_detail,
        IToolFunction(
            name = "get_recipe_detail",
            description = R.string.tool_desc_recipe_detail,
            parameters = IParameters(
                properties = mapOf(
                    "recipe_id" to IPropertyDetail(
                        type = "integer",
                        description = R.string.tool_param_recipe_id
                    )
                ),
                required = listOf("recipe_id")
            )
        )
    ),

    GET_INGREDIENT_DETAIL(
        R.string.tool_desc_for_user_ingredient_detail,
        IToolFunction(
            name = "get_ingredient_detail",
            description = R.string.tool_desc_ingredient_detail,
            parameters = IParameters(
                properties = mapOf(
                    "ingredient_id" to IPropertyDetail(
                        type = "integer",
                        description = R.string.tool_param_ingredient_id
                    )
                ),
                required = listOf("ingredient_id")
            )
        )
    ),

    GO_FOR_PREPARATION(
        R.string.tool_desc_for_user_gfp,
        IToolFunction(
            name = "go_for_preparation",
            description = R.string.tool_desc_gfp,
            parameters = IParameters(
                properties = mapOf(
                    "title" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_tittle_gfp
                    ),
                    "preparation_time" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_prep_time_gfp
                    ),
                    "cook_time" to IPropertyDetail(
                        type = "string",
                        description = R.string.tool_param_cook_time_gfp
                    ),
                    "complexity" to IPropertyDetail(
                        type = "integer",
                        description = R.string.tool_param_complexity_gfp
                    ),
                    "ingredients" to IPropertyDetail(
                        type = "array",
                        items = IPropertyDetail(
                            type = "string",
                            description = R.string.tool_param_ingredients_item_gfp
                        ),
                        description = R.string.tool_param_ingredients_gfp
                    ),
                    "steps" to IPropertyDetail(
                        type = "array",
                        items = IPropertyDetail(
                            type = "string",
                            description = R.string.tool_param_steps_item_gfp
                        ),
                        description = R.string.tool_param_steps_gfp
                    ),
                ),
                required = listOf("title", "preparation_time", "cook_time", "complexity", "ingredients", "steps")
            )
        )
    ),



    GET_SPORTS(
        R.string.tool_desc_for_user_sports,
        IToolFunction(
            name = "get_sports_data",
            description = R.string.tool_desc_sports,
            parameters = IParameters(
                properties = mapOf(
                    "days" to IPropertyDetail(
                        type = "integer",
                        description = R.string.tool_param_days
                    )
                ),
                required = listOf("days")
            )
        )
    ),
    GET_WEIGHT(
        R.string.tool_desc_for_user_weight,
        IToolFunction(
            name = "get_weight_data",
            description = R.string.tool_desc_weight,
            parameters = IParameters(
                properties = mapOf(
                    "days" to IPropertyDetail(
                        type = "integer",
                        description = R.string.tool_param_days
                    )
                ),
                required = listOf("days")
            )
        )
    ),
    GET_STRENGTH(
        R.string.tool_desc_for_user_strength,
        IToolFunction(
            name = "get_strength_trainings",
            description = R.string.tool_desc_strength,
            parameters = IParameters(
                properties = mapOf(
                    "days" to IPropertyDetail(
                        type = "integer",
                        description = R.string.tool_param_days
                    )
                ),
                required = listOf("days")
            )
        )
    ),
}
