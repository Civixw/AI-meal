package com.recipe.ai.ui.recommendation

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipe.ai.domain.model.MealType
import com.recipe.ai.ui.recommendation.components.RecipeCard
import com.recipe.ai.ui.recommendation.components.RecipeTag

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecommendationScreen(
    mealType: MealType = MealType.LUNCH,
    onRecipeClick: (Long, MealType) -> Unit = { _, _ -> },
    onBack: () -> Unit = {},
    viewModel: RecommendationViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()

    LaunchedEffect(mealType) {
        viewModel.loadRecommendations(mealType)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI 智能食谱") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.refresh() },
                containerColor = MaterialTheme.colorScheme.primaryContainer
            ) {
                Icon(Icons.Filled.SmartToy, "AI 助手")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // Hero Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(top = 24.dp, bottom = 16.dp)
            ) {
                val mealName = when (mealType) {
                    MealType.BREAKFAST -> "早餐"
                    MealType.LUNCH -> "午餐"
                    MealType.DINNER -> "晚餐"
                }
                Text(
                    text = "${mealName}智能推荐",
                    style = MaterialTheme.typography.headlineMedium
                )
                Text(
                    text = "根据你的营养目标和偏好定制的菜谱",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // 加载状态
            if (state.isLoading) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }
            // 错误状态
            else if (state.error != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = state.error ?: "加载失败",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.height(16.dp))
                    Button(onClick = { viewModel.clearError(); viewModel.refresh() }) {
                        Text("重试")
                    }
                }
            }
            // 推荐结果
            else {
                // 横向滚动的卡片列表
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    state.recipes.forEachIndexed { index, recipe ->
                        val tag = when (index) {
                            0 -> RecipeTag.TOP_CHOICE
                            1 -> RecipeTag.VITALITY_GREEN
                            else -> RecipeTag.CHEF_SPECIAL
                        }
                        RecipeCard(
                            recipe = recipe,
                            tag = tag.displayName,
                            onCardClick = { onRecipeClick(recipe.id, mealType) },
                            modifier = Modifier.padding(bottom = 24.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                // 推荐理由
                if (state.reason.isNotEmpty()) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        )
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = "推荐理由",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                text = state.reason,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }

                // 刷新按钮
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Button(
                        onClick = { viewModel.refresh() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .height(48.dp)
                    ) {
                        Icon(Icons.Filled.Refresh, null)
                        Spacer(Modifier.width(8.dp))
                        Text("换一批推荐")
                    }
                }

                Spacer(Modifier.height(100.dp))
            }
        }
    }
}
