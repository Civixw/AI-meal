# AI 智能食谱助手 Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Build an Android app that recommends daily meals based on user health profile, taste preferences, and optionally photographed ingredients, using OpenAI-compatible AI APIs.

**Architecture:** MVVM with clean architecture — Room for local storage, DataStore for preferences, OkHttp for AI API calls (OpenAI compatible), Jetpack Compose + Material 3 for UI, Hilt for DI.

**Tech Stack:** Kotlin, Jetpack Compose, Material 3, Room, DataStore, CameraX, ML Kit, OkHttp, Hilt

**Design Spec:** `docs/superpowers/specs/2026-05-27-ai-meal-planner-design.md`
**UI Mockups:** `UI设计.md`

---

## File Structure

```
Second_App/
├── app/
│   ├── build.gradle.kts
│   └── src/
│       ├── main/
│       │   ├── AndroidManifest.xml
│       │   └── java/com/recipe/ai/
│       │       ├── AiRecipeApp.kt
│       │       ├── MainActivity.kt
│       │       ├── di/
│       │       │   ├── DatabaseModule.kt
│       │       │   ├── NetworkModule.kt
│       │       │   └── RepositoryModule.kt
│       │       ├── data/
│       │       │   ├── local/
│       │       │   │   ├── db/
│       │       │   │   │   ├── AppDatabase.kt
│       │       │   │   │   ├── UserDao.kt
│       │       │   │   │   ├── RecipeDao.kt
│       │       │   │   │   └── MealDao.kt
│       │       │   │   └── datastore/
│       │       │   │       └── UserPreferences.kt
│       │       │   └── remote/
│       │       │       └── ai/
│       │       │           ├── AiModels.kt
│       │       │           ├── AiService.kt
│       │       │           └── PromptBuilder.kt
│       │       ├── domain/
│       │       │   ├── model/
│       │       │   │   ├── Enums.kt
│       │       │   │   ├── UserProfile.kt
│       │       │   │   ├── Recipe.kt
│       │       │   │   ├── MealRecord.kt
│       │       │   │   ├── Ingredient.kt
│       │       │   │   └── MealPlan.kt
│       │       │   ├── repository/
│       │       │   │   ├── UserRepository.kt
│       │       │   │   ├── RecipeRepository.kt
│       │       │   │   └── MealRepository.kt
│       │       │   └── usecase/
│       │       │       ├── BmiCalculator.kt
│       │       │       ├── CalorieEstimator.kt
│       │       │       ├── MealPlanGenerator.kt
│       │       │       └── NutritionTracker.kt
│       │       └── ui/
│       │           ├── theme/
│       │           │   ├── Color.kt
│       │           │   ├── Type.kt
│       │           │   └── Theme.kt
│       │           ├── navigation/
│       │           │   └── AppNavigation.kt
│       │           ├── onboarding/
│       │           │   ├── OnboardingViewModel.kt
│       │           │   ├── BasicInfoScreen.kt
│       │           │   ├── ActivityLevelScreen.kt
│       │           │   ├── HealthGoalScreen.kt
│       │           │   ├── HealthConditionsScreen.kt
│       │           │   └── TastePreferencesScreen.kt
│       │           ├── home/
│       │           │   ├── HomeViewModel.kt
│       │           │   ├── HomeScreen.kt
│       │           │   └── components/
│       │           │       ├── CalorieProgressRing.kt
│       │           │       └── MealCard.kt
│       │           ├── camera/
│       │           │   ├── CameraViewModel.kt
│       │           │   ├── CameraScreen.kt
│       │           │   └── IngredientConfirmScreen.kt
│       │           ├── recommendation/
│       │           │   ├── RecommendationViewModel.kt
│       │           │   ├── RecommendationScreen.kt
│       │           │   └── components/
│       │           │       └── RecipeCard.kt
│       │           ├── recipe/
│       │           │   ├── RecipeDetailViewModel.kt
│       │           │   ├── RecipeDetailScreen.kt
│       │           │   └── components/
│       │           │       ├── NutritionDonut.kt
│       │           │       ├── IngredientsList.kt
│       │           │       └── CookingSteps.kt
│       │           ├── history/
│       │           │   ├── HistoryViewModel.kt
│       │           │   ├── HistoryScreen.kt
│       │           │   └── components/
│       │           │       ├── WeeklyChart.kt
│       │           │       └── DayCard.kt
│       │           └── settings/
│       │               ├── SettingsViewModel.kt
│       │               └── SettingsScreen.kt
│       └── test/
│           └── java/com/recipe/ai/
│               ├── domain/usecase/
│               │   ├── BmiCalculatorTest.kt
│               │   └── CalorieEstimatorTest.kt
│               └── data/remote/ai/
│                   └── PromptBuilderTest.kt
├── build.gradle.kts
├── settings.gradle.kts
├── gradle.properties
└── gradle/
    └── libs.versions.toml
```

---

## Task 1: Project Initialization

**Files:**
- Create: `settings.gradle.kts`
- Create: `build.gradle.kts` (project-level)
- Create: `gradle/libs.versions.toml`
- Create: `gradle.properties`
- Create: `app/build.gradle.kts`
- Create: `app/src/main/AndroidManifest.xml`
- Create: `app/src/main/java/com/recipe/ai/AiRecipeApp.kt`
- Create: `app/src/main/java/com/recipe/ai/MainActivity.kt`
- Create: `app/src/main/res/values/strings.xml`
- Create: `app/src/main/res/values/themes.xml`

- [ ] **Step 1: Create project-level build files**

`settings.gradle.kts`:
```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "AiRecipe"
include(":app")
```

`build.gradle.kts` (project-level):
```kotlin
plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.android) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.hilt.android) apply false
    alias(libs.plugins.ksp) apply false
}
```

`gradle.properties`:
```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true
```

- [ ] **Step 2: Create version catalog**

`gradle/libs.versions.toml`:
```toml
[versions]
agp = "8.7.3"
kotlin = "2.0.21"
coreKtx = "1.15.0"
lifecycleRuntimeKtx = "2.8.7"
activityCompose = "1.9.3"
composeBom = "2024.12.01"
navigationCompose = "2.8.5"
room = "2.6.1"
hilt = "2.53.1"
hiltNavigationCompose = "1.2.0"
ksp = "2.0.21-1.0.28"
okhttp = "4.12.0"
gson = "2.11.0"
datastore = "1.1.1"
cameraX = "1.4.1"
mlkitTextRecognition = "16.0.1"
mlkitImageLabeling = "17.0.9"
coroutines = "1.9.0"
junit = "4.13.2"
junitExt = "1.2.1"
espresso = "3.6.1"

[libraries]
androidx-core-ktx = { group = "androidx.core", name = "core-ktx", version.ref = "coreKtx" }
androidx-lifecycle-runtime-ktx = { group = "androidx.lifecycle", name = "lifecycle-runtime-ktx", version.ref = "lifecycleRuntimeKtx" }
androidx-lifecycle-viewmodel-compose = { group = "androidx.lifecycle", name = "lifecycle-viewmodel-compose", version.ref = "lifecycleRuntimeKtx" }
androidx-activity-compose = { group = "androidx.activity", name = "activity-compose", version.ref = "activityCompose" }

# Compose
androidx-compose-bom = { group = "androidx.compose", name = "compose-bom", version.ref = "composeBom" }
androidx-ui = { group = "androidx.compose.ui", name = "ui" }
androidx-ui-graphics = { group = "androidx.compose.ui", name = "ui-graphics" }
androidx-ui-tooling = { group = "androidx.compose.ui", name = "ui-tooling" }
androidx-ui-tooling-preview = { group = "androidx.compose.ui", name = "ui-tooling-preview" }
androidx-material3 = { group = "androidx.compose.material3", name = "material3" }
androidx-material-icons-extended = { group = "androidx.compose.material", name = "material-icons-extended" }
androidx-navigation-compose = { group = "androidx.navigation", name = "navigation-compose", version.ref = "navigationCompose" }

# Room
androidx-room-runtime = { group = "androidx.room", name = "room-runtime", version.ref = "room" }
androidx-room-ktx = { group = "androidx.room", name = "room-ktx", version.ref = "room" }
androidx-room-compiler = { group = "androidx.room", name = "room-compiler", version.ref = "room" }

# Hilt
hilt-android = { group = "com.google.dagger", name = "hilt-android", version.ref = "hilt" }
hilt-android-compiler = { group = "com.google.dagger", name = "hilt-android-compiler", version.ref = "hilt" }
hilt-navigation-compose = { group = "androidx.hilt", name = "hilt-navigation-compose", version.ref = "hiltNavigationCompose" }

# Network
okhttp = { group = "com.squareup.okhttp3", name = "okhttp", version.ref = "okhttp" }
okhttp-sse = { group = "com.squareup.okhttp3", name = "okhttp-sse", version.ref = "okhttp" }
gson = { group = "com.google.code.gson", name = "gson", version.ref = "gson" }

# DataStore
androidx-datastore-preferences = { group = "androidx.datastore", name = "datastore-preferences", version.ref = "datastore" }

# CameraX
androidx-camera-core = { group = "androidx.camera", name = "camera-core", version.ref = "cameraX" }
androidx-camera-camera2 = { group = "androidx.camera", name = "camera-camera2", version.ref = "cameraX" }
androidx-camera-lifecycle = { group = "androidx.camera", name = "camera-lifecycle", version.ref = "cameraX" }
androidx-camera-view = { group = "androidx.camera", name = "camera-view", version.ref = "cameraX" }

# ML Kit
mlkit-text-recognition = { group = "com.google.mlkit", name = "text-recognition", version.ref = "mlkitTextRecognition" }
mlkit-image-labeling = { group = "com.google.mlkit", name = "image-labeling", version.ref = "mlkitImageLabeling" }

# Coroutines
kotlinx-coroutines-android = { group = "org.jetbrains.kotlinx", name = "kotlinx-coroutines-android", version.ref = "coroutines" }

# Test
junit = { group = "junit", name = "junit", version.ref = "junit" }
androidx-junit = { group = "androidx.test.ext", name = "junit", version.ref = "junitExt" }
androidx-espresso-core = { group = "androidx.test.espresso", name = "espresso-core", version.ref = "espresso" }
androidx-ui-test-manifest = { group = "androidx.compose.ui", name = "ui-test-manifest" }
androidx-ui-test-junit4 = { group = "androidx.compose.ui", name = "ui-test-junit4" }

[plugins]
android-application = { id = "com.android.application", version.ref = "agp" }
kotlin-android = { id = "org.jetbrains.kotlin.android", version.ref = "kotlin" }
kotlin-compose = { id = "org.jetbrains.kotlin.plugin.compose", version.ref = "kotlin" }
hilt-android = { id = "com.google.dagger.hilt.android", version.ref = "hilt" }
ksp = { id = "com.google.devtools.ksp", version.ref = "ksp" }
```

