# Recipe Detail Screen — Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement the recipe detail screen with full nutrition info, ingredients, cooking steps, and meal completion flow.

**Architecture:** Single ViewModel + Screen pattern following existing conventions. RecipeDetailViewModel loads recipe from DB, checks meal status, and handles mark-as-completed via MealRepository. RecipeDetailScreen renders hero image, nutrition donut chart, ingredient list, cooking steps, and success modal.

**Tech Stack:** Kotlin, Jetpack Compose, Material 3, Room, Hilt, Coil

---

## File Structure

| Operation | File | Purpose |
|-----------|------|---------|
| Modify | `domain/model/Recipe.kt` | +servings, +healthLabel fields |
| Modify | `data/local/db/entity/RecipeEntity.kt` | +servings, +healthLabel columns |
| Modify | `data/local/db/AppDatabase.kt` | Migration 2→3 |
| Modify | `domain/repository/RecipeRepository.kt` | Map new fields in toDomain/toEntity |
| Modify | `data/remote/ai/AiRecipeResponse.kt` | RecipeSuggestion +servings, +healthLabel; update toDomain |
| Modify | `data/remote/ai/PromptBuilder.kt` | Add servings + healthLabel to prompt JSON |
| Modify | `ui/navigation/AppNavigation.kt` | Route params + composable |
| Modify | `ui/home/HomeScreen.kt` | onRecipeClick signature |
| Modify | `ui/recommendation/RecommendationScreen.kt` | onRecipeClick signature |
| Create | `ui/detail/RecipeDetailViewModel.kt` | State + loadRecipe + markAsCompleted |
| Create | `ui/detail/RecipeDetailScreen.kt` | Full detail UI |

---

### Task 1: Add servings and healthLabel to data model

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/domain/model/Recipe.kt`
- Modify: `app/src/main/java/com/recipe/ai/data/local/db/entity/RecipeEntity.kt`
- Modify: `app/src/main/java/com/recipe/ai/data/local/db/AppDatabase.kt`
- Modify: `app/src/main/java/com/recipe/ai/domain/repository/RecipeRepository.kt`

- [ ] **Step 1: Add fields to Recipe domain model**

Edit `app/src/main/java/com/recipe/ai/domain/model/Recipe.kt`:

```kotlin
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
    val imageLocalPath: String? = null,
    val servings: Int = 1,
    val healthLabel: String? = null
)
```

- [ ] **Step 2: Add fields to RecipeEntity**

Edit `app/src/main/java/com/recipe/ai/data/local/db/entity/RecipeEntity.kt`:

```kotlin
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
    val imageLocalPath: String? = null,
    val servings: Int = 1,
    val healthLabel: String? = null
)
```

- [ ] **Step 3: Add DB migration 2→3**

Edit `app/src/main/java/com/recipe/ai/data/local/db/AppDatabase.kt`:

Add after `MIGRATION_1_2`:
```kotlin
val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE recipes ADD COLUMN servings INTEGER NOT NULL DEFAULT 1")
        db.execSQL("ALTER TABLE recipes ADD COLUMN healthLabel TEXT DEFAULT NULL")
    }
}
```

Update `@Database` version to 3.

If `AppDatabase` is instantiated with `addMigrations()`, add `MIGRATION_2_3` to the list. If using `fallbackToDestructiveMigration()`, just bump the version.

- [ ] **Step 4: Map new fields in RecipeRepository**

Edit `app/src/main/java/com/recipe/ai/domain/repository/RecipeRepository.kt`:

In `toDomain()`:
```kotlin
private fun RecipeEntity.toDomain(): Recipe {
    val ingredientType = object : TypeToken<List<Ingredient>>() {}.type
    val stepType = object : TypeToken<List<String>>() {}.type
    return Recipe(id = id, name = name, calories = calories, protein = protein, carbs = carbs, fat = fat,
        cookTime = cookTime, difficulty = RecipeDifficulty.valueOf(difficulty),
        ingredients = gson.fromJson(ingredients, ingredientType), steps = gson.fromJson(steps, stepType),
        tips = tips, source = source, imageUrl = imageUrl, imageLocalPath = imageLocalPath,
        servings = servings, healthLabel = healthLabel)
}
```

In `toEntity()`:
```kotlin
private fun Recipe.toEntity() = RecipeEntity(id = id, name = name, calories = calories, protein = protein,
    carbs = carbs, fat = fat, cookTime = cookTime, difficulty = difficulty.name,
    ingredients = gson.toJson(ingredients), steps = gson.toJson(steps), tips = tips, source = source,
    createdAt = System.currentTimeMillis(), imageUrl = imageUrl, imageLocalPath = imageLocalPath,
    servings = servings, healthLabel = healthLabel)
