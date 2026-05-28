package com.recipe.ai.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipe.ai.data.local.datastore.SecurePreferences
import com.recipe.ai.data.local.datastore.UserPreferences
import com.recipe.ai.data.remote.ai.AiConfigManager
import com.recipe.ai.data.remote.ai.VendorPreset
import com.recipe.ai.domain.model.*
import com.recipe.ai.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsState(
    val apiKey: String = "",
    val darkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val userProfile: UserProfile? = null,
    val displayName: String = "",
    val culinaryGoals: String = "",
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null,
    val selectedVendor: VendorPreset? = null,
    val vendorList: List<VendorPreset> = emptyList(),
    val isTestingConnection: Boolean = false,
    val connectionTestResult: ConnectionTestResult? = null
)

sealed class ConnectionTestResult {
    data object Success : ConnectionTestResult()
    data class Failure(val message: String) : ConnectionTestResult()
}

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val userPreferences: UserPreferences,
    private val aiConfigManager: AiConfigManager,
    private val securePreferences: SecurePreferences
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state

    init {
        loadSettings()
        loadUserProfile()
        migrateApiKey()
        migrateVendor()
    }

    private fun migrateApiKey() {
        viewModelScope.launch {
            userPreferences.migrateApiKeyIfNeeded(securePreferences)
        }
    }

    private fun migrateVendor() {
        viewModelScope.launch {
            userPreferences.migrateVendorIfNeeded()
        }
    }

    private fun loadSettings() {
        val vendors = aiConfigManager.getVendors()
        _state.update { it.copy(vendorList = vendors) }

        viewModelScope.launch {
            securePreferences.apiKey.collect { key ->
                _state.update { it.copy(apiKey = key) }
            }
        }
        viewModelScope.launch {
            userPreferences.selectedVendorName.collect { name ->
                val vendor = vendors.find { it.name == name } ?: vendors.first()
                _state.update { it.copy(selectedVendor = vendor) }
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

    fun onApiKeyChanged(key: String) {
        _state.update { it.copy(apiKey = key) }
    }

    fun onVendorSelected(vendor: VendorPreset) {
        _state.update { it.copy(selectedVendor = vendor) }
    }

    fun testConnection() {
        val vendor = _state.value.selectedVendor ?: return
        val apiKey = _state.value.apiKey
        viewModelScope.launch {
            _state.update { it.copy(isTestingConnection = true, connectionTestResult = null) }
            val result = aiConfigManager.testConnection(vendor.baseUrl, apiKey, vendor.textModel)
            result.fold(
                onSuccess = {
                    _state.update {
                        it.copy(
                            isTestingConnection = false,
                            connectionTestResult = ConnectionTestResult.Success
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            isTestingConnection = false,
                            connectionTestResult = ConnectionTestResult.Failure(
                                error.message ?: "连接失败"
                            )
                        )
                    }
                }
            )
        }
    }

    fun saveApiConfig(apiKey: String) {
        val vendor = _state.value.selectedVendor ?: return
        viewModelScope.launch {
            try {
                _state.update { it.copy(isSaving = true) }
                securePreferences.saveApiKey(apiKey)
                userPreferences.setSelectedVendor(vendor.name)
                _state.update {
                    it.copy(
                        apiKey = apiKey,
                        isSaving = false,
                        saveSuccess = true
                    )
                }
                delay(2000)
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

    fun clearConnectionTestResult() {
        _state.update { it.copy(connectionTestResult = null) }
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
                delay(2000)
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
