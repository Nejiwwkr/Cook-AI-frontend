package com.nejiwwkr.chatwithdeepseek.fork.domain.model

import com.google.gson.annotations.SerializedName
import java.io.Serializable

data class SteppedDataPack(
    val title: String,
    @SerializedName("image_url") val imageUrl: String,
    @SerializedName("preparation_time") val prepTime: String,
    @SerializedName("cook_time") val cookTime: String,
    val complexity: Int,
    val ingredients: List<String>,
    val steps: List<String>,
) : Serializable


fun Int.displayComplexity(): String {
    return when (this) {
        0 -> "☆☆☆"
        1 -> "⭐☆☆"
        3 -> "⭐⭐☆"
        else -> "⭐⭐⭐"
    }
}