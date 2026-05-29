# AI 智能食谱助手 — 开发进度

## 项目信息

- **项目名称**：AI 智能食谱（AiRecipe）
- **包名**：`com.recipe.ai`
- **技术栈**：Kotlin + Jetpack Compose + Material 3 + Room + Hilt + OkHttp
- **最低 SDK**：Android 8.0 (API 26)
- **目标 SDK**：Android 15 (API 35)

## 已完成功能

### 1. 项目基础架构 ✅

| 组件 | 状态 | 说明 |
|------|------|------|
| Gradle 配置 | ✅ | 项目级 + 应用级 build.gradle.kts、版本目录 |
| 依赖管理 | ✅ | Compose、Room、Hilt、CameraX、ML Kit、OkHttp |
| Hilt DI | ✅ | DatabaseModule、NetworkModule、AppModule |
| 主题系统 | ✅ | Material 3 橙绿色系（主色 #A14000、辅色 #006E1C） |
| 导航框架 | ✅ | Compose Navigation，完整路由定义 |

### 2. 数据层 ✅

| 组件 | 文件 | 说明 |
|------|------|------|
| 用户档案实体 | `data/local/db/entity/UserProfileEntity.kt` | Room 实体，存储用户身体数据 |
| 菜谱实体 | `data/local/db/entity/RecipeEntity.kt` | Room 实体，存储菜谱信息 |
| 餐次记录实体 | `data/local/db/entity/MealRecordEntity.kt` | Room 实体，存储每日三餐记录 |
| UserDao | `data/local/db/UserDao.kt` | 用户档案 CRUD |
| RecipeDao | `data/local/db/RecipeDao.kt` | 菜谱 CRUD |
| MealDao | `data/local/db/MealDao.kt` | 餐次记录 CRUD + 日期查询 |
| AppDatabase | `data/local/db/AppDatabase.kt` | Room 数据库定义 |
| UserPreferences | `data/local/datastore/DataStore 偏好存储` | API 配置、暗黑模式、引导完成状态 |

### 3. 领域层 ✅

| 组件 | 文件 | 说明 |
|------|------|------|
| 枚举定义 | `domain/model/Enums.kt` | Gender、ActivityLevel、HealthGoal、MealType、RecipeDifficulty |
| UserProfile | `domain/model/UserProfile.kt` | 用户档案数据类（含 BMI 计算） |
| Recipe | `domain/model/Recipe.kt` | 菜谱数据类 |
| MealRecord | `domain/model/MealRecord.kt` | 餐次记录数据类 |
| MealPlan | `domain/model/MealPlan.kt` | 每日三餐计划 |
| Ingredient | `domain/model/Ingredient.kt` | 食材数据类 |
| UserRepository | `domain/repository/UserRepository.kt` | 用户数据仓库（含 JSON 序列化） |
| RecipeRepository | `domain/repository/RecipeRepository.kt` | 菜谱数据仓库 |
| MealRepository | `domain/repository/MealRepository.kt` | 餐次记录仓库 |
| CalorieEstimator | `domain/usecase/CalorieEstimator.kt` | 每日热量需求计算（Harris-Benedict 公式） |
| NutritionTracker | `domain/usecase/NutritionTracker.kt` | 营养素追踪 |

### 4. AI 服务层 ✅

| 组件 | 文件 | 说明 |
|------|------|------|
| AiModels | `data/remote/ai/AiModels.kt` | OpenAI 兼容 API 请求/响应模型 |
| AiService | `data/remote/ai/AiService.kt` | AI API 客户端，AiTask 枚举区分识图/推荐，自动选模型 |
| VendorPresets | `data/remote/ai/VendorPresets.kt` | 厂商预设（3 个厂商，内置识图+推荐模型） |
| AiConfigManager | `data/remote/ai/AiConfigManager.kt` | 厂商列表获取 + 连接测试（POST chat/completions） |
| PromptBuilder | `data/remote/ai/PromptBuilder.kt` | Prompt 构建器（食材识别 + 菜谱推荐） |
| SecurePreferences | `data/local/datastore/SecurePreferences.kt` | 加密存储 API Key |

### 5. 引导页（Onboarding）✅

5 步分步填写用户档案，与 UI 设计稿对齐：