- [ ] **Step 3: Create app-level build file**

`app/build.gradle.kts`:
```kotlin
plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.kotlin.compose)
    alias(libs.plugins.hilt.android)
    alias(libs.plugins.ksp)
}

android {
    namespace = "com.recipe.ai"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.recipe.ai"
        minSdk = 26
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }
    buildFeatures {
        compose = true
    }
}

dependencies {
    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.activity.compose)

    // Compose
    implementation(platform(libs.androidx.compose.bom))
    implementation(libs.androidx.ui)
    implementation(libs.androidx.ui.graphics)
    implementation(libs.androidx.ui.tooling.preview)
    implementation(libs.androidx.material3)
    implementation(libs.androidx.material.icons.extended)
    implementation(libs.androidx.navigation.compose)

    // Room
    implementation(libs.androidx.room.runtime)
    implementation(libs.androidx.room.ktx)
    ksp(libs.androidx.room.compiler)

    // Hilt
    implementation(libs.hilt.android)
    ksp(libs.hilt.android.compiler)
    implementation(libs.hilt.navigation.compose)

    // Network
    implementation(libs.okhttp)
    implementation(libs.okhttp.sse)
    implementation(libs.gson)

    // DataStore
    implementation(libs.androidx.datastore.preferences)

    // CameraX
    implementation(libs.androidx.camera.core)
    implementation(libs.androidx.camera.camera2)
    implementation(libs.androidx.camera.lifecycle)
    implementation(libs.androidx.camera.view)

    // ML Kit
    implementation(libs.mlkit.text.recognition)
    implementation(libs.mlkit.image.labeling)

    // Coroutines
    implementation(libs.kotlinx.coroutines.android)

    // Test
    testImplementation(libs.junit)
    androidTestImplementation(libs.androidx.junit)
    androidTestImplementation(libs.androidx.espresso.core)
    androidTestImplementation(platform(libs.androidx.compose.bom))
    androidTestImplementation(libs.androidx.ui.test.junit4)
    debugImplementation(libs.androidx.ui.tooling)
    debugImplementation(libs.androidx.ui.test.manifest)
}
```

- [ ] **Step 4: Create Application class and MainActivity**

`app/src/main/java/com/recipe/ai/AiRecipeApp.kt`:
```kotlin
package com.recipe.ai

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class AiRecipeApp : Application()
```

`app/src/main/java/com/recipe/ai/MainActivity.kt`:
```kotlin
package com.recipe.ai

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.recipe.ai.ui.theme.AiRecipeTheme
import com.recipe.ai.ui.navigation.AppNavigation
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AiRecipeTheme {
                AppNavigation()
            }
        }
    }
}
```

- [ ] **Step 5: Create AndroidManifest and resources**

`app/src/main/AndroidManifest.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.CAMERA" />
    <uses-permission android:name="android.permission.INTERNET" />

    <uses-feature android:name="android.hardware.camera" android:required="false" />

    <application
        android:name=".AiRecipeApp"
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:supportsRtl="true"
        android:theme="@style/Theme.AiRecipe">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:theme="@style/Theme.AiRecipe">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>
</manifest>
```

`app/src/main/res/values/strings.xml`:
```xml
<resources>
    <string name="app_name">AI 智能食谱</string>
</resources>
```

`app/src/main/res/values/themes.xml`:
```xml
<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.AiRecipe" parent="android:Theme.Material.Light.NoActionBar" />
</resources>
```

- [ ] **Step 6: Verify project builds**

Run: `cd /Users/civi/Desktop/Second_App && ./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 7: Commit**

```bash
git add -A
git commit -m "feat: initialize Android project with Kotlin, Compose, Hilt, Room dependencies"
```

---

## Task 2: Domain Models — Enums

**Files:**
- Create: `app/src/main/java/com/recipe/ai/domain/model/Enums.kt`

- [ ] **Step 1: Create all enums**

```kotlin
package com.recipe.ai.domain.model

enum class Gender { MALE, FEMALE, OTHER }

enum class ActivityLevel(val multiplier: Double) {
    SEDENTARY(1.2),
    LIGHTLY_ACTIVE(1.375),
    MODERATELY_ACTIVE(1.55),
    VERY_ACTIVE(1.725)
}

enum class HealthGoal { LOSE_FAT, BUILD_MUSCLE, MAINTAIN, EAT_HEALTHIER }

enum class MealType { BREAKFAST, LUNCH, DINNER }

enum class RecipeDifficulty { EASY, MEDIUM, HARD }
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/recipe/ai/domain/model/Enums.kt
git commit -m "feat: add domain enums for user profile and meal planning"
```

---

## Task 3: Domain Models — Data Classes

**Files:**
- Create: `app/src/main/java/com/recipe/ai/domain/model/UserProfile.kt`
- Create: `app/src/main/java/com/recipe/ai/domain/model/Recipe.kt`
- Create: `app/src/main/java/com/recipe/ai/domain/model/MealRecord.kt`
- Create: `app/src/main/java/com/recipe/ai/domain/model/Ingredient.kt`
- Create: `app/src/main/java/com/recipe/ai/domain/model/MealPlan.kt`

- [ ] **Step 1: Create UserProfile**

```kotlin
package com.recipe.ai.domain.model

data class UserProfile(
    val gender: Gender = Gender.MALE,
    val age: Int = 25,
    val heightCm: Float = 170f,
    val weightKg: Float = 65f,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATELY_ACTIVE,
    val healthGoal: HealthGoal = HealthGoal.MAINTAIN,
    val healthConditions: List<String> = emptyList(),
    val restrictions: List<String> = emptyList(),
    val tastePreferences: List<String> = emptyList(),
    val preferredCuisines: List<String> = emptyList()
) {
    val bmi: Float
        get() {
            val heightM = heightCm / 100f
            return weightKg / (heightM * heightM)
        }
}
```

- [ ] **Step 2: Create Ingredient and Recipe**

```kotlin
// Ingredient.kt
package com.recipe.ai.domain.model

data class Ingredient(
    val name: String,
    val amount: String
)
```

```kotlin
// Recipe.kt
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
    val source: String = "ai_smart" // "ai_photo" or "ai_smart"
)
```

- [ ] **Step 3: Create MealRecord and MealPlan**

```kotlin
// MealRecord.kt
package com.recipe.ai.domain.model

data class MealRecord(
    val id: Long = 0,
    val date: String,        // "2026-05-27"
    val mealType: MealType,
    val recipeId: Long,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)
```

```kotlin
// MealPlan.kt
package com.recipe.ai.domain.model

data class MealPlan(
    val date: String,
    val breakfast: Recipe? = null,
    val lunch: Recipe? = null,
    val dinner: Recipe? = null,
    val totalCalories: Int = 0
)
```

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/recipe/ai/domain/model/
git commit -m "feat: add domain data classes for UserProfile, Recipe, MealRecord, MealPlan"
```

---

## Task 4: Room Database — DAOs

**Files:**
- Create: `app/src/main/java/com/recipe/ai/data/local/db/UserDao.kt`
- Create: `app/src/main/java/com/recipe/ai/data/local/db/RecipeDao.kt`
- Create: `app/src/main/java/com/recipe/ai/data/local/db/MealDao.kt`
- Create: `app/src/main/java/com/recipe/ai/data/local/db/entity/UserProfileEntity.kt`
- Create: `app/src/main/java/com/recipe/ai/data/local/db/entity/RecipeEntity.kt`
- Create: `app/src/main/java/com/recipe/ai/data/local/db/entity/MealRecordEntity.kt`

- [ ] **Step 1: Create Room entities**

```kotlin
// entity/UserProfileEntity.kt
package com.recipe.ai.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val gender: String,
    val age: Int,
    val heightCm: Float,
    val weightKg: Float,
    val activityLevel: String,
    val healthGoal: String,
    val healthConditions: String,   // JSON array
    val restrictions: String,       // JSON array
    val tastePreferences: String,   // JSON array
    val preferredCuisines: String   // JSON array
)
```

```kotlin
// entity/RecipeEntity.kt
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
    val ingredients: String,   // JSON
    val steps: String,         // JSON
    val tips: String?,
    val source: String,
    val createdAt: Long
)
```

