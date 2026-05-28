package com.recipe.ai.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipe.ai.data.local.datastore.UserPreferences
import com.recipe.ai.domain.model.*
import com.recipe.ai.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsState(
    val apiBaseUrl: String = "",
    val apiKey: String = "",
    val modelName: String = "",
    val darkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val userProfile: UserProfile? = null,
    val displayName: String = "",
    val culinaryGoals: String = "",
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state

    init {
        loadSettings()
        loadUserProfile()
    }

    private fun loadSettings() {
        viewModelScope.launch {
            userPreferences.apiBaseUrl.collect { baseUrl ->
                _state.update { it.copy(apiBaseUrl = baseUrl) }
            }
        }
        viewModelScope.launch {
            userPreferences.apiKey.collect { key ->
                _state.update { it.copy(apiKey = key) }
            }
        }
        viewModelScope.launch {
            userPreferences.modelName.collect { model ->
                _state.update { it.copy(modelName = model) }
            }
        }
        viewModelScope.launch {
            userPreferences.darkMode.collect { darkMode ->
                _state.update { it.copy(darkMode = darkMode) }
            }
        }
        viewModelScope.launch {
            userPreferences.notificationsEnabled.collect { enabled ->
                _state.update { it.copy(notificationsEnabled = enabled) }
            }
        }
        viewModelScope.launch {
            userPreferences.displayName.collect { name ->
                _state.update { it.copy(displayName = name) }
            }
        }
        viewModelScope.launch {
            userPreferences.culinaryGoals.collect { goals ->
                _state.update { it.copy(culinaryGoals = goals) }
            }
        }
    }

    private fun loadUserProfile() {
        viewModelScope.launch {
            userRepository.userProfile.collect { profile ->
                _state.update { it.copy(userProfile = profile) }
            }
        }
    }

    fun updateApiConfig(baseUrl: String, apiKey: String, modelName: String) {
        viewModelScope.launch {
            try {
                userPreferences.setApiConfig(baseUrl, apiKey, modelName)
                _state.update { it.copy(apiBaseUrl = baseUrl, apiKey = apiKey, modelName = modelName) }
            } catch (e: Exception) {
                _state.update { it.copy(error = "保存失败: ${e.message}") }
            }
        }
    }

    fun toggleDarkMode() {
        viewModelScope.launch {
            val newMode = !_state.value.darkMode
            userPreferences.setDarkMode(newMode)
            _state.update { it.copy(darkMode = newMode) }
        }
    }

    fun toggleNotifications() {
        viewModelScope.launch {
            val enabled = !_state.value.notificationsEnabled
            userPreferences.setNotificationsEnabled(enabled)
            _state.update { it.copy(notificationsEnabled = enabled) }
        }
    }

    fun updateDisplayName(name: String) {
        viewModelScope.launch {
            userPreferences.setDisplayName(name)
            _state.update { it.copy(displayName = name) }
        }
    }

    fun updateCulinaryGoals(goals: String) {
        viewModelScope.launch {
            userPreferences.setCulinaryGoals(goals)
            _state.update { it.copy(culinaryGoals = goals) }
        }
    }

    fun updateUserProfile(profile: UserProfile) {
        viewModelScope.launch {
            try {
                userRepository.saveUserProfile(profile)
                _state.update {
                    it.copy(
                        userProfile = profile,
                        saveSuccess = true,
                        isSaving = false
                    )
                }
                // 延迟清除成功提示
                kotlinx.coroutines.delay(2000)
                _state.update { it.copy(saveSuccess = false) }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isSaving = false,
                        error = "保存失败: ${e.message}"
                    )
                }
            }
        }
    }

    fun clearError() {
        _state.update { it.copy(error = null) }
    }
}
