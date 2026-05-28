# 设置页编辑按钮功能 — 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现设置页 Profile 区域所有编辑按钮的实际编辑与保存功能（9 个字段，3 种编辑器组件）

**Architecture:** 新建 3 个可复用编辑器组件（SingleSelectBottomSheet / MultiSelectBottomSheet / NumberEditDialog），在 SettingsScreen 中添加 EditTarget 枚举控制显示逻辑，每个编辑按钮设置对应 target 弹出编辑器，确认后通过已有的 ViewModel.updateUserProfile() 保存

**Tech Stack:** Kotlin + Jetpack Compose + Material 3 (ModalBottomSheet, AlertDialog) + Hilt

---

### Task 1: 创建 SingleSelectBottomSheet 组件

**Files:**
- Create: `app/src/main/java/com/recipe/ai/ui/settings/components/SingleSelectBottomSheet.kt`

- [ ] **Step 1: 创建组件文件**

```kotlin
package com.recipe.ai.ui.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SingleSelectBottomSheet(
    title: String,
    options: List<String>,
    selectedOption: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
        )
        Spacer(Modifier.height(8.dp))
        options.forEach { option ->
            val isSelected = option == selectedOption
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onSelect(option) }
                    .padding(horizontal = 24.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    option,
                    style = MaterialTheme.typography.bodyLarge,
                    color = if (isSelected) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.onSurface
                )
                if (isSelected) {
                    Icon(
                        Icons.Filled.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}
```

- [ ] **Step 2: 构建验证编译通过**

```bash
./gradlew assembleDebug
```

---

### Task 2: 创建 MultiSelectBottomSheet 组件

**Files:**
- Create: `app/src/main/java/com/recipe/ai/ui/settings/components/MultiSelectBottomSheet.kt`

- [ ] **Step 1: 创建组件文件**

```kotlin
package com.recipe.ai.ui.settings.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MultiSelectBottomSheet(
    title: String,
    options: List<String>,
    selectedOptions: List<String>,
    onConfirm: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    var tempSelected by remember(selectedOptions) {
        mutableStateOf(selectedOptions.toSet())
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Text(
            title,
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(horizontal = 24.dp, vertical = 12.dp)
        )
        Spacer(Modifier.height(8.dp))
        options.forEach { option ->
            val isSelected = option in tempSelected
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        tempSelected = if (isSelected) tempSelected - option
                                       else tempSelected + option
                    }
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Checkbox(checked = isSelected, onCheckedChange = null)
                Text(option, style = MaterialTheme.typography.bodyLarge)
            }
        }
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { onConfirm(tempSelected.toList()) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("确认")
        }
        Spacer(Modifier.height(32.dp))
    }
}
```

- [ ] **Step 2: 构建验证编译通过**

```bash
./gradlew assembleDebug
```

---

### Task 3: 创建 NumberEditDialog 组件

**Files:**
- Create: `app/src/main/java/com/recipe/ai/ui/settings/components/NumberEditDialog.kt`

- [ ] **Step 1: 创建组件文件**

```kotlin
package com.recipe.ai.ui.settings.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun NumberEditDialog(
    title: String,
    value: String,
    unit: String,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var textValue by remember(value) { mutableStateOf(value) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = textValue,
                    onValueChange = { newValue ->
                        if (newValue.isEmpty() || newValue.all { it.isDigit() || it == '.' }) {
                            textValue = newValue
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.width(140.dp),
                    shape = RoundedCornerShape(8.dp)
                )
                Text(unit, style = MaterialTheme.typography.bodyLarge)
            }
        },
        confirmButton = {
            TextButton(onClick = {
                if (textValue.isNotEmpty()) {
                    onConfirm(textValue)
                }
            }) {
                Text("确认")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        }
    )
}
```

- [ ] **Step 2: 构建验证编译通过**

```bash
./gradlew assembleDebug
```

---

### Task 4: 修改 SettingsScreen 集成编辑器

**Files:**
- Modify: `app/src/main/java/com/recipe/ai/ui/settings/SettingsScreen.kt`

- [ ] **Step 1: 添加导入和 EditTarget 枚举**

在文件顶部 `package` 声明之后、`@OptIn` 之前添加导入和枚举：

```kotlin
import com.recipe.ai.ui.settings.components.SingleSelectBottomSheet
import com.recipe.ai.ui.settings.components.MultiSelectBottomSheet
import com.recipe.ai.ui.settings.components.NumberEditDialog

private enum class EditTarget { GENDER, AGE, HEIGHT, WEIGHT, ACTIVITY,
                                 HEALTH_GOAL, RESTRICTIONS, TASTE, CUISINE }
```