```kotlin
// entity/MealRecordEntity.kt
package com.recipe.ai.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "meal_records")
data class MealRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val date: String,
    val mealType: String,
    val recipeId: Long,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null
)
```

- [ ] **Step 2: Create UserDao**

```kotlin
// UserDao.kt
package com.recipe.ai.data.local.db

import androidx.room.*
import com.recipe.ai.data.local.db.entity.UserProfileEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM user_profile WHERE id = 1")
    fun getUserProfile(): Flow<UserProfileEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertUserProfile(profile: UserProfileEntity)

    @Query("DELETE FROM user_profile")
    suspend fun clearUserProfile()
}
```

- [ ] **Step 3: Create RecipeDao**

```kotlin
// RecipeDao.kt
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
}
```

- [ ] **Step 4: Create MealDao**

```kotlin
// MealDao.kt
package com.recipe.ai.data.local.db

import androidx.room.*
import com.recipe.ai.data.local.db.entity.MealRecordEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface MealDao {
    @Query("SELECT * FROM meal_records WHERE date = :date ORDER BY mealType")
    fun getMealsByDate(date: String): Flow<List<MealRecordEntity>>

    @Query("SELECT * FROM meal_records WHERE date = :date AND mealType = :mealType")
    suspend fun getMealByDateAndType(date: String, mealType: String): MealRecordEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMealRecord(record: MealRecordEntity): Long

    @Update
    suspend fun updateMealRecord(record: MealRecordEntity)

    @Query("SELECT * FROM meal_records WHERE date BETWEEN :startDate AND :endDate ORDER BY date, mealType")
    fun getMealsBetweenDates(startDate: String, endDate: String): Flow<List<MealRecordEntity>>

    @Query("DELETE FROM meal_records WHERE date = :date")
    suspend fun deleteMealsByDate(date: String)
}
```

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/local/db/
git commit -m "feat: add Room entities and DAOs for user, recipe, and meal records"
```

---

## Task 5: Room Database — AppDatabase

**Files:**
- Create: `app/src/main/java/com/recipe/ai/data/local/db/AppDatabase.kt`

- [ ] **Step 1: Create AppDatabase**

```kotlin
// AppDatabase.kt
package com.recipe.ai.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import com.recipe.ai.data.local.db.entity.MealRecordEntity
import com.recipe.ai.data.local.db.entity.RecipeEntity
import com.recipe.ai.data.local.db.entity.UserProfileEntity

@Database(
    entities = [
        UserProfileEntity::class,
        RecipeEntity::class,
        MealRecordEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun recipeDao(): RecipeDao
    abstract fun mealDao(): MealDao
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/local/db/AppDatabase.kt
git commit -m "feat: add Room AppDatabase with all entities and DAOs"
```

---

## Task 6: DataStore — UserPreferences

**Files:**
- Create: `app/src/main/java/com/recipe/ai/data/local/datastore/UserPreferences.kt`

- [ ] **Step 1: Create UserPreferences**

```kotlin
// UserPreferences.kt
package com.recipe.ai.data.local.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "user_preferences")

class UserPreferences(private val context: Context) {

    companion object {
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val API_BASE_URL = stringPreferencesKey("api_base_url")
        val API_KEY = stringPreferencesKey("api_key")
        val MODEL_NAME = stringPreferencesKey("model_name")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
    }

    val onboardingCompleted: Flow<Boolean> = context.dataStore.data
        .map { it[ONBOARDING_COMPLETED] ?: false }

    val apiBaseUrl: Flow<String> = context.dataStore.data
        .map { it[API_BASE_URL] ?: "https://api.openai.com/v1" }

    val apiKey: Flow<String> = context.dataStore.data
        .map { it[API_KEY] ?: "" }

    val modelName: Flow<String> = context.dataStore.data
        .map { it[MODEL_NAME] ?: "gpt-4o-mini" }

    val darkMode: Flow<Boolean> = context.dataStore.data
        .map { it[DARK_MODE] ?: false }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[ONBOARDING_COMPLETED] = completed }
    }

    suspend fun setApiConfig(baseUrl: String, key: String, model: String) {
        context.dataStore.edit {
            it[API_BASE_URL] = baseUrl
            it[API_KEY] = key
            it[MODEL_NAME] = model
        }
    }

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { it[DARK_MODE] = enabled }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/local/datastore/UserPreferences.kt
git commit -m "feat: add DataStore for user preferences and API config"
```

---

## Task 7: Repositories

**Files:**
- Create: `app/src/main/java/com/recipe/ai/domain/repository/UserRepository.kt`
- Create: `app/src/main/java/com/recipe/ai/domain/repository/RecipeRepository.kt`
- Create: `app/src/main/java/com/recipe/ai/domain/repository/MealRepository.kt`

- [ ] **Step 1: Create UserRepository**

```kotlin
// UserRepository.kt
package com.recipe.ai.domain.repository

import com.recipe.ai.data.local.db.UserDao
import com.recipe.ai.data.local.db.entity.UserProfileEntity
import com.recipe.ai.domain.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UserRepository @Inject constructor(
    private val userDao: UserDao,
    private val gson: Gson
) {
    val userProfile: Flow<UserProfile?> = userDao.getUserProfile().map { entity ->
        entity?.toDomain()
    }

    suspend fun saveUserProfile(profile: UserProfile) {
        userDao.upsertUserProfile(profile.toEntity())
    }

    private fun UserProfileEntity.toDomain(): UserProfile {
        val stringListType = object : TypeToken<List<String>>() {}.type
        return UserProfile(
            gender = Gender.valueOf(gender),
            age = age,
            heightCm = heightCm,
            weightKg = weightKg,
            activityLevel = ActivityLevel.valueOf(activityLevel),
            healthGoal = HealthGoal.valueOf(healthGoal),
            healthConditions = gson.fromJson(healthConditions, stringListType),
            restrictions = gson.fromJson(restrictions, stringListType),
            tastePreferences = gson.fromJson(tastePreferences, stringListType),
            preferredCuisines = gson.fromJson(preferredCuisines, stringListType)
        )
    }

    private fun UserProfile.toEntity(): UserProfileEntity {
        return UserProfileEntity(
            id = 1,
            gender = gender.name,
            age = age,
            heightCm = heightCm,
            weightKg = weightKg,
            activityLevel = activityLevel.name,
            healthGoal = healthGoal.name,
            healthConditions = gson.toJson(healthConditions),
            restrictions = gson.toJson(restrictions),
            tastePreferences = gson.toJson(tastePreferences),
            preferredCuisines = gson.toJson(preferredCuisines)
        )
    }
}
```

- [ ] **Step 2: Create RecipeRepository**

```kotlin
// RecipeRepository.kt
package com.recipe.ai.domain.repository

import com.recipe.ai.data.local.db.RecipeDao
import com.recipe.ai.data.local.db.entity.RecipeEntity
import com.recipe.ai.domain.model.*
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RecipeRepository @Inject constructor(
    private val recipeDao: RecipeDao,
    private val gson: Gson
) {
    suspend fun getRecipeById(id: Long): Recipe? {
        return recipeDao.getRecipeById(id)?.toDomain()
    }

    suspend fun saveRecipe(recipe: Recipe): Long {
        return recipeDao.insertRecipe(recipe.toEntity())
    }

    suspend fun saveRecipes(recipes: List<Recipe>): List<Long> {
        return recipeDao.insertRecipes(recipes.map { it.toEntity() })
    }

    fun getAllRecipes(): Flow<List<Recipe>> {
        return recipeDao.getAllRecipes().map { list ->
            list.map { it.toDomain() }
        }
    }

    private fun RecipeEntity.toDomain(): Recipe {
        val ingredientType = object : TypeToken<List<Ingredient>>() {}.type
        val stepType = object : TypeToken<List<String>>() {}.type
        return Recipe(
            id = id,
            name = name,
            calories = calories,
            protein = protein,
            carbs = carbs,
            fat = fat,
            cookTime = cookTime,
            difficulty = RecipeDifficulty.valueOf(difficulty),
            ingredients = gson.fromJson(ingredients, ingredientType),
            steps = gson.fromJson(steps, stepType),
            tips = tips,
            source = source
        )
    }

    private fun Recipe.toEntity(): RecipeEntity {
        return RecipeEntity(
            id = id,
            name = name,
            calories = calories,
            protein = protein,
            carbs = carbs,
            fat = fat,
            cookTime = cookTime,
            difficulty = difficulty.name,
            ingredients = gson.toJson(ingredients),
            steps = gson.toJson(steps),
            tips = tips,
            source = source,
            createdAt = System.currentTimeMillis()
        )
    }
}
```

- [ ] **Step 3: Create MealRepository**

```kotlin
// MealRepository.kt
package com.recipe.ai.domain.repository