| 步骤 | 页面 | 内容 |
|------|------|------|
| Step 1/5 | BasicInfoScreen | 性别（图标卡片）、年龄（滑块+药丸徽章）、身高体重（带图标卡片） |
| Step 2/5 | ActivityLevelScreen | 活动量选择（圆形图标卡片：久坐/轻度/中度/高强度） |
| Step 3/5 | HealthGoalScreen | 健康目标（2x2 网格+图标：减脂/增肌/维持/吃得更健康） |
| Step 4/5 | HealthConditionsScreen | 健康状况+忌口（带图标标签：糖尿病、高血压、素食等） |
| Step 5/5 | TastePreferencesScreen | 口味偏好（图标卡片）+ 喜欢的菜系（带图标标签） |

共用组件：
- `OnboardingScaffold.kt` — 共用脚手架（进度条、标题、返回、跳过）
- `OnboardingViewModel.kt` — 共用 ViewModel（管理所有引导页状态）

### 6. 首页（Home）✅

与 UI 设计稿对齐：

| 组件 | 文件 | 说明 |
|------|------|------|
| HomeViewModel | `ui/home/HomeViewModel.kt` | 加载今日数据、计算热量 |
| HomeScreen | `ui/home/HomeScreen.kt` | 完整首页（glass-card 热量卡、三餐、Bento 推广区、浮动 FAB） |
| CalorieProgressRing | `ui/home/components/CalorieProgressRing.kt` | 热量进度环形图（96dp, 8dp strokeWidth） |
| MealCard | `ui/home/components/MealCard.kt` | 三餐卡片：已完成（绿色勾+食物缩略图）、待推荐（虚线边框+推荐按钮）、待开放（半透明+时间提示） |

首页功能：
- 顶部栏：用户头像 + App 名称 + 日历按钮
- 问候区：左侧日期+问候语+副标题，右侧 glass-card 热量卡片（进度环 + 今日摄入 + 目标 + 剩余）
- 今日三餐：三张卡片（早餐/午餐/晚餐），区分完成状态
- Bento 推广区：「解锁更多 Pro 功能」+「时令食材推荐」双卡片
- 浮动按钮：拍照识食材 + 智能推荐（药丸形 FAB，按时间段判断餐次）
- 已完成餐次拦截：弹窗提示并提供下一餐推荐
- 底部导航：首页 / 历史 / 设置

### 7. 智能推荐（Recommendation）✅

与 UI 设计稿对齐：

| 组件 | 文件 | 说明 |
|------|------|------|
| RecommendationViewModel | `ui/recommendation/RecommendationViewModel.kt` | 加载用户档案、构建 prompt、调用 AI、解析 JSON |
| RecommendationScreen | `ui/recommendation/RecommendationScreen.kt` | AI 智能食谱页面，Hero 区域 + 菜谱卡片列表 + 刷新按钮 |
| RecipeCard | `ui/recommendation/components/RecipeCard.kt` | 菜谱卡片（占位图 + 菜名 + 热量 + 难度 + 收藏按钮） |

推荐流程：
1. 获取用户档案、今日已吃餐食
2. 构建 Prompt（BMI、目标、忌口、口味、热量预算、难度要求）
3. 调用 AI（AiTask.RECOMMEND → 阿里云 qwen-turbo / OpenAI gpt-4.1-mini），返回 3 道菜（简单/中等/复杂各一）
4. 解析 JSON → 保存 Recipe 到 Room
5. UI 展示占位图 + 文字信息

餐次专属推荐：首页点击早餐/午餐/晚餐卡片直接进入对应餐次推荐，智能推荐 FAB 按时间段自动判断（10:30 前早餐、10:30-16:30 午餐、16:30 后晚餐）。已完成的餐次会弹窗提示并提供下一餐推荐。

### 8. 菜谱详情（Recipe Detail）✅

与 UI 设计稿对齐：

| 组件 | 文件 | 说明 |
|------|------|------|
| RecipeDetailViewModel | `ui/detail/RecipeDetailViewModel.kt` | 加载菜谱、查询餐次状态、标记完成、弹窗管理 |
| RecipeDetailScreen | `ui/detail/RecipeDetailScreen.kt` | Hero 图片+渐变遮罩、营养环形图、食材清单、烹饪步骤、成功弹窗 |
| NutritionDonutChart | `RecipeDetailScreen.kt`（内部） | Canvas 绘制蛋白质/脂肪/碳水环形图，中心显示热量 |
| NutritionBar | `RecipeDetailScreen.kt`（内部） | 单条营养素色标+数值 |

