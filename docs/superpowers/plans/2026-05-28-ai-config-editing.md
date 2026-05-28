# AI 配置可编辑化 — 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将设置页 AI 配置从硬编码占位改为可编辑、可保存，支持 5 家厂商预设，模型列表通过 /v1/models 动态获取，API Key 加密存储

**Architecture:** 新增 AiConfigManager（模型获取 + 连接测试）、VendorPresets（厂商数据）、SecurePreferences（加密存储），SettingsViewModel 注入 AiConfigManager 并新增防抖获取逻辑，SettingsScreen AI 配置 UI 重做

**Tech Stack:** Kotlin + Jetpack Compose + Material 3 + Hilt + OkHttp + EncryptedSharedPreferences + DataStore

---

### Task 1: 添加 androidx-security-crypto 依赖

**Files:**
- Modify: `gradle/libs.versions.toml`
- Modify: `app/build.gradle.kts`

- [ ] **Step 1: 在版本目录中添加依赖声明**

在 `gradle/libs.versions.toml` 的 `[versions]` 块末尾添加：

```toml
androidx-security-crypto = "1.1.0-alpha06"
```

在 `[libraries]` 块末尾添加：

```toml
androidx-security-crypto = { group = "androidx.security", name = "security-crypto", version.ref = "androidx-security-crypto" }
```

- [ ] **Step 2: 在 app/build.gradle.kts 中添加依赖**

打开 `app/build.gradle.kts`，在 `dependencies` 块中找到其他 `libs.xxx` 依赖，在其附近添加：

```kotlin
implementation(libs.androidx.security.crypto)
```

- [ ] **Step 3: 验证依赖可解析**

Run: `./gradlew app:dependencies --configuration debugRuntimeClasspath 2>&1 | grep security-crypto`
Expected: 输出中包含 `androidx.security:security-crypto` 的版本信息

- [ ] **Step 4: Commit**

```bash
git add gradle/libs.versions.toml app/build.gradle.kts
git commit -m "build: add androidx-security-crypto for encrypted API key storage"
```

---

### Task 2: 创建 VendorPresets.kt

**Files:**
- Create: `app/src/main/java/com/recipe/ai/data/remote/ai/VendorPresets.kt`

- [ ] **Step 1: 创建厂商预设数据文件**

```kotlin
package com.recipe.ai.data.remote.ai

data class VendorPreset(
    val name: String,
    val baseUrl: String,
    val isCustom: Boolean = false
) {
    companion object {
        fun all(): List<VendorPreset> = listOf(
            VendorPreset("OpenAI", "https://api.openai.com/v1"),
            VendorPreset("阿里云 (DashScope)", "https://dashscope.aliyuncs.com/compatible-mode/v1"),
            VendorPreset("DeepSeek", "https://api.deepseek.com/v1"),
            VendorPreset("智谱 GLM", "https://open.bigmodel.cn/api/paas/v4"),
            VendorPreset("OpenRouter", "https://openrouter.ai/api/v1"),
            VendorPreset("自定义", "", isCustom = true)
        )

        fun custom(): VendorPreset = all().last()
    }

    val displayName: String get() = if (isCustom) name else "$name ($baseUrl)"
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/remote/ai/VendorPresets.kt
git commit -m "feat: add VendorPresets with 5 AI vendor presets"
```

---

### Task 3: 创建 SecurePreferences + 更新 AppModule

**Files:**
- Create: `app/src/main/java/com/recipe/ai/data/local/datastore/SecurePreferences.kt`
- Modify: `app/src/main/java/com/recipe/ai/di/AppModule.kt`

- [ ] **Step 1: 创建 SecurePreferences**

```kotlin
package com.recipe.ai.data.local.datastore

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SecurePreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context,
        "secure_ai_config",
        masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val _apiKey = MutableStateFlow(prefs.getString(KEY_API_KEY, "") ?: "")
    val apiKey: Flow<String> = _apiKey

    fun saveApiKey(key: String) {
        prefs.edit().putString(KEY_API_KEY, key).apply()
        _apiKey.value = key
    }

    fun getApiKeySync(): String = prefs.getString(KEY_API_KEY, "") ?: ""

    companion object {
        private const val KEY_API_KEY = "api_key"
    }
}
```

- [ ] **Step 2: 在 AppModule 中添加 SecurePreferences 提供方法**

在 `app/src/main/java/com/recipe/ai/di/AppModule.kt` 中添加：

