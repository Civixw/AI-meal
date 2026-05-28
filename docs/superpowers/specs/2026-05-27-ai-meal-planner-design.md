# AI 智能食谱助手 — 设计文档

## 概述

一款 Android 应用：拍食材或零输入，AI 根据用户身体状况和偏好，推荐每日三餐食谱。不需要自建服务器，所有数据本地存储，AI 调用走 OpenAI 兼容 API。

**目标用户**：不知道吃什么、想健康饮食、懒得规划三餐的人。

**核心价值**：打开就有推荐，拍一下更精准。

## 功能设计

### 1. 用户档案

首次使用引导用户填写：

| 字段 | 类型 | 用途 |
|------|------|------|
| 性别 | 男/女 | 基础代谢计算 |
| 年龄 | 数字 | 基础代谢计算 |
| 身高 (cm) | 数字 | BMI 计算 |
| 体重 (kg) | 数字 | BMI 计算 |
| 活动量 | 久坐/轻度/中度/高强度 | 每日热量需求估算 |
| 健康目标 | 减脂/增肌/维持/养生 | 推荐策略调整 |
| 健康状况 | 多选：糖尿病、高血压、高血脂、孕期、哺乳期、无 | 食材和烹饪方式过滤 |
| 忌口 | 多选+自定义：过敏食材、宗教、素食等 | 食材过滤 |
| 口味偏好 | 多选：辣/清淡/酸甜/咸鲜，喜欢的菜系 | 菜谱匹配 |

自动计算：
- BMI = 体重 / (身高m)^2
- 每日热量需求（基于 Harris-Benedict 公式 + 活动系数 + 健康目标调整）
- 推荐营养素比例（碳水/蛋白质/脂肪）

用户可随时在设置中修改档案。

### 2. 两种使用模式

#### 拍食材模式

流程：
1. 用户拍照或从相册选择食材图片（支持多张）
2. ML Kit 本地初步识别食材列表（可让用户手动修正）
3. 将食材列表 + 用户档案 + 今日已吃记录打包发给 AI
4. AI 返回推荐菜谱（结构化 JSON）
5. 用户查看菜谱详情，可标记"做了这道菜"

#### 智能推荐模式

流程：
1. 用户点击"智能推荐"（无需拍照）
2. 取用户档案 + 今日已吃记录 + 当前餐次（早/中/晚）
3. AI 根据营养均衡、口味偏好、忌口等综合推荐
4. 返回推荐菜谱

智能推荐会考虑：
- 今天已吃的营养素，补充缺失部分
- 避免重复食材
- 季节时令（通过 prompt 引导）
- 用户健康状况（如糖尿病避开高糖食材）

### 3. 每日三餐

主界面展示今日三餐卡片：

```
┌────────────────────────────┐
│  今日饮食计划    5月27日     │
├────────────────────────────┤
│  ☀️ 早餐                   │
│  小米粥 + 水煮蛋 + 凉拌黄瓜  │
│  约 380 kcal    [已完成 ✓]  │
├────────────────────────────┤
│  🌤️ 午餐                   │
│  番茄牛腩 + 清炒西兰花 + 糙米饭│
│  约 580 kcal    [标记完成]   │
├────────────────────────────┤
│  🌙 晚餐                   │
│  等待推荐...                │
│  根据早餐午餐调整     [查看]  │
└────────────────────────────┘
```

**标记已完成**后：
- 该餐记录存入本地数据库
- 如果下一餐还未查看，重新生成（补充已摄入的营养）
- 如果下一餐已查看但未标记完成，提示是否更新

### 4. 菜谱详情

每道菜展开显示：
- 菜名
- 食材清单（含用量）
- 烹饪步骤（分步骤）
- 预计烹饪时间
- 热量和营养素（蛋白质/碳水/脂肪）
- 烹饪难度（简单/中等/复杂）
- 小贴士（可选，AI 给出的技巧）

### 5. 历史记录

- 按日期查看历史三餐记录
- 每周/月统计：热量趋势、营养素分布
- 简单图表展示（Compose Canvas 绘制）

## 技术架构

```
app/
├── data/
│   ├── local/
│   │   ├── db/          # Room 数据库
│   │   │   ├── AppDatabase.kt
│   │   │   ├── UserDao.kt
│   │   │   ├── MealDao.kt
│   │   │   └── RecipeDao.kt
│   │   └── datastore/   # DataStore 偏好
│   └── remote/
│       └── ai/          # AI API 客户端
│           ├── AiService.kt
│           ├── AiModels.kt
│           └── PromptBuilder.kt
├── domain/
│   ├── model/           # 数据模型
│   │   ├── UserProfile.kt
│   │   ├── MealPlan.kt
│   │   ├── Recipe.kt
│   │   └── Ingredient.kt
│   ├── repository/      # 仓库接口
│   └── usecase/         # 业务逻辑
│       ├── BmiCalculator.kt
│       ├── CalorieEstimator.kt
│       ├── MealPlanGenerator.kt
│       └── NutritionTracker.kt
├── ui/
│   ├── theme/           # Material 3 主题
│   ├── onboarding/      # 首次引导（填写档案）
│   ├── home/            # 主页（今日三餐）
│   ├── camera/          # 拍食材
│   ├── recipe/          # 菜谱详情
│   ├── history/         # 历史记录
│   └── settings/        # 设置（修改档案）
└── di/                  # Hilt 依赖注入
```