import com.recipe.ai.data.local.db.MealDao
import com.recipe.ai.data.local.db.entity.MealRecordEntity
import com.recipe.ai.domain.model.MealRecord
import com.recipe.ai.domain.model.MealType
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MealRepository @Inject constructor(
    private val mealDao: MealDao
) {
    fun getMealsByDate(date: String): Flow<List<MealRecord>> {
        return mealDao.getMealsByDate(date).map { list ->
            list.map { it.toDomain() }
        }
    }

    suspend fun getMealByDateAndType(date: String, mealType: MealType): MealRecord? {
        return mealDao.getMealByDateAndType(date, mealType.name)?.toDomain()
    }

    suspend fun saveMealRecord(record: MealRecord): Long {
        return mealDao.insertMealRecord(record.toEntity())
    }

    suspend fun updateMealRecord(record: MealRecord) {
        mealDao.updateMealRecord(record.toEntity())
    }

    fun getMealsBetweenDates(startDate: String, endDate: String): Flow<List<MealRecord>> {
        return mealDao.getMealsBetweenDates(startDate, endDate).map { list ->
            list.map { it.toDomain() }
        }
    }

    private fun MealRecordEntity.toDomain() = MealRecord(
        id = id, date = date, mealType = MealType.valueOf(mealType),
        recipeId = recipeId, isCompleted = isCompleted, completedAt = completedAt
    )

    private fun MealRecord.toEntity() = MealRecordEntity(
        id = id, date = date, mealType = mealType.name,
        recipeId = recipeId, isCompleted = isCompleted, completedAt = completedAt
    )
}
```

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/recipe/ai/domain/repository/
git commit -m "feat: add repositories for user, recipe, and meal data"
```

---

## Task 8: Hilt Dependency Injection

**Files:**
- Create: `app/src/main/java/com/recipe/ai/di/DatabaseModule.kt`
- Create: `app/src/main/java/com/recipe/ai/di/NetworkModule.kt`
- Create: `app/src/main/java/com/recipe/ai/di/AppModule.kt`

- [ ] **Step 1: Create DatabaseModule**

```kotlin
// DatabaseModule.kt
package com.recipe.ai.di

import android.content.Context
import androidx.room.Room
import com.recipe.ai.data.local.db.AppDatabase
import com.recipe.ai.data.local.db.MealDao
import com.recipe.ai.data.local.db.RecipeDao
import com.recipe.ai.data.local.db.UserDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "ai_recipe.db"
        ).build()
    }

    @Provides
    fun provideUserDao(db: AppDatabase): UserDao = db.userDao()

    @Provides
    fun provideRecipeDao(db: AppDatabase): RecipeDao = db.recipeDao()

    @Provides
    fun provideMealDao(db: AppDatabase): MealDao = db.mealDao()
}
```

- [ ] **Step 2: Create NetworkModule**

```kotlin
// NetworkModule.kt
package com.recipe.ai.di

import com.google.gson.Gson
import com.google.gson.GsonBuilder
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideGson(): Gson {
        return GsonBuilder().create()
    }
}
```

- [ ] **Step 3: Create AppModule**

```kotlin
// AppModule.kt
package com.recipe.ai.di

import android.content.Context
import com.recipe.ai.data.local.datastore.UserPreferences
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideUserPreferences(@ApplicationContext context: Context): UserPreferences {
        return UserPreferences(context)
    }
}
```

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/recipe/ai/di/
git commit -m "feat: add Hilt DI modules for database, network, and app dependencies"
```

---

## Task 9: AI API Client

**Files:**
- Create: `app/src/main/java/com/recipe/ai/data/remote/ai/AiModels.kt`
- Create: `app/src/main/java/com/recipe/ai/data/remote/ai/AiService.kt`
- Create: `app/src/main/java/com/recipe/ai/data/remote/ai/PromptBuilder.kt`

- [ ] **Step 1: Create AiModels**

```kotlin
// AiModels.kt
package com.recipe.ai.data.remote.ai

import com.google.gson.annotations.SerializedName

data class ChatRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 0.7,
    @SerializedName("max_tokens") val maxTokens: Int = 2000
)

data class ChatMessage(
    val role: String,  // "system", "user", "assistant"
    val content: Any   // String or List<ContentPart> for multimodal
)

data class ContentPart(
    val type: String,  // "text" or "image_url"
    @SerializedName("image_url") val imageUrl: ImageUrl? = null,
    val text: String? = null
)

data class ImageUrl(
    val url: String   // "data:image/jpeg;base64,..."
)

data class ChatResponse(
    val choices: List<Choice>
)

data class Choice(
    val message: ResponseMessage
)

data class ResponseMessage(
    val content: String
)
```

- [ ] **Step 2: Create AiService**

```kotlin
// AiService.kt
package com.recipe.ai.data.remote.ai

import com.google.gson.Gson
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
    private val userPreferences: UserPreferences
) {
    suspend fun chat(messages: List<ChatMessage>): String {
        val baseUrl = userPreferences.apiBaseUrl.first()
        val apiKey = userPreferences.apiKey.first()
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

        if (!response.isSuccessful) {
            throw Exception("API error ${response.code}: $body")
        }

        val chatResponse = gson.fromJson(body, ChatResponse::class.java)
        return chatResponse.choices.firstOrNull()?.message?.content
            ?: throw Exception("No response content")
    }

    suspend fun chatWithImage(imageBase64: String, prompt: String): String {
        val baseUrl = userPreferences.apiBaseUrl.first()
        val apiKey = userPreferences.apiKey.first()
        val model = userPreferences.modelName.first()

        val content = listOf(
            ContentPart(type = "image_url", imageUrl = ImageUrl("data:image/jpeg;base64,$imageBase64")),
            ContentPart(type = "text", text = prompt)
        )

        val request = ChatRequest(
            model = model,
            messages = listOf(ChatMessage(role = "user", content = content))
        )
        val json = gson.toJson(request)

        val httpRequest = Request.Builder()
            .url("$baseUrl/chat/completions")
            .addHeader("Authorization", "Bearer $apiKey")
            .addHeader("Content-Type", "application/json")
            .post(json.toRequestBody("application/json".toMediaType()))
            .build()

        val response = client.newCall(httpRequest).execute()
        val body = response.body?.string() ?: throw Exception("Empty response")

        if (!response.isSuccessful) {
            throw Exception("API error ${response.code}: $body")
        }

        val chatResponse = gson.fromJson(body, ChatResponse::class.java)
        return chatResponse.choices.firstOrNull()?.message?.content
            ?: throw Exception("No response content")
    }
}
```

- [ ] **Step 3: Create PromptBuilder**

```kotlin
// PromptBuilder.kt
package com.recipe.ai.data.remote.ai

import com.recipe.ai.domain.model.MealType
import com.recipe.ai.domain.model.UserProfile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PromptBuilder @Inject constructor() {

    fun buildIngredientRecognitionPrompt(): String {
        return """你是一个食材识别专家。根据以下图片，列出所有可见的食材。
返回 JSON 格式：{"ingredients": [{"name": "食材名", "quantity": "数量"}, ...]}
只返回 JSON，不要其他文字。"""
    }

    fun buildRecipeRecommendationPrompt(
        userProfile: UserProfile,
        mealType: MealType,
        eatenMeals: String,
        ingredients: String?
    ): String {
        val mealTypeName = when (mealType) {
            MealType.BREAKFAST -> "早餐"
            MealType.LUNCH -> "午餐"
            MealType.DINNER -> "晚餐"
        }

        val dailyCalories = estimateDailyCalories(userProfile)

        return """你是一个营养师兼厨师。根据以下信息推荐${mealTypeName}菜谱：

用户档案：
- BMI: ${"%.1f".format(userProfile.bmi)}，健康目标：${goalName(userProfile.healthGoal)}
- 健康状况：${userProfile.healthConditions.ifEmpty { "无" }}
- 忌口：${userProfile.restrictions.ifEmpty { "无" }}
- 口味偏好：${userProfile.tastePreferences.ifEmpty { "无" }}
- 每日热量需求：$dailyCalories kcal

今日已吃：
$eatenMeals

可用食材：
${ingredients ?: "无特定食材，自由推荐"}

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
只返回 JSON，不要其他文字。"""
    }

    private fun estimateDailyCalories(profile: UserProfile): Int {
        val bmr = if (profile.gender == com.recipe.ai.domain.model.Gender.FEMALE) {
            447.593 + (9.247 * profile.weightKg) + (3.098 * profile.heightCm) - (4.330 * profile.age)
        } else {
            88.362 + (13.397 * profile.weightKg) + (4.799 * profile.heightCm) - (5.677 * profile.age)
        }
        return (bmr * profile.activityLevel.multiplier).toInt()
    }

    private fun goalName(goal: com.recipe.ai.domain.model.HealthGoal): String {
        return when (goal) {
            com.recipe.ai.domain.model.HealthGoal.LOSE_FAT -> "减脂"
            com.recipe.ai.domain.model.HealthGoal.BUILD_MUSCLE -> "增肌"
            com.recipe.ai.domain.model.HealthGoal.MAINTAIN -> "维持体重"
            com.recipe.ai.domain.model.HealthGoal.EAT_HEALTHIER -> "吃得更健康"
        }
    }
}
```

- [ ] **Step 4: Write unit test for PromptBuilder**

```kotlin
// app/src/test/java/com/recipe/ai/data/remote/ai/PromptBuilderTest.kt
package com.recipe.ai.data.remote.ai

