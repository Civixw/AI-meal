# 设置页 AI 配置可编辑化 — 设计文档

## 目标

将设置页 AI 配置区域从硬编码占位改为可编辑、可保存，支持国产大模型厂商，模型列表从 API 动态获取。

## 当前状态

- `SettingsScreen` 中 AI 配置 UI 存在但模型列表硬编码（`gpt-4o-mini`、`gpt-4-turbo-preview`、`gpt-3.5-turbo`、`claude-3-opus`）
- `SettingsViewModel.updateApiConfig()` 和 `UserPreferences.setApiConfig()` 已实现保存逻辑
- API Key 明文存储在 DataStore Preferences 中
- `AiService.chat()` 读取 DataStore 中的配置，调用 OpenAI 兼容 `/chat/completions` 端点

## 架构

### 新增文件

| 文件 | 职责 |
|------|------|
| `data/remote/ai/VendorPresets.kt` | 厂商预设数据类 + 5 家厂商常量 |
| `data/remote/ai/AiConfigManager.kt` | 核心逻辑：厂商预设提供、模型列表获取、连接测试 |
| `data/local/datastore/SecurePreferences.kt` | EncryptedSharedPreferences 封装，加密存储 API Key |

### 修改文件

| 文件 | 改动 |
|------|------|
| `data/local/datastore/UserPreferences.kt` | API Key 读写改为委托 SecurePreferences |
| `ui/settings/SettingsViewModel.kt` | 注入 AiConfigManager，新增模型获取/测试连接状态和方法 |
| `ui/settings/SettingsScreen.kt` | AI 配置 UI 重做：厂商选择、模型动态下拉、测试按钮 |

### 依赖关系

```
SettingsScreen
  └─> SettingsViewModel
        ├─> UserPreferences (Base URL、Model Name → DataStore)
        ├─> AiConfigManager
        │     ├─> VendorPresets (静态数据)
        │     └─> OkHttpClient (调用 /v1/models)
        └─> UserRepository (不变)

AiService (现有，修改读取来源)
  ├─> UserPreferences (baseUrl、modelName)
  └─> SecurePreferences (apiKey，替代原 UserPreferences.apiKey)
```

## AiConfigManager 设计

```kotlin
@Singleton
class AiConfigManager @Inject constructor(
    private val client: OkHttpClient,
    private val gson: Gson
) {
    fun getVendors(): List<VendorPreset>
    suspend fun fetchModels(baseUrl: String, apiKey: String): Result<List<String>>
    suspend fun testConnection(baseUrl: String, apiKey: String): Result<Boolean>
}
```

### 方法说明

| 方法 | 说明 |
|------|------|
| `getVendors()` | 返回 5 家厂商 + 自定义选项 |
| `fetchModels(baseUrl, apiKey)` | 调用 `GET {baseUrl}/models`，解析 `data[].id` 返回模型 ID 列表 |
| `testConnection(baseUrl, apiKey)` | 调用 `/v1/models`，200 即成功，否则返回错误信息 |

### fetchModels 实现细节

- 标准 OpenAI 格式：`GET {baseUrl}/models`，返回 `{"data": [{"id": "model-name", ...}]}`
- 兼容厂商差异：部分厂商返回 `code`/`msg` 外层包装，需额外适配
- 超时：10 秒

## 厂商预设

| 厂商 | Base URL |
|------|----------|
| OpenAI | `https://api.openai.com/v1` |
| 阿里云 (DashScope) | `https://dashscope.aliyuncs.com/compatible-mode/v1` |
| DeepSeek | `https://api.deepseek.com/v1` |
| 智谱 GLM | `https://open.bigmodel.cn/api/paas/v4` |
| OpenRouter | `https://openrouter.ai/api/v1` |
| 自定义 | 用户手动输入 |

选择厂商后自动填入 Base URL；选择"自定义"时清空 Base URL 供手动输入。

## SettingsState 新增字段

```kotlin
data class SettingsState(
    // ...现有字段不变...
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
```

## 数据流

