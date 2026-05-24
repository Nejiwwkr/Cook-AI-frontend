package com.nejiwwkr.chatwithdeepseek.fork.domain.model

class HomeCardData (
    val id: Int,
    val title: String,
    val imageUrl: String,
    val prepTime: String,
    val cookTime: String,
    val complexity: Int,
    val ingredients: List<String>,
    val steps: List<String>,
)