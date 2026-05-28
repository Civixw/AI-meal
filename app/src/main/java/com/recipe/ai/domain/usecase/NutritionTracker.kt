package com.recipe.ai.domain.usecase

import com.recipe.ai.domain.model.Recipe
import javax.inject.Inject

data class DailyNutrition(
    val totalCalories: Int,
    val totalProtein: Float,
    val totalCarbs: Float,
    val totalFat: Float
)

class NutritionTracker @Inject constructor() {

    fun calculateDailyTotal(meals: List<Recipe>): DailyNutrition {
        return DailyNutrition(
            totalCalories = meals.sumOf { it.calories },
            totalProtein = meals.sumOf { it.protein.toDouble() }.toFloat(),
            totalCarbs = meals.sumOf { it.carbs.toDouble() }.toFloat(),
            totalFat = meals.sumOf { it.fat.toDouble() }.toFloat()
        )
    }

    fun formatEatenMeals(meals: List<Pair<String, Recipe>>): String {
        if (meals.isEmpty()) return "无"
        return meals.joinToString("\n") { (mealType, recipe) ->
            "- $mealType: ${recipe.name} (${recipe.calories}kcal)"
        }
    }
}
