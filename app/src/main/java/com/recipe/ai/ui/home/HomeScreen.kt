package com.recipe.ai.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipe.ai.domain.model.MealType
import com.recipe.ai.ui.home.components.CalorieProgressRing
import com.recipe.ai.ui.home.components.MealCard

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onCameraClick: () -> Unit,
    onRecommendClick: (MealType) -> Unit,
    onRecipeClick: (Long, MealType) -> Unit,
    onHistoryClick: () -> Unit,
    onSettingsClick: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    // 弹窗状态：当前推荐的餐次已完成时，显示下一餐推荐
    var completedDialogTarget by remember { mutableStateOf<MealType?>(null) }

    fun handleRecommend(requested: MealType) {
        val isCompleted = state.meals.any { (type, recipe) -> type == requested && recipe != null }
        if (isCompleted) {
            completedDialogTarget = requested
        } else {
            onRecommendClick(requested)
        }
    }

    fun nextMealAfter(current: MealType): MealType? {
        val order = listOf(MealType.BREAKFAST, MealType.LUNCH, MealType.DINNER)
        val idx = order.indexOf(current)
        return order.drop(idx + 1).firstOrNull { next ->
            state.meals.none { (type, recipe) -> type == next && recipe != null }
        }
    }

    // 已完成弹窗
    completedDialogTarget?.let { completed ->
        val mealName = when (completed) {
            MealType.BREAKFAST -> "早餐"; MealType.LUNCH -> "午餐"; MealType.DINNER -> "晚餐"
        }
        val next = nextMealAfter(completed)
        val nextName = when (next) {
            MealType.BREAKFAST -> "早餐推荐"; MealType.LUNCH -> "午餐推荐"; MealType.DINNER -> "晚餐推荐"
            null -> null
        }
        AlertDialog(
            onDismissRequest = { completedDialogTarget = null },
            confirmButton = {
                if (next != null) {
                    Button(
                        onClick = { completedDialogTarget = null; onRecommendClick(next) },
                        shape = RoundedCornerShape(24.dp)
                    ) { Text(nextName!!) }
                }
            },
            dismissButton = {
                TextButton(onClick = { completedDialogTarget = null }) { Text("关闭") }
            },
            title = null,
            text = {
                Text(
                    text = if (next != null) "今天的${mealName}已经完成了，需要看看${when (next) {
                        MealType.BREAKFAST -> "早餐"; MealType.LUNCH -> "午餐"; MealType.DINNER -> "晚餐"
                    }}推荐吗？"
                    else "今天的三餐都已完成，做得真棒！",
                    style = MaterialTheme.typography.titleMedium
                )
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier.size(40.dp).clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surfaceContainerHighest),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.Person, "用户", modifier = Modifier.size(24.dp),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.width(12.dp))
                        Text("AI 智能食谱", style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.primary)
                    }
                },
                actions = {
                    IconButton(onClick = { }) { Icon(Icons.Filled.CalendarToday, "日历") }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(selected = true, onClick = {},
                    icon = { Icon(Icons.Filled.Home, "首页") }, label = { Text("首页") })
                NavigationBarItem(selected = false, onClick = onHistoryClick,
                    icon = { Icon(Icons.Filled.History, "历史") }, label = { Text("历史") })
                NavigationBarItem(selected = false, onClick = onSettingsClick,
                    icon = { Icon(Icons.Filled.Settings, "设置") }, label = { Text("设置") })
            }
        }
    ) { padding ->
        if (state.isLoading) {
            Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else {
            Box(Modifier.fillMaxSize().padding(padding)) {
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    // Greeting + Calorie Glass Card (Responsive: stacked on mobile)
                    Column(
                        Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Greeting section
                        Column {
                            Text(
                                state.date,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                "${state.greeting}！",
                                style = MaterialTheme.typography.headlineMedium
                            )
                            Text(
                                "你的厨房准备好大展身手了吗？",
                                style = MaterialTheme.typography.bodyLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        // Glass-card calorie card
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(32.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                        ) {
                            Row(
                                Modifier.padding(24.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(24.dp)
                            ) {
                                CalorieProgressRing(
                                    eaten = state.eatenCalories,
                                    goal = state.dailyCalorieGoal
                                )
                                Column {
                                    Text(
                                        "每日摄入",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        "目标: ${state.dailyCalorieGoal} kcal",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            Icons.AutoMirrored.Filled.TrendingUp, null,
                                            modifier = Modifier.size(18.dp),
                                            tint = MaterialTheme.colorScheme.secondary
                                        )
                                        Spacer(Modifier.width(4.dp))
                                        Text(
                                            "还剩 ${state.remainingCalories} kcal",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Meal Cards
                    Text(
                        "今日三餐",
                        style = MaterialTheme.typography.titleLarge
                    )
                    state.meals.forEach { (mealType, recipe) ->
                        MealCard(
                            mealType = mealType,
                            recipe = recipe,
                            isCompleted = recipe != null,
                            onRecommend = { handleRecommend(it) },
                            onView = { recipe?.let { onRecipeClick(it.id, mealType) } }
                        )
                    }

                    // Bento Promotional Section
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Pro features card
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer
                            )
                        ) {
                            Column(
                                Modifier.padding(16.dp).heightIn(min = 140.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "解锁更多 Pro 功能",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer
                                )
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        Text(
                                            "了解更多",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                                            textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline
                                        )
                                        Icon(
                                            Icons.Filled.RestaurantMenu, null,
                                            modifier = Modifier.size(32.dp),
                                            tint = MaterialTheme.colorScheme.onSecondaryContainer.copy(alpha = 0.5f)
                                        )
                                    }
                            }
                        }
                        // Seasonal ingredients card
                        Card(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.tertiaryContainer
                            )
                        ) {
                            Column(
                                Modifier.padding(16.dp).heightIn(min = 140.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    "时令食材推荐",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onTertiaryContainer
                                )
                                    Row(
                                        Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.Bottom
                                    ) {
                                        // Placeholder dots
                                        Row(horizontalArrangement = Arrangement.spacedBy((-8).dp)) {
                                            repeat(3) { i ->
                                                Box(
                                                    modifier = Modifier
                                                        .size(32.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            MaterialTheme.colorScheme.onTertiaryContainer.copy(
                                                                alpha = 0.1f + i * 0.1f
                                                            )
                                                        )
                                                )
                                            }
                                        }
                                        Icon(
                                            Icons.Filled.Eco, null,
                                            modifier = Modifier.size(32.dp),
                                            tint = MaterialTheme.colorScheme.onTertiaryContainer.copy(alpha = 0.5f)
                                        )
                                    }
                            }
                        }
                    }

                    Spacer(Modifier.height(80.dp))
                }

                // Floating Action Buttons
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(horizontal = 16.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Surface(
                        onClick = onCameraClick,
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest,
                        shadowElevation = 8.dp,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Row(
                            Modifier.padding(horizontal = 28.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.PhotoCamera, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "拍照识食材",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                    Surface(
                        onClick = {
                            val now = java.time.LocalTime.now()
                            val minutes = now.hour * 60 + now.minute
                            val mealType = when {
                                minutes < 10 * 60 + 30 -> MealType.BREAKFAST
                                minutes < 16 * 60 + 30 -> MealType.LUNCH
                                else -> MealType.DINNER
                            }
                            handleRecommend(mealType)
                        },
                        shape = RoundedCornerShape(28.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shadowElevation = 8.dp
                    ) {
                        Row(
                            Modifier.padding(horizontal = 28.dp, vertical = 18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Filled.AutoAwesome, null, tint = MaterialTheme.colorScheme.onPrimaryContainer)
                            Spacer(Modifier.width(12.dp))
                            Text(
                                "智能推荐",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }
    }
}