```kotlin
@Provides @Singleton
fun provideSecurePreferences(@ApplicationContext context: Context): SecurePreferences =
    SecurePreferences(context)
```

默认构造函数已加 `@Inject`，Hilt 可以自动注入。为了明确，在 AppModule 中显式提供。

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/local/datastore/SecurePreferences.kt app/src/main/java/com/recipe/ai/di/AppModule.kt
git commit -m "feat: add SecurePreferences for encrypted API key storage"
```

---

### Task 4: 更新 UserPreferences 添加 API Key 迁移

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/data/local/datastore/UserPreferences.kt`

- [ ] **Step 1: 移除 API_KEY 常量和明文 apiKey Flow，添加迁移方法**

修改 `app/src/main/java/com/recipe/ai/data/local/datastore/UserPreferences.kt`：

1. 删除 `companion object` 中的 `val API_KEY = stringPreferencesKey("api_key")` 一行
2. 删除 `apiKey` Flow 属性（第 31-32 行）
3. 删除 `setApiConfig` 中 `it[API_KEY] = key` 一行（第 56 行）
4. 更新 `setApiConfig` 签名和方法体：

```kotlin
// 将第 53 行的方法改为：
suspend fun setApiConfig(baseUrl: String, model: String) {
    context.dataStore.edit {
        it[API_BASE_URL] = baseUrl
        it[MODEL_NAME] = model
    }
}
```

5. 添加迁移方法：

```kotlin
suspend fun migrateApiKeyIfNeeded(securePreferences: SecurePreferences) {
    val oldKey = context.dataStore.data.map { it[API_KEY] ?: "" }.first()
    if (oldKey.isNotEmpty() && securePreferences.getApiKeySync().isEmpty()) {
        securePreferences.saveApiKey(oldKey)
        context.dataStore.edit { it.remove(API_KEY) }
    }
}
```

添加 import：`import kotlinx.coroutines.flow.first`

注意：`API_KEY` 常量仍保留在 companion object 中（用于读取旧值），不删除。

- [ ] **Step 2: 更新所有调用 setApiConfig 的地方**

`SettingsViewModel.kt` 第 90 行 `userPreferences.setApiConfig(baseUrl, apiKey, modelName)` 需要改为新签名。这一步在 Task 8 中一并处理。

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/local/datastore/UserPreferences.kt
git commit -m "feat: remove plaintext API key storage, add migration to SecurePreferences"
```

---

### Task 5: 创建 AiConfigManager

**Files:**
- Create: `app/src/main/java/com/recipe/ai/data/remote/ai/AiConfigManager.kt`

- [ ] **Step 1: 创建 AiConfigManager**

```kotlin
package com.recipe.ai.data.remote.ai

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

data class ModelListResponse(
    val `data`: List<ModelItem>? = null
)

data class ModelItem(
    val id: String
)

@Singleton
class AiConfigManager @Inject constructor(
    private val client: OkHttpClient,
    private val gson: Gson
) {
    fun getVendors(): List<VendorPreset> = VendorPreset.all()

    suspend fun fetchModels(baseUrl: String, apiKey: String): Result<List<String>> {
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
            val body = response.body?.string() ?: ""

            if (!response.isSuccessful) {
                val errorMsg = when (response.code) {
                    401 -> "API Key 无效"
                    404 -> "该厂商不支持模型列表接口"
                    else -> "获取模型列表失败 (${response.code})"
                }
                return Result.failure(Exception(errorMsg))
            }

            val modelResponse = gson.fromJson(body, ModelListResponse::class.java)
            val models = modelResponse.data?.map { it.id } ?: emptyList()

            if (models.isEmpty()) {
                return Result.failure(Exception("该厂商无可用模型"))
            }
            Result.success(models)
        } catch (e: java.net.SocketTimeoutException) {
            Result.failure(Exception("获取模型列表超时，请检查网络"))
        } catch (e: Exception) {
            if (e.message?.contains("API Key") == true || e.message?.contains("不支持") == true) {
                Result.failure(e)
            } else {
                Result.failure(Exception("模型列表解析失败"))
            }
        }
    }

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

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/remote/ai/AiConfigManager.kt
git commit -m "feat: add AiConfigManager for model fetching and connection testing"
```

---

### Task 6: 编写 AiConfigManager 单元测试

**Files:**
- Create: `app/src/test/java/com/recipe/ai/data/remote/ai/AiConfigManagerTest.kt`

- [ ] **Step 1: 创建测试文件**

```kotlin
package com.recipe.ai.data.remote.ai

