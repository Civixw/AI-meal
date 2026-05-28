# Recipe Images Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add Unsplash food photo search + local image caching to AI-generated recipes, with Coil-powered AsyncImage in recipe cards.

**Architecture:** UnsplashApi searches by dish name for the first matching photo. ImageCacheManager downloads it to internal storage. Recipe model gains imageUrl/imageLocalPath. RecommendationViewModel fetches images synchronously after AI recipe generation. RecipeCard renders with Coil AsyncImage, falling back to placeholder on failure.

**Tech Stack:** Kotlin, OkHttp, Gson, Room, Coil (Compose), Hilt

---

### Task 1: Add Coil dependency

**Files:**
- Modify: `gradle/libs.versions.toml`
- Modify: `app/build.gradle.kts`

- [ ] **Step 1: Add Coil version to libs.versions.toml**

In `gradle/libs.versions.toml`, add to `[versions]`:
```
coil = "2.7.0"
```

In `[libraries]`:
```
coil-compose = { group = "io.coil-kt", name = "coil-compose", version.ref = "coil" }
```

- [ ] **Step 2: Add dependency to build.gradle.kts**

In `app/build.gradle.kts`, add to the `dependencies` block:
```kotlin
implementation(libs.coil.compose)
```

- [ ] **Step 3: Verify Gradle sync**

Run: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew compileDebugKotlin`
Expected: BUILD SUCCESSFUL (may fail with unresolved reference to libs.coil.compose if version catalog syntax is wrong — if so, use `implementation("io.coil-kt:coil-compose:2.7.0")` instead)

- [ ] **Step 4: Commit**

```bash
git add gradle/libs.versions.toml app/build.gradle.kts
git commit -m "build: add Coil for image loading"
```

---

### Task 2: Update data models (Recipe, RecipeEntity, DB migration, RecipeDao)

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/domain/model/Recipe.kt`
- Modify: `app/src/main/java/com/recipe/ai/data/local/db/entity/RecipeEntity.kt`
- Modify: `app/src/main/java/com/recipe/ai/data/local/db/AppDatabase.kt`
- Modify: `app/src/main/java/com/recipe/ai/data/local/db/RecipeDao.kt`

- [ ] **Step 1: Add imageUrl + imageLocalPath to Recipe**

Update `app/src/main/java/com/recipe/ai/domain/model/Recipe.kt`:

```kotlin
package com.recipe.ai.domain.model

data class Recipe(
    val id: Long = 0,
    val name: String,
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val cookTime: String,
    val difficulty: RecipeDifficulty,
    val ingredients: List<Ingredient>,
    val steps: List<String>,
    val tips: String? = null,
    val source: String = "ai_smart",
    val imageUrl: String? = null,
    val imageLocalPath: String? = null
)
```

- [ ] **Step 2: Add columns to RecipeEntity**

Update `app/src/main/java/com/recipe/ai/data/local/db/entity/RecipeEntity.kt`:

```kotlin
package com.recipe.ai.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val calories: Int,
    val protein: Float,
    val carbs: Float,
    val fat: Float,
    val cookTime: String,
    val difficulty: String,
    val ingredients: String,
    val steps: String,
    val tips: String?,
    val source: String,
    val createdAt: Long,
    val imageUrl: String? = null,
    val imageLocalPath: String? = null
)
```

- [ ] **Step 3: Bump database version and add migration**

Update `app/src/main/java/com/recipe/ai/data/local/db/AppDatabase.kt`:

```kotlin
package com.recipe.ai.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.recipe.ai.data.local.db.entity.MealRecordEntity
import com.recipe.ai.data.local.db.entity.RecipeEntity
import com.recipe.ai.data.local.db.entity.UserProfileEntity

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE recipes ADD COLUMN imageUrl TEXT DEFAULT NULL")
        db.execSQL("ALTER TABLE recipes ADD COLUMN imageLocalPath TEXT DEFAULT NULL")
    }
}

@Database(
    entities = [UserProfileEntity::class, RecipeEntity::class, MealRecordEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun recipeDao(): RecipeDao
    abstract fun mealDao(): MealDao
}
```

- [ ] **Step 4: Add update method to RecipeDao**

