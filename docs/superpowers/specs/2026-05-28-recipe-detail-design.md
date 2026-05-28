# Recipe Detail Screen — Design Spec

## Overview

实现菜谱详情页（Recipe Detail Screen），从首页餐次卡片或智能推荐结果进入，展示菜谱完整信息（图片、营养、食材、步骤），支持标记餐次完成。

**UI 参考**：`UI设计.md` 第 836-1191 行（Honey Glazed Salmon 详情页）

## Navigation

**路由改为**：`RECIPE_DETAIL = "recipe_detail/{recipeId}/{mealType}"`

两个参数：
- `recipeId: Long` — 菜谱 ID
- `mealType: String` — 餐次类型（BREAKFAST/LUNCH/DINNER）

**调用点更新**：
- `HomeScreen` — `onRecipeClick` 传入当前餐次的 mealType
- `RecommendationScreen` — `onRecipeClick` 传入已有的 mealType 参数
- `AppNavigation` — composable 解析两个参数并传递给 RecipeDetailScreen

## Data Model

### Recipe / RecipeEntity 新增字段

| 字段 | 类型 | 说明 |
|------|------|------|
| `servings` | `Int` | 几人份，AI 返回，默认 1 |
| `healthLabel` | `String?` | 健康标签，如 "High Protein"、"Low Carb"、"Balanced"，AI 返回 |

### DB Migration

版本 2 → 3：
```sql
ALTER TABLE recipes ADD COLUMN servings INTEGER NOT NULL DEFAULT 1
ALTER TABLE recipes ADD COLUMN healthLabel TEXT DEFAULT NULL
```

### AI Prompt

推荐返回的 JSON 中新增两个字段，AI 根据营养素分布判断 healthLabel。

## Architecture

单一 ViewModel + 单一 Screen（遵循项目现有模式）。

### New Files

| 文件 | 职责 |
|------|------|
| `ui/detail/RecipeDetailViewModel.kt` | 加载菜谱、查询餐次状态、标记完成 |
| `ui/detail/RecipeDetailScreen.kt` | 完整详情页 UI + 成功弹窗 |

### RecipeDetailViewModel

**State**：
```kotlin
data class RecipeDetailState(
    val recipe: Recipe? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val mealAlreadyCompleted: Boolean = false,
    val isCompleting: Boolean = false,
    val showSuccessModal: Boolean = false,
    val navigateBack: Boolean = false
)
```

**Actions**：
- `loadRecipe(recipeId: Long, mealType: MealType)` — 加载菜谱 + 查询餐次是否已完成
- `markAsCompleted()` — upsert MealRecord（今日 + mealType），成功弹出弹窗
- `dismissSuccessModal()` — 关闭弹窗，设置 navigateBack = true

### RecipeDetailScreen UI 结构

自上而下可滚动：

1. **TopAppBar** — 返回箭头 + "AI Smart Recipe" 标题
2. **Hero Section** — 全宽图片（aspect-video），渐变遮罩，菜名，难度徽章（绿色），时间徽章（橙色）
3. **Nutrition Bento** — 环形图（蛋白质/脂肪/碳水）+ 三大营养素条 + 中心热量值 + Quick Details（servings + healthLabel）
4. **Ingredients** — 带 checkbox 的食材列表（纯展示，checkbox 不打钩逻辑）
5. **Cooking Steps** — 编号圆形 + 步骤标题 + 步骤描述
6. **BottomBar** — 固定在底部，"Mark as Completed" 按钮

**弹窗**：
7. **Success Dialog** — celebration 图标 + "Great Job!" + "You've successfully completed..." + "Return to Dashboard" 按钮

## Data Flow

### 加载流程
1. Screen init → ViewModel.loadRecipe(recipeId, mealType)
2. RecipeRepository.getRecipeById() 获取菜谱
3. MealRepository.getMealByDateAndType(today, mealType) 查询餐次状态
4. 成功 → recipe 渲染；失败 → 显示错误

### 标记完成流程
1. 用户点击 "Mark as Completed"
2. isCompleting = true，按钮 loading 态
3. MealRepository upsert：已有记录 update，没有则 insert
4. 成功 → showSuccessModal = true；失败 → Snackbar 提示

### 返回流程
1. 用户点击 "Return to Dashboard"
2. navigateBack = true
3. Screen 监听 navigatBack → navController.popBackStack()

## Edge Cases

| 场景 | 处理 |
|------|------|
| recipeId 无效/菜谱不存在 | 空状态提示"菜谱未找到"，提供返回按钮 |
| 标记完成失败 | Snackbar "操作失败，请重试"，不弹成功弹窗 |
| 餐次已完成 | 按钮变灰显示"已完成"，不可点击 |
| 图片加载 | localPath 优先 → imageUrl → placeholder（沿用 Coil 模式）|
| 内容超屏 | 列表可滚动，底部按钮固定在屏幕底部 |

## Files Changed

| 操作 | 文件 |
|------|------|
| 修改 | `ui/navigation/AppNavigation.kt` — 路由参数 + composable |
| 修改 | `ui/home/HomeScreen.kt` — onRecipeClick 传 mealType |
| 修改 | `ui/recommendation/RecommendationScreen.kt` — onRecipeClick 传 mealType |
| 修改 | `domain/model/Recipe.kt` — +servings, +healthLabel |
| 修改 | `data/local/db/entity/RecipeEntity.kt` — +servings, +healthLabel |
| 修改 | `data/local/db/AppDatabase.kt` — migration 2→3 |
| 修改 | `domain/repository/RecipeRepository.kt` — toDomain/toEntity 映射新字段 |
| 修改 | `data/remote/ai/PromptBuilder.kt` — 推荐 prompt 加 servings + healthLabel |
| 修改 | `data/remote/ai/AiModels.kt` — 解析 JSON 加 servings + healthLabel |
| 新增 | `ui/detail/RecipeDetailViewModel.kt` |
| 新增 | `ui/detail/RecipeDetailScreen.kt` |