- [ ] **Step 2: 移除 `onEditProfile` 参数，添加 `currentEdit` 状态**

将 `SettingsScreen` 函数签名从：
```kotlin
fun SettingsScreen(
    onBack: () -> Unit = {},
    onEditProfile: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
)
```
改为：
```kotlin
fun SettingsScreen(
    onBack: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
)
```

在 `val state by viewModel.state.collectAsState()` 之后添加：
```kotlin
var currentEdit by remember { mutableStateOf<EditTarget?>(null) }
```

- [ ] **Step 3: 替换所有 `onEditClick = onEditProfile`**

将 `SectionWithAvatar` 的 `onEditClick = onEditProfile` 改为：
```kotlin
onEditClick = { currentEdit = EditTarget.GENDER }
```

将所有 InfoCard 的 `onEditClick = onEditProfile` 改为对应 target：
- 性别: `onEditClick = { currentEdit = EditTarget.GENDER }`
- 年龄/BMI: `onEditClick = { currentEdit = EditTarget.AGE }`
- 身高: `onEditClick = { currentEdit = EditTarget.HEIGHT }`
- 体重: `onEditClick = { currentEdit = EditTarget.WEIGHT }`
- 活动量: `onEditClick = { currentEdit = EditTarget.ACTIVITY }`

将所有 GridTagCard 的 `onEditClick = onEditProfile` 改为对应 target：
- 健康目标: `onEditClick = { currentEdit = EditTarget.HEALTH_GOAL }`
- 忌口/过敏: `onEditClick = { currentEdit = EditTarget.RESTRICTIONS }`
- 口味偏好: `onEditClick = { currentEdit = EditTarget.TASTE }`
- 喜欢的菜系: `onEditClick = { currentEdit = EditTarget.CUISINE }`

**注意：** SectionWithAvatar 有一个编辑按钮在头像上，这个也改为 `{ currentEdit = EditTarget.GENDER }`，和性别 InfoCard 行为一致。

- [ ] **Step 4: 在 Scaffold 闭包末尾、最后 `}` 之前添加编辑器显示逻辑**

在 Scaffold 的 content lambda 末尾、`Spacer(Modifier.height(32.dp))` 之后，`Column` 关闭之前，添加：