详情页功能：
- 顶部栏：返回箭头 + App 名称
- Hero 区：全宽 16:9 占位图 + 渐变遮罩 + 菜名 + 难度徽章（绿色）+ 时间徽章（橙色）
- 营养 Bento：环形图（蛋白质/脂肪/碳水）+ 三大营养素条 + Quick Details（份数、健康标签）
- 食材清单：带 checkbox 的食材列表（纯展示），分隔线分隔
- 烹饪步骤：编号圆形（primary 色）+ 完整步骤文字，每步一张卡片
- 底部固定栏：标记完成按钮（已完成的餐次显示绿色"已完成"且禁用）
- 成功弹窗：庆祝图标 + "太棒了！" + 菜名 + "返回首页"按钮
- 返回首页逻辑：清除回退栈直接跳转到首页，而非 popBack

数据新增：
- Recipe 模型新增 `servings: Int`（几人份）和 `healthLabel: String?`（健康标签，如 High Protein）
- DB 版本 2→3，新增 servings 和 healthLabel 列
- AI Prompt 和 Response 解析同步更新，AI 返回 servings + health_label

路由：`recipe_detail/{recipeId}/{mealType}`，从首页餐次卡片或推荐结果进入。

### 9. 占位页面

以下页面已有路由占位，待后续实现：
- 拍照识食材（Camera）
- 历史记录（History）

### 10. 设置页 ✅

完整的设置页面，与 UI 设计稿对齐：

| 组件 | 文件 | 说明 |
|------|------|------|
| SettingsViewModel | `ui/settings/SettingsViewModel.kt` | 加载/保存设置、用户档案、API 配置 |
| SettingsScreen | `ui/settings/SettingsScreen.kt` | Profile 展示 + AI 配置 + 应用设置 + 关于 |
| SingleSelectBottomSheet | `ui/settings/components/SingleSelectBottomSheet.kt` | 单选底部弹窗（性别/活动量/健康目标） |
| MultiSelectBottomSheet | `ui/settings/components/MultiSelectBottomSheet.kt` | 多选底部弹窗（忌口/口味/菜系） |
| NumberEditDialog | `ui/settings/components/NumberEditDialog.kt` | 数字编辑对话框（年龄/身高/体重） |

设置页功能：
- Profile 区域：展示用户档案（基本信息、健康目标、忌口、口味偏好、菜系偏好）
- 9 个字段均支持独立编辑，点击编辑图标弹出对应编辑器，即时保存
- AI 配置区域：厂商选择（3 个预设厂商，模型后台指定）、API Key（密码遮罩）、测试连接、保存
- 应用设置：深色模式、通知开关
- 关于：版本号、服务条款、隐私政策
- 保存成功/失败 Snackbar 反馈

## 文件结构

```
app/src/main/java/com/recipe/ai/
├── AiRecipeApp.kt                    # Application 类
├── MainActivity.kt                   # 主 Activity
├── di/
│   ├── AppModule.kt                  # DataStore 注入
│   ├── DatabaseModule.kt             # Room 注入
│   └── NetworkModule.kt              # OkHttp + Gson 注入
├── data/
│   ├── local/
│   │   ├── db/
│   │   │   ├── AppDatabase.kt
│   │   │   ├── UserDao.kt
│   │   │   ├── RecipeDao.kt
│   │   │   ├── MealDao.kt
│   │   │   └── entity/
│   │   │       ├── UserProfileEntity.kt
│   │   │       ├── RecipeEntity.kt
│   │   │       └── MealRecordEntity.kt
│   │   └── datastore/
│   │       ├── UserPreferences.kt
│   │       └── SecurePreferences.kt
│   │   └── image/
│   │       └── ImageCacheManager.kt
│   └── remote/
│       ├── ai/
│       │   ├── AiModels.kt
│       │   ├── AiService.kt
│       │   ├── AiConfigManager.kt
│       │   ├── VendorPresets.kt
│       │   └── PromptBuilder.kt
│       └── image/
│           └── UnsplashApi.kt
├── domain/
│   ├── model/
│   │   ├── Enums.kt
│   │   ├── UserProfile.kt
│   │   ├── Recipe.kt
│   │   ├── MealRecord.kt
│   │   ├── MealPlan.kt
│   │   └── Ingredient.kt
│   ├── repository/
│   │   ├── UserRepository.kt
│   │   ├── RecipeRepository.kt
│   │   └── MealRepository.kt
│   └── usecase/
│       ├── CalorieEstimator.kt
│       └── NutritionTracker.kt
└── ui/
    ├── theme/
    │   ├── Color.kt
    │   ├── Type.kt
    │   └── Theme.kt
    ├── navigation/
    │   └── AppNavigation.kt
    ├── onboarding/
    │   ├── OnboardingViewModel.kt
    │   ├── OnboardingScaffold.kt
    │   ├── BasicInfoScreen.kt
    │   ├── ActivityLevelScreen.kt
    │   ├── HealthGoalScreen.kt
    │   ├── HealthConditionsScreen.kt
    │   └── TastePreferencesScreen.kt
    ├── home/
    │   ├── HomeViewModel.kt
    │   ├── HomeScreen.kt
    │   └── components/
    │       ├── CalorieProgressRing.kt
    │       └── MealCard.kt
    ├── detail/
    │   ├── RecipeDetailViewModel.kt
    │   └── RecipeDetailScreen.kt
    ├── recommendation/
    │   ├── RecommendationViewModel.kt
    │   ├── RecommendationScreen.kt
    │   └── components/
    │       └── RecipeCard.kt
    └── settings/
        ├── SettingsViewModel.kt
        ├── SettingsScreen.kt
        └── components/
            ├── SingleSelectBottomSheet.kt
            ├── MultiSelectBottomSheet.kt
            └── NumberEditDialog.kt
```

