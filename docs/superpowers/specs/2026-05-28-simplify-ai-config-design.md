# 简化 AI 配置：厂商预设模型

## 目标

将设置页面的 AI 配置从"选厂商 + 填 Base URL + 填模型名"简化为"选厂商 + 填 API Key"，模型由后台按厂商预设，用户无需关心。

## 背景

当前设置页面暴露了 Base URL 和模型名称两个字段，但本应用的两个 AI 场景（食材识图、智能菜谱推荐）对模型的需求是确定的——识图需要视觉模型，推荐需要推理模型。让用户自由选择模型没有实际价值，反而增加配置负担和出错可能。

## 范围

- 修改 `VendorPreset` — 内置 visionModel / textModel
- 修改 `SettingsScreen` — 移除 Base URL、模型选择器
- 修改 `SettingsViewModel` / `SettingsState` — 精简字段
- 修改 `AiConfigManager` — 移除 fetchModels、简化 testConnection
- 修改 `AiService` — 根据任务类型选择对应模型
- 修改 `UserPreferences` — 存储选中的厂商名
- 迁移旧数据

## 厂商预设

| 厂商 | Base URL | 识图模型 | 推荐模型 |
|------|----------|---------|---------|
| OpenAI | `https://api.openai.com/v1` | gpt-4o-mini | gpt-4.1-mini |
| 阿里云 (DashScope) | `https://dashscope.aliyuncs.com/compatible-mode/v1` | qwen-vl-max | qwen-max |
| 智谱 GLM | `https://open.bigmodel.cn/api/paas/v4` | GLM-4V-Flash | GLM-4-Plus |

移除 DeepSeek（API 不支持视觉模型）、OpenRouter、自定义厂商。

## 数据模型

### VendorPreset

```kotlin
data class VendorPreset(
    val name: String,
    val baseUrl: String,
    val visionModel: String,
    val textModel: String
)
```

只保留 3 个预设，去掉 `isCustom` 字段。

### SettingsState

```kotlin
data class SettingsState(
    // 移除: apiBaseUrl, modelName, availableModels, isFetchingModels, modelFetchError
    val apiKey: String = "",
    val selectedVendor: VendorPreset? = null,
    val vendorList: List<VendorPreset> = emptyList(),
    val isTestingConnection: Boolean = false,
    val connectionTestResult: ConnectionTestResult? = null,
    // 保留下面的字段不变
    val darkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val userProfile: UserProfile? = null,
    val displayName: String = "",
    val culinaryGoals: String = "",
    val isSaving: Boolean = false,
    val saveSuccess: Boolean = false,
    val error: String? = null
)

sealed class ConnectionTestResult {
    data object Success : ConnectionTestResult()  // 简化为无参数
    data class Failure(val message: String) : ConnectionTestResult()
}
```

### UserPreferences 存储变更

- **新增**: `selectedVendorName: String` — 记录当前选中的厂商名
- **移除**: `apiBaseUrl`, `modelName`
- **保留**: API Key 仍在 `SecurePreferences` 中

## UI 变更

设置页面 AI 配置区域：

1. 厂商下拉 — 3 个选项，每项显示「厂商名 + 支持识图 + 智能推荐」
2. API Key 输入框 — 带显示/隐藏切换
3. 测试连接按钮 — 只验证连通性，返回成功/失败
4. 保存按钮 — 持久化厂商选择 + API Key

移除：
- Base URL 输入框（从 VendorPreset 读取）
- 模型下拉框 / 手动输入（硬编码）
- 获取模型列表逻辑

## AiConfigManager 变更

```kotlin
// 移除 fetchModels()
// getVendors() 返回 3 个预设厂商
// testConnection() 简化为只验证连通性
suspend fun testConnection(baseUrl: String, apiKey: String): Result<Boolean>
```

## AiService 变更

新增 `AiTask` 枚举，调用时选择对应模型：

```kotlin
enum class AiTask { RECOMMEND, VISION }

suspend fun chat(messages: List<ChatMessage>, task: AiTask = AiTask.RECOMMEND): String {
    val model = when (task) {
        AiTask.RECOMMEND -> vendor.textModel
        AiTask.VISION    -> vendor.visionModel
    }
    // ...
}
```

注意：识图场景需要支持多模态消息格式（image_url），后续单独实现。

## 迁移策略

1. API Key 保留不动（SecurePreferences）
2. 根据旧 `apiBaseUrl` 匹配厂商：含 `openai.com` → OpenAI，含 `dashscope` → 阿里云，含 `bigmodel` → 智谱，其他 → 默认 OpenAI
3. 旧 `modelName` 丢弃，改用预设模型
4. 迁移逻辑在 `SettingsViewModel.init` 中执行一次
