package com.recipe.ai.data.remote.ai

import com.recipe.ai.domain.model.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PromptBuilder @Inject constructor() {

    fun buildIngredientRecognitionPrompt(): String =
        """你是一个食材识别专家。根据以下图片，列出所有可见的食材。
返回 JSON 格式：{"ingredients": [{"name": "食材名", "quantity": "数量"}, ...]}
只返回 JSON，不要其他文字。"""

    fun buildRecipeRecommendationPrompt(
        userProfile: UserProfile,
        mealType: MealType,
        eatenMeals: String,
        ingredients: String?,
        historyRecipes: List<String> = emptyList()
    ): String {
        val mealName = when (mealType) {
            MealType.BREAKFAST -> "早餐"; MealType.LUNCH -> "午餐"; MealType.DINNER -> "晚餐"
        }
        val goalName = when (userProfile.healthGoal) {
            HealthGoal.LOSE_FAT -> "减脂"; HealthGoal.BUILD_MUSCLE -> "增肌"
            HealthGoal.MAINTAIN -> "维持体重"; HealthGoal.EAT_HEALTHIER -> "吃得更健康"
        }
        val dailyCalories = estimateDailyCalories(userProfile)

        val historyLine = if (historyRecipes.isNotEmpty()) {
            "\n近期已推荐过的菜品：${historyRecipes.joinToString("、")}\n请避免推荐以上菜品，尽量推荐不同的菜品。"
        } else ""

        return """你是一个营养师兼厨师。推荐${mealName}菜谱。
用户：BMI ${"%.1f".format(userProfile.bmi)}，目标$goalName，忌口${userProfile.restrictions.ifEmpty { "无" }}，口味${userProfile.tastePreferences.ifEmpty { "无" }}，每日${dailyCalories}kcal
今日已吃：$eatenMeals
可用食材：${ingredients ?: "自由推荐"}$historyLine
推荐 2-3 道菜，返回 JSON：{"recipes":[{"name":"","calories":0,"nutrients":{"protein":0,"carbs":0,"fat":0},"cook_time":"","difficulty":"简单","ingredients":[{"name":"","amount":""}],"steps":[""],"tips":"","servings":1,"health_label":""}],"reason":""}
只返回 JSON。"""
    }

    private fun estimateDailyCalories(p: UserProfile): Int {
        val bmr = if (p.gender == Gender.FEMALE) 447.593 + 9.247 * p.weightKg + 3.098 * p.heightCm - 4.33 * p.age
        else 88.362 + 13.397 * p.weightKg + 4.799 * p.heightCm - 5.677 * p.age
        return (bmr * p.activityLevel.multiplier).toInt()
    }
}