## 待实现功能

| 优先级 | 功能 | 说明 |
|--------|------|------|
| P0 | 拍照识食材 | CameraX 拍照 + ML Kit 识别 + AI 确认 |
| P0 | 智能推荐 | ✅ 已完成：根据档案推荐菜谱 + Unsplash 食物图片 |
| P0 | 菜谱详情 | ✅ 已完成：营养环形图、食材清单、烹饪步骤、标记完成 |
| P1 | 历史记录 | 周热量趋势图、每日三餐展开 |
| P1 | 设置页 | ✅ 已完成：档案编辑、API 配置、主题切换、通知开关 |
| P2 | 三餐动态调整 | 标记已完成后续餐次自动重新推荐 |
| P2 | 周报统计 | 热量趋势、营养素分布 |

## 最近更新

### 2026-05-29 推荐体验优化与 Bug 修复

多项推荐系统改进：

| 改动 | 文件 |
|------|------|
| 餐次卡片点击直接进入对应餐次推荐（早餐→早餐推荐） | `MealCard.kt`, `HomeScreen.kt`, `AppNavigation.kt` |
| 详情页和推荐页改用占位图，移除 Unsplash API 调用 | `RecipeDetailScreen.kt`, `RecipeCard.kt` |
| 移除推荐页小机器人浮动按钮 | `RecommendationScreen.kt` |
| 难度解析兼容中英文（easy/简单 → EASY 等） | `AiRecipeResponse.kt` |
| Prompt 指定三道菜分别为简单、中等、复杂 | `PromptBuilder.kt` |
| 已完成餐次推荐拦截：弹窗提示并提供下一餐推荐按钮 | `HomeScreen.kt` |
| 智能推荐时间段调整：10:30→午餐，16:30→晚餐 | `HomeScreen.kt` |
| 修复推荐 ViewModel 缓存 bug：hasLoaded → lastLoadedMealType | `RecommendationViewModel.kt` |

### 2026-05-28 推荐系统优化与 Bug 修复

多项推荐系统改进和问题修复：

| 改动 | 文件 |
|------|------|
| BMR 公式从 Harris-Benedict 换成 Mifflin-St Jeor | `CalorieEstimator.kt` |
| 首页热量目标实时更新（用 flatMapLatest 监听档案变化） | `HomeViewModel.kt` |
| 推荐 Prompt 增加已摄入热量和本餐预算 | `PromptBuilder.kt` |
| 推荐 ViewModel 计算热量预算（早30%/午40%/晚30%） | `RecommendationViewModel.kt` |
| 删除 PromptBuilder 重复的 estimateDailyCalories 方法 | `PromptBuilder.kt` |
| 推荐增加餐次类型引导（早餐清淡/午餐正餐/晚餐适量） | `PromptBuilder.kt` |
| 推荐页面返回不再自动重新推荐（hasLoaded 标记） | `RecommendationViewModel.kt` |
| 晚餐卡片不再显示"稍后可用"，三餐均可推荐 | `MealCard.kt` |
| 菜谱图片兜底：Unsplash 失败时显示内置食物插画 | `RecipeCard.kt`, `RecipeDetailScreen.kt` |
| 新增 5 张食物主题矢量占位图 | `drawable/placeholder_food_*.xml` |
| ImageCacheManager 请求添加 User-Agent header | `ImageCacheManager.kt` |
| UnsplashApi 请求添加 User-Agent header，删除无用兜底 URL | `UnsplashApi.kt` |