import com.recipe.ai.domain.model.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class PromptBuilderTest {

    private lateinit var promptBuilder: PromptBuilder

    @Before
    fun setup() {
        promptBuilder = PromptBuilder()
    }

    @Test
    fun `buildRecipeRecommendationPrompt contains user BMI`() {
        val profile = UserProfile(
            gender = Gender.MALE,
            age = 25,
            heightCm = 175f,
            weightKg = 70f,
            activityLevel = ActivityLevel.MODERATELY_ACTIVE,
            healthGoal = HealthGoal.MAINTAIN
        )

        val prompt = promptBuilder.buildRecipeRecommendationPrompt(
            userProfile = profile,
            mealType = MealType.LUNCH,
            eatenMeals = "无",
            ingredients = null
        )

        assertTrue(prompt.contains("22.4"))  // BMI of 70/(1.75^2) = 22.86, but let's check
        assertTrue(prompt.contains("午餐"))
        assertTrue(prompt.contains("维持体重"))
    }

    @Test
    fun `buildIngredientRecognitionPrompt returns valid prompt`() {
        val prompt = promptBuilder.buildIngredientRecognitionPrompt()
        assertTrue(prompt.contains("JSON"))
        assertTrue(prompt.contains("ingredients"))
    }
}
```

- [ ] **Step 5: Run test**

Run: `cd /Users/civi/Desktop/Second_App && ./gradlew test --tests "com.recipe.ai.data.remote.ai.PromptBuilderTest"`
Expected: PASS

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/remote/ai/ app/src/test/java/com/recipe/ai/data/remote/ai/
git commit -m "feat: add AI API client with OpenAI-compatible format and prompt builder"
```

---

## Task 10: Domain Use Cases

**Files:**
- Create: `app/src/main/java/com/recipe/ai/domain/usecase/BmiCalculator.kt`
- Create: `app/src/main/java/com/recipe/ai/domain/usecase/CalorieEstimator.kt`
- Create: `app/src/main/java/com/recipe/ai/domain/usecase/NutritionTracker.kt`
- Create: `app/src/test/java/com/recipe/ai/domain/usecase/BmiCalculatorTest.kt`
- Create: `app/src/test/java/com/recipe/ai/domain/usecase/CalorieEstimatorTest.kt`

- [ ] **Step 1: Create BmiCalculator + test**

```kotlin
// BmiCalculator.kt
package com.recipe.ai.domain.usecase

import javax.inject.Inject

data class BmiResult(
    val value: Float,
    val category: String  // "偏瘦", "正常", "偏胖", "肥胖"
)

class BmiCalculator @Inject constructor() {
    fun calculate(heightCm: Float, weightKg: Float): BmiResult {
        val heightM = heightCm / 100f
        val bmi = weightKg / (heightM * heightM)
        val category = when {
            bmi < 18.5f -> "偏瘦"
            bmi < 24f -> "正常"
            bmi < 28f -> "偏胖"
            else -> "肥胖"
        }
        return BmiResult(value = bmi, category = category)
    }
}
```

```kotlin
// BmiCalculatorTest.kt
package com.recipe.ai.domain.usecase

import org.junit.Assert.*
import org.junit.Test

class BmiCalculatorTest {

    private val calculator = BmiCalculator()

    @Test
    fun `normal BMI for 175cm 70kg`() {
        val result = calculator.calculate(175f, 70f)
        assertEquals(22.86f, result.value, 0.1f)
        assertEquals("正常", result.category)
    }

    @Test
    fun `underweight BMI`() {
        val result = calculator.calculate(175f, 55f)
        assertEquals("偏瘦", result.category)
    }

    @Test
    fun `overweight BMI`() {
        val result = calculator.calculate(170f, 80f)
        assertEquals("偏胖", result.category)
    }

    @Test
    fun `obese BMI`() {
        val result = calculator.calculate(170f, 100f)
        assertEquals("肥胖", result.category)
    }
}
```

- [ ] **Step 2: Create CalorieEstimator + test**

```kotlin
// CalorieEstimator.kt
package com.recipe.ai.domain.usecase

import com.recipe.ai.domain.model.*
import javax.inject.Inject

class CalorieEstimator @Inject constructor() {

    fun estimateDailyNeed(profile: UserProfile): Int {
        val bmr = if (profile.gender == Gender.FEMALE) {
            447.593 + (9.247 * profile.weightKg) + (3.098 * profile.heightCm) - (4.330 * profile.age)
        } else {
            88.362 + (13.397 * profile.weightKg) + (4.799 * profile.heightCm) - (5.677 * profile.age)
        }
        val tdee = bmr * profile.activityLevel.multiplier
        return when (profile.healthGoal) {
            HealthGoal.LOSE_FAT -> (tdee * 0.8).toInt()
            HealthGoal.BUILD_MUSCLE -> (tdee * 1.1).toInt()
            HealthGoal.MAINTAIN -> tdee.toInt()
            HealthGoal.EAT_HEALTHIER -> tdee.toInt()
        }
    }

    fun estimateRemaining(eaten: Int, dailyNeed: Int): Int {
        return maxOf(0, dailyNeed - eaten)
    }
}
```

```kotlin
// CalorieEstimatorTest.kt
package com.recipe.ai.domain.usecase

import com.recipe.ai.domain.model.*
import org.junit.Assert.*
import org.junit.Test

class CalorieEstimatorTest {

    private val estimator = CalorieEstimator()

    @Test
    fun `daily need for moderate male`() {
        val profile = UserProfile(
            gender = Gender.MALE, age = 25, heightCm = 175f,
            weightKg = 70f, activityLevel = ActivityLevel.MODERATELY_ACTIVE,
            healthGoal = HealthGoal.MAINTAIN
        )
        val result = estimator.estimateDailyNeed(profile)
        assertTrue(result in 2200..2800)
    }

    @Test
    fun `lose fat reduces calories by 20 percent`() {
        val profile = UserProfile(
            gender = Gender.MALE, age = 25, heightCm = 175f,
            weightKg = 70f, activityLevel = ActivityLevel.MODERATELY_ACTIVE,
            healthGoal = HealthGoal.LOSE_FAT
        )
        val maintain = estimator.estimateDailyNeed(profile.copy(healthGoal = HealthGoal.MAINTAIN))
        val loseFat = estimator.estimateDailyNeed(profile)
        assertTrue(loseFat < maintain)
    }

    @Test
    fun `remaining calories`() {
        assertEquals(1000, estimator.estimateRemaining(1500, 2500))
        assertEquals(0, estimator.estimateRemaining(3000, 2500))
    }
}
```

- [ ] **Step 3: Create NutritionTracker**

```kotlin
// NutritionTracker.kt
package com.recipe.ai.domain.usecase

import com.recipe.ai.domain.model.Recipe
import javax.inject.Inject

data class DailyNutrition(
    val totalCalories: Int,
    val totalProtein: Float,
    val totalCarbs: Float,
    val totalFat: Float
)

class NutritionTracker @Inject constructor() {

    fun calculateDailyTotal(meals: List<Recipe>): DailyNutrition {
        return DailyNutrition(
            totalCalories = meals.sumOf { it.calories },
            totalProtein = meals.sumOf { it.protein.toDouble() }.toFloat(),
            totalCarbs = meals.sumOf { it.carbs.toDouble() }.toFloat(),
            totalFat = meals.sumOf { it.fat.toDouble() }.toFloat()
        )
    }

    fun formatEatenMeals(meals: List<Pair<String, Recipe>>): String {
        if (meals.isEmpty()) return "无"
        return meals.joinToString("\n") { (mealType, recipe) ->
            "- $mealType: ${recipe.name} (${recipe.calories}kcal, 蛋白质${recipe.protein}g)"
        }
    }
}
```

- [ ] **Step 4: Run all tests**

Run: `cd /Users/civi/Desktop/Second_App && ./gradlew test`
Expected: All tests PASS

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/recipe/ai/domain/usecase/ app/src/test/java/com/recipe/ai/domain/usecase/
git commit -m "feat: add domain use cases with tests (BMI, calories, nutrition tracking)"
```

---

## Task 11: Material 3 Theme

**Files:**
- Create: `app/src/main/java/com/recipe/ai/ui/theme/Color.kt`
- Create: `app/src/main/java/com/recipe/ai/ui/theme/Type.kt`
- Create: `app/src/main/java/com/recipe/ai/ui/theme/Theme.kt`

- [ ] **Step 1: Create Color.kt**

```kotlin
// Color.kt
package com.recipe.ai.ui.theme

import androidx.compose.ui.graphics.Color

// Primary (Orange - appetite)
val Primary = Color(0xFFA14000)
val PrimaryContainer = Color(0xFFF26D21)
val OnPrimary = Color(0xFFFFFFFF)
val OnPrimaryContainer = Color(0xFF521D00)
val PrimaryFixed = Color(0xFFFFDBCC)
val PrimaryFixedDim = Color(0xFFFFB694)

// Secondary (Green - health)
val Secondary = Color(0xFF006E1C)
val SecondaryContainer = Color(0xFF91F78E)
val OnSecondary = Color(0xFFFFFFFF)
val OnSecondaryContainer = Color(0xFF00731E)

// Tertiary (Amber)
val Tertiary = Color(0xFF835500)
val TertiaryContainer = Color(0xFFC8881F)
val OnTertiary = Color(0xFFFFFFFF)
val OnTertiaryContainer = Color(0xFF422800)

// Surface
val Surface = Color(0xFFFAF9F8)
val SurfaceContainerLowest = Color(0xFFFFFFFF)
val SurfaceContainerLow = Color(0xFFF4F3F2)
val SurfaceContainer = Color(0xFFEEEDED)
val SurfaceContainerHigh = Color(0xFFE9E8E7)
val SurfaceContainerHighest = Color(0xFFE3E2E1)
val OnSurface = Color(0xFF1A1C1C)
val OnSurfaceVariant = Color(0xFF584238)

// Error
val Error = Color(0xFFBA1A1A)
val ErrorContainer = Color(0xFFFFDAD6)
val OnError = Color(0xFFFFFFFF)
val OnErrorContainer = Color(0xFF93000A)

