package com.recipe.ai.ui.onboarding

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipe.ai.data.local.datastore.UserPreferences
import com.recipe.ai.domain.model.*
import com.recipe.ai.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingState(
    val gender: Gender = Gender.MALE,
    val age: Int = 25,
    val heightCm: Float = 170f,
    val weightKg: Float = 65f,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATELY_ACTIVE,
    val healthGoal: HealthGoal = HealthGoal.MAINTAIN,
    val healthConditions: List<String> = emptyList(),
    val restrictions: List<String> = emptyList(),
    val tastePreferences: List<String> = emptyList(),
    val preferredCuisines: List<String> = emptyList(),
    val isSaving: Boolean = false,
    val saveCompleted: Boolean = false
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state

    fun updateGender(g: Gender) { _state.value = _state.value.copy(gender = g) }
    fun updateAge(a: Int) { _state.value = _state.value.copy(age = a) }
    fun updateHeight(h: Float) { _state.value = _state.value.copy(heightCm = h) }
    fun updateWeight(w: Float) { _state.value = _state.value.copy(weightKg = w) }
    fun updateActivityLevel(l: ActivityLevel) { _state.value = _state.value.copy(activityLevel = l) }
    fun updateHealthGoal(g: HealthGoal) { _state.value = _state.value.copy(healthGoal = g) }

    fun toggleHealthCondition(c: String) {
        val cur = _state.value.healthConditions
        _state.value = _state.value.copy(healthConditions = if (c in cur) cur - c else cur + c)
    }

    fun toggleRestriction(r: String) {
        val cur = _state.value.restrictions
        _state.value = _state.value.copy(restrictions = if (r in cur) cur - r else cur + r)
    }

    fun toggleTastePreference(t: String) {
        val cur = _state.value.tastePreferences
        _state.value = _state.value.copy(tastePreferences = if (t in cur) cur - t else cur + t)
    }

    fun toggleCuisine(c: String) {
        val cur = _state.value.preferredCuisines
        _state.value = _state.value.copy(preferredCuisines = if (c in cur) cur - c else cur + c)
    }

    fun saveProfile() {
        Log.d("OnboardingViewModel", "saveProfile() called")
        viewModelScope.launch {
            Log.d("OnboardingViewModel", "Coroutine started")
            _state.value = _state.value.copy(isSaving = true)
            try {
                val s = _state.value
                Log.d("OnboardingViewModel", "Saving profile: gender=${s.gender}, age=${s.age}")
                userRepository.saveUserProfile(UserProfile(
                    gender = s.gender, age = s.age, heightCm = s.heightCm, weightKg = s.weightKg,
                    activityLevel = s.activityLevel, healthGoal = s.healthGoal,
                    healthConditions = s.healthConditions, restrictions = s.restrictions,
                    tastePreferences = s.tastePreferences, preferredCuisines = s.preferredCuisines
                ))
                Log.d("OnboardingViewModel", "Profile saved, setting onboarding completed")
                userPreferences.setOnboardingCompleted(true)
                _state.value = _state.value.copy(isSaving = false, saveCompleted = true)
                Log.d("OnboardingViewModel", "Save completed successfully")
            } catch (e: Exception) {
                Log.e("OnboardingViewModel", "Save failed", e)
                _state.value = _state.value.copy(isSaving = false)
            }
        }
    }
}