Update `app/src/main/java/com/recipe/ai/data/local/db/RecipeDao.kt`:

```kotlin
package com.recipe.ai.data.local.db

import androidx.room.*
import com.recipe.ai.data.local.db.entity.RecipeEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface RecipeDao {
    @Query("SELECT * FROM recipes WHERE id = :id")
    suspend fun getRecipeById(id: Long): RecipeEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipe(recipe: RecipeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipes(recipes: List<RecipeEntity>): List<Long>

    @Query("SELECT * FROM recipes ORDER BY createdAt DESC")
    fun getAllRecipes(): Flow<List<RecipeEntity>>

    @Query("UPDATE recipes SET imageUrl = :imageUrl, imageLocalPath = :imageLocalPath WHERE id = :recipeId")
    suspend fun updateRecipeImage(recipeId: Long, imageUrl: String?, imageLocalPath: String?)
}
```

- [ ] **Step 5: Update DatabaseModule to add migration**

Update `app/src/main/java/com/recipe/ai/di/DatabaseModule.kt`, replace `.fallbackToDestructiveMigration()` with `.addMigrations(MIGRATION_1_2).fallbackToDestructiveMigration()`:

In the `provideDatabase` method, change:
```kotlin
.fallbackToDestructiveMigration()
```
to:
```kotlin
.addMigrations(MIGRATION_1_2)
.fallbackToDestructiveMigration()
```

Add import at top:
```kotlin
import com.recipe.ai.data.local.db.MIGRATION_1_2
```

- [ ] **Step 6: Verify compilation**

Run: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew compileDebugKotlin`
Expected: BUILD SUCCESSFUL (will have compile errors in RecipeRepository and RecommendationViewModel — that's expected, Tasks 3 and 6 will fix them)

- [ ] **Step 7: Commit**

```bash
git add app/src/main/java/com/recipe/ai/domain/model/Recipe.kt app/src/main/java/com/recipe/ai/data/local/db/entity/RecipeEntity.kt app/src/main/java/com/recipe/ai/data/local/db/AppDatabase.kt app/src/main/java/com/recipe/ai/data/local/db/RecipeDao.kt app/src/main/java/com/recipe/ai/di/DatabaseModule.kt
git commit -m "feat: add imageUrl/imageLocalPath to Recipe model and DB schema"
```

---

### Task 3: Update RecipeRepository (add toDomain/toEntity fields + updateRecipeImage)

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/domain/repository/RecipeRepository.kt`

- [ ] **Step 1: Update toDomain and toEntity, add updateRecipeImage**

Replace `app/src/main/java/com/recipe/ai/domain/repository/RecipeRepository.kt`:

```kotlin
package com.recipe.ai.domain.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.recipe.ai.data.local.db.RecipeDao
import com.recipe.ai.data.local.db.entity.RecipeEntity
import com.recipe.ai.domain.model.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecipeRepository @Inject constructor(
    private val recipeDao: RecipeDao,
    private val gson: Gson
) {
    suspend fun getRecipeById(id: Long): Recipe? = recipeDao.getRecipeById(id)?.toDomain()

    suspend fun saveRecipe(recipe: Recipe): Long = recipeDao.insertRecipe(recipe.toEntity())

    suspend fun saveRecipes(recipes: List<Recipe>): List<Long> = recipeDao.insertRecipes(recipes.map { it.toEntity() })

    fun getAllRecipes(): Flow<List<Recipe>> = recipeDao.getAllRecipes().map { list -> list.map { it.toDomain() } }

    suspend fun updateRecipeImage(recipeId: Long, imageUrl: String?, imageLocalPath: String?) {
        recipeDao.updateRecipeImage(recipeId, imageUrl, imageLocalPath)
    }

    private fun RecipeEntity.toDomain(): Recipe {
        val ingredientType = object : TypeToken<List<Ingredient>>() {}.type
        val stepType = object : TypeToken<List<String>>() {}.type
        return Recipe(id = id, name = name, calories = calories, protein = protein, carbs = carbs, fat = fat,
            cookTime = cookTime, difficulty = RecipeDifficulty.valueOf(difficulty),
            ingredients = gson.fromJson(ingredients, ingredientType), steps = gson.fromJson(steps, stepType),
            tips = tips, source = source, imageUrl = imageUrl, imageLocalPath = imageLocalPath)
    }

    private fun Recipe.toEntity() = RecipeEntity(id = id, name = name, calories = calories, protein = protein,
        carbs = carbs, fat = fat, cookTime = cookTime, difficulty = difficulty.name,
        ingredients = gson.toJson(ingredients), steps = gson.toJson(steps), tips = tips, source = source,
        createdAt = System.currentTimeMillis(), imageUrl = imageUrl, imageLocalPath = imageLocalPath)
}
```

