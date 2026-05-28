# 菜谱图片功能：Unsplash + 本地缓存

## 目标

AI 智能推荐生成的菜谱自动匹配食物图片，首次加载后缓存到本地，离线也可展示。

## 背景

当前菜谱只有文字内容（菜名、食材、步骤等），没有图片。Unsplash 提供免费食物图片搜索 API，配合本地缓存可以实现快速、离线可用的图片体验。

## 范围

- 新增 `UnsplashApi` — 根据菜名搜索食物图片
- 新增 `ImageCacheManager` — 下载并缓存图片到本地
- 修改 `Recipe` 领域模型 — 新增 `imageUrl`、`imageLocalPath` 字段
- 修改数据库 — `recipes` 表新增对应列
- 修改 `RecommendationViewModel` — AI 返回后同步获取图片
- 修改 UI — 菜谱卡片展示图片
- 添加 Coil 依赖（Compose 图片加载库）

## 数据模型

### Recipe

```kotlin
data class Recipe(
    // 现有字段不变 ...
    val imageUrl: String? = null,
    val imageLocalPath: String? = null
)
```

### Room Entity

`recipes` 表新增列：
```sql
ALTER TABLE recipes ADD COLUMN imageUrl TEXT;
ALTER TABLE recipes ADD COLUMN imageLocalPath TEXT;
```

## 新增组件

### UnsplashApi

```kotlin
@Singleton
class UnsplashApi @Inject constructor(
    private val client: OkHttpClient,
    private val gson: Gson
) {
    suspend fun searchFoodPhoto(dishName: String): String?
    // GET https://api.unsplash.com/search/photos?query={dishName}+food&per_page=1&orientation=squarish
    // 返回第一张图片的 small URL（400px），失败返回 null
}
```

### ImageCacheManager

```kotlin
@Singleton
class ImageCacheManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    suspend fun downloadAndCache(imageUrl: String, recipeId: Long): String?
    // 下载图片 → 存入 context.cacheDir/recipes/{recipeId}.jpg
    // 返回本地文件路径，失败返回 null
}
```

## 流程

```
RecommendationViewModel.loadRecommendations:
  1. AI 返回菜谱 → toDomain() → saveRecipe() → 拿到 recipe IDs
  2. for each recipe:
       url = unsplashApi.searchFoodPhoto(recipe.name)
       localPath = if url != null → imageCacheManager.downloadAndCache(url, recipe.id)
                   else → null
       recipeRepository.updateRecipeImage(recipe.id, url, localPath)
  3. 更新 state.recipes（含图片信息）
```

## UI 变更

- Coil `AsyncImage` 加载本地文件：`File(imageLocalPath)`
- 加载中：灰色 placeholder + 浅色 shimmer
- 加载失败/无图片：默认食材图标
- 首页菜谱卡片新增图片展示

## 边缘情况

- **Unsplash 搜索无结果** → `imageUrl` 为 null，UI 显示默认图标
- **下载失败** → `imageLocalPath` 为 null，UI 尝试从 `imageUrl` 加载，都不行则默认图标
- **已有本地缓存** → 直接加载本地文件，不触发网络请求
- **Unsplash 限速（50 次/小时 demo）** → 异常捕获，静默降级为无图片

## 数据库迁移

AppDatabase 版本 1 → 2，新增 migration：
```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE recipes ADD COLUMN imageUrl TEXT DEFAULT NULL")
        db.execSQL("ALTER TABLE recipes ADD COLUMN imageLocalPath TEXT DEFAULT NULL")
    }
}
```
