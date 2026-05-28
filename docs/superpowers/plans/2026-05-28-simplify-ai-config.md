# Simplify AI Config Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Simplify AI config from "vendor + base URL + model name" to "vendor + API key", with models hardcoded per vendor.

**Architecture:** VendorPreset gains visionModel/textModel fields. AiConfigManager loses fetchModels. SettingsState drops model-related fields. AiService gains an AiTask enum to select the right model per call. SettingsScreen removes base URL and model selector UI.

**Tech Stack:** Kotlin, Jetpack Compose, Hilt, DataStore, OkHttp

---

### Task 1: Update VendorPreset with hardcoded models

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/data/remote/ai/VendorPresets.kt`
- Modify: `app/src/test/java/com/recipe/ai/data/remote/ai/VendorPresetsTest.kt`

- [ ] **Step 1: Rewrite VendorPreset data class**

Replace the entire file:

```kotlin
package com.recipe.ai.data.remote.ai

data class VendorPreset(
    val name: String,
    val baseUrl: String,
    val visionModel: String,
    val textModel: String
) {
    companion object {
        fun all(): List<VendorPreset> = listOf(
            VendorPreset(
                name = "OpenAI",
                baseUrl = "https://api.openai.com/v1",
                visionModel = "gpt-4o-mini",
                textModel = "gpt-4.1-mini"
            ),
            VendorPreset(
                name = "阿里云 (DashScope)",
                baseUrl = "https://dashscope.aliyuncs.com/compatible-mode/v1",
                visionModel = "qwen-vl-max",
                textModel = "qwen-max"
            ),
            VendorPreset(
                name = "智谱 GLM",
                baseUrl = "https://open.bigmodel.cn/api/paas/v4",
                visionModel = "GLM-4V-Flash",
                textModel = "GLM-4-Plus"
            )
        )
    }

    val displayName: String get() = "$name (支持识图 + 智能推荐)"
}
```

- [ ] **Step 2: Rewrite VendorPresetsTest**

Replace the entire file:

```kotlin
package com.recipe.ai.data.remote.ai

import org.junit.Assert.*
import org.junit.Test

class VendorPresetsTest {

    @Test
    fun `all vendors have non-empty name`() {
        VendorPreset.all().forEach { vendor ->
            assertTrue("${vendor.name} has empty name", vendor.name.isNotEmpty())
        }
    }

    @Test
    fun `all vendors have URL starting with https`() {
        VendorPreset.all().forEach { vendor ->
            assertTrue(
                "${vendor.name} URL not https: ${vendor.baseUrl}",
                vendor.baseUrl.startsWith("https://")
            )
        }
    }

    @Test
    fun `all vendors have non-empty vision model`() {
        VendorPreset.all().forEach { vendor ->
            assertTrue("${vendor.name} has empty visionModel", vendor.visionModel.isNotEmpty())
        }
    }

    @Test
    fun `all vendors have non-empty text model`() {
        VendorPreset.all().forEach { vendor ->
            assertTrue("${vendor.name} has empty textModel", vendor.textModel.isNotEmpty())
        }
    }

    @Test
    fun `exactly 3 vendors`() {
        assertEquals(3, VendorPreset.all().size)
    }
}
```

- [ ] **Step 3: Run tests to verify**

Run: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew test --tests "com.recipe.ai.data.remote.ai.VendorPresetsTest"`
Expected: All 5 tests PASS

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/remote/ai/VendorPresets.kt app/src/test/java/com/recipe/ai/data/remote/ai/VendorPresetsTest.kt
git commit -m "refactor: hardcode vision and text models into VendorPreset, reduce to 3 vendors"
```

---

### Task 2: Simplify AiConfigManager (remove fetchModels)

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/data/remote/ai/AiConfigManager.kt`
- Modify: `app/src/test/java/com/recipe/ai/data/remote/ai/AiConfigManagerTest.kt`

- [ ] **Step 1: Remove fetchModels and ModelListResponse from AiConfigManager**

Replace the entire file:

```kotlin
package com.recipe.ai.data.remote.ai

import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AiConfigManager @Inject constructor(
    private val client: OkHttpClient
) {
    fun getVendors(): List<VendorPreset> = VendorPreset.all()

    suspend fun testConnection(baseUrl: String, apiKey: String): Result<Boolean> {
        return try {
            val url = baseUrl.trimEnd('/') + "/models"
            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Bearer $apiKey")
                .get()
                .build()

            val timeoutClient = client.newBuilder()
                .callTimeout(10, TimeUnit.SECONDS)
                .build()

            val response = timeoutClient.newCall(request).execute()
            if (response.isSuccessful) {
                Result.success(true)
            } else {
                val body = response.body?.string() ?: ""
                Result.failure(Exception("连接失败 (${response.code}): $body"))
            }
        } catch (e: Exception) {
            Result.failure(Exception("连接失败: ${e.message}"))
        }
    }
}
```

- [ ] **Step 2: Rewrite AiConfigManagerTest (remove fetchModels tests, simplify)**

Replace the entire file:

```kotlin
package com.recipe.ai.data.remote.ai

import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AiConfigManagerTest {

    private lateinit var server: MockWebServer
    private lateinit var manager: AiConfigManager

    @Before
    fun setup() {
        server = MockWebServer()
        val client = OkHttpClient.Builder().build()
        manager = AiConfigManager(client)
    }

    @After
    fun teardown() {
        server.shutdown()
    }

    @Test
    fun `testConnection returns success on 200`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{}"""))
        server.start()

        val result = manager.testConnection(server.url("/").toString().trimEnd('/'), "test-key")
        assertTrue(result.isSuccess)
        assertEquals(true, result.getOrDefault(false))
    }

    @Test
    fun `testConnection returns failure on non-200`() = runBlocking {
        server.enqueue(MockResponse().setResponseCode(500))
        server.start()

        val result = manager.testConnection(server.url("/").toString().trimEnd('/'), "test-key")
        assertTrue(result.isFailure)
    }

    @Test
    fun `getVendors returns 3 items`() {
        val vendors = manager.getVendors()
        assertEquals(3, vendors.size)
    }
}
```

- [ ] **Step 3: Run tests to verify**

Run: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew test --tests "com.recipe.ai.data.remote.ai.AiConfigManagerTest"`
Expected: All 3 tests PASS

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/remote/ai/AiConfigManager.kt app/src/test/java/com/recipe/ai/data/remote/ai/AiConfigManagerTest.kt
git commit -m "refactor: remove fetchModels from AiConfigManager, keep only testConnection"
```

---

### Task 3: Update UserPreferences (add selectedVendorName, remove apiBaseUrl/modelName)

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/data/local/datastore/UserPreferences.kt`

- [ ] **Step 1: Update UserPreferences**

Replace the entire file:

```kotlin
package com.recipe.ai.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {

    companion object {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val API_KEY = stringPreferencesKey("api_key")
        val SELECTED_VENDOR = stringPreferencesKey("selected_vendor")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DISPLAY_NAME = stringPreferencesKey("display_name")
        val CULINARY_GOALS = stringPreferencesKey("culinary_goals")
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { it[ONBOARDING_COMPLETED] ?: false }

    val selectedVendorName: Flow<String> = context.dataStore.data
        .map { it[SELECTED_VENDOR] ?: "OpenAI" }

    val darkMode: Flow<Boolean> = context.dataStore.data
        .map { it[DARK_MODE] ?: false }

    val notificationsEnabled: Flow<Boolean> = context.dataStore.data
        .map { it[NOTIFICATIONS_ENABLED] ?: true }

    val displayName: Flow<String> = context.dataStore.data
        .map { it[DISPLAY_NAME] ?: "" }

    val culinaryGoals: Flow<String> = context.dataStore.data
        .map { it[CULINARY_GOALS] ?: "" }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setSelectedVendor(name: String) {
        context.dataStore.edit { it[SELECTED_VENDOR] = name }
    }

    suspend fun migrateVendorIfNeeded() {
        val oldBaseUrl = context.dataStore.data.map {
            it[stringPreferencesKey("api_base_url")] ?: ""
        }.first()
        if (oldBaseUrl.isNotBlank()) {
            val vendorName = when {
                oldBaseUrl.contains("dashscope") -> "阿里云 (DashScope)"
                oldBaseUrl.contains("bigmodel") -> "智谱 GLM"
                else -> "OpenAI"
            }
            val currentVendor = context.dataStore.data.map {
                it[SELECTED_VENDOR]
            }.first()
            if (currentVendor == null) {
                context.dataStore.edit { it[SELECTED_VENDOR] = vendorName }
            }
        }
    }

    suspend fun migrateApiKeyIfNeeded(securePreferences: SecurePreferences) {
        val oldKey = context.dataStore.data.map { it[API_KEY] ?: "" }.first()
        if (oldKey.isNotEmpty() && securePreferences.getApiKeySync().isEmpty()) {
            securePreferences.saveApiKey(oldKey)
            context.dataStore.edit { it.remove(API_KEY) }
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[DARK_MODE] = enabled }
    }

    suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[NOTIFICATIONS_ENABLED] = enabled }
    }

    suspend fun setDisplayName(name: String) {
        context.dataStore.edit { it[DISPLAY_NAME] = name }
    }

    suspend fun setCulinaryGoals(goals: String) {
        context.dataStore.edit { it[CULINARY_GOALS] = goals }
    }
}
```

- [ ] **Step 2: Run all tests to check for compilation errors**

Run: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew test`
Expected: Some tests may fail due to SettingsViewModel still referencing old fields — that's OK, Task 5 will fix them.

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/local/datastore/UserPreferences.kt
git commit -m "refactor: replace apiBaseUrl/modelName with selectedVendorName in UserPreferences"
```

---

### Task 4: Update SettingsState and ConnectionTestResult

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/ui/settings/SettingsViewModel.kt` (SettingsState and ConnectionTestResult only)

