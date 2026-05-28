package com.recipe.ai.domain.model

data class MealPlan(
    val date: String,
    val breakfast: Recipe? = null,
    val lunch: Recipe? = null,
    val dinner: Recipe? = null,
    val totalCalories: Int = 0
)
