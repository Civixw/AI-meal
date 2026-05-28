package com.recipe.ai.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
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
import com.recipe.ai.domain.model.ActivityLevel

@Composable
fun ActivityLevelScreen(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel
) {
    val state by viewModel.state.collectAsState()

    data class ActivityOption(val level: ActivityLevel, val icon: ImageVector, val title: String, val desc: String)

    val options = listOf(
        ActivityOption(ActivityLevel.SEDENTARY, Icons.Filled.DesktopMac, "久坐", "办公室工作，很少运动"),
        ActivityOption(ActivityLevel.LIGHTLY_ACTIVE, Icons.Filled.DirectionsWalk, "轻度活动", "每周运动 1-3 次"),
        ActivityOption(ActivityLevel.MODERATELY_ACTIVE, Icons.Filled.FitnessCenter, "中度活动", "每周运动 3-5 次"),
        ActivityOption(ActivityLevel.VERY_ACTIVE, Icons.Filled.Bolt, "高强度", "每周运动 6-7 次")
    )

    OnboardingScaffold(title = "活动量", step = 2, onBack = onBack, onSkip = onNext) {
        options.forEach { opt ->
            val selected = state.activityLevel == opt.level
            ElevatedCard(
                onClick = { viewModel.updateActivityLevel(opt.level) },
                modifier = Modifier.fillMaxWidth(),
                colors = if (selected) CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                else CardDefaults.elevatedCardColors()
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier.size(48.dp)
                            .background(MaterialTheme.colorScheme.surfaceContainerHighest, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(opt.icon, opt.title, modifier = Modifier.size(24.dp),
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(opt.title, style = MaterialTheme.typography.titleMedium)
                        Text(opt.desc, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
        Spacer(Modifier.weight(1f))
        Button(onClick = onNext, modifier = Modifier.fillMaxWidth().height(56.dp), shape = MaterialTheme.shapes.extraLarge) {
            Text("下一步"); Spacer(Modifier.width(8.dp)); Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
        }
    }
}
