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
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.delay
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
    val error: String? = null,
    val selectedVendor: VendorPreset? = null,
    val vendorList: List<VendorPreset> = emptyList(),
    val availableModels: List<String> = emptyList(),
    val isFetchingModels: Boolean = false,
    val isTestingConnection: Boolean = false,
    val connectionTestResult: ConnectionTestResult? = null,
    val modelFetchError: String? = null
)

sealed class ConnectionTestResult {
    data class Success(val modelCount: Int) : ConnectionTestResult()
    data class Failure(val message: String) : ConnectionTestResult()
}

@OptIn(FlowPreview::class)
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val userPreferences: UserPreferences,
    private val aiConfigManager: AiConfigManager,
    private val securePreferences: SecurePreferences
) : ViewModel() {

    private val _state = MutableStateFlow(SettingsState())
    val state: StateFlow<SettingsState> = _state

    private val _baseUrlChanges = MutableSharedFlow<String>(extraBufferCapacity = 1)
    private val _apiKeyChanges = MutableSharedFlow<String>(extraBufferCapacity = 1)

    init {
        loadSettings()
        loadUserProfile()
        setupModelAutoFetch()
        migrateApiKey()
    }

    private fun migrateApiKey() {
        viewModelScope.launch {
            userPreferences.migrateApiKeyIfNeeded(securePreferences)
        }
    }

    private fun loadSettings() {
        _state.update { it.copy(vendorList = aiConfigManager.getVendors()) }

        viewModelScope.launch {
            securePreferences.apiKey.collect { key ->
                _state.update { it.copy(apiKey = key) }
            }
        }
        viewModelScope.launch {
            userPreferences.apiBaseUrl.collect { baseUrl ->
                _state.update { it.copy(apiBaseUrl = baseUrl) }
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

    private fun setupModelAutoFetch() {
        viewModelScope.launch {
            _baseUrlChanges
                .onSubscription { emit(_state.value.apiBaseUrl) }
                .debounce(500)
                .collect { url ->
                    val key = _state.value.apiKey
                    if (url.isNotBlank() && key.isNotBlank()) {
                        fetchModels(url, key)
                    }
                }
        }
        viewModelScope.launch {
            _apiKeyChanges
                .onSubscription { emit(_state.value.apiKey) }
                .debounce(500)
                .collect { key ->
                    val url = _state.value.apiBaseUrl
                    if (url.isNotBlank() && key.isNotBlank()) {
                        fetchModels(url, key)
                    }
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

    fun onBaseUrlChanged(url: String) {
        _state.update { it.copy(apiBaseUrl = url) }
        _baseUrlChanges.tryEmit(url)
    }

    fun onApiKeyChanged(key: String) {
        _state.update { it.copy(apiKey = key) }
        _apiKeyChanges.tryEmit(key)
    }

    fun onVendorSelected(vendor: VendorPreset) {
        _state.update { it.copy(selectedVendor = vendor) }
        if (vendor.isCustom) {
            onBaseUrlChanged("")
        } else {
            onBaseUrlChanged(vendor.baseUrl)
        }
    }

    fun onModelSelected(model: String) {
        _state.update { it.copy(modelName = model) }
    }

    fun refreshModels() {
        val url = _state.value.apiBaseUrl
        val key = _state.value.apiKey
        if (url.isNotBlank() && key.isNotBlank()) {
            fetchModels(url, key)
        }
    }

    private fun fetchModels(baseUrl: String, apiKey: String) {
        viewModelScope.launch {
            _state.update { it.copy(isFetchingModels = true, modelFetchError = null) }
            val result = aiConfigManager.fetchModels(baseUrl, apiKey)
            result.fold(
                onSuccess = { models ->
                    _state.update {
                        it.copy(
                            availableModels = models,
                            isFetchingModels = false,
                            modelFetchError = null
                        )
                    }
                },
                onFailure = { error ->
                    _state.update {
                        it.copy(
                            isFetchingModels = false,
                            modelFetchError = error.message
                        )
                    }
                }
            )
        }
    }

    fun testConnection(baseUrl: String, apiKey: String) {
        viewModelScope.launch {
            _state.update { it.copy(isTestingConnection = true, connectionTestResult = null) }
            val result = aiConfigManager.testConnection(baseUrl, apiKey)
            result.fold(
                onSuccess = {
                    _state.update {
                        it.copy(
                            isTestingConnection = false,
                            connectionTestResult = ConnectionTestResult.Success(
                                _state.value.availableModels.size
                            )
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

    fun saveApiConfig(baseUrl: String, apiKey: String, modelName: String) {
        viewModelScope.launch {
            try {
                _state.update { it.copy(isSaving = true) }
                securePreferences.saveApiKey(apiKey)
                userPreferences.setApiConfig(baseUrl, modelName)
                _state.update {
                    it.copy(
                        apiBaseUrl = baseUrl,
                        apiKey = apiKey,
                        modelName = modelName,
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
