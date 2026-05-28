package com.recipe.ai.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipe.ai.domain.model.MealType
import com.recipe.ai.domain.model.Recipe
import com.recipe.ai.domain.repository.MealRepository
import com.recipe.ai.domain.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class RecipeDetailState(
    val recipe: Recipe? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val mealAlreadyCompleted: Boolean = false,
    val isCompleting: Boolean = false,
    val showSuccessModal: Boolean = false,
    val navigateBack: Boolean = false
)

@HiltViewModel
class RecipeDetailViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository,
    private val mealRepository: MealRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RecipeDetailState())
    val state: StateFlow<RecipeDetailState> = _state

    fun loadRecipe(recipeId: Long, mealType: MealType) {
        viewModelScope.launch {
            _state.value = RecipeDetailState(isLoading = true)
            try {
                val recipe = recipeRepository.getRecipeById(recipeId)
                if (recipe == null) {
                    _state.value = RecipeDetailState(isLoading = false, error = "菜谱未找到")
                    return@launch
                }

                val today = LocalDate.now().toString()
                val mealRecord = mealRepository.getMealByDateAndType(today, mealType)
                val alreadyCompleted = mealRecord?.isCompleted == true

                _state.value = RecipeDetailState(
                    recipe = recipe,
                    isLoading = false,
                    mealAlreadyCompleted = alreadyCompleted
                )
            } catch (e: Exception) {
                _state.value = RecipeDetailState(
                    isLoading = false,
                    error = e.message ?: "加载失败"
                )
            }
        }
    }

    fun markAsCompleted(mealType: MealType) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isCompleting = true)
            try {
                val today = LocalDate.now().toString()
                val recipe = _state.value.recipe ?: return@launch
                val existing = mealRepository.getMealByDateAndType(today, mealType)

                if (existing != null) {
                    mealRepository.updateMealRecord(
                        existing.copy(isCompleted = true, completedAt = System.currentTimeMillis())
                    )
                } else {
                    mealRepository.saveMealRecord(
                        com.recipe.ai.domain.model.MealRecord(
                            date = today,
                            mealType = mealType,
                            recipeId = recipe.id,
                            isCompleted = true,
                            completedAt = System.currentTimeMillis()
                        )
                    )
                }

                _state.value = _state.value.copy(
                    isCompleting = false,
                    showSuccessModal = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isCompleting = false,
                    error = "操作失败，请重试"
                )
            }
        }
    }

    fun dismissSuccessModal() {
        _state.value = _state.value.copy(
            showSuccessModal = false,
            navigateBack = true
        )
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