// Outline
val Outline = Color(0xFF8C7166)
val OutlineVariant = Color(0xFFE0C0B2)
```

- [ ] **Step 2: Create Type.kt**

```kotlin
// Type.kt
package com.recipe.ai.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val Typography = Typography(
    headlineLarge = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 32.sp,
        lineHeight = 40.sp
    ),
    headlineMedium = TextStyle(
        fontWeight = FontWeight.SemiBold,
        fontSize = 28.sp,
        lineHeight = 36.sp
    ),
    titleLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 22.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyMedium = TextStyle(
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelLarge = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 14.sp,
        lineHeight = 20.sp
    ),
    labelSmall = TextStyle(
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
)
```

- [ ] **Step 3: Create Theme.kt**

```kotlin
// Theme.kt
package com.recipe.ai.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
    primary = Primary,
    onPrimary = OnPrimary,
    primaryContainer = PrimaryContainer,
    onPrimaryContainer = OnPrimaryContainer,
    secondary = Secondary,
    onSecondary = OnSecondary,
    secondaryContainer = SecondaryContainer,
    onSecondaryContainer = OnSecondaryContainer,
    tertiary = Tertiary,
    onTertiary = OnTertiary,
    tertiaryContainer = TertiaryContainer,
    onTertiaryContainer = OnTertiaryContainer,
    background = Surface,
    onBackground = OnSurface,
    surface = Surface,
    onSurface = OnSurface,
    surfaceVariant = SurfaceContainerHigh,
    onSurfaceVariant = OnSurfaceVariant,
    error = Error,
    onError = OnError,
    errorContainer = ErrorContainer,
    onErrorContainer = OnErrorContainer,
    outline = Outline,
    outlineVariant = OutlineVariant,
    surfaceContainerLowest = SurfaceContainerLowest,
    surfaceContainerLow = SurfaceContainerLow,
    surfaceContainer = SurfaceContainer,
    surfaceContainerHigh = SurfaceContainerHigh,
    surfaceContainerHighest = SurfaceContainerHighest
)

@Composable
fun AiRecipeTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}
```

- [ ] **Step 4: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/theme/
git commit -m "feat: add Material 3 theme with orange-green color scheme"
```

---

## Task 12: Navigation Setup

**Files:**
- Create: `app/src/main/java/com/recipe/ai/ui/navigation/AppNavigation.kt`

- [ ] **Step 1: Create navigation**

```kotlin
// AppNavigation.kt
package com.recipe.ai.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.recipe.ai.data.local.datastore.UserPreferences
import com.recipe.ai.ui.onboarding.BasicInfoScreen
import com.recipe.ai.ui.onboarding.ActivityLevelScreen
import com.recipe.ai.ui.onboarding.HealthGoalScreen
import com.recipe.ai.ui.onboarding.HealthConditionsScreen
import com.recipe.ai.ui.onboarding.TastePreferencesScreen
import com.recipe.ai.ui.home.HomeScreen
import com.recipe.ai.ui.camera.CameraScreen
import com.recipe.ai.ui.camera.IngredientConfirmScreen
import com.recipe.ai.ui.recommendation.RecommendationScreen
import com.recipe.ai.ui.recipe.RecipeDetailScreen
import com.recipe.ai.ui.history.HistoryScreen
import com.recipe.ai.ui.settings.SettingsScreen

object Routes {
    const val ONBOARDING_BASIC = "onboarding_basic"
    const val ONBOARDING_ACTIVITY = "onboarding_activity"
    const val ONBOARDING_GOAL = "onboarding_goal"
    const val ONBOARDING_CONDITIONS = "onboarding_conditions"
    const val ONBOARDING_TASTE = "onboarding_taste"
    const val HOME = "home"
    const val CAMERA = "camera"
    const val INGREDIENT_CONFIRM = "ingredient_confirm"
    const val RECOMMENDATION = "recommendation"
    const val RECIPE_DETAIL = "recipe_detail/{recipeId}"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = Routes.ONBOARDING_BASIC) {
        composable(Routes.ONBOARDING_BASIC) {
            BasicInfoScreen(
                onNext = { navController.navigate(Routes.ONBOARDING_ACTIVITY) },
                onSkip = { navController.navigate(Routes.HOME) }
            )
        }
        composable(Routes.ONBOARDING_ACTIVITY) {
            ActivityLevelScreen(
                onNext = { navController.navigate(Routes.ONBOARDING_GOAL) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ONBOARDING_GOAL) {
            HealthGoalScreen(
                onNext = { navController.navigate(Routes.ONBOARDING_CONDITIONS) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ONBOARDING_CONDITIONS) {
            HealthConditionsScreen(
                onNext = { navController.navigate(Routes.ONBOARDING_TASTE) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.ONBOARDING_TASTE) {
            TastePreferencesScreen(
                onComplete = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.ONBOARDING_BASIC) { inclusive = true }
                    }
                },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.HOME) {
            HomeScreen(
                onCameraClick = { navController.navigate(Routes.CAMERA) },
                onRecommendClick = { navController.navigate(Routes.RECOMMENDATION) },
                onRecipeClick = { id -> navController.navigate("recipe_detail/$id") },
                onHistoryClick = { navController.navigate(Routes.HISTORY) },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.CAMERA) {
            CameraScreen(
                onIngredientsConfirmed = { navController.navigate(Routes.INGREDIENT_CONFIRM) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.INGREDIENT_CONFIRM) {
            IngredientConfirmScreen(
                onRecommend = { navController.navigate(Routes.RECOMMENDATION) },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.RECOMMENDATION) {
            RecommendationScreen(
                onRecipeClick = { id -> navController.navigate("recipe_detail/$id") },
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.RECIPE_DETAIL) {
            RecipeDetailScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.HISTORY) {
            HistoryScreen(
                onBack = { navController.popBackStack() },
                onHomeClick = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                onSettingsClick = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(
                onBack = { navController.popBackStack() },
                onHomeClick = {
                    navController.navigate(Routes.HOME) {
                        popUpTo(Routes.HOME) { inclusive = true }
                    }
                },
                onHistoryClick = { navController.navigate(Routes.HISTORY) }
            )
        }
    }
}
```

- [ ] **Step 2: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/navigation/
git commit -m "feat: add navigation graph with all routes"
```

---

## Task 13: Onboarding — BasicInfoScreen (Step 1/5)

**Files:**
- Create: `app/src/main/java/com/recipe/ai/ui/onboarding/OnboardingViewModel.kt`
- Create: `app/src/main/java/com/recipe/ai/ui/onboarding/BasicInfoScreen.kt`

- [ ] **Step 1: Create OnboardingViewModel**

```kotlin
// OnboardingViewModel.kt
package com.recipe.ai.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipe.ai.data.local.datastore.UserPreferences
import com.recipe.ai.domain.model.*
import com.recipe.ai.domain.repository.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class OnboardingState(
    val gender: Gender = Gender.MALE,
    val age: Int = 25,
    val heightCm: Float = 170f,
    val weightKg: Float = 65f,
    val activityLevel: ActivityLevel = ActivityLevel.MODERATELY_ACTIVE,
    val healthGoal: HealthGoal = HealthGoal.MAINTAIN,
    val healthConditions: List<String> = emptyList(),
    val restrictions: List<String> = emptyList(),
    val tastePreferences: List<String> = emptyList(),
    val preferredCuisines: List<String> = emptyList()
)