```

- [ ] **Step 5: Build to verify compilation**

Run: `./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 6: Commit**

```bash
git add app/src/main/java/com/recipe/ai/domain/model/Recipe.kt \
        app/src/main/java/com/recipe/ai/data/local/db/entity/RecipeEntity.kt \
        app/src/main/java/com/recipe/ai/data/local/db/AppDatabase.kt \
        app/src/main/java/com/recipe/ai/domain/repository/RecipeRepository.kt
git commit -m "feat: add servings and healthLabel to Recipe model (DB v3)"
```

---

### Task 2: Add servings and healthLabel to AI response parsing

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/data/remote/ai/AiRecipeResponse.kt`

- [ ] **Step 1: Add fields to RecipeSuggestion and update toDomain**

Edit `app/src/main/java/com/recipe/ai/data/remote/ai/AiRecipeResponse.kt`:

```kotlin
data class RecipeSuggestion(
    val name: String,
    val calories: Int,
    val nutrients: NutrientInfo,
    val cook_time: String,
    val difficulty: String,
    val ingredients: List<IngredientSuggestion>,
    val steps: List<String>,
    val tips: String? = null,
    val servings: Int = 1,
    val health_label: String? = null
)
```

Update `toDomain()`:
```kotlin
fun RecipeSuggestion.toDomain(source: String = "ai_smart"): com.recipe.ai.domain.model.Recipe {
    return com.recipe.ai.domain.model.Recipe(
        id = 0,
        name = name,
        calories = calories,
        protein = nutrients.protein.toFloat(),
        carbs = nutrients.carbs.toFloat(),
        fat = nutrients.fat.toFloat(),
        cookTime = cook_time,
        difficulty = when (difficulty) {
            "简单" -> RecipeDifficulty.EASY
            "中等" -> RecipeDifficulty.MEDIUM
            "复杂" -> RecipeDifficulty.HARD
            else -> RecipeDifficulty.EASY
        },
        ingredients = ingredients.map {
            com.recipe.ai.domain.model.Ingredient(name = it.name, amount = it.amount)
        },
        steps = steps,
        tips = tips,
        source = source,
        servings = servings,
        healthLabel = health_label
    )
}
```

- [ ] **Step 2: Build to verify**

Run: `./gradlew assembleDebug`

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/remote/ai/AiRecipeResponse.kt
git commit -m "feat: add servings and healthLabel to AI recipe response parsing"
```

---

### Task 3: Update AI prompt to include servings and health_label

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/data/remote/ai/PromptBuilder.kt`

- [ ] **Step 1: Add servings and health_label to prompt JSON format**

Edit `app/src/main/java/com/recipe/ai/data/remote/ai/PromptBuilder.kt`:

Change the return statement's JSON template from:
```kotlin
推荐 2-3 道菜，返回 JSON：{"recipes":[{"name":"","calories":0,"nutrients":{"protein":0,"carbs":0,"fat":0},"cook_time":"","difficulty":"简单","ingredients":[{"name":"","amount":""}],"steps":[""],"tips":""}],"reason":""}
```

To:
```kotlin
推荐 2-3 道菜，返回 JSON：{"recipes":[{"name":"","calories":0,"nutrients":{"protein":0,"carbs":0,"fat":0},"cook_time":"","difficulty":"简单","ingredients":[{"name":"","amount":""}],"steps":[""],"tips":"","servings":1,"health_label":""}],"reason":""}
```

- [ ] **Step 2: Build to verify**

Run: `./gradlew assembleDebug`

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/data/remote/ai/PromptBuilder.kt
git commit -m "feat: add servings and health_label to AI recommendation prompt"
```