- [ ] **Step 1: Update SettingsState and ConnectionTestResult**

Replace `SettingsState` (lines 18-37) and `ConnectionTestResult` (lines 39-42) with:

```kotlin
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
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/settings/SettingsViewModel.kt
git commit -m "refactor: simplify SettingsState, remove model fields, simplify ConnectionTestResult"
```

---

### Task 5: Rewrite SettingsViewModel (remove model logic, add migration)

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/ui/settings/SettingsViewModel.kt`
- Modify: `app/src/test/java/com/recipe/ai/ui/settings/SettingsViewModelTest.kt`

- [ ] **Step 1: Rewrite SettingsViewModel**

Replace the entire file:

```kotlin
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
            val result = aiConfigManager.testConnection(vendor.baseUrl, apiKey)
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
```

Key changes from original:
- Removed `_baseUrlChanges`, `_apiKeyChanges` SharedFlows, `setupModelAutoFetch()`, `fetchModels()`, `refreshModels()`, `onModelSelected()`, `onBaseUrlChanged()`
- `onVendorSelected` no longer sets baseUrl
- `saveApiConfig` only takes `apiKey`, persists vendor name separately
- `testConnection()` reads baseUrl from selected vendor
- `loadSettings` restores vendor from `selectedVendorName`

- [ ] **Step 2: Rewrite SettingsViewModelTest**

Replace the entire file:

```kotlin
package com.recipe.ai.ui.settings

