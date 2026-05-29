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
        historyRecipes: List<String> = emptyList(),
        eatenCalories: Int = 0,
        dailyCalories: Int = 2000,
        mealCalorieBudget: Int = 800
    ): String {
        val mealName = when (mealType) {
            MealType.BREAKFAST -> "早餐"; MealType.LUNCH -> "午餐"; MealType.DINNER -> "晚餐"
        }
        val mealStyle = when (mealType) {
            MealType.BREAKFAST -> "早餐应选择清淡易消化的食物（如粥、蛋、面包、牛奶、豆浆等），避免重油重辣的正餐菜品。"
            MealType.LUNCH -> "午餐是主力餐，可以推荐正餐主菜，荤素搭配。"
            MealType.DINNER -> "晚餐宜适量，避免过于油腻，推荐清淡但有饱腹感的菜品。"
        }
        val goalName = when (userProfile.healthGoal) {
            HealthGoal.LOSE_FAT -> "减脂"; HealthGoal.BUILD_MUSCLE -> "增肌"
            HealthGoal.MAINTAIN -> "维持体重"; HealthGoal.EAT_HEALTHIER -> "吃得更健康"
        }

        val historyLine = if (historyRecipes.isNotEmpty()) {
            "\n约束：不要推荐以下菜品——${historyRecipes.joinToString("、")}。"
        } else ""

        return """你是一个营养师兼厨师。为用户的${mealName}推荐 3 道菜。
$mealStyle
用户信息：BMI ${"%.1f".format(userProfile.bmi)}，目标$goalName，忌口${userProfile.restrictions.ifEmpty { "无" }}，口味${userProfile.tastePreferences.ifEmpty { "无" }}，每日目标${dailyCalories}kcal
今日已摄入：${eatenCalories}kcal，本餐热量预算：约${mealCalorieBudget}kcal
今日已吃：$eatenMeals
可用食材：${ingredients ?: "自由推荐"}$historyLine
注意：每道菜的热量应控制在本餐预算范围内，确保全天热量不超过目标。reason 字段只写推荐理由（如营养搭配、口味偏好），不要提到"避免重复"或列出了哪些被排除的菜品。
返回 3 道菜，难度分别为简单、中等、复杂各一道。
注意：对于适量、少许等模糊用量，根据菜品语境给出合理估算克数。amount 字段显示为"2个(100g)"的格式（用量+括号内克数）。
返回 JSON：{"recipes":[{"name":"","calories":0,"nutrients":{"protein":0,"carbs":0,"fat":0},"cook_time":"","difficulty":"简单","ingredients":[{"name":"","amount":"","grams":0,"calories":0}],"steps":[""],"tips":"","servings":1,"health_label":""},{"name":"","calories":0,"nutrients":{"protein":0,"carbs":0,"fat":0},"cook_time":"","difficulty":"中等","ingredients":[{"name":"","amount":"","grams":0,"calories":0}],"steps":[""],"tips":"","servings":1,"health_label":""},{"name":"","calories":0,"nutrients":{"protein":0,"carbs":0,"fat":0},"cook_time":"","difficulty":"复杂","ingredients":[{"name":"","amount":"","grams":0,"calories":0}],"steps":[""],"tips":"","servings":1,"health_label":""}],"reason":""}
只返回 JSON。"""
    }
}
