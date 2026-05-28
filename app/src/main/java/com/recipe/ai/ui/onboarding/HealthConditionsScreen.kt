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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipe.ai.ui.theme.PrimaryFixed

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HealthConditionsScreen(
    onNext: () -> Unit,
    onBack: () -> Unit,
    viewModel: OnboardingViewModel
) {
    val state by viewModel.state.collectAsState()

    data class ConditionItem(val label: String, val icon: ImageVector)
    data class RestrictionItem(val label: String, val icon: ImageVector)

    val conditions = listOf(
        ConditionItem("糖尿病", Icons.Filled.Bloodtype),
        ConditionItem("高血压", Icons.Filled.MonitorHeart),
        ConditionItem("高血脂", Icons.Filled.Opacity),
        ConditionItem("孕期", Icons.Filled.PregnantWoman),
        ConditionItem("哺乳期", Icons.Filled.ChildCare)
    )

    val restrictions = listOf(
        RestrictionItem("素食", Icons.Filled.Eco),
        RestrictionItem("无麸质", Icons.Filled.Grain),
        RestrictionItem("乳糖不耐", Icons.Filled.WaterDrop),
        RestrictionItem("坚果过敏", Icons.Filled.Warning),
        RestrictionItem("海鲜过敏", Icons.Filled.SetMeal),
        RestrictionItem("清真", Icons.Filled.Mosque),
        RestrictionItem("犹太洁食", Icons.Filled.Synagogue)
    )

    OnboardingScaffold(title = "健康状况与忌口", step = 4, onBack = onBack, onSkip = onNext) {
        Text("健康状况", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            conditions.forEach { item ->
                val selected = item.label in state.healthConditions
                ConditionChip(item.label, item.icon, selected) { viewModel.toggleHealthCondition(item.label) }
            }
        }

        Spacer(Modifier.height(16.dp))

        Text("忌口", style = MaterialTheme.typography.titleMedium)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            restrictions.forEach { item ->
                val selected = item.label in state.restrictions
                ConditionChip(item.label, item.icon, selected) { viewModel.toggleRestriction(item.label) }
            }
        }

        Spacer(Modifier.weight(1f))
        Button(onClick = onNext, modifier = Modifier.fillMaxWidth().height(56.dp), shape = MaterialTheme.shapes.extraLarge) {
            Text("下一步"); Spacer(Modifier.width(8.dp)); Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
        }
    }
}

@Composable
private fun ConditionChip(label: String, icon: ImageVector, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        border = if (selected) ButtonDefaults.outlinedButtonBorder(enabled = true) else null
    ) {
        Row(Modifier.padding(horizontal = 12.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(32.dp).background(PrimaryFixed, RoundedCornerShape(50)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, label, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelLarge)
            if (selected) {
                Spacer(Modifier.width(4.dp))
                Icon(Icons.Filled.CheckCircle, null, modifier = Modifier.size(18.dp), tint = MaterialTheme.colorScheme.primary)
            }
        }
    }
}
