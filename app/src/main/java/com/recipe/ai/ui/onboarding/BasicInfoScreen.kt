package com.recipe.ai.ui.onboarding

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipe.ai.domain.model.Gender
import com.recipe.ai.ui.theme.PrimaryFixed

@Composable
fun BasicInfoScreen(
    onNext: () -> Unit,
    onSkip: () -> Unit,
    viewModel: OnboardingViewModel
) {
    val state by viewModel.state.collectAsState()

    OnboardingScaffold(title = "基础信息", step = 1, onBack = {}, onSkip = onSkip) {
        Column(
            modifier = Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text("告诉我们关于你", style = MaterialTheme.typography.headlineMedium)
            Text("帮助 AI 为你个性化推荐食谱", style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant)

            // Gender - icon cards
            Text("性别", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Gender.entries.forEach { gender ->
                    val selected = state.gender == gender
                    val icon = when (gender) {
                        Gender.MALE -> Icons.Filled.Male
                        Gender.FEMALE -> Icons.Filled.Female
                        Gender.OTHER -> Icons.Filled.Transgender
                    }
                    val label = when (gender) {
                        Gender.MALE -> "男"; Gender.FEMALE -> "女"; Gender.OTHER -> "其他"
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(16.dp))
                            .then(
                                if (selected) Modifier
                                    .background(PrimaryFixed)
                                    .border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(16.dp))
                                else Modifier
                                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                    .border(2.dp, MaterialTheme.colorScheme.surfaceContainerLow, RoundedCornerShape(16.dp))
                            )
                            .clickable { viewModel.updateGender(gender) }
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(icon, label, modifier = Modifier.size(32.dp),
                            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
                        Spacer(Modifier.height(8.dp))
                        Text(label, style = MaterialTheme.typography.labelLarge,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                    }
                }
            }

            // Age - pill badge + slider
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text("年龄", style = MaterialTheme.typography.titleMedium)
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(20.dp))
                        .padding(horizontal = 16.dp, vertical = 6.dp)
                ) {
                    Text("${state.age}", style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Slider(value = state.age.toFloat(), onValueChange = { viewModel.updateAge(it.toInt()) }, valueRange = 13f..100f)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("13", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("100", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            // Height & Weight - card style with icons
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                // Height card
                ElevatedCard(modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Height, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("身高", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            OutlinedTextField(
                                value = state.heightCm.toInt().toString(),
                                onValueChange = { it.toFloatOrNull()?.let { v -> viewModel.updateHeight(v) } },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                textStyle = MaterialTheme.typography.headlineMedium
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("cm", style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                // Weight card
                ElevatedCard(modifier = Modifier.weight(1f)) {
                    Column(Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.FitnessCenter, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("体重", style = MaterialTheme.typography.titleMedium)
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.Bottom) {
                            OutlinedTextField(
                                value = state.weightKg.toInt().toString(),
                                onValueChange = { it.toFloatOrNull()?.let { v -> viewModel.updateWeight(v) } },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier.weight(1f),
                                textStyle = MaterialTheme.typography.headlineMedium
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("kg", style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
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
                Icon(Icons.AutoMirrored.Filled.ArrowForward, null)
            }
            Spacer(Modifier.height(32.dp))
        }
    }
}