- [ ] **Step 2: Verify compilation**

Run: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew compileDebugKotlin`
Expected: BUILD SUCCESSFUL (RecommendationViewModel may still fail — that's Task 6)

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/domain/repository/RecipeRepository.kt
git commit -m "feat: add image fields to RecipeRepository mappings and updateRecipeImage"
```

---

### Task 4: Create UnsplashApi

**Files:**
- Create: `app/src/main/java/com/recipe/ai/data/remote/image/UnsplashApi.kt`

- [ ] **Step 1: Create UnsplashApi**

Create `app/src/main/java/com/recipe/ai/data/remote/image/UnsplashApi.kt`:

```kotlin
package com.recipe.ai.data.remote.image

import com.google.gson.Gson
import com.google.gson.annotations.SerializedName
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.net.URLEncoder
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UnsplashApi @Inject constructor(
    private val client: OkHttpClient,
    private val gson: Gson
) {
    companion object {
        private const val ACCESS_KEY = "9TQ-6mg6FoSxrxLWhdfbjUsMRXXgwsqJjEV_cl4sIY0"
        private const val BASE_URL = "https://api.unsplash.com/search/photos"
    }

    suspend fun searchFoodPhoto(dishName: String): String? = withContext(Dispatchers.IO) {
        try {
            val query = URLEncoder.encode("$dishName food", "UTF-8")
            val url = "$BASE_URL?query=$query&per_page=1&orientation=squarish"
            val request = Request.Builder()
                .url(url)
                .addHeader("Authorization", "Client-ID $ACCESS_KEY")
                .get()
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return@withContext null
            val body = response.body?.string() ?: return@withContext null
            val result = gson.fromJson(body, UnsplashResponse::class.java)
            result.results.firstOrNull()?.urls?.small
        } catch (e: Exception) {
            null
        }
    }
}

data class UnsplashResponse(
    val results: List<UnsplashPhoto>
)

data class UnsplashPhoto(
    val urls: UnsplashUrls
)

data class UnsplashUrls(
    val small: String
)
```

- [ ] **Step 2: Verify compilation**

