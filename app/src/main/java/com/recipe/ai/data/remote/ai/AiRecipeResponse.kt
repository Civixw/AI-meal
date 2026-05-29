package com.recipe.ai.data.remote.ai

import com.recipe.ai.domain.model.Ingredient
import com.recipe.ai.domain.model.RecipeDifficulty

/**
 * AI 菜谱推荐响应
 */
data class AiRecipeResponse(
    val recipes: List<RecipeSuggestion>,
    val reason: String
)

/**
 * AI 建议的单个菜谱
 */
data class RecipeSuggestion(
    val name: String,
    val calories: Int,
    val nutrients: NutrientInfo,
    val cook_time: String,
    val difficulty: String,
    val ingredients: List<IngredientSuggestion>,
    val steps: List<String>,
    val tips: String? = null,
    val servings: Int = 1,
    val health_label: String? = null
)

/**
 * 营养素信息
 */
data class NutrientInfo(
    val protein: Int,
    val carbs: Int,
    val fat: Int
)

/**
 * AI 建议的食材
 */
data class IngredientSuggestion(
    val name: String,
    val amount: String,
    val grams: Float = 0f,
    val calories: Int = 0
)

/**
 * 转换为领域模型 Recipe
 */
fun RecipeSuggestion.toDomain(source: String = "ai_smart"): com.recipe.ai.domain.model.Recipe {
    return com.recipe.ai.domain.model.Recipe(
        id = 0, // 新菜谱，保存时会生成 ID
        name = name,
        calories = ingredients.sumOf { it.calories }.takeIf { it > 0 } ?: calories,
        protein = nutrients.protein.toFloat(),
        carbs = nutrients.carbs.toFloat(),
        fat = nutrients.fat.toFloat(),
        cookTime = cook_time,
        difficulty = when (difficulty.lowercase()) {
            "简单", "easy" -> RecipeDifficulty.EASY
            "中等", "medium", "普通" -> RecipeDifficulty.MEDIUM
            "复杂", "hard", "困难" -> RecipeDifficulty.HARD
            else -> RecipeDifficulty.EASY
        },
        ingredients = ingredients.map {
            com.recipe.ai.domain.model.Ingredient(
                name = it.name,
                amount = it.amount,
                grams = it.grams,
                calories = it.calories
            )
        },
        steps = steps,
        tips = tips,
        source = source,
        servings = servings,
        healthLabel = health_label
    )
}