import com.google.gson.Gson
import okhttp3.OkHttpClient
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.net.SocketTimeoutException

class AiConfigManagerTest {

    private lateinit var server: MockWebServer
    private lateinit var manager: AiConfigManager

    @Before
    fun setup() {
        server = MockWebServer()
        val client = OkHttpClient.Builder().build()
        manager = AiConfigManager(client, Gson())
    }

    @After
    fun teardown() {
        server.shutdown()
    }

    @Test
    fun `fetchModels returns model list on successful response`() {
        server.enqueue(MockResponse()
            .setResponseCode(200)
            .setBody("""{"data":[{"id":"model-a"},{"id":"model-b"}]}""")
        )
        server.start()

        val result = manager.fetchModels(server.url("/").toString().trimEnd('/'), "test-key")
        assertTrue(result.isSuccess)
        assertEquals(listOf("model-a", "model-b"), result.getOrDefault(emptyList()))
    }

    @Test
    fun `fetchModels returns failure on 401`() {
        server.enqueue(MockResponse().setResponseCode(401))
        server.start()

        val result = manager.fetchModels(server.url("/").toString().trimEnd('/'), "bad-key")
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("API Key 无效") == true)
    }

    @Test
    fun `fetchModels returns failure on 404`() {
        server.enqueue(MockResponse().setResponseCode(404))
        server.start()

        val result = manager.fetchModels(server.url("/").toString().trimEnd('/'), "test-key")
        assertTrue(result.isFailure)
        assertTrue(result.exceptionOrNull()?.message?.contains("不支持") == true)
    }

    @Test
    fun `testConnection returns success on 200`() {
        server.enqueue(MockResponse().setResponseCode(200).setBody("""{}"""))
        server.start()

        val result = manager.testConnection(server.url("/").toString().trimEnd('/'), "test-key")
        assertTrue(result.isSuccess)
        assertEquals(true, result.getOrDefault(false))
    }

    @Test
    fun `testConnection returns failure on non-200`() {
        server.enqueue(MockResponse().setResponseCode(500))
        server.start()

        val result = manager.testConnection(server.url("/").toString().trimEnd('/'), "test-key")
        assertTrue(result.isFailure)
    }

    @Test
    fun `getVendors returns 6 items including custom`() {
        val vendors = manager.getVendors()
        assertEquals(6, vendors.size)
        assertTrue(vendors.last().isCustom)
    }
}
```

- [ ] **Step 2: 确认测试依赖**

检查 `app/build.gradle.kts` 中是否已有 MockWebServer 的 test 依赖。如果没有，运行 `./gradlew app:dependencies --configuration testRuntimeClasspath 2>&1 | grep mockwebserver` 检查。OkHttp 4.x 的 `mockwebserver` 是独立 artifact，需要添加到版本目录。

在 `gradle/libs.versions.toml` `[libraries]` 中添加：

```toml
okhttp-mockwebserver = { group = "com.squareup.okhttp3", name = "mockwebserver3", version.ref = "okhttp" }
```

在 `app/build.gradle.kts` `dependencies` 中已有 test 依赖的地方添加：

```kotlin
testImplementation(libs.okhttp.mockwebserver)
```

(注：`mockwebserver3` 是 OkHttp 4.x 的正确 artifact 名)

- [ ] **Step 3: 运行测试**

Run: `./gradlew test --tests "com.recipe.ai.data.remote.ai.AiConfigManagerTest"`
Expected: 6 tests PASS

- [ ] **Step 4: Commit**

```bash
git add app/src/test/java/com/recipe/ai/data/remote/ai/AiConfigManagerTest.kt gradle/libs.versions.toml app/build.gradle.kts
git commit -m "test: add AiConfigManager unit tests with MockWebServer"
```

---

### Task 7: 编写 SecurePreferences 和 VendorPresets 单元测试

**Files:**
- Create: `app/src/test/java/com/recipe/ai/data/local/datastore/SecurePreferencesTest.kt`
- Create: `app/src/test/java/com/recipe/ai/data/remote/ai/VendorPresetsTest.kt`

- [ ] **Step 1: VendorPresets 测试**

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
    fun `non-custom vendors have URL starting with https`() {
        VendorPreset.all().filter { !it.isCustom }.forEach { vendor ->
            assertTrue("${vendor.name} URL not https: ${vendor.baseUrl}",
                vendor.baseUrl.startsWith("https://"))
        }
    }

    @Test
    fun `custom vendor has empty URL`() {
        val custom = VendorPreset.custom()
        assertTrue(custom.isCustom)
        assertEquals("", custom.baseUrl)
    }

    @Test
    fun `exactly 5 vendors plus 1 custom`() {
        val all = VendorPreset.all()
        assertEquals(6, all.size)
        assertEquals(5, all.count { !it.isCustom })
        assertEquals(1, all.count { it.isCustom })
    }
}
```