### 2026-05-28 菜谱详情页实现

实现完整的菜谱详情页，从首页或推荐页进入，支持查看营养、食材、步骤并标记餐次完成。

| 改动 | 文件 |
|------|------|
| Recipe 模型新增 servings/healthLabel 字段 | `Recipe.kt` |
| RecipeEntity 新增对应列，DB 版本 2→3 | `RecipeEntity.kt`, `AppDatabase.kt` |
| RecipeRepository 映射新字段 | `RecipeRepository.kt` |
| AiRecipeResponse 新增 servings/health_label 解析 | `AiRecipeResponse.kt` |
| PromptBuilder 新增 servings/health_label JSON 字段 | `PromptBuilder.kt` |
| 导航路由改为 recipe_detail/{recipeId}/{mealType} | `AppNavigation.kt` |
| HomeScreen、RecommendationScreen 更新 onRecipeClick 签名 | `HomeScreen.kt`, `RecommendationScreen.kt` |
| 新建 RecipeDetailViewModel（加载/标记完成/弹窗） | `ui/detail/RecipeDetailViewModel.kt` |
| 新建 RecipeDetailScreen（Hero/营养/食材/步骤/弹窗） | `ui/detail/RecipeDetailScreen.kt` |

- **设计文档**：`docs/superpowers/specs/2026-05-28-recipe-detail-design.md`
- **实现计划**：`docs/superpowers/plans/2026-05-28-recipe-detail.md`

### 2026-05-28 智能推荐多样性优化

修复智能推荐反复推荐相同菜品的问题：
- 新增 `getRecentRecipeNames` 查询，获取近 7 天推荐过的菜名（上限 20）
- Prompt 中以"约束"形式告知 AI 避免重复，明确指示不要在 reason 中提及
- temperature 从 0.7 调整为 0.9，提高输出多样性

| 改动 | 文件 |
|------|------|
| RecipeDao 新增 getRecentRecipeNames 查询 | `RecipeDao.kt` |
| RecipeRepository 新增 getRecentRecipeNames 方法 | `RecipeRepository.kt` |
| PromptBuilder 新增 historyRecipes 参数 + reason 字段指导 | `PromptBuilder.kt` |
| RecommendationViewModel 查询近 7 天历史并传入 PromptBuilder | `RecommendationViewModel.kt` |
| temperature 0.7 → 0.9 | `AiModels.kt` |

### 2026-05-28 菜谱图片功能

AI 智能推荐生成的菜谱自动匹配 Unsplash 食物照片，首次加载后缓存到本地。

| 改动 | 文件 |
|------|------|
| Recipe 模型新增 imageUrl/imageLocalPath 字段 | `Recipe.kt` |
| RecipeEntity 新增对应列，DB 版本 1→2 | `RecipeEntity.kt`, `AppDatabase.kt` |
| RecipeDao 新增 updateRecipeImage 方法 | `RecipeDao.kt` |
| RecipeRepository 映射新字段 + updateRecipeImage | `RecipeRepository.kt` |
| 新建 UnsplashApi，根据菜名搜索食物照片 | `data/remote/image/UnsplashApi.kt` |
| 新建 ImageCacheManager，下载并缓存到本地 | `data/local/image/ImageCacheManager.kt` |
| RecommendationViewModel 注入图片服务，AI 返回后同步获取图片 | `RecommendationViewModel.kt` |
| RecipeCard 用 Coil AsyncImage 展示图片，带 placeholder/fallback | `RecipeCard.kt` |
| 添加 Coil 依赖 | `libs.versions.toml`, `build.gradle.kts` |

- **设计文档**：`docs/superpowers/specs/2026-05-28-recipe-images-design.md`
- **实现计划**：`docs/superpowers/plans/2026-05-28-recipe-images.md`

### 2026-05-28 AI 配置简化