---

### Task 4: Update navigation route and callbacks

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/ui/navigation/AppNavigation.kt`
- Modify: `app/src/main/java/com/recipe/ai/ui/home/HomeScreen.kt`
- Modify: `app/src/main/java/com/recipe/ai/ui/recommendation/RecommendationScreen.kt`

- [ ] **Step 1: Update RECIPE_DETAIL route constant**

Edit `app/src/main/java/com/recipe/ai/ui/navigation/AppNavigation.kt`, change:
```kotlin
const val RECIPE_DETAIL = "recipe_detail/{recipeId}"
```
To:
```kotlin
const val RECIPE_DETAIL = "recipe_detail/{recipeId}/{mealType}"
```

- [ ] **Step 2: Update onRecipeClick signatures in HomeScreen**

Edit `app/src/main/java/com/recipe/ai/ui/home/HomeScreen.kt`:

Change parameter from `(Long) -> Unit` to `(Long, MealType) -> Unit`:
```kotlin
fun HomeScreen(
    onCameraClick: () -> Unit,
    onRecommendClick: () -> Unit,
    onRecipeClick: (Long, MealType) -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
)
```

Update MealCard call site:
```kotlin
onView = { recipe?.let { onRecipeClick(it.id, mealType) } }
```

- [ ] **Step 3: Update onRecipeClick signature in RecommendationScreen**

Edit `app/src/main/java/com/recipe/ai/ui/recommendation/RecommendationScreen.kt`:

Change parameter from `(Long) -> Unit` to `(Long, MealType) -> Unit`:
```kotlin
fun RecommendationScreen(
    mealType: MealType = MealType.LUNCH,
    onRecipeClick: (Long, MealType) -> Unit = {},
    onBack: () -> Unit = {},
    viewModel: RecommendationViewModel = hiltViewModel()
)
```

Update RecipeCard call site:
```kotlin
onCardClick = { onRecipeClick(recipe.id, mealType) }
```

- [ ] **Step 4: Update navigation call sites in AppNavigation**

Edit `app/src/main/java/com/recipe/ai/ui/navigation/AppNavigation.kt`:

HomeScreen:
```kotlin
onRecipeClick = { id, mealType -> navController.navigate("recipe_detail/$id/${mealType.name}") },
```

RecommendationScreen (with meal type):
```kotlin
onRecipeClick = { id, mealType -> navController.navigate("recipe_detail/$id/${mealType.name}") },
```

- [ ] **Step 5: Add composable for RECIPE_DETAIL route**

Edit `app/src/main/java/com/recipe/ai/ui/navigation/AppNavigation.kt`:

Replace the placeholder:
```kotlin
composable(Routes.RECIPE_DETAIL) { Text("菜谱详情 - 开发中") }
```

With:
```kotlin
composable(
    route = Routes.RECIPE_DETAIL,
    arguments = listOf(
        navArgument("recipeId") { type = NavType.LongType },
        navArgument("mealType") { type = NavType.StringType }
    )
) { backStackEntry ->
    val recipeId = backStackEntry.arguments?.getLong("recipeId") ?: return@composable
    val mealTypeString = backStackEntry.arguments?.getString("mealType") ?: "LUNCH"
    val mealType = try { MealType.valueOf(mealTypeString) } catch (e: Exception) { MealType.LUNCH }

    RecipeDetailScreen(
        recipeId = recipeId,
        mealType = mealType,
        onBack = { navController.popBackStack() }
    )
}
```

Add import for RecipeDetailScreen: `import com.recipe.ai.ui.detail.RecipeDetailScreen`

- [ ] **Step 6: Build to verify**

Run: `./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 7: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/navigation/AppNavigation.kt \
        app/src/main/java/com/recipe/ai/ui/home/HomeScreen.kt \
        app/src/main/java/com/recipe/ai/ui/recommendation/RecommendationScreen.kt