### 技术选型

| 组件 | 选择 | 理由 |
|------|------|------|
| 语言 | Kotlin | Android 官方推荐 |
| UI | Jetpack Compose + Material 3 | 声明式 UI，现代美观 |
| 本地数据库 | Room | 结构化数据存储，支持 Flow 响应式查询 |
| 偏好存储 | DataStore | 替代 SharedPreferences，支持协程 |
| 相机 | CameraX | Google 官方相机库，API 简洁 |
| 图像识别 | ML Kit (On-device) | 免费、离线可用、速度快 |
| AI 调用 | OkHttp + OpenAI 兼容格式 | 可切换不同模型提供商 |
| DI | Hilt | Android 官方推荐的依赖注入 |
| 导航 | Compose Navigation | 官方导航方案 |
| 图表 | Compose Canvas | 自绘，无额外依赖 |

### AI 调用设计

**API 客户端**：基于 OkHttp 实现 OpenAI 兼容格式的 chat completion 调用。用户在设置中配置：
- API Base URL（默认 https://api.openai.com/v1）
- API Key
- 模型名称（默认 gpt-4o-mini）

支持切换到国产大模型（通义千问、文心一言等），只需修改 Base URL 和 Key。

**Prompt 策略**：

食材识别 prompt：
```
你是一个食材识别专家。根据以下图片，列出所有可见的食材。
返回 JSON 格式：{"ingredients": [{"name": "番茄", "quantity": "2个"}, ...]}
```

菜谱推荐 prompt：
```
你是一个营养师兼厨师。根据以下信息推荐{meal_type}菜谱：

用户档案：
- BMI: {bmi}，健康目标：{goal}
- 健康状况：{conditions}
- 忌口：{restrictions}
- 口味偏好：{preferences}
- 每日热量需求：{daily_calories} kcal

今日已吃：
{eaten_meals}

可用食材：
{ingredients} 或 "无特定食材，自由推荐"

请推荐 2-3 道菜，返回 JSON 格式：
{
  "recipes": [
    {
      "name": "菜名",
      "calories": 350,
      "nutrients": {"protein": 20, "carbs": 40, "fat": 15},
      "cook_time": "30分钟",
      "difficulty": "简单",
      "ingredients": [{"name": "番茄", "amount": "2个"}],
      "steps": ["步骤1", "步骤2"],
      "tips": "小贴士"
    }
  ],
  "reason": "推荐理由"
}
```

### 数据模型

```kotlin
// 用户档案
@Entity
data class UserProfile(
    @PrimaryKey val id: Int = 1,  // 单用户
    val gender: Gender,
    val age: Int,
    val heightCm: Float,
    val weightKg: Float,
    val activityLevel: ActivityLevel,
    val healthGoal: HealthGoal,
    val healthConditions: List<String>,
    val restrictions: List<String>,
    val tastePreferences: List<String>,
    val preferredCuisines: List<String>
)

// 餐次记录
@Entity
data class MealRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,        // "2026-05-27"
    val mealType: MealType,  // BREAKFAST, LUNCH, DINNER
    val recipeId: Long,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)

// 菜谱
@Entity
data class Recipe(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val cookTime: String,
    val difficulty: String,
    val ingredients: String,   // JSON
    val steps: String,         // JSON
    val tips: String?,
    val source: String,        // "ai_photo" | "ai_smart"
    val createdAt: Long
)
```

## UI 设计

详细 UI 设计稿见 `UI设计.md`（HTML + Tailwind CSS 实现，可直接在浏览器中预览）。

### 设计风格

- **设计系统**：Material 3 (Material You)
- **主色调**：橙绿色系（primary: #a14000，secondary: #006e1c）— 橙色代表食欲，绿色代表健康
- **字体**：Inter
- **圆角**：默认 1rem，大 2rem
- **卡片风格**：圆角卡片 + 轻阴影 + 边框，部分使用毛玻璃效果
- **整体感觉**：温暖、轻盈、友好、无压力

### 色彩 Token（Material 3）