import com.recipe.ai.data.local.datastore.SecurePreferences
import com.recipe.ai.data.local.datastore.UserPreferences
import com.recipe.ai.data.remote.ai.AiConfigManager
import com.recipe.ai.data.remote.ai.VendorPreset
import com.recipe.ai.domain.repository.UserRepository
import io.mockk.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var userRepository: UserRepository
    private lateinit var userPreferences: UserPreferences
    private lateinit var aiConfigManager: AiConfigManager
    private lateinit var securePreferences: SecurePreferences
    private lateinit var viewModel: SettingsViewModel

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        userRepository = mockk(relaxed = true)
        userPreferences = mockk(relaxed = true)
        aiConfigManager = mockk(relaxed = true)
        securePreferences = mockk(relaxed = true)

        every { userPreferences.selectedVendorName } returns flowOf("OpenAI")
        every { userPreferences.darkMode } returns flowOf(false)
        every { userPreferences.notificationsEnabled } returns flowOf(true)
        every { userPreferences.displayName } returns flowOf("")
        every { userPreferences.culinaryGoals } returns flowOf("")
        every { securePreferences.apiKey } returns flowOf("")
        every { aiConfigManager.getVendors() } returns VendorPreset.all()
        coEvery { userPreferences.migrateApiKeyIfNeeded(any()) } just runs
        coEvery { userPreferences.setSelectedVendor(any()) } just runs
        every { userRepository.userProfile } returns flowOf(null)

        viewModel = SettingsViewModel(
            userRepository, userPreferences, aiConfigManager, securePreferences
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `onVendorSelected updates selected vendor in state`() =
        runTest {
            val vendor = VendorPreset.all().first()
            viewModel.onVendorSelected(vendor)
            testDispatcher.scheduler.advanceUntilIdle()

            val state = viewModel.state.first()
            assertEquals(vendor, state.selectedVendor)
        }

    @Test
    fun `saveApiConfig calls secure preferences and sets vendor`() =
        runTest {
            val vendor = VendorPreset.all().first()
            viewModel.onVendorSelected(vendor)
            testDispatcher.scheduler.advanceUntilIdle()

            viewModel.saveApiConfig("sk-test")
            testDispatcher.scheduler.advanceUntilIdle()

            coVerify { securePreferences.saveApiKey("sk-test") }
            coVerify { userPreferences.setSelectedVendor(vendor.name) }
        }

    @Test
    fun `testConnection updates state on success`() =
        runTest {
            coEvery { aiConfigManager.testConnection(any(), any()) } returns Result.success(true)

            viewModel.testConnection()
            testDispatcher.scheduler.advanceUntilIdle()

            val result = viewModel.state.first().connectionTestResult
            assertTrue(result is ConnectionTestResult.Success)
        }

    @Test
    fun `testConnection updates state on failure`() =
        runTest {
            coEvery { aiConfigManager.testConnection(any(), any()) } returns
                Result.failure(Exception("连接失败"))

            viewModel.testConnection()
            testDispatcher.scheduler.advanceUntilIdle()

            val result = viewModel.state.first().connectionTestResult
            assertTrue(result is ConnectionTestResult.Failure)
            assertEquals("连接失败", (result as ConnectionTestResult.Failure).message)
        }
}
```

- [ ] **Step 3: Run tests to verify**

Run: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew test --tests "com.recipe.ai.ui.settings.SettingsViewModelTest"`
Expected: All 4 tests PASS

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/settings/SettingsViewModel.kt app/src/test/java/com/recipe/ai/ui/settings/SettingsViewModelTest.kt
git commit -m "refactor: simplify SettingsViewModel, remove model fetch and base URL logic"
```

---

### Task 6: Update AiService with AiTask enum

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/data/remote/ai/AiService.kt`

- [ ] **Step 1: Add AiTask enum and update chat method**

Replace the entire file:

```kotlin
package com.recipe.ai.data.remote.ai

import com.google.gson.Gson
import com.recipe.ai.data.local.datastore.SecurePreferences
import com.recipe.ai.data.local.datastore.UserPreferences
import kotlinx.coroutines.flow.first
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject
import javax.inject.Singleton

enum class AiTask { RECOMMEND, VISION }

@Singleton
class AiService @Inject constructor(
    private val client: OkHttpClient,
    private val gson: Gson,
    private val userPreferences: UserPreferences,
    private val securePreferences: SecurePreferences
) {
    private fun resolveModel(task: AiTask): String {
        val vendorName = userPreferences.selectedVendorName.first()
        val vendor = VendorPreset.all().find { it.name == vendorName } ?: VendorPreset.all().first()
        return when (task) {
            AiTask.RECOMMEND -> vendor.textModel
            AiTask.VISION -> vendor.visionModel
        }
    }

    suspend fun chat(messages: List<ChatMessage>, task: AiTask = AiTask.RECOMMEND): String {
        val vendorName = userPreferences.selectedVendorName.first()
        val vendor = VendorPreset.all().find { it.name == vendorName } ?: VendorPreset.all().first()
        val baseUrl = vendor.baseUrl
        val apiKey = securePreferences.apiKey.first()
        val model = resolveModel(task)

        val request = ChatRequest(model = model, messages = messages)
        val json = gson.toJson(request)

        val httpRequest = Request.Builder()
            .url("$baseUrl/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(json.toRequestBody("application/json".toMediaType()))
            .build()

        val response = client.newCall(httpRequest).execute()
        val body = response.body?.string() ?: throw Exception("Empty response")
        if (!response.isSuccessful) throw Exception("API error ${response.code}: $body")

        return gson.fromJson(body, ChatResponse::class.java)
            .choices.firstOrNull()?.message?.content ?: throw Exception("No content")
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew compileDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/remote/ai/AiService.kt
git commit -m "feat: add AiTask enum to AiService for per-task model selection"
```

---

