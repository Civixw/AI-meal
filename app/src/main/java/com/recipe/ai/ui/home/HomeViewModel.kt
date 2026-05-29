package com.recipe.ai.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipe.ai.domain.model.*
import com.recipe.ai.domain.repository.MealRepository
import com.recipe.ai.domain.repository.RecipeRepository
import com.recipe.ai.domain.repository.UserRepository
import com.recipe.ai.domain.usecase.CalorieEstimator
import com.recipe.ai.domain.usecase.NutritionTracker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import javax.inject.Inject

data class HomeState(
    val greeting: String = "",
    val date: String = "",
    val dailyCalorieGoal: Int = 2000,
    val eatenCalories: Int = 0,
    val remainingCalories: Int = 2000,
    val meals: List<Pair<MealType, Recipe?>> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val mealRepository: MealRepository,
    private val recipeRepository: RecipeRepository,
    private val calorieEstimator: CalorieEstimator,
    private val nutritionTracker: NutritionTracker
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state

    init {
        loadData()
    }

    @OptIn(ExperimentalCoroutinesApi::class)
    fun loadData() {
        viewModelScope.launch {
            val today = LocalDate.now().toString()

            userRepository.userProfile.flatMapLatest { profile ->
                val dailyNeed = profile?.let { calorieEstimator.estimateDailyNeed(it) } ?: 2000
                mealRepository.getMealsByDate(today).map { records ->
                    val meals = mutableListOf<Pair<MealType, Recipe?>>()
                    val completedRecipes = mutableListOf<Recipe>()

                    for (mealType in MealType.entries) {
                        val record = records.find { it.mealType == mealType }
                        val recipe = record?.let { recipeRepository.getRecipeById(it.recipeId) }
                        meals.add(mealType to recipe)
                        if (record?.isCompleted == true && recipe != null) {
                            completedRecipes.add(recipe)
                        }
                    }

                    val nutrition = nutritionTracker.calculateDailyTotal(completedRecipes)
                    val hour = LocalTime.now().hour
                    val greeting = when {
                        hour < 12 -> "早上好"; hour < 18 -> "下午好"; else -> "晚上好"
                    }

                    HomeState(
                        greeting = greeting,
                        date = today,
                        dailyCalorieGoal = dailyNeed,
                        eatenCalories = nutrition.totalCalories,
                        remainingCalories = calorieEstimator.estimateRemaining(nutrition.totalCalories, dailyNeed),
                        meals = meals,
                        isLoading = false
                    )
                }
            }.collect { state ->
                _state.value = state
            }
        }
    }
}