将 AI 配置从「选厂商 + 填 Base URL + 填模型名」简化为「选厂商 + 填 API Key」，模型由厂商预设：

| 改动 | 文件 |
|------|------|
| VendorPreset 内置 visionModel/textModel，精简为 3 个厂商 | `VendorPresets.kt` |
| AiConfigManager 移除 fetchModels，testConnection 改用 /chat/completions | `AiConfigManager.kt` |
| UserPreferences 用 selectedVendorName 替代 apiBaseUrl/modelName | `UserPreferences.kt` |
| SettingsState 移除模型相关字段，简化 ConnectionTestResult | `SettingsViewModel.kt` |
| SettingsViewModel 移除 fetch/auto-fetch/refreshModels，加入厂商迁移 | `SettingsViewModel.kt` |
| AiService 新增 AiTask 枚举（RECOMMEND/VISION），自动选择对应模型 | `AiService.kt` |
| SettingsScreen 移除 Base URL 和模型选择器，只保留厂商 + API Key | `SettingsScreen.kt` |
| withContext(Dispatchers.IO) 修复 NetworkOnMainThreadException | `AiConfigManager.kt`, `AiService.kt` |

3 个预设厂商：

| 厂商 | 识图模型 | 推荐模型 |
|------|---------|---------|
| OpenAI | gpt-4o-mini | gpt-4.1-mini |
| 阿里云 (DashScope) | qwen-vl-max | qwen-turbo |
| 智谱 GLM | glm-4v-flash | glm-4-plus |

- **设计文档**：`docs/superpowers/specs/2026-05-28-simplify-ai-config-design.md`
- **实现计划**：`docs/superpowers/plans/2026-05-28-simplify-ai-config.md`

### 2026-05-28 设置页编辑功能实现

设置页 Profile 区域编辑按钮现已可用：

| 文件 | 改动 |
|------|------|
| `SingleSelectBottomSheet.kt` | 新建 — 单选底部弹窗（绿色选中标记、无障碍描述） |
| `MultiSelectBottomSheet.kt` | 新建 — 多选底部弹窗（Checkbox + 确认按钮） |
| `NumberEditDialog.kt` | 新建 — 数字编辑对话框（正则输入验证、空值保护） |
| `SettingsScreen.kt` | 修改 — 集成 3 种编辑器、EditTarget 枚举、Snackbar 反馈、清理死代码、移除 onEditProfile 参数 |
| `SettingsViewModel.kt` | 无需改动（已有 updateUserProfile） |

9 个可编辑字段：性别/年龄/身高/体重/活动量/健康目标/忌口/口味偏好/菜系偏好

### 2026-05-27 UI 设计稿对齐

已实现页面全部与 `UI设计.md` 对齐：

| 文件 | 改动 |
|------|------|
| `CalorieProgressRing.kt` | 尺寸 100dp→96dp，strokeWidth 10dp→8dp |
| `ActivityLevelScreen.kt` | 图标背景方形→圆形 |
| `HomeScreen.kt` | 问候区改为 glass-card 热量卡布局，新增 Bento 推广区 |
| `MealCard.kt` | 三种状态重写：已完成（绿色勾+缩略图）、待推荐（边框+推荐按钮）、待开放（半透明+时间） |

## 设计参考

- **设计文档**：`docs/superpowers/specs/2026-05-27-ai-meal-planner-design.md`
- **设置页编辑设计**：`docs/superpowers/specs/2026-05-28-settings-edit-profile-design.md`
- **AI 配置简化设计**：`docs/superpowers/specs/2026-05-28-simplify-ai-config-design.md`
- **菜谱图片设计**：`docs/superpowers/specs/2026-05-28-recipe-images-design.md`
- **菜谱详情设计**：`docs/superpowers/specs/2026-05-28-recipe-detail-design.md`
- **UI 设计稿**：`UI设计.md`（HTML + Tailwind CSS，可浏览器预览）
- **实现计划**：`docs/superpowers/plans/2026-05-27-ai-meal-planner.md`
- **设置页编辑计划**：`docs/superpowers/plans/2026-05-28-settings-edit-profile.md`
- **AI 配置简化计划**：`docs/superpowers/plans/2026-05-28-simplify-ai-config.md`
- **菜谱图片计划**：`docs/superpowers/plans/2026-05-28-recipe-images.md`
- **菜谱详情计划**：`docs/superpowers/plans/2026-05-28-recipe-detail.md`
