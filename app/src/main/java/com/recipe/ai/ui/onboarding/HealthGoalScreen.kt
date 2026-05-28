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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipe.ai.domain.model.HealthGoal
import com.recipe.ai.ui.theme.PrimaryFixed
import com.recipe.ai.ui.theme.SecondaryContainer

@Composable
fun HealthGoalScreen(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel
) {
    val state by viewModel.state.collectAsState()

    OnboardingScaffold(title = "健康目标", step = 3, onBack = onBack, onSkip = onNext) {
        Text("选择你的主要目标", style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant)

        // 2x2 grid
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GoalCard(HealthGoal.LOSE_FAT, Icons.Filled.MonitorWeight, "减脂",
                PrimaryFixed, state.healthGoal == HealthGoal.LOSE_FAT,
                { viewModel.updateHealthGoal(it) }, Modifier.weight(1f))
            GoalCard(HealthGoal.BUILD_MUSCLE, Icons.Filled.FitnessCenter, "增肌",
                SecondaryContainer, state.healthGoal == HealthGoal.BUILD_MUSCLE,
                { viewModel.updateHealthGoal(it) }, Modifier.weight(1f))
        }
        Spacer(Modifier.height(12.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            GoalCard(HealthGoal.MAINTAIN, Icons.Filled.Balance, "维持体重",
                MaterialTheme.colorScheme.tertiaryContainer, state.healthGoal == HealthGoal.MAINTAIN,
                { viewModel.updateHealthGoal(it) }, Modifier.weight(1f))
            GoalCard(HealthGoal.EAT_HEALTHIER, Icons.Filled.Eco, "吃得更健康",
                MaterialTheme.colorScheme.secondaryContainer, state.healthGoal == HealthGoal.EAT_HEALTHIER,
                { viewModel.updateHealthGoal(it) }, Modifier.weight(1f))
        }

        Spacer(Modifier.weight(1f))
        Button(onClick = onNext, modifier = Modifier.fillMaxWidth().height(56.dp), shape = MaterialTheme.shapes.extraLarge) {
            Text("下一步"); Spacer(Modifier.width(8.dp)); Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
        }
    }
}

@Composable
private fun GoalCard(
    goal: HealthGoal,
    icon: ImageVector,
    label: String,
    bgColor: Color,
    selected: Boolean,
    onSelect: (HealthGoal) -> Unit,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        onClick = { onSelect(goal) },
        modifier = modifier.height(160.dp),
        colors = if (selected) CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
        else CardDefaults.elevatedCardColors()
    ) {
        Column(
            Modifier.fillMaxSize().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(48.dp).background(bgColor, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, label, modifier = Modifier.size(24.dp), tint = MaterialTheme.colorScheme.onSurface)
            }
            Spacer(Modifier.height(12.dp))
            Text(label, style = MaterialTheme.typography.titleMedium)
        }
    }
}
