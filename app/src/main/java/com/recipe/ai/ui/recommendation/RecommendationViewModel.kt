package com.recipe.ai.ui.recommendation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipe.ai.data.local.datastore.UserPreferences
import com.recipe.ai.data.remote.ai.AiRecipeResponse
import com.recipe.ai.data.remote.ai.AiService
import com.recipe.ai.data.remote.ai.ChatMessage
import com.recipe.ai.domain.model.MealType
import com.recipe.ai.domain.model.Recipe
import com.recipe.ai.domain.repository.MealRepository
import com.recipe.ai.domain.repository.RecipeRepository
import com.recipe.ai.domain.repository.UserRepository
import com.recipe.ai.domain.usecase.NutritionTracker
import com.google.gson.Gson
import com.recipe.ai.data.remote.ai.toDomain
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class RecommendationState(
    val recipes: List<Recipe> = emptyList(),
    val reason: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val mealType: MealType = MealType.LUNCH
)

@HiltViewModel
class RecommendationViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val recipeRepository: RecipeRepository,
    private val mealRepository: MealRepository,
    private val aiService: AiService,
    private val userPreferences: UserPreferences,
    private val nutritionTracker: NutritionTracker,
    private val gson: Gson
) : ViewModel() {

    private val _state = MutableStateFlow(RecommendationState())
    val state: StateFlow<RecommendationState> = _state

    /**
     * 加载推荐菜谱
     * @param mealType 餐次类型
     * @param ingredients 可选食材列表（拍照模式）
     */
    fun loadRecommendations(mealType: MealType, ingredients: List<String>? = null) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                mealType = mealType
            )

            try {
                // 1. 获取用户档案
                val profile = userRepository.userProfile.first()
                    ?: throw Exception("请先完成用户设置")

                // 2. 获取今日已吃的餐食
                val today = LocalDate.now().toString()
                val records = mealRepository.getMealsByDate(today).first()
                val completedRecipes = mutableListOf<Recipe>()

                for (record in records) {
                    if (record.isCompleted) {
                        recipeRepository.getRecipeById(record.recipeId)?.let {
                            completedRecipes.add(it)
                        }
                    }
                }

                // 3. 格式化已吃餐食信息
                val eatenMealsText = nutritionTracker.formatEatenMeals(
                    completedRecipes.mapNotNull { recipe ->
                        val record = records.find { it.recipeId == recipe.id }
                        record?.let {
                            val mealName = when (record.mealType) {
                                MealType.BREAKFAST -> "早餐"
                                MealType.LUNCH -> "午餐"
                                MealType.DINNER -> "晚餐"
                            }
                            mealName to recipe
                        }
                    }
                )

                // 4. 构建 AI 请求
                val ingredientsText = ingredients?.joinToString(", ") ?: null
                val prompt = com.recipe.ai.data.remote.ai.PromptBuilder().buildRecipeRecommendationPrompt(
                    userProfile = profile,
                    mealType = mealType,
                    eatenMeals = eatenMealsText,
                    ingredients = ingredientsText
                )

                // 5. 调用 AI
                val response = aiService.chat(listOf(
                    ChatMessage(role = "user", content = prompt)
                ))

                // 6. 解析响应
                val aiResponse = gson.fromJson(response, AiRecipeResponse::class.java)

                // 7. 转换并保存菜谱
                val recipes = aiResponse.recipes.map { suggestion ->
                    val recipe = suggestion.toDomain(source = if (ingredients != null) "ai_photo" else "ai_smart")
                    val id = recipeRepository.saveRecipe(recipe)
                    recipe.copy(id = id)
                }

                _state.value = RecommendationState(
                    recipes = recipes,
                    reason = aiResponse.reason,
                    isLoading = false,
                    error = null,
                    mealType = mealType
                )

            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "推荐失败"
                )
            }
        }
    }

    /**
     * 刷新推荐（重新加载）
     */
    fun refresh() {
        loadRecommendations(_state.value.mealType)
    }

    /**
     * 清除错误状态
     */
    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
