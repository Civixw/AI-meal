package com.recipe.ai.domain.model

data class Recipe(
    val id: Long = 0,
    val name: String,
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val cookTime: String,
    val difficulty: RecipeDifficulty,
    val ingredients: List<Ingredient>,
    val steps: List<String>,
    val tips: String? = null,
    val source: String = "ai_smart",
    val imageUrl: String? = null,
    val imageLocalPath: String? = null,
    val servings: Int = 1,
    val healthLabel: String? = null
)