```
选择厂商 → 自动填入 Base URL
                ↓
        防抖 500ms → fetchModels()
                       ├─ 成功 → availableModels 更新 → 下拉框刷新
                       └─ 失败 → modelFetchError → Snackbar + 模型框降级为可编辑文本

修改 API Key → 防抖 500ms → fetchModels() （同上）

点击测试连接 → testConnection()
                  ├─ 200 OK → ConnectionTestResult.Success → 绿色提示
                  └─ 失败   → ConnectionTestResult.Failure → 红色错误

点击保存 → SecurePreferences.saveApiKey() → UserPreferences.setApiConfig()
           → Snackbar "保存成功"
```

### 防抖实现

SettingsViewModel 内使用 `MutableStateFlow` 监听 Base URL 和 API Key 变更，`debounce(500)` 后触发 `fetchModels()`。

## UI 设计

### AI 配置区域布局（从上到下）

1. **AI 厂商** — 下拉选择框（OutlinedTextField + DropdownMenu）
2. **API 基础 URL** — 可编辑文本框，选择厂商时自动填充，选择自定义时手动输入
3. **API 密钥** — 密码输入框，带可见性切换图标
4. **模型名称** — 标签右侧有刷新按钮（🔄 刷新列表）；动态下拉框，获取成功时展示列表，获取中显示 spinner，失败时变为可编辑文本框
5. **测试连接按钮** — Outlined 样式，点击后显示结果（绿色成功/红色失败文字）
6. **保存配置按钮** — 主色填充，保存所有配置

### 状态展示

| 状态 | 模型下拉框表现 |
|------|---------------|
| 初始/未配置 | 空下拉，提示"请先配置 URL 和 Key" |
| 获取中 | trailing icon 显示 CircularProgressIndicator |
| 获取成功 | 下拉展示模型列表，选中当前模型 |
| 获取失败 | 变为普通 OutlinedTextField，可手动输入 |
| 手动输入过 | 保持手动输入的文本，刷新按钮可重新尝试获取 |

## 安全存储

### SecurePreferences

```kotlin
class SecurePreferences @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val masterKey = MasterKey.Builder(context)
        .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
        .build()

    private val prefs = EncryptedSharedPreferences.create(
        context, "secure_ai_config", masterKey,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    fun saveApiKey(key: String)
    fun getApiKey(): Flow<String>
}
```

### 迁移策略

`UserPreferences` 中 `apiKey` 字段保留读取方法，首次读取时检测旧明文 Key 是否存在：
1. 读取 DataStore 中旧 Key
2. 若非空且 SecurePreferences 中为空 → 迁移到 SecurePreferences
3. 删除 DataStore 中旧 Key
4. 后续读写均通过 SecurePreferences

`AiService.chat()` 改为从 SecurePreferences 读取 API Key。

## 依赖变更

新增 `gradle/libs.versions.toml`：

```toml
[versions]
androidx-security-crypto = "1.1.0-alpha06"

[libraries]
androidx-security-crypto = { group = "androidx.security", name = "security-crypto", version.ref = "androidx-security-crypto" }
```

## 错误处理

| 场景 | 处理 |
|------|------|
| `/v1/models` 网络超时 | Snackbar "获取模型列表超时，请检查网络"，模型框降级为手动输入 |
| `/v1/models` 返回 401 | Snackbar "API Key 无效"，模型框降级 |
| `/v1/models` 返回 404 | Snackbar "该厂商不支持模型列表接口"，模型框降级 |
| 保存时加密失败 | Snackbar "保存失败: {message}" |
| 厂商返回格式不兼容 | Snackbar "模型列表解析失败"，模型框降级 |

## 测试策略

| 测试对象 | 测试类型 | 内容 |
|----------|----------|------|
| VendorPresets | Unit | 验证 5 家厂商 URL 格式和 name 非空 |
| AiConfigManager.fetchModels() | Unit | Mock OkHttpClient，验证成功 JSON 解析、401/404/超时 |
| AiConfigManager.testConnection() | Unit | 验证 200→Success、非 200→Failure |
| SecurePreferences | Unit | 使用 Android Test 加密支持验证读写 |
| SettingsViewModel | Unit | Mock AiConfigManager，验证防抖、状态变更、错误降级 |
| UI | 手动 | 各交互状态验收 |