- [ ] **Step 2: SecurePreferences 测试说明**

`SecurePreferences` 依赖 `EncryptedSharedPreferences`，需要 Android 设备或 Robolectric 才能运行。纯 JVM 单元测试中不对其做测试，加密存储的正确性由集成测试/手动验收保证。测试文件保留为空壳或跳过。

```kotlin
package com.recipe.ai.data.local.datastore

import org.junit.Assert.*
import org.junit.Test

class SecurePreferencesTest {
    @Test
    fun `placeholder - EncryptedSharedPreferences requires Android runtime`() {
        assertTrue(true)
    }
}
```

- [ ] **Step 3: 运行测试**

Run: `./gradlew test --tests "com.recipe.ai.data.remote.ai.VendorPresetsTest"`
Expected: 4 tests PASS

- [ ] **Step 4: Commit**

```bash
git add app/src/test/java/com/recipe/ai/data/remote/ai/VendorPresetsTest.kt app/src/test/java/com/recipe/ai/data/local/datastore/SecurePreferencesTest.kt
git commit -m "test: add VendorPresets unit tests"
```

---

### Task 8: 更新 SettingsViewModel

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/ui/settings/SettingsViewModel.kt`

- [ ] **Step 1: 更新 SettingsState 新增字段，重写 SettingsViewModel**

用以下完整内容替换 `app/src/main/java/com/recipe/ai/ui/settings/SettingsViewModel.kt`：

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
    // AI 配置新增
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
```

关键变更：
- 移除旧的 `loadSettings()` 中 `userPreferences.apiKey` 监听，改为监听 `securePreferences.apiKey`
- 移除旧的 `updateApiConfig()`，新增 `saveApiConfig()` 使用加密存储
- 新增 `onBaseUrlChanged`、`onApiKeyChanged`、`onVendorSelected`、`refreshModels`、`testConnection`、`clearConnectionTestResult`
- 新增防抖逻辑 `setupModelAutoFetch()` 使用 `SharedFlow` + `debounce(500)`

- [ ] **Step 2: 验证编译**

Run: `./gradlew compileDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/settings/SettingsViewModel.kt
git commit -m "feat: add AI config management to SettingsViewModel with debounce and encrypted storage"
```

---

### Task 9: 编写 SettingsViewModel 单元测试

**Files:**
- Create: `app/src/test/java/com/recipe/ai/ui/settings/SettingsViewModelTest.kt`
- Add test dependency: `kotlinx-coroutines-test`、`mockk`

- [ ] **Step 0: 添加测试依赖**

在 `gradle/libs.versions.toml` 的 `[versions]` 中添加：
```toml
mockk = "1.13.12"
```
在 `[libraries]` 中添加：
```toml
kotlinx-coroutines-test = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-test", version.ref = "coroutines" }
mockk = { group = "io.mockk", name = "mockk", version.ref = "mockk" }
```
在 `app/build.gradle.kts` 的 `dependencies` 中已有测试依赖区域添加：
```kotlin
testImplementation(libs.kotlinx.coroutines.test)
testImplementation(libs.mockk)
```

- [ ] **Step 1: 创建测试文件**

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

        every { userPreferences.apiBaseUrl } returns flowOf("")
        every { userPreferences.modelName } returns flowOf("")
        every { userPreferences.darkMode } returns flowOf(false)
        every { userPreferences.notificationsEnabled } returns flowOf(true)
        every { userPreferences.displayName } returns flowOf("")
        every { userPreferences.culinaryGoals } returns flowOf("")
        every { securePreferences.apiKey } returns flowOf("")
        every { aiConfigManager.getVendors() } returns VendorPreset.all()
        coEvery { userPreferences.migrateApiKeyIfNeeded(any()) } just runs
        coEvery { userPreferences.setApiConfig(any(), any()) } just runs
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
    fun `onVendorSelected auto-fills base URL for preset vendor`() =
        runTest {
            val vendor = VendorPreset.all().first { !it.isCustom }
            viewModel.onVendorSelected(vendor)

            val state = viewModel.state.first()
            assertEquals(vendor.baseUrl, state.apiBaseUrl)
            assertEquals(vendor, state.selectedVendor)
        }

    @Test
    fun `onVendorSelected clears base URL for custom vendor`() =
        runTest {
            viewModel.onVendorSelected(VendorPreset.custom())

            val state = viewModel.state.first()
            assertEquals("", state.apiBaseUrl)
        }

    @Test
    fun `saveApiConfig calls secure preferences and user preferences`() =
        runTest {
            viewModel.saveApiConfig("https://api.test.com/v1", "sk-test", "test-model")

            testDispatcher.scheduler.advanceUntilIdle()

            coVerify { securePreferences.saveApiKey("sk-test") }
            coVerify { userPreferences.setApiConfig("https://api.test.com/v1", "test-model") }
        }

    @Test
    fun `testConnection updates state on success`() =
        runTest {
            coEvery { aiConfigManager.testConnection(any(), any()) } returns Result.success(true)

            viewModel.testConnection("https://api.test.com/v1", "sk-test")

            testDispatcher.scheduler.advanceUntilIdle()

            val result = viewModel.state.first().connectionTestResult
            assertTrue(result is ConnectionTestResult.Success)
        }

    @Test
    fun `testConnection updates state on failure`() =
        runTest {
            coEvery { aiConfigManager.testConnection(any(), any()) } returns
                Result.failure(Exception("连接失败"))

            viewModel.testConnection("https://api.test.com/v1", "bad-key")

            testDispatcher.scheduler.advanceUntilIdle()

            val result = viewModel.state.first().connectionTestResult
            assertTrue(result is ConnectionTestResult.Failure)
            assertEquals("连接失败", (result as ConnectionTestResult.Failure).message)
        }
}
```

- [ ] **Step 2: 运行测试**

Run: `./gradlew test --tests "com.recipe.ai.ui.settings.SettingsViewModelTest"`
Expected: 5 tests PASS

- [ ] **Step 3: Commit**

```bash
git add app/src/test/java/com/recipe/ai/ui/settings/SettingsViewModelTest.kt gradle/libs.versions.toml app/build.gradle.kts
git commit -m "test: add SettingsViewModel AI config tests"
```

---

### Task 10: 重做 SettingsScreen AI 配置 UI

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/ui/settings/SettingsScreen.kt`

- [ ] **Step 1: 重写 AI 配置区域**

在 `SettingsScreen.kt` 中，将第 225-346 行（AI Configuration Section 整块）替换为以下内容。

需要新增的 import：
```kotlin
import com.recipe.ai.data.remote.ai.VendorPreset
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.CheckCircle
```

删除第 44-56 行（旧的 AI 配置本地状态），替换为：

```kotlin
// AI 配置本地状态
var baseUrl by remember { mutableStateOf(state.apiBaseUrl) }
var apiKey by remember { mutableStateOf(state.apiKey) }
var selectedModel by remember { mutableStateOf(state.modelName) }
var apiKeyVisible by remember { mutableStateOf(false) }
var vendorDropdownExpanded by remember { mutableStateOf(false) }
var modelDropdownExpanded by remember { mutableStateOf(false) }
var isModelManualInput by remember { mutableStateOf(false) }

LaunchedEffect(state.apiBaseUrl, state.apiKey, state.modelName) {
    baseUrl = state.apiBaseUrl
    apiKey = state.apiKey
    selectedModel = state.modelName
}

// 当获取失败时切换到手动输入模式
LaunchedEffect(state.modelFetchError) {
    if (state.modelFetchError != null) {
        isModelManualInput = true
    }
}

// 当模型列表获取成功时退出手动输入模式
LaunchedEffect(state.availableModels) {
    if (state.availableModels.isNotEmpty()) {
        isModelManualInput = false
    }
}
```

替换 AI Configuration Section（第 227-346 行）：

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
                    value = state.selectedVendor?.name ?: "请选择厂商",
                    onValueChange = { },
                    readOnly = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { vendorDropdownExpanded = true },
                    shape = RoundedCornerShape(8.dp),
                    trailingIcon = {
                        Icon(Icons.Filled.KeyboardArrowDown, "展开")
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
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
                                    if (vendor.baseUrl.isNotEmpty()) {
                                        Text(
                                            vendor.baseUrl,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline
                                        )
                                    }
                                }
                            },
                            onClick = {
                                viewModel.onVendorSelected(vendor)
                                baseUrl = vendor.baseUrl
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

        // 2. API Base URL
        Column {
            Text(
                "API 基础 URL",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline
            )
            Spacer(Modifier.height(4.dp))
            OutlinedTextField(
                value = baseUrl,
                onValueChange = {
                    baseUrl = it
                    viewModel.onBaseUrlChanged(it)
                },
                placeholder = { Text("https://api.openai.com/v1") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                colors = OutlinedTextFieldDefaults.colors(
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                )
            )
        }

        // 3. API Key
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

        // 4. 模型名称
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "模型名称",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
                TextButton(
                    onClick = { viewModel.refreshModels() },
                    enabled = baseUrl.isNotBlank() && apiKey.isNotBlank() && !state.isFetchingModels,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Icon(
                        Icons.Filled.Refresh,
                        contentDescription = "刷新模型列表",
                        modifier = Modifier.size(16.dp),
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "刷新列表",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            Spacer(Modifier.height(4.dp))
            if (isModelManualInput) {
                // 手动输入模式
                OutlinedTextField(
                    value = selectedModel,
                    onValueChange = {
                        selectedModel = it
                        viewModel.onModelSelected(it)
                    },
                    placeholder = { Text("请输入模型名称") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                    )
                )
            } else {
                // 下拉选择模式
                Box {
                    OutlinedTextField(
                        value = selectedModel.ifEmpty { "请先配置 URL 和 Key" },
                        onValueChange = { },
                        readOnly = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { modelDropdownExpanded = state.availableModels.isNotEmpty() },
                        shape = RoundedCornerShape(8.dp),
                        trailingIcon = {
                            if (state.isFetchingModels) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Filled.KeyboardArrowDown, "展开")
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                            focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        )
                    )
                    DropdownMenu(
                        expanded = modelDropdownExpanded && state.availableModels.isNotEmpty(),
                        onDismissRequest = { modelDropdownExpanded = false },
                        modifier = Modifier.fillMaxWidth(0.9f)
                    ) {
                        state.availableModels.forEach { model ->
                            DropdownMenuItem(
                                text = { Text(model) },
                                onClick = {
                                    selectedModel = model
                                    viewModel.onModelSelected(model)
                                    modelDropdownExpanded = false
                                },
                                leadingIcon = if (model == selectedModel) {
                                    { Icon(Icons.Filled.CheckCircle, "已选", tint = MaterialTheme.colorScheme.primary) }
                                } else null
                            )
                        }
                    }
                }
            }
        }

        // 5. 连接测试结果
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
                            "连接成功，可用模型 ${result.modelCount} 个",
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

        // 6. 操作按钮
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = {
                    viewModel.testConnection(baseUrl, apiKey)
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(8.dp),
                enabled = baseUrl.isNotBlank() && apiKey.isNotBlank() && !state.isTestingConnection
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
                onClick = {
                    viewModel.saveApiConfig(baseUrl, apiKey, selectedModel)
                },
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

删除第 44-56 行旧的本地状态代码块，用新的替换（已在上面给出）。

- [ ] **Step 2: 验证编译**

Run: `./gradlew compileDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/settings/SettingsScreen.kt
git commit -m "feat: redesign AI config UI with vendor selector, dynamic model list, and connection test"
```

---

### Task 11: 更新 AiService 从 SecurePreferences 读取 API Key

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/data/remote/ai/AiService.kt`

- [ ] **Step 1: 修改 AiService**

用以下内容替换 `app/src/main/java/com/recipe/ai/data/remote/ai/AiService.kt`：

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

@Singleton
class AiService @Inject constructor(
    private val client: OkHttpClient,
    private val gson: Gson,
    private val userPreferences: UserPreferences,
    private val securePreferences: SecurePreferences
) {
    suspend fun chat(messages: List<ChatMessage>): String {
        val baseUrl = userPreferences.apiBaseUrl.first()
        val apiKey = securePreferences.apiKey.first()
        val model = userPreferences.modelName.first()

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

关键变更：新增 `securePreferences` 注入，API Key 读取从 `userPreferences.apiKey.first()` 改为 `securePreferences.apiKey.first()`。

- [ ] **Step 2: 验证编译**

Run: `./gradlew compileDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/remote/ai/AiService.kt
git commit -m "feat: switch AiService to read API key from encrypted storage"
```