### Task 7: Simplify SettingsScreen UI

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/ui/settings/SettingsScreen.kt`

- [ ] **Step 1: Replace local state variables (lines 45-52)**

Remove these local state variables:
```kotlin
var baseUrl by remember { mutableStateOf(state.apiBaseUrl) }
var selectedModel by remember { mutableStateOf(state.modelName) }
var vendorDropdownExpanded by remember { mutableStateOf(false) }
var modelDropdownExpanded by remember { mutableStateOf(false) }
var isModelManualInput by remember { mutableStateOf(false) }
```

Keep only:
```kotlin
var apiKey by remember { mutableStateOf(state.apiKey) }
var apiKeyVisible by remember { mutableStateOf(false) }
var vendorDropdownExpanded by remember { mutableStateOf(false) }
```

- [ ] **Step 2: Replace LaunchedEffect blocks (lines 56-83)**

Remove:
```kotlin
LaunchedEffect(state.apiBaseUrl, state.apiKey, state.modelName) { ... }
LaunchedEffect(state.modelFetchError) { ... }
LaunchedEffect(state.availableModels) { ... }
```

Keep only:
```kotlin
val snackbarHostState = remember { SnackbarHostState() }

LaunchedEffect(state.apiKey) {
    apiKey = state.apiKey
}

LaunchedEffect(state.saveSuccess, state.error) {
    if (state.saveSuccess) {
        snackbarHostState.showSnackbar("保存成功")
    }
    state.error?.let { error ->
        snackbarHostState.showSnackbar(error)
        viewModel.clearError()
    }
}
```

- [ ] **Step 3: Replace the entire AI config section (lines 236-550)**

Replace from `// AI Configuration Section` through the closing of the Card with:

```kotlin
            // AI Configuration Section
            SectionHeader(title = "AI 配置", icon = Icons.Filled.SmartToy)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. AI 厂商选择
                    Column {
                        Text(
                            "AI 厂商",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Spacer(Modifier.height(4.dp))
                        Box {
                            OutlinedTextField(
                                value = state.selectedVendor?.displayName ?: "请选择厂商",
                                onValueChange = { },
                                readOnly = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                trailingIcon = {
                                    Icon(Icons.Filled.KeyboardArrowDown, "展开")
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                )
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { vendorDropdownExpanded = true }
                            )
                            DropdownMenu(
                                expanded = vendorDropdownExpanded,
                                onDismissRequest = { vendorDropdownExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.9f)
                            ) {
                                state.vendorList.forEach { vendor ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(vendor.name, style = MaterialTheme.typography.bodyMedium)
                                                Text(
                                                    "支持识图 + 智能推荐",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.outline
                                                )
                                            }
                                        },
                                        onClick = {
                                            viewModel.onVendorSelected(vendor)
                                            vendorDropdownExpanded = false
                                        },
                                        leadingIcon = if (vendor == state.selectedVendor) {
                                            { Icon(Icons.Filled.CheckCircle, "已选", tint = MaterialTheme.colorScheme.primary) }
                                        } else null
                                    )
                                }
                            }
                        }
                    }

                    // 2. API Key
                    Column {
                        Text(
                            "API 密钥",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Spacer(Modifier.height(4.dp))
                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = {
                                apiKey = it
                                viewModel.onApiKeyChanged(it)
                            },
                            placeholder = { Text("sk-...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            visualTransformation = if (apiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { apiKeyVisible = !apiKeyVisible }) {
                                    Icon(
                                        if (apiKeyVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        "显示/隐藏"
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            )
                        )
                    }

                    // 3. 连接测试结果
                    state.connectionTestResult?.let { result ->
                        when (result) {
                            is ConnectionTestResult.Success -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        "成功",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        "连接成功",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            is ConnectionTestResult.Failure -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Error,
                                        "失败",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        result.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    // 4. 操作按钮
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = { viewModel.testConnection() },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            enabled = state.selectedVendor != null
                                && apiKey.isNotBlank()
                                && !state.isTestingConnection
                        ) {
                            if (state.isTestingConnection) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            Text("测试连接")
                        }
                        Button(
                            onClick = { viewModel.saveApiConfig(apiKey) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            enabled = !state.isSaving
                        ) {
                            if (state.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            Text("保存配置")
                        }
                    }
                }
            }
```

- [ ] **Step 4: Verify compilation**

Run: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew compileDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/settings/SettingsScreen.kt
git commit -m "refactor: simplify AI config UI, remove base URL and model selector"
```

---

### Task 8: Full test suite verification

**Files:**
- None (verification only)

- [ ] **Step 1: Run full test suite**

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew test
```

Expected: All tests PASS. If any fail, diagnose and fix.

- [ ] **Step 2: Verify full build**

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew assembleDebug
```

Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit any remaining fixes**

Only if fixes were needed in Step 1 or 2.