git commit -m "feat: update navigation for recipe detail with mealType param"
```

---

### Task 5: Create RecipeDetailViewModel

**File:**
- Create: `app/src/main/java/com/recipe/ai/ui/detail/RecipeDetailViewModel.kt`

- [ ] **Step 1: Create the ViewModel**

New file `app/src/main/java/com/recipe/ai/ui/detail/RecipeDetailViewModel.kt`:

```kotlin
package com.recipe.ai.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.recipe.ai.data.local.db.entity.MealRecordEntity
import com.recipe.ai.domain.model.MealType
import com.recipe.ai.domain.model.Recipe
import com.recipe.ai.domain.repository.MealRepository
import com.recipe.ai.domain.repository.RecipeRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

data class RecipeDetailState(
    val recipe: Recipe? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val mealAlreadyCompleted: Boolean = false,
    val isCompleting: Boolean = false,
    val showSuccessModal: Boolean = false,
    val navigateBack: Boolean = false
)

@HiltViewModel
class RecipeDetailViewModel @Inject constructor(
    private val recipeRepository: RecipeRepository,
    private val mealRepository: MealRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RecipeDetailState())
    val state: StateFlow<RecipeDetailState> = _state

    fun loadRecipe(recipeId: Long, mealType: MealType) {
        viewModelScope.launch {
            _state.value = RecipeDetailState(isLoading = true)
            try {
                val recipe = recipeRepository.getRecipeById(recipeId)
                if (recipe == null) {
                    _state.value = RecipeDetailState(isLoading = false, error = "菜谱未找到")
                    return@launch
                }

                val today = LocalDate.now().toString()
                val mealRecord = mealRepository.getMealByDateAndType(today, mealType)
                val alreadyCompleted = mealRecord?.isCompleted == true

                _state.value = RecipeDetailState(
                    recipe = recipe,
                    isLoading = false,
                    mealAlreadyCompleted = alreadyCompleted
                )
            } catch (e: Exception) {
                _state.value = RecipeDetailState(
                    isLoading = false,
                    error = e.message ?: "加载失败"
                )
            }
        }
    }

    fun markAsCompleted(mealType: MealType) {
        viewModelScope.launch {
            _state.value = _state.value.copy(isCompleting = true)
            try {
                val today = LocalDate.now().toString()
                val recipe = _state.value.recipe ?: return@launch
                val existing = mealRepository.getMealByDateAndType(today, mealType)

                if (existing != null) {
                    mealRepository.updateMealRecord(
                        existing.copy(isCompleted = true, completedAt = System.currentTimeMillis())
                    )
                } else {
                    mealRepository.saveMealRecord(
                        com.recipe.ai.domain.model.MealRecord(
                            date = today,
                            mealType = mealType,
                            recipeId = recipe.id,
                            isCompleted = true,
                            completedAt = System.currentTimeMillis()
                        )
                    )
                }

                _state.value = _state.value.copy(
                    isCompleting = false,
                    showSuccessModal = true
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(
                    isCompleting = false,
                    error = "操作失败，请重试"
                )
            }
        }
    }

    fun dismissSuccessModal() {
        _state.value = _state.value.copy(
            showSuccessModal = false,
            navigateBack = true
        )
    }

    fun clearError() {
        _state.value = _state.value.copy(error = null)
    }
}
```

- [ ] **Step 2: Build to verify**

Run: `./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 3: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/detail/RecipeDetailViewModel.kt
git commit -m "feat: add RecipeDetailViewModel"
```

---

### Task 6: Create RecipeDetailScreen

**File:**
- Create: `app/src/main/java/com/recipe/ai/ui/detail/RecipeDetailScreen.kt`

- [ ] **Step 1: Create the Screen composable**

New file `app/src/main/java/com/recipe/ai/ui/detail/RecipeDetailScreen.kt`:

```kotlin
package com.recipe.ai.ui.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.recipe.ai.R
import com.recipe.ai.domain.model.MealType
import com.recipe.ai.domain.model.RecipeDifficulty
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipeId: Long,
    mealType: MealType,
    onBack: () -> Unit,
    viewModel: RecipeDetailViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(recipeId, mealType) {
        viewModel.loadRecipe(recipeId, mealType)
    }

    // Navigate back when done
    LaunchedEffect(state.navigateBack) {
        if (state.navigateBack) onBack()
    }

    // Error snackbar
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.error) {
        state.error?.let { error ->
            if (!state.showSuccessModal) {
                snackbarHostState.showSnackbar(error)
                viewModel.clearError()
            }
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("AI 智能食谱") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        },
        bottomBar = {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shadowElevation = 8.dp,
                color = MaterialTheme.colorScheme.surface
            ) {
                Button(
                    onClick = { viewModel.markAsCompleted(mealType) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .height(52.dp),
                    shape = RoundedCornerShape(28.dp),
                    enabled = !state.mealAlreadyCompleted && !state.isCompleting && state.recipe != null,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (state.mealAlreadyCompleted)
                            MaterialTheme.colorScheme.secondary
                        else
                            MaterialTheme.colorScheme.primaryContainer,
                        contentColor = if (state.mealAlreadyCompleted)
                            MaterialTheme.colorScheme.onSecondary
                        else
                            MaterialTheme.colorScheme.onPrimaryContainer,
                        disabledContainerColor = MaterialTheme.colorScheme.secondary,
                        disabledContentColor = MaterialTheme.colorScheme.onSecondary
                    )
                ) {
                    if (state.isCompleting) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            if (state.mealAlreadyCompleted) Icons.Outlined.CheckCircle
                            else Icons.Outlined.CheckCircle,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = if (state.mealAlreadyCompleted) "已完成" else "标记完成",
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                }
            }
        }
    ) { padding ->
        when {
            state.isLoading -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            state.recipe == null && state.error != null -> {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(state.error ?: "菜谱未找到", style = MaterialTheme.typography.bodyLarge)
                        Spacer(Modifier.height(16.dp))
                        Button(onClick = onBack) { Text("返回") }
                    }
                }
            }
            state.recipe != null -> {
                val recipe = state.recipe!!

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Hero Section
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(16f / 9f)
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
                                Icons.Outlined.Restaurant, null,
                                modifier = Modifier.align(Alignment.Center).size(64.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                            )
                        }

                        // Gradient overlay
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp)
                                .align(Alignment.BottomCenter)
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.5f))
                                    )
                                )
                        )

                        // Name + badges
                        Column(
                            modifier = Modifier
                                .align(Alignment.BottomStart)
                                .padding(16.dp)
                        ) {
                            Text(
                                recipe.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    color = MaterialTheme.colorScheme.secondary,
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Outlined.Speed, null, Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.onSecondary)
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            when (recipe.difficulty) {
                                                RecipeDifficulty.EASY -> "简单"
                                                RecipeDifficulty.MEDIUM -> "中等"
                                                RecipeDifficulty.HARD -> "复杂"
                                            },
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSecondary
                                        )
                                    }
                                }
                                Surface(
                                    color = MaterialTheme.colorScheme.primaryContainer,
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Row(
                                        Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(Icons.Outlined.Schedule, null, Modifier.size(14.dp),
                                            tint = MaterialTheme.colorScheme.onPrimaryContainer)
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            recipe.cookTime,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // Nutrition Bento Section
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                        ),
                        border = CardDefaults.outlinedCardBorder()
                    ) {
                        Row(
                            modifier = Modifier.padding(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Donut chart
                            NutritionDonutChart(
                                calories = recipe.calories,
                                protein = recipe.protein,
                                carbs = recipe.carbs,
                                fat = recipe.fat,
                                modifier = Modifier.size(140.dp)
                            )
                            Spacer(Modifier.width(24.dp))
                            // Nutrition breakdown
                            Column(modifier = Modifier.weight(1f)) {
                                Text("营养", style = MaterialTheme.typography.titleLarge)
                                Spacer(Modifier.height(12.dp))
                                NutritionBar("蛋白质", recipe.protein.toInt(), "g", MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.height(8.dp))
                                NutritionBar("脂肪", recipe.fat.toInt(), "g", MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(8.dp))
                                NutritionBar("碳水", recipe.carbs.toInt(), "g", MaterialTheme.colorScheme.tertiaryContainer)
                            }
                        }
                    }

                    Spacer(Modifier.height(12.dp))

                    // Quick Details
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            ),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Column(
                                Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Outlined.Restaurant, null,
                                    modifier = Modifier.size(28.dp),
                                    tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.height(4.dp))
                                Text("份数", style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("${recipe.servings} 人份",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold)
                            }
                        }
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            ),
                            border = CardDefaults.outlinedCardBorder()
                        ) {
                            Column(
                                Modifier.padding(16.dp).fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(Icons.Outlined.Eco, null,
                                    modifier = Modifier.size(28.dp),
                                    tint = MaterialTheme.colorScheme.secondary)
                                Spacer(Modifier.height(4.dp))
                                Text("健康", style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(recipe.healthLabel ?: "均衡",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // Ingredients Section
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.ShoppingCart, null,
                                tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("食材", style = MaterialTheme.typography.headlineMedium)
                        }
                        Spacer(Modifier.height(12.dp))
                        Card(
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                recipe.ingredients.forEach { ingredient ->
                                    Surface(
                                        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surface,
                                        border = ButtonDefaults.outlinedButtonBorder()
                                    ) {
                                        Row(
                                            Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Checkbox(
                                                    checked = false,
                                                    onCheckedChange = null,
                                                    colors = CheckboxDefaults.colors(
                                                        checkedColor = MaterialTheme.colorScheme.primary
                                                    )
                                                )
                                                Spacer(Modifier.width(8.dp))
                                                Text(ingredient.name, style = MaterialTheme.typography.bodyLarge)
                                            }
                                            Text(
                                                ingredient.amount,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))

                    // Cooking Steps Section
                    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.Cooking, null,
                                tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("烹饪步骤", style = MaterialTheme.typography.headlineMedium)
                        }
                        Spacer(Modifier.height(12.dp))
                        recipe.steps.forEachIndexed { index, step ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp)
                            ) {
                                // Step number circle
                                Surface(
                                    modifier = Modifier.size(44.dp),
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            "${index + 1}",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                                Spacer(Modifier.width(16.dp))
                                // Step content
                                Card(
                                    modifier = Modifier.weight(1f),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                    ),
                                    border = CardDefaults.outlinedCardBorder(),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        // Try to split step into title + description at the first period or line break
                                        val parts = step.split(Regex("[。.]"), limit = 2)
                                        Text(
                                            parts[0].trim(),
                                            style = MaterialTheme.typography.titleLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                        if (parts.size > 1 && parts[1].isNotBlank()) {
                                            Spacer(Modifier.height(4.dp))
                                            Text(
                                                parts[1].trim(),
                                                style = MaterialTheme.typography.bodyLarge,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Extra bottom space for the fixed button bar
                    Spacer(Modifier.height(100.dp))
                }
            }
        }
    }

    // Success Modal
    if (state.showSuccessModal) {
        AlertDialog(
            onDismissRequest = {},
            confirmButton = {
                Button(
                    onClick = { viewModel.dismissSuccessModal() },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Text("返回首页")
                }
            },
            title = null,
            text = {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(80.dp),
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Icon(
                            Icons.Outlined.Celebration, null,
                            modifier = Modifier.padding(20.dp),
                            tint = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "太棒了！",
                        style = MaterialTheme.typography.headlineMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "你已成功完成了「${state.recipe?.name ?: ""}」这道菜。Bon appétit!",
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    }
}

@Composable
private fun NutritionDonutChart(
    calories: Int,
    protein: Float,
    carbs: Float,
    fat: Float,
    modifier: Modifier = Modifier
) {
    val total = protein + carbs + fat
    if (total == 0f) return

    val proteinAngle = (protein / total * 360f)
    val carbsAngle = (carbs / total * 360f)
    val fatAngle = (fat / total * 360f)

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        // Simple donut using Canvas
        androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 24f
            val radius = (size.minDimension - strokeWidth) / 2
            val topLeft = androidx.compose.ui.geometry.Offset(
                (size.width - radius * 2) / 2,
                (size.height - radius * 2) / 2
            )
            val arcSize = androidx.compose.ui.geometry.Size(radius * 2, radius * 2)

            // Protein (green)
            drawArc(
                color = Color(0xFF006E1C),
                startAngle = -90f,
                sweepAngle = proteinAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth)
            )
            // Fat (orange)
            drawArc(
                color = Color(0xFFA14000),
                startAngle = -90f + proteinAngle,
                sweepAngle = fatAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth)
            )
            // Carbs (amber)
            drawArc(
                color = Color(0xFFC8881F),
                startAngle = -90f + proteinAngle + fatAngle,
                sweepAngle = carbsAngle,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = androidx.compose.ui.graphics.drawscope.Stroke(strokeWidth)
            )
        }

        // Center text
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$calories", style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            Text("kcal", style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun NutritionBar(
    label: String,
    amount: Int,
    unit: String,
    color: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, modifier = Modifier.weight(1f),
            color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("${amount}$unit", style = MaterialTheme.typography.titleMedium)
    }
}
```

- [ ] **Step 2: Add Celebration icon fallback**

The `Icons.Outlined.Celebration` icon may not exist in Material Icons. Replace with `Icons.Outlined.EmojiEvents` or create a simple emoji text. Use this for the success modal icon:

```kotlin
// In the success modal, instead of:
Icon(Icons.Outlined.Celebration, null, ...)
// Use:
Text("🎉", style = MaterialTheme.typography.displaySmall)
```

- [ ] **Step 3: Check for missing material icons**

Verify these icons exist or substitute:
- `Icons.Outlined.Speed` — available
- `Icons.Outlined.Schedule` — available
- `Icons.Outlined.Restaurant` — available
- `Icons.Outlined.ShoppingCart` — available
- `Icons.Outlined.Cooking` — may not exist, use `Icons.Outlined.RestaurantMenu` as fallback
- `Icons.Outlined.Eco` — available
- `Icons.Outlined.CheckCircle` — available

If `Icons.Outlined.Cooking` is unavailable, replace with:
```kotlin
Icon(Icons.Outlined.RestaurantMenu, "步骤", tint = MaterialTheme.colorScheme.primary)
```

- [ ] **Step 4: Build to verify**

Run: `./gradlew assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 5: Commit**

```bash
git add app/src/main/java/com/recipe/ai/ui/detail/RecipeDetailScreen.kt
git commit -m "feat: add RecipeDetailScreen with nutrition, ingredients, steps, and completion flow"
```

---

### Task 7: Final integration build and review

- [ ] **Step 1: Full clean build**

Run: `./gradlew clean assembleDebug`
Expected: BUILD SUCCESSFUL

- [ ] **Step 2: Verify all files**

```bash
git status
git diff --stat
```

- [ ] **Step 3: Commit any remaining changes**

```bash
git commit -m "$(cat <<'EOF'
feat: implement recipe detail screen

Route: recipe_detail/{recipeId}/{mealType}
- Nutrition donut chart with protein/fat/carbs breakdown
- Ingredient list with checkboxes
- Numbered cooking steps
- Mark as completed with success modal
- servings + healthLabel from AI

Co-Authored-By: Claude Opus 4.7 <noreply@anthropic.com>
EOF
)"
```