| Token | 值 | 用途 |
|-------|-----|------|
| primary | #a14000 | 主按钮、强调色 |
| primary-container | #f26d21 | 按钮背景、标签 |
| secondary | #006e1c | 完成状态、健康指标 |
| secondary-container | #91f78e | 成功提示背景 |
| tertiary | #835500 | 第三强调色 |
| surface | #faf9f8 | 页面背景 |
| surface-container-lowest | #ffffff | 卡片背景 |
| on-surface | #1a1c1c | 主文本 |

### 屏幕列表与交互说明

#### 1. 引导页（Onboarding）— 5 步

| 步骤 | 标题 | 交互方式 |
|------|------|---------|
| Step 1/5 | 基础信息 | 性别：卡片选择（男/女/其他）；年龄：滑块（13-100）；身高/体重：数字输入 |
| Step 2/5 | 活动量 | 4 个卡片选择：久坐/轻度活动/中度活动/高强度活动，每个带图标和描述 |
| Step 3/5 | 健康目标 | 4 个卡片选择：减脂/增肌/维持体重/吃得更健康 |
| Step 4/5 | 健康状况与忌口 | 多选标签（Chips）：糖尿病、高血压、无麸质、乳糖不耐、素食、坚果过敏、海鲜过敏等 |
| Step 5/5 | 口味偏好 | 多选标签：辣/甜/咸鲜/清淡/亚洲/西餐/地中海 |

每步底部有进度条 + "下一步"/"跳过"按钮。

#### 2. 首页（Home）

- **顶部栏**：App Logo + 用户头像 + 日历按钮
- **问候区**：日期 + 问候语 + 热量进度环形图（已摄入/目标/剩余）
- **今日三餐**：3 张卡片
  - 已完成：绿色勾选标记 + 菜名 + 热量
  - 待推荐：虚线边框 + "Recommend" 按钮
  - 未到时间：半透明 + "Available at X:XX PM"
- **浮动按钮**：底部两个 — "Scan Ingredients"（拍照）+ "AI Recommend"（智能推荐）
- **底部导航**：Home / History / Settings

#### 3. 拍食材页（Camera）

- **上半屏**：相机取景框 + 扫描角标 + 扫描动画线 + AI 实时识别标签（食材名 + 置信度）
- **下半屏**：识别结果确认
  - 已识别食材标签（可删除）
  - "Add Ingredient" 手动添加按钮
  - "Frequently Paired" 常用搭配建议（可点选添加）
  - 底部 "Confirm & Recommend" 主按钮

#### 4. 菜谱详情页（Recipe Detail）

- **Hero 区**：菜名 + 难度标签 + 烹饪时间
- **营养信息**：环形图（蛋白质/脂肪/碳水比例）+ 卡路里数值 + 份量/健康评级
- **食材清单**：带勾选框的列表（食材名 + 用量）
- **烹饪步骤**：分步骤卡片，每步有序号圆形标记 + 标题 + 详细说明
- **底部按钮**："Mark as Completed"，点击后弹出成功弹窗

#### 5. 智能推荐页（Smart Recommendation）

- **标题**："Today's Smart Picks"
- **横向滑动卡片**：2-3 张推荐菜谱卡片，每张含图片 + 标签（Vitality Green / Top Choice / Chef's Special）+ 菜名 + 热量 + 难度
- **底部按钮**："Refresh / Change batch" 换一批
- **FAB**：右下角 AI 助手按钮

#### 6. 历史记录页（History）

- **周热量趋势**：SVG 折线图（Mon-Sun），显示每日热量 + 平均值 + 周对比
- **历史列表**：按日期分组的可展开卡片
  - 收起：日期 + 星期 + 当日总热量
  - 展开：当日三餐详情（图片 + 餐次 + 菜名 + 热量 + 完成状态）

#### 7. 设置页（Settings）

- **Profile 区**：头像（可编辑）+ 基本信息（可编辑）+ 健康目标 + 偏好忌口
- **AI 配置区**：API Base URL + API Key（密码输入）+ 模型名称（下拉选择）
- **App 设置区**：主题切换（亮/暗）、通知开关
- **关于区**：版本号、服务条款、隐私政策

### 交互细节

- 所有按钮有 `active:scale-95` 按压反馈
- 卡片有 hover/press 状态变化
- 标签（Chips）可点选/取消，带过渡动画
- 历史记录卡片展开/收起有 `max-height` 过渡
- 完成标记后弹出成功弹窗
- 底部导航栏当前页高亮（pill 形状背景）
- 列表删除有 fade-out + scale 动画

## 不做的事情（MVP 范围外）

- 社交分享
- 菜谱收藏/书签（后续可加）
- 购物清单生成（后续可加）
- 多语言支持（先做中文）
- 离线 AI（模型太大，MVP 走在线 API）

## 成功标准

- 用户能在 2 分钟内完成首次设置
- 拍食材到看到推荐不超过 10 秒
- 不拍照也能获得合理推荐
- 三餐标记流程顺畅，后续餐次能正确调整