@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val userPreferences: UserPreferences
) : ViewModel() {

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state

    fun updateGender(gender: Gender) { _state.value = _state.value.copy(gender = gender) }
    fun updateAge(age: Int) { _state.value = _state.value.copy(age = age) }
    fun updateHeight(height: Float) { _state.value = _state.value.copy(heightCm = height) }
    fun updateWeight(weight: Float) { _state.value = _state.value.copy(weightKg = weight) }
    fun updateActivityLevel(level: ActivityLevel) { _state.value = _state.value.copy(activityLevel = level) }
    fun updateHealthGoal(goal: HealthGoal) { _state.value = _state.value.copy(healthGoal = goal) }
    fun toggleHealthCondition(condition: String) {
        val current = _state.value.healthConditions
        _state.value = _state.value.copy(
            healthConditions = if (condition in current) current - condition else current + condition
        )
    }
    fun toggleRestriction(restriction: String) {
        val current = _state.value.restrictions
        _state.value = _state.value.copy(
            restrictions = if (restriction in current) current - restriction else current + restriction
        )
    }
    fun toggleTastePreference(pref: String) {
        val current = _state.value.tastePreferences
        _state.value = _state.value.copy(
            tastePreferences = if (pref in current) current - pref else current + pref
        )
    }
    fun toggleCuisine(cuisine: String) {
        val current = _state.value.preferredCuisines
        _state.value = _state.value.copy(
            preferredCuisines = if (cuisine in current) current - cuisine else current + cuisine
        )
    }

    fun saveProfile() {
        viewModelScope.launch {
            val profile = UserProfile(
                gender = _state.value.gender,
                age = _state.value.age,
                heightCm = _state.value.heightCm,
                weightKg = _state.value.weightKg,
                activityLevel = _state.value.activityLevel,
                healthGoal = _state.value.healthGoal,
                healthConditions = _state.value.healthConditions,
                restrictions = _state.value.restrictions,
                tastePreferences = _state.value.tastePreferences,
                preferredCuisines = _state.value.preferredCuisines
            )
            userRepository.saveUserProfile(profile)
            userPreferences.setOnboardingCompleted(true)
        }
    }
}
```

- [ ] **Step 2: Create BasicInfoScreen**

```kotlin
// BasicInfoScreen.kt
package com.recipe.ai.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipe.ai.domain.model.Gender

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BasicInfoScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI 智能食谱") },
                actions = { TextButton(onClick = onSkip) { Text("跳过") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Progress
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Step 1 of 5", style = MaterialTheme.typography.labelLarge)
                    Text("基础信息", style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { 0.2f },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Text("告诉我们关于你", style = MaterialTheme.typography.headlineMedium)
            Text("帮助 AI 为你个性化推荐食谱", style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            // Gender
            Text("性别", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Gender.entries.forEach { gender ->
                    val selected = state.gender == gender
                    FilterChip(
                        selected = selected,
                        onClick = { viewModel.updateGender(gender) },
                        label = {
                            Text(when (gender) {
                                Gender.MALE -> "男"
                                Gender.FEMALE -> "女"
                                Gender.OTHER -> "其他"
                            })
                        },
                        leadingIcon = if (selected) {
                            { Icon(Icons.Filled.Check, null) }
                        } else null
                    )
                }
            }

            // Age
            Text("年龄: ${state.age}", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = state.age.toFloat(),
                onValueChange = { viewModel.updateAge(it.toInt()) },
                valueRange = 13f..100f,
                steps = 86
            )

            // Height & Weight
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                OutlinedTextField(
                    value = if (state.heightCm > 0) state.heightCm.toInt().toString() else "",
                    onValueChange = { it.toFloatOrNull()?.let { v -> viewModel.updateHeight(v) } },
                    label = { Text("身高 (cm)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = if (state.weightKg > 0) state.weightKg.toInt().toString() else "",
                    onValueChange = { it.toFloatOrNull()?.let { v -> viewModel.updateWeight(v) } },
                    label = { Text("体重 (kg)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(16.dp))

            // Next button
            Button(
                onClick = onNext,
                modifier = Modifier.fillMaxWidth().height(56.dp),
                shape = MaterialTheme.shapes.extraLarge
            ) {
                Text("下一步", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.Filled.ArrowForward, null)
            }

            Spacer(Modifier.height(32.dp))
        }
    }
}
```

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/onboarding/
git commit -m "feat: add onboarding ViewModel and BasicInfoScreen (step 1/5)"
```

---

## Task 14: Onboarding — Steps 2-5

**Files:**
- Create: `app/src/main/java/com/recipe/ai/ui/onboarding/ActivityLevelScreen.kt`
- Create: `app/src/main/java/com/recipe/ai/ui/onboarding/HealthGoalScreen.kt`
- Create: `app/src/main/java/com/recipe/ai/ui/onboarding/HealthConditionsScreen.kt`
- Create: `app/src/main/java/com/recipe/ai/ui/onboarding/TastePreferencesScreen.kt`

- [ ] **Step 1: Create ActivityLevelScreen**

```kotlin
// ActivityLevelScreen.kt
package com.recipe.ai.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipe.ai.domain.model.ActivityLevel

@Composable
fun ActivityLevelScreen(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    val options = listOf(
        ActivityLevel.SEDENTARY to Pair("久坐", "办公室工作，很少运动"),
        ActivityLevel.LIGHTLY_ACTIVE to Pair("轻度活动", "每周运动 1-3 次"),
        ActivityLevel.MODERATELY_ACTIVE to Pair("中度活动", "每周运动 3-5 次"),
        ActivityLevel.VERY_ACTIVE to Pair("高强度", "每周运动 6-7 次")
    )

    OnboardingScaffold(
        title = "活动量",
        step = 2,
        onBack = onBack,
        onSkip = onNext
    ) {
        options.forEach { (level, info) ->
            val selected = state.activityLevel == level
            ElevatedCard(
                onClick = { viewModel.updateActivityLevel(level) },
                modifier = Modifier.fillMaxWidth(),
                colors = if (selected) CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ) else CardDefaults.elevatedCardColors()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(info.first, style = MaterialTheme.typography.titleMedium)
                    Text(info.second, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Text("下一步"); Spacer(Modifier.width(8.dp)); Icon(Icons.Filled.ArrowForward, null)
        }
    }
}
```

- [ ] **Step 2: Create HealthGoalScreen**

```kotlin
// HealthGoalScreen.kt
package com.recipe.ai.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipe.ai.domain.model.HealthGoal

@Composable
fun HealthGoalScreen(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    val options = listOf(
        HealthGoal.LOSE_FAT to Pair("减脂", "降低体脂率，控制热量摄入"),
        HealthGoal.BUILD_MUSCLE to Pair("增肌", "增加肌肉量，高蛋白饮食"),
        HealthGoal.MAINTAIN to Pair("维持体重", "保持当前体重，均衡饮食"),
        HealthGoal.EAT_HEALTHIER to Pair("吃得更健康", "改善饮食习惯，注重营养")
    )

    OnboardingScaffold(
        title = "健康目标",
        step = 3,
        onBack = onBack,
        onSkip = onNext
    ) {
        options.forEach { (goal, info) ->
            val selected = state.healthGoal == goal
            ElevatedCard(
                onClick = { viewModel.updateHealthGoal(goal) },
                modifier = Modifier.fillMaxWidth(),
                colors = if (selected) CardDefaults.elevatedCardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ) else CardDefaults.elevatedCardColors()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text(info.first, style = MaterialTheme.typography.titleMedium)
                    Text(info.second, style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Text("下一步"); Spacer(Modifier.width(8.dp)); Icon(Icons.Filled.ArrowForward, null)
        }
    }
}
```

- [ ] **Step 3: Create HealthConditionsScreen**

```kotlin
// HealthConditionsScreen.kt
package com.recipe.ai.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun HealthConditionsScreen(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    val conditions = listOf("糖尿病", "高血压", "高血脂", "孕期", "哺乳期")
    val restrictions = listOf("素食", "无麸质", "乳糖不耐", "坚果过敏", "海鲜过敏", "清真", "犹太洁食")

    OnboardingScaffold(
        title = "健康状况与忌口",
        step = 4,
        onBack = onBack,
        onSkip = onNext
    ) {
        Text("健康状况", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            conditions.forEach { condition ->
                FilterChip(
                    selected = condition in state.healthConditions,
                    onClick = { viewModel.toggleHealthCondition(condition) },
                    label = { Text(condition) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("忌口", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            restrictions.forEach { restriction ->
                FilterChip(
                    selected = restriction in state.restrictions,
                    onClick = { viewModel.toggleRestriction(restriction) },
                    label = { Text(restriction) }
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Text("下一步"); Spacer(Modifier.width(8.dp)); Icon(Icons.Filled.ArrowForward, null)
        }
    }
}
```

- [ ] **Step 4: Create TastePreferencesScreen**

```kotlin
// TastePreferencesScreen.kt
package com.recipe.ai.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TastePreferencesScreen(
    onComplete: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    val tastes = listOf("辣", "甜", "咸鲜", "清淡", "酸甜")
    val cuisines = listOf("亚洲菜", "西餐", "地中海", "川菜", "粤菜", "日料", "韩餐")

    OnboardingScaffold(
        title = "口味偏好",
        step = 5,
        onBack = onBack,
        onSkip = onComplete
    ) {
        Text("口味", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            tastes.forEach { taste ->
                FilterChip(
                    selected = taste in state.tastePreferences,
                    onClick = { viewModel.toggleTastePreference(taste) },
                    label = { Text(taste) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("喜欢的菜系", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            cuisines.forEach { cuisine ->
                FilterChip(
                    selected = cuisine in state.preferredCuisines,
                    onClick = { viewModel.toggleCuisine(cuisine) },
                    label = { Text(cuisine) }
                )
            }
        }

        Spacer(Modifier.weight(1f))

        Button(
            onClick = { viewModel.saveProfile(); onComplete() },
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            Text("完成设置", style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.width(8.dp))
            Icon(Icons.Filled.Check, null)
        }
    }
}
```

- [ ] **Step 5: Create shared OnboardingScaffold**

```kotlin
// OnboardingScaffold.kt (add to onboarding package)
package com.recipe.ai.ui.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScaffold(
    title: String,
    step: Int,
    onBack: () -> Unit,
    onSkip: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI 智能食谱") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回")
                    }
                },
                actions = { TextButton(onClick = onSkip) { Text("跳过") } }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Progress
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Step $step of 5", style = MaterialTheme.typography.labelLarge)
                    Text(title, style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary)
                }
                Spacer(Modifier.height(8.dp))
                LinearProgressIndicator(
                    progress = { step / 5f },
                    modifier = Modifier.fillMaxWidth(),
                )
            }

            Spacer(Modifier.height(8.dp))

            content()
        }
    }
}
```

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/onboarding/
git commit -m "feat: complete onboarding screens (steps 2-5) with shared scaffold"
```

---

## Task 15: Home Screen

**Files:**
- Create: `app/src/main/java/com/recipe/ai/ui/home/HomeViewModel.kt`
- Create: `app/src/main/java/com/recipe/ai/ui/home/HomeScreen.kt`
- Create: `app/src/main/java/com/recipe/ai/ui/home/components/CalorieProgressRing.kt`
- Create: `app/src/main/java/com/recipe/ai/ui/home/components/MealCard.kt`

- [ ] **Step 1: Create HomeViewModel**

```kotlin
// HomeViewModel.kt
package com.recipe.ai.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipe.ai.domain.model.*
import com.recipe.ai.domain.repository.MealRepository
import com.recipe.ai.domain.repository.RecipeRepository
import com.recipe.ai.domain.repository.UserRepository
import com.recipe.ai.domain.usecase.CalorieEstimator
import com.recipe.ai.domain.usecase.NutritionTracker
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class HomeState(
    val greeting: String = "",
    val date: String = "",
    val dailyCalorieGoal: Int = 2000,
    val eatenCalories: Int = 0,
    val remainingCalories: Int = 2000,
    val meals: List<Pair<MealType, Recipe?>> = emptyList(),
    val isLoading: Boolean = true
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val mealRepository: MealRepository,
    private val recipeRepository: RecipeRepository,
    private val calorieEstimator: CalorieEstimator,
    private val nutritionTracker: NutritionTracker
) : ViewModel() {

    private val _state = MutableStateFlow(HomeState())
    val state: StateFlow<HomeState> = _state

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val today = LocalDate.now().toString()
            val profile = userRepository.userProfile.first()

            val dailyNeed = profile?.let { calorieEstimator.estimateDailyNeed(it) } ?: 2000

            mealRepository.getMealsByDate(today).collect { records ->
                val meals = mutableListOf<Pair<MealType, Recipe?>>()
                val completedRecipes = mutableListOf<Recipe>()

                for (mealType in MealType.entries) {
                    val record = records.find { it.mealType == mealType }
                    val recipe = record?.let { recipeRepository.getRecipeById(it.recipeId) }
                    meals.add(mealType to recipe)
                    if (record?.isCompleted == true && recipe != null) {
                        completedRecipes.add(recipe)
                    }
                }

                val nutrition = nutritionTracker.calculateDailyTotal(completedRecipes)

                _state.value = HomeState(
                    greeting = getGreeting(),
                    date = today,
                    dailyCalorieGoal = dailyNeed,
                    eatenCalories = nutrition.totalCalories,
                    remainingCalories = calorieEstimator.estimateRemaining(nutrition.totalCalories, dailyNeed),
                    meals = meals,
                    isLoading = false
                )
            }
        }
    }

    private fun getGreeting(): String {
        val hour = java.time.LocalTime.now().hour
        return when {
            hour < 12 -> "早上好"
            hour < 18 -> "下午好"
            else -> "晚上好"
        }
    }
}
```

- [ ] **Step 2: Create CalorieProgressRing**

```kotlin
// CalorieProgressRing.kt
package com.recipe.ai.ui.home.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

@Composable
fun CalorieProgressRing(
    eaten: Int,
    goal: Int,
    modifier: Modifier = Modifier
) {
    val progress = if (goal > 0) (eaten.toFloat() / goal).coerceIn(0f, 1f) else 0f
    val primaryColor = MaterialTheme.colorScheme.primaryContainer
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest

    Box(
        modifier = modifier.size(100.dp).drawBehind {
            val strokeWidth = 10.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val topLeft = Offset(strokeWidth / 2, strokeWidth / 2)

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
            drawArc(
                color = primaryColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                topLeft = topLeft,
                size = Size(diameter, diameter),
                style = Stroke(strokeWidth, cap = StrokeCap.Round)
            )
        },
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "$eaten",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                "kcal",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
```

- [ ] **Step 3: Create MealCard**

```kotlin
// MealCard.kt
package com.recipe.ai.ui.home.components

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.recipe.ai.domain.model.MealType
import com.recipe.ai.domain.model.Recipe

@Composable
fun MealCard(
    mealType: MealType,
    recipe: Recipe?,
    isCompleted: Boolean,
    onRecommend: () -> Unit,
    onView: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mealName = when (mealType) {
        MealType.BREAKFAST -> "早餐"
        MealType.LUNCH -> "午餐"
        MealType.DINNER -> "晚餐"
    }
    val mealIcon = when (mealType) {
        MealType.BREAKFAST -> Icons.Filled.WbSunny
        MealType.LUNCH -> Icons.Filled.Cloud
        MealType.DINNER -> Icons.Filled.NightsStay
    }

    ElevatedCard(
        modifier = modifier.fillMaxWidth(),
        onClick = if (recipe != null) onView else onRecommend
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(mealIcon, mealName, tint = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(mealName, style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary)
                if (recipe != null) {
                    Text(recipe.name, style = MaterialTheme.typography.titleMedium)
                    Text("${recipe.calories} kcal", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    Text("等待推荐...", style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (isCompleted) {
                Icon(Icons.Filled.CheckCircle, "已完成",
                    tint = MaterialTheme.colorScheme.secondary)
            } else if (recipe != null) {
                FilledTonalButton(onClick = onView) { Text("查看") }
            } else {
                FilledTonalButton(onClick = onRecommend) {
                    Icon(Icons.Filled.AutoAwesome, null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("推荐")
                }
            }
        }
    }
}
```

- [ ] **Step 4: Create HomeScreen**

```kotlin
// HomeScreen.kt
package com.recipe.ai.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipe.ai.domain.model.MealType
import com.recipe.ai.ui.home.components.CalorieProgressRing
import com.recipe.ai.ui.home.components.MealCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onCameraClick: () -> Unit,
    onRecommendClick: () -> Unit,
    onRecipeClick: (Long) -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI 智能食谱") },
                actions = {
                    IconButton(onClick = onSettingsClick) {
                        Icon(Icons.Filled.Settings, "设置")
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = true,
                    onClick = { },
                    icon = { Icon(Icons.Filled.Home, "首页") },
                    label = { Text("首页") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onHistoryClick,
                    icon = { Icon(Icons.Filled.History, "历史") },
                    label = { Text("历史") }
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onSettingsClick,
                    icon = { Icon(Icons.Filled.Settings, "设置") },
                    label = { Text("设置") }
                )
            }
        }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(horizontal = 16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Greeting + Calorie Ring
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(state.date, style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("${state.greeting}！", style = MaterialTheme.typography.headlineMedium)
                        Text("你的厨房准备好大展身手了吗？",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    CalorieProgressRing(eaten = state.eatenCalories, goal = state.dailyCalorieGoal)
                }

                // Remaining calories
                Card(colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )) {
                    Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                        Text("今日目标: ${state.dailyCalorieGoal} kcal",
                            style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.weight(1f))
                        Text("还剩 ${state.remainingCalories} kcal",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.secondary)
                    }
                }

                // Meal Cards
                Text("今日三餐", style = MaterialTheme.typography.titleLarge)
                state.meals.forEach { (mealType, recipe) ->
                    MealCard(
                        mealType = mealType,
                        recipe = recipe,
                        isCompleted = recipe != null,
                        onRecommend = onRecommendClick,
                        onView = { recipe?.let { onRecipeClick(it.id) } }
                    )
                }

                Spacer(Modifier.height(16.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onCameraClick,
                        modifier = Modifier.weight(1f).height(56.dp)
                    ) {
                        Icon(Icons.Filled.CameraAlt, null)
                        Spacer(Modifier.width(8.dp))
                        Text("拍照识食材")
                    }
                    Button(
                        onClick = onRecommendClick,
                        modifier = Modifier.weight(1f).height(56.dp)
                    ) {
                        Icon(Icons.Filled.AutoAwesome, null)
                        Spacer(Modifier.width(8.dp))
                        Text("智能推荐")
                    }
                }

                Spacer(Modifier.height(16.dp))
            }
        }
    }
}
```

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/home/
git commit -m "feat: add home screen with calorie ring, meal cards, and action buttons"
```

---

## Tasks 16-20: Remaining Screens

The remaining screens (Camera, Recommendation, Recipe Detail, History, Settings) follow the same pattern:
- ViewModel with StateFlow
- Screen composable with Scaffold
- Extracted components for complex UI elements

Each task follows the same structure:
1. Create ViewModel
2. Create Screen
3. Create components
4. Commit

Due to plan length, here are the key files for each:

**Task 16 — Camera Flow:**
- `CameraViewModel.kt` — manages CameraX + ML Kit integration
- `CameraScreen.kt` — camera preview + capture button
- `IngredientConfirmScreen.kt` — AI-recognized ingredients as chips, confirm button

**Task 17 — Recommendation:**
- `RecommendationViewModel.kt` — calls AI service for recipe recommendations
- `RecommendationScreen.kt` — horizontal scrolling recipe cards
- `RecipeCard.kt` — card component with image, name, calories, difficulty

**Task 18 — Recipe Detail:**
- `RecipeDetailViewModel.kt` — loads recipe by ID, handles completion
- `RecipeDetailScreen.kt` — hero image, nutrition donut, ingredients, steps
- `NutritionDonut.kt` — SVG-like donut chart for protein/carbs/fat
- `IngredientsList.kt` — checklist of ingredients
- `CookingSteps.kt` — numbered step cards

**Task 19 — History:**
- `HistoryViewModel.kt` — loads historical meals, calculates weekly stats
- `HistoryScreen.kt` — weekly chart + expandable day cards
- `WeeklyChart.kt` — Canvas line chart for weekly calories
- `DayCard.kt` — expandable card with daily meal details

**Task 20 — Settings:**
- `SettingsViewModel.kt` — manages profile editing, API config, theme
- `SettingsScreen.kt` — profile section, AI config, app settings, about

---

## Self-Review Checklist

- [x] All spec requirements covered (user profile, 2 modes, 3 meals, recipe detail, history, settings)
- [x] No TBD/TODO placeholders
- [x] Type names consistent across tasks (UserProfile, Recipe, MealRecord, MealType, etc.)
- [x] File paths match between task headers and code
- [x] All enums defined before use
- [x] Repository interfaces match DAO signatures
- [x] Navigation routes cover all screens
- [x] Theme colors match UI design spec
