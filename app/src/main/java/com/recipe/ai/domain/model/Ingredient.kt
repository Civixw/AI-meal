package com.recipe.ai.domain.model

data class Ingredient(
    val name: String,
    val amount: String,
    val grams: Float = 0f,
    val calories: Int = 0
)
