package com.recipe.ai.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TastePreferencesScreen(
    onComplete: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel
) {
    val state by viewModel.state.collectAsState()

    // 当保存完成时自动跳转
    LaunchedEffect(state.saveCompleted) {
        if (state.saveCompleted) {
            onComplete()
        }
    }

    val tastes = listOf("辣" to Icons.Filled.LocalFireDepartment, "甜" to Icons.Filled.Cake,
        "咸鲜" to Icons.Filled.Restaurant, "清淡" to Icons.Filled.Spa, "酸甜" to Icons.Filled.EmojiFoodBeverage)
    val cuisines = listOf("亚洲菜" to Icons.Filled.RamenDining, "西餐" to Icons.Filled.LunchDining,
        "地中海" to Icons.Filled.KebabDining, "川菜" to Icons.Filled.LocalFireDepartment,
        "粤菜" to Icons.Filled.Dining, "日料" to Icons.Filled.SetMeal, "韩餐" to Icons.Filled.OutdoorGrill)

    OnboardingScaffold(title = "口味偏好", step = 5, onBack = onBack, onSkip = onComplete) {
        Text("口味", style = MaterialTheme.typography.titleMedium)
        // Bento grid for tastes - 2 columns
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TasteCard("辣", Icons.Filled.LocalFireDepartment, state.tastePreferences.contains("辣"),
                { viewModel.toggleTastePreference(it) }, Modifier.weight(1f))
            TasteCard("甜", Icons.Filled.Cake, state.tastePreferences.contains("甜"),
                { viewModel.toggleTastePreference(it) }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TasteCard("咸鲜", Icons.Filled.Restaurant, state.tastePreferences.contains("咸鲜"),
                { viewModel.toggleTastePreference(it) }, Modifier.weight(1f))
            TasteCard("清淡", Icons.Filled.Spa, state.tastePreferences.contains("清淡"),
                { viewModel.toggleTastePreference(it) }, Modifier.weight(1f))
        }

        Spacer(Modifier.height(16.dp))

        Text("喜欢的菜系", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            cuisines.forEach { (label, icon) ->
                val selected = label in state.preferredCuisines
                Surface(
                    modifier = Modifier.clickable { viewModel.toggleCuisine(label) },
                    shape = RoundedCornerShape(12.dp),
                    color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(icon, label, modifier = Modifier.size(20.dp),
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.width(8.dp))
                        Text(label, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }

        Spacer(Modifier.weight(1f))
        Button(
            onClick = { viewModel.saveProfile() },
            enabled = !state.isSaving,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = MaterialTheme.shapes.extraLarge
        ) {
            if (state.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text("完成设置", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
            }
        }
    }
}

@Composable
private fun TasteCard(label: String, icon: ImageVector, selected: Boolean, onToggle: (String) -> Unit, modifier: Modifier) {
    ElevatedCard(
        onClick = { onToggle(label) },
        modifier = modifier.height(100.dp),
        colors = if (selected) CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        else CardDefaults.elevatedCardColors()
    ) {
        Column(Modifier.fillMaxSize().padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, label, modifier = Modifier.size(28.dp),
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(4.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
        }
    }
}
