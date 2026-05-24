package com.nejiwwkr.chatwithdeepseek.fork.ui.activity.front.recipe

import androidx.lifecycle.ViewModel
import com.nejiwwkr.chatwithdeepseek.fork.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class RecipeViewModel : ViewModel() {
    private val _recommend = MutableStateFlow(listOf(
        RecipeSearched(R.drawable.recipe1,"清炒时蔬"),
        RecipeSearched(R.drawable.recipe2,"草莓芝士蛋糕"),
        RecipeSearched(R.drawable.recipe3,"南瓜饭"),
        RecipeSearched(R.drawable.recipe4,"炝炒时蔬"),
        RecipeSearched(R.drawable.recipe5,"清炒玉米"),
    ))

    val recommend: StateFlow<List<RecipeSearched>> = _recommend
}