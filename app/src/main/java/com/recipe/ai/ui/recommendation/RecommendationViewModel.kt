package com.recipe.ai.ui.recommendation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipe.ai.data.local.datastore.UserPreferences
import com.recipe.ai.data.local.image.ImageCacheManager
import com.recipe.ai.data.remote.ai.AiRecipeResponse
import com.recipe.ai.data.remote.ai.AiService
import com.recipe.ai.data.remote.ai.ChatMessage
import com.recipe.ai.data.remote.ai.PromptBuilder
import com.recipe.ai.data.remote.ai.toDomain
import com.recipe.ai.data.remote.image.UnsplashApi
import com.recipe.ai.domain.model.MealType
import com.recipe.ai.domain.model.Recipe
import com.recipe.ai.domain.repository.MealRepository
import com.recipe.ai.domain.repository.RecipeRepository
import com.recipe.ai.domain.repository.UserRepository
import com.recipe.ai.domain.usecase.CalorieEstimator
import com.recipe.ai.domain.usecase.NutritionTracker
import com.google.gson.Gson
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
    private val calorieEstimator: CalorieEstimator,
    private val unsplashApi: UnsplashApi,
    private val imageCacheManager: ImageCacheManager,
    private val gson: Gson
) : ViewModel() {

    private val _state = MutableStateFlow(RecommendationState())
    val state: StateFlow<RecommendationState> = _state
    private var lastLoadedMealType: MealType? = null

    fun loadRecommendations(mealType: MealType, ingredients: List<String>? = null, forceRefresh: Boolean = false) {
        if (lastLoadedMealType == mealType && !forceRefresh && _state.value.recipes.isNotEmpty()) return
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                mealType = mealType
            )

            try {
                val profile = userRepository.userProfile.first()
                    ?: throw Exception("请先完成用户设置")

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

                // 查询近 7 天推荐过的菜名，避免重复推荐
                val sevenDaysAgo = System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000L
                val historyNames = recipeRepository.getRecentRecipeNames(since = sevenDaysAgo)

                // 计算热量
                val eatenCalories = completedRecipes.sumOf { it.calories }
                val dailyCalories = calorieEstimator.estimateDailyNeed(profile)
                val mealRatio = when (mealType) {
                    MealType.BREAKFAST -> 0.3
                    MealType.LUNCH -> 0.4
                    MealType.DINNER -> 0.3
                }
                val mealCalorieBudget = (dailyCalories * mealRatio).toInt()

                val ingredientsText = ingredients?.joinToString(", ") ?: null
                val prompt = PromptBuilder().buildRecipeRecommendationPrompt(
                    userProfile = profile,
                    mealType = mealType,
                    eatenMeals = eatenMealsText,
                    ingredients = ingredientsText,
                    historyRecipes = historyNames,
                    eatenCalories = eatenCalories,
                    dailyCalories = dailyCalories,
                    mealCalorieBudget = mealCalorieBudget
                )

                val response = aiService.chat(listOf(
                    ChatMessage(role = "user", content = prompt)
                ))

                val aiResponse = gson.fromJson(response, AiRecipeResponse::class.java)

                val recipes = aiResponse.recipes.map { suggestion ->
                    val recipe = suggestion.toDomain(source = if (ingredients != null) "ai_photo" else "ai_smart")
                    val id = recipeRepository.saveRecipe(recipe)
                    recipe.copy(id = id)
                }

                lastLoadedMealType = mealType
                _state.value = RecommendationState(
                    recipes = recipes,
                    reason = aiResponse.reason,
                    isLoading = false,
                    error = null,
                    mealType = mealType
                )

                // 同步获取图片
                fetchImages(recipes)

            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "推荐失败"
                )
            }
        }
    }

    private suspend fun fetchImages(recipes: List<Recipe>) {
        for (recipe in recipes) {
            val imageUrl = unsplashApi.searchFoodPhoto(recipe.name) ?: continue
            val localPath = imageCacheManager.downloadAndCache(imageUrl, recipe.id)
            if (localPath != null) {
                recipeRepository.updateRecipeImage(recipe.id, imageUrl, localPath)
            }
        }
        // 更新 state，UI 自动刷新
        _state.value = _state.value.copy(
            recipes = _state.value.recipes.map { recipe ->
                recipeRepository.getRecipeById(recipe.id) ?: recipe
            }
        )
    }

    fun refresh() {
        loadRecommendations(_state.value.mealType, forceRefresh = true)
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