Run: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew compileDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/remote/image/UnsplashApi.kt
git commit -m "feat: add UnsplashApi for food photo search"
```

---

### Task 5: Create ImageCacheManager

**Files:**
- Create: `app/src/main/java/com/recipe/ai/data/local/image/ImageCacheManager.kt`

- [ ] **Step 1: Create ImageCacheManager**

Create `app/src/main/java/com/recipe/ai/data/local/image/ImageCacheManager.kt`:

```kotlin
package com.recipe.ai.data.local.image

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageCacheManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val client: OkHttpClient
) {
    suspend fun downloadAndCache(imageUrl: String, recipeId: Long): String? = withContext(Dispatchers.IO) {
        try {
            val cacheDir = File(context.cacheDir, "recipes")
            if (!cacheDir.exists()) cacheDir.mkdirs()
            val file = File(cacheDir, "${recipeId}.jpg")

            val request = Request.Builder().url(imageUrl).get().build()
            val response = client.newCall(request).execute()
            if (!response.isSuccessful) return@withContext null

            response.body?.byteStream()?.use { input ->
                file.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            file.absolutePath
        } catch (e: Exception) {
            null
        }
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew compileDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/local/image/ImageCacheManager.kt
git commit -m "feat: add ImageCacheManager for local image caching"
```

---

### Task 6: Update RecommendationViewModel to fetch images after AI response

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/ui/recommendation/RecommendationViewModel.kt`

- [ ] **Step 1: Inject UnsplashApi and ImageCacheManager, fetch images after recipe save**

Replace `app/src/main/java/com/recipe/ai/ui/recommendation/RecommendationViewModel.kt`:

```kotlin
package com.recipe.ai.ui.recommendation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipe.ai.data.local.datastore.UserPreferences
import com.recipe.ai.data.local.image.ImageCacheManager
import com.recipe.ai.data.remote.ai.AiRecipeResponse
import com.recipe.ai.data.remote.ai.AiService
import com.recipe.ai.data.remote.ai.ChatMessage
import com.recipe.ai.data.remote.ai.PromptBuilder
import com.recipe.ai.data.remote.ai.toDomain
import com.recipe.ai.data.remote.image.UnsplashApi
import com.recipe.ai.domain.model.MealType
import com.recipe.ai.domain.model.Recipe
import com.recipe.ai.domain.repository.MealRepository
import com.recipe.ai.domain.repository.RecipeRepository
import com.recipe.ai.domain.repository.UserRepository
import com.recipe.ai.domain.usecase.NutritionTracker
import com.google.gson.Gson
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class RecommendationState(
    val recipes: List<Recipe> = emptyList(),
    val reason: String = "",
    val isLoading: Boolean = false,
    val error: String? = null,
    val mealType: MealType = MealType.LUNCH
)

@HiltViewModel
class RecommendationViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val recipeRepository: RecipeRepository,
    private val mealRepository: MealRepository,
    private val aiService: AiService,
    private val userPreferences: UserPreferences,
    private val nutritionTracker: NutritionTracker,
    private val unsplashApi: UnsplashApi,
    private val imageCacheManager: ImageCacheManager,
    private val gson: Gson
) : ViewModel() {

    private val _state = MutableStateFlow(RecommendationState())
    val state: StateFlow<RecommendationState> = _state

    fun loadRecommendations(mealType: MealType, ingredients: List<String>? = null) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                isLoading = true,
                error = null,
                mealType = mealType
            )

            try {
                val profile = userRepository.userProfile.first()
                    ?: throw Exception("请先完成用户设置")

                val today = LocalDate.now().toString()
                val records = mealRepository.getMealsByDate(today).first()
                val completedRecipes = mutableListOf<Recipe>()

                for (record in records) {
                    if (record.isCompleted) {
                        recipeRepository.getRecipeById(record.recipeId)?.let {
                            completedRecipes.add(it)
                        }
                    }
                }

                val eatenMealsText = nutritionTracker.formatEatenMeals(
                    completedRecipes.mapNotNull { recipe ->
                        val record = records.find { it.recipeId == recipe.id }
                        record?.let {
                            val mealName = when (record.mealType) {
                                MealType.BREAKFAST -> "早餐"
                                MealType.LUNCH -> "午餐"
                                MealType.DINNER -> "晚餐"
                            }
                            mealName to recipe
                        }
                    }
                )

                val ingredientsText = ingredients?.joinToString(", ") ?: null
                val prompt = PromptBuilder().buildRecipeRecommendationPrompt(
                    userProfile = profile,
                    mealType = mealType,
                    eatenMeals = eatenMealsText,
                    ingredients = ingredientsText
                )

                val response = aiService.chat(listOf(
                    ChatMessage(role = "user", content = prompt)
                ))

                val aiResponse = gson.fromJson(response, AiRecipeResponse::class.java)

                val recipes = aiResponse.recipes.map { suggestion ->
                    val recipe = suggestion.toDomain(source = if (ingredients != null) "ai_photo" else "ai_smart")
                    val id = recipeRepository.saveRecipe(recipe)
                    recipe.copy(id = id)
                }

                _state.value = RecommendationState(
                    recipes = recipes,
                    reason = aiResponse.reason,
                    isLoading = false,
                    error = null,
                    mealType = mealType
                )

                // 同步获取图片
                fetchImages(recipes)

            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isLoading = false,
                    error = e.message ?: "推荐失败"
                )
            }
        }
    }

    private suspend fun fetchImages(recipes: List<Recipe>) {
        for (recipe in recipes) {
            val imageUrl = unsplashApi.searchFoodPhoto(recipe.name)
            if (imageUrl != null) {
                val localPath = imageCacheManager.downloadAndCache(imageUrl, recipe.id)
                recipeRepository.updateRecipeImage(recipe.id, imageUrl, localPath)
            }
        }
        // 更新 state，UI 自动刷新
        _state.value = _state.value.copy(
            recipes = _state.value.recipes.map { recipe ->
                recipeRepository.getRecipeById(recipe.id) ?: recipe
            }
        )
    }

    fun refresh() {
        loadRecommendations(_state.value.mealType)
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
```

- [ ] **Step 2: Verify compilation**

Run: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew compileDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/recommendation/RecommendationViewModel.kt
git commit -m "feat: fetch Unsplash images after AI recipe generation"
```

---

### Task 7: Update RecipeCard to display images with Coil

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/ui/recommendation/components/RecipeCard.kt`

- [ ] **Step 1: Replace placeholder with Coil AsyncImage**

Replace the image Box in `RecipeCard.kt` (lines 64-92). Find:

```kotlin
            // 图片区域（4:3 比例）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                // TODO: 添加实际图片加载，暂时用占位符
                /*AsyncImage(
                    model = recipe.imageUrl,
                    contentDescription = recipe.name,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )*/

                // 标签
```

Replace with:

```kotlin
            // 图片区域（4:3 比例）
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
            ) {
                val imageModel = when {
                    recipe.imageLocalPath != null -> File(recipe.imageLocalPath)
                    recipe.imageUrl != null -> ImageRequest.Builder(LocalContext.current)
                        .data(recipe.imageUrl)
                        .crossfade(true)
                        .build()
                    else -> null
                }

                if (imageModel != null) {
                    AsyncImage(
                        model = imageModel,
                        contentDescription = recipe.name,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop,
                        placeholder = painterResource(R.drawable.ic_recipe_placeholder),
                        error = painterResource(R.drawable.ic_recipe_placeholder)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.Restaurant,
                        contentDescription = null,
                        modifier = Modifier
                            .align(Alignment.Center)
                            .size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                    )
                }

                // 标签
```

Add imports at top:
```kotlin
import android.content.Context
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import coil.compose.AsyncImage
import coil.request.ImageRequest
import java.io.File
```

- [ ] **Step 2: Create placeholder drawable resource**

Create `app/src/main/res/drawable/ic_recipe_placeholder.xml`:

```xml
<vector xmlns:android="http://schemas.android.com/apk/res/android"
    android:width="24dp"
    android:height="24dp"
    android:viewportWidth="24"
    android:viewportHeight="24">
    <path
        android:fillColor="#E0E0E0"
        android:pathData="M11,9H9V2H7v7H5V2H3v7c0,2.12 1.66,3.84 3.75,3.97V22h2.5v-9.03C11.34,12.84 13,11.12 13,9V2h-2V9zM16,6v8h2.5v8H21V2c-2.76,0 -5,2.24 -5,4z"/>
</vector>
```

- [ ] **Step 3: Verify compilation**

Run: `export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew compileDebugKotlin`
Expected: BUILD SUCCESSFUL

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/recommendation/components/RecipeCard.kt app/src/main/res/drawable/ic_recipe_placeholder.xml
git commit -m "feat: add image display to RecipeCard with Coil AsyncImage"
```

---

### Task 8: Full build and test verification

**Files:**
- None (verification only)

- [ ] **Step 1: Run full build**

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew assembleDebug
```
Expected: BUILD SUCCESSFUL

- [ ] **Step 2: Run unit tests**

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home" && ./gradlew test
```
Expected: All tests PASS (or existing pass count maintained)

- [ ] **Step 3: If build/test failures, diagnose and fix**

Check error messages and apply fixes. Common issues:
- `painterResource` import may need `androidx.compose.ui.res.painterResource` instead of `androidx.compose.foundation.painterResource`
- `Icons.Outlined.Restaurant` was added in Material Icons Extended — if not available, use `Icons.Outlined.Image` instead
- Coil version compatibility with Compose BOM 2024.12.01

- [ ] **Step 4: Commit any remaining fixes**

Only if fixes were needed.
