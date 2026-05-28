package com.recipe.ai.domain.model

data class MealRecord(
    val id: Long = 0,
    val date: String,
    val mealType: MealType,
    val recipeId: Long,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)