```kotlin
// 编辑器显示逻辑
val profile = state.userProfile
if (profile != null && currentEdit != null) {
    when (currentEdit) {
        EditTarget.GENDER -> {
            val genderLabel = when (profile.gender) {
                com.recipe.ai.domain.model.Gender.MALE -> "男性"
                com.recipe.ai.domain.model.Gender.FEMALE -> "女性"
                com.recipe.ai.domain.model.Gender.OTHER -> "其他"
            }
            SingleSelectBottomSheet(
                title = "性别",
                options = listOf("男性", "女性", "其他"),
                selectedOption = genderLabel,
                onSelect = { label ->
                    val newGender = when (label) {
                        "男性" -> com.recipe.ai.domain.model.Gender.MALE
                        "女性" -> com.recipe.ai.domain.model.Gender.FEMALE
                        else -> com.recipe.ai.domain.model.Gender.OTHER
                    }
                    viewModel.updateUserProfile(profile.copy(gender = newGender))
                    currentEdit = null
                },
                onDismiss = { currentEdit = null }
            )
        }

        EditTarget.AGE -> NumberEditDialog(
            title = "年龄",
            value = profile.age.toString(),
            unit = "岁",
            onConfirm = { viewModel.updateUserProfile(profile.copy(age = it.toIntOrNull() ?: profile.age)); currentEdit = null },
            onDismiss = { currentEdit = null }
        )

        EditTarget.HEIGHT -> NumberEditDialog(
            title = "身高",
            value = profile.heightCm.toInt().toString(),
            unit = "cm",
            onConfirm = { viewModel.updateUserProfile(profile.copy(heightCm = it.toFloatOrNull() ?: profile.heightCm)); currentEdit = null },
            onDismiss = { currentEdit = null }
        )

        EditTarget.WEIGHT -> NumberEditDialog(
            title = "体重",
            value = profile.weightKg.toString(),
            unit = "kg",
            onConfirm = { viewModel.updateUserProfile(profile.copy(weightKg = it.toFloatOrNull() ?: profile.weightKg)); currentEdit = null },
            onDismiss = { currentEdit = null }
        )

        EditTarget.ACTIVITY -> {
            val activityLabel = when (profile.activityLevel) {
                com.recipe.ai.domain.model.ActivityLevel.SEDENTARY -> "久坐"
                com.recipe.ai.domain.model.ActivityLevel.LIGHTLY_ACTIVE -> "轻度活动"
                com.recipe.ai.domain.model.ActivityLevel.MODERATELY_ACTIVE -> "中度活动"
                com.recipe.ai.domain.model.ActivityLevel.VERY_ACTIVE -> "高强度活动"
            }
            SingleSelectBottomSheet(
                title = "活动量",
                options = listOf("久坐", "轻度活动", "中度活动", "高强度活动"),
                selectedOption = activityLabel,
                onSelect = { label ->
                    val newLevel = when (label) {
                        "久坐" -> com.recipe.ai.domain.model.ActivityLevel.SEDENTARY
                        "轻度活动" -> com.recipe.ai.domain.model.ActivityLevel.LIGHTLY_ACTIVE
                        "中度活动" -> com.recipe.ai.domain.model.ActivityLevel.MODERATELY_ACTIVE
                        else -> com.recipe.ai.domain.model.ActivityLevel.VERY_ACTIVE
                    }
                    viewModel.updateUserProfile(profile.copy(activityLevel = newLevel))
                    currentEdit = null
                },
                onDismiss = { currentEdit = null }
            )
        }

        EditTarget.HEALTH_GOAL -> {
            val goalLabel = when (profile.healthGoal) {
                com.recipe.ai.domain.model.HealthGoal.LOSE_FAT -> "减脂"
                com.recipe.ai.domain.model.HealthGoal.BUILD_MUSCLE -> "增肌"
                com.recipe.ai.domain.model.HealthGoal.MAINTAIN -> "维持体重"
                com.recipe.ai.domain.model.HealthGoal.EAT_HEALTHIER -> "健康饮食"
            }
            SingleSelectBottomSheet(
                title = "健康目标",
                options = listOf("减脂", "增肌", "维持体重", "健康饮食"),
                selectedOption = goalLabel,
                onSelect = { label ->
                    val newGoal = when (label) {
                        "减脂" -> com.recipe.ai.domain.model.HealthGoal.LOSE_FAT
                        "增肌" -> com.recipe.ai.domain.model.HealthGoal.BUILD_MUSCLE
                        "维持体重" -> com.recipe.ai.domain.model.HealthGoal.MAINTAIN
                        else -> com.recipe.ai.domain.model.HealthGoal.EAT_HEALTHIER
                    }
                    viewModel.updateUserProfile(profile.copy(healthGoal = newGoal))
                    currentEdit = null
                },
                onDismiss = { currentEdit = null }
            )
        }

        EditTarget.RESTRICTIONS -> MultiSelectBottomSheet(
            title = "忌口/过敏",
            options = listOf("素食", "无麸质", "乳糖不耐", "坚果过敏", "海鲜过敏", "清真", "犹太洁食"),
            selectedOptions = profile.restrictions,
            onConfirm = {
                viewModel.updateUserProfile(profile.copy(restrictions = it))
                currentEdit = null
            },
            onDismiss = { currentEdit = null }
        )

        EditTarget.TASTE -> MultiSelectBottomSheet(
            title = "口味偏好",
            options = listOf("辣", "甜", "咸鲜", "清淡", "酸甜"),
            selectedOptions = profile.tastePreferences,
            onConfirm = {
                viewModel.updateUserProfile(profile.copy(tastePreferences = it))
                currentEdit = null
            },
            onDismiss = { currentEdit = null }
        )

        EditTarget.CUISINE -> MultiSelectBottomSheet(
            title = "喜欢的菜系",
            options = listOf("亚洲菜", "西餐", "地中海", "川菜", "粤菜", "日料", "韩餐"),
            selectedOptions = profile.preferredCuisines,
            onConfirm = {
                viewModel.updateUserProfile(profile.copy(preferredCuisines = it))
                currentEdit = null
            },
            onDismiss = { currentEdit = null }
        )

        null -> {}
    }
}
```

- [ ] **Step 5: 构建验证编译通过**

```bash
./gradlew assembleDebug
```

---

### Task 5: 构建并验证

- [ ] **Step 1: 完整构建**

```bash
./gradlew assembleDebug
```

确认 BUILD SUCCESSFUL，无编译错误。

- [ ] **Step 2: 安装到设备/模拟器验证**

```bash
./gradlew installDebug
```

验证点：
1. 进入设置页，点击性别旁的编辑图标 → 弹出底部弹窗，显示三个选项，当前选中带绿色勾
2. 点击不同性别 → 弹窗关闭，设置页显示更新
3. 点击年龄编辑 → 弹出对话框，可输入新数字
4. 点击忌口编辑 → 弹出多选弹窗，勾选/取消，点确认后保存
5. 退出设置页再进入 → 修改过的字段保持
