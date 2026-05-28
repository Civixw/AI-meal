package com.recipe.ai.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.EventNote
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.recipe.ai.data.remote.ai.VendorPreset
import com.recipe.ai.ui.settings.components.SingleSelectBottomSheet
import com.recipe.ai.ui.settings.components.MultiSelectBottomSheet
import com.recipe.ai.ui.settings.components.NumberEditDialog

private enum class EditTarget { GENDER, AGE, HEIGHT, WEIGHT, ACTIVITY,
                                 HEALTH_GOAL, RESTRICTIONS, TASTE, CUISINE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    onBack: () -> Unit = {},
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val state by viewModel.state.collectAsState()
    var currentEdit by remember { mutableStateOf<EditTarget?>(null) }

    // AI 配置本地状态
    var baseUrl by remember { mutableStateOf(state.apiBaseUrl) }
    var apiKey by remember { mutableStateOf(state.apiKey) }
    var selectedModel by remember { mutableStateOf(state.modelName) }
    var apiKeyVisible by remember { mutableStateOf(false) }
    var vendorDropdownExpanded by remember { mutableStateOf(false) }
    var modelDropdownExpanded by remember { mutableStateOf(false) }
    var isModelManualInput by remember { mutableStateOf(false) }

    LaunchedEffect(state.apiBaseUrl, state.apiKey, state.modelName) {
        baseUrl = state.apiBaseUrl
        apiKey = state.apiKey
        selectedModel = state.modelName
    }

    LaunchedEffect(state.modelFetchError) {
        if (state.modelFetchError != null) {
            isModelManualInput = true
        }
    }

    LaunchedEffect(state.availableModels) {
        if (state.availableModels.isNotEmpty()) {
            isModelManualInput = false
        }
    }

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.saveSuccess, state.error) {
        if (state.saveSuccess) {
            snackbarHostState.showSnackbar("保存成功")
        }
        state.error?.let { error ->
            snackbarHostState.showSnackbar(error)
            viewModel.clearError()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("AI Smart Recipe") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "返回")
                    }
                },
                actions = {
                    IconButton(onClick = { /* TODO: Calendar */ }) {
                        Icon(Icons.AutoMirrored.Filled.EventNote, "日历")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(24.dp))

            // Profile Section - 结构化档案
            SectionWithAvatar(
                title = "Profile",
                onEditClick = { currentEdit = EditTarget.GENDER }
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Basic Info
                    ProfileSection(title = "基本信息") {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            InfoCard(
                                label = "性别",
                                value = when (state.userProfile?.gender) {
                                    com.recipe.ai.domain.model.Gender.MALE -> "男性"
                                    com.recipe.ai.domain.model.Gender.FEMALE -> "女性"
                                    com.recipe.ai.domain.model.Gender.OTHER -> "其他"
                                    null -> "未设置"
                                },
                                onEditClick = { currentEdit = EditTarget.GENDER },
                                modifier = Modifier.weight(1f)
                            )
                            InfoCard(
                                label = "年龄 / BMI",
                                value = state.userProfile?.let {
                                    "${it.age} / ${"%.1f".format(it.bmi)}"
                                } ?: "未设置",
                                onEditClick = { currentEdit = EditTarget.AGE },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            InfoCard(
                                label = "身高",
                                value = state.userProfile?.let { "${it.heightCm} cm" } ?: "未设置",
                                onEditClick = { currentEdit = EditTarget.HEIGHT },
                                modifier = Modifier.weight(1f)
                            )
                            InfoCard(
                                label = "体重",
                                value = state.userProfile?.let { "${it.weightKg} kg" } ?: "未设置",
                                onEditClick = { currentEdit = EditTarget.WEIGHT },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Spacer(Modifier.height(12.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            InfoCard(
                                label = "活动量",
                                value = when (state.userProfile?.activityLevel) {
                                    com.recipe.ai.domain.model.ActivityLevel.SEDENTARY -> "久坐"
                                    com.recipe.ai.domain.model.ActivityLevel.LIGHTLY_ACTIVE -> "轻度活动"
                                    com.recipe.ai.domain.model.ActivityLevel.MODERATELY_ACTIVE -> "中度活动"
                                    com.recipe.ai.domain.model.ActivityLevel.VERY_ACTIVE -> "高强度活动"
                                    null -> "未设置"
                                },
                                onEditClick = { currentEdit = EditTarget.ACTIVITY },
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }

                    // Goals & Restrictions Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GridTagCard(
                            title = "健康目标",
                            tags = listOfNotNull(
                                when (state.userProfile?.healthGoal) {
                                    com.recipe.ai.domain.model.HealthGoal.LOSE_FAT -> "减脂"
                                    com.recipe.ai.domain.model.HealthGoal.BUILD_MUSCLE -> "增肌"
                                    com.recipe.ai.domain.model.HealthGoal.MAINTAIN -> "维持体重"
                                    com.recipe.ai.domain.model.HealthGoal.EAT_HEALTHIER -> "健康饮食"
                                    null -> null
                                }
                            ).ifEmpty { listOf("未设置") },
                            onEditClick = { currentEdit = EditTarget.HEALTH_GOAL },
                            modifier = Modifier.weight(1f)
                        )
                        val restrictionTags = state.userProfile?.restrictions ?: emptyList()
                        GridTagCard(
                            title = "忌口/过敏",
                            tags = restrictionTags.ifEmpty { listOf("无") },
                            onEditClick = { currentEdit = EditTarget.RESTRICTIONS },
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Taste & Cuisine Row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        GridTagCard(
                            title = "口味偏好",
                            tags = state.userProfile?.tastePreferences?.ifEmpty { listOf("未设置") }
                                ?: listOf("未设置"),
                            onEditClick = { currentEdit = EditTarget.TASTE },
                            modifier = Modifier.weight(1f)
                        )
                        GridTagCard(
                            title = "喜欢的菜系",
                            tags = state.userProfile?.preferredCuisines?.ifEmpty { listOf("未设置") }
                                ?: listOf("未设置"),
                            onEditClick = { currentEdit = EditTarget.CUISINE },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // AI Configuration Section
            SectionHeader(title = "AI 配置", icon = Icons.Filled.SmartToy)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 1. AI 厂商选择
                    Column {
                        Text(
                            "AI 厂商",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Spacer(Modifier.height(4.dp))
                        Box {
                            OutlinedTextField(
                                value = state.selectedVendor?.name ?: "请选择厂商",
                                onValueChange = { },
                                readOnly = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { vendorDropdownExpanded = true },
                                shape = RoundedCornerShape(8.dp),
                                trailingIcon = {
                                    Icon(Icons.Filled.KeyboardArrowDown, "展开")
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                )
                            )
                            DropdownMenu(
                                expanded = vendorDropdownExpanded,
                                onDismissRequest = { vendorDropdownExpanded = false },
                                modifier = Modifier.fillMaxWidth(0.9f)
                            ) {
                                state.vendorList.forEach { vendor ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(vendor.name, style = MaterialTheme.typography.bodyMedium)
                                                if (vendor.baseUrl.isNotEmpty()) {
                                                    Text(
                                                        vendor.baseUrl,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = MaterialTheme.colorScheme.outline
                                                    )
                                                }
                                            }
                                        },
                                        onClick = {
                                            viewModel.onVendorSelected(vendor)
                                            baseUrl = vendor.baseUrl
                                            vendorDropdownExpanded = false
                                        },
                                        leadingIcon = if (vendor == state.selectedVendor) {
                                            { Icon(Icons.Filled.CheckCircle, "已选", tint = MaterialTheme.colorScheme.primary) }
                                        } else null
                                    )
                                }
                            }
                        }
                    }

                    // 2. API Base URL
                    Column {
                        Text(
                            "API 基础 URL",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Spacer(Modifier.height(4.dp))
                        OutlinedTextField(
                            value = baseUrl,
                            onValueChange = {
                                baseUrl = it
                                viewModel.onBaseUrlChanged(it)
                            },
                            placeholder = { Text("https://api.openai.com/v1") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            )
                        )
                    }

                    // 3. API Key
                    Column {
                        Text(
                            "API 密钥",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                        Spacer(Modifier.height(4.dp))
                        OutlinedTextField(
                            value = apiKey,
                            onValueChange = {
                                apiKey = it
                                viewModel.onApiKeyChanged(it)
                            },
                            placeholder = { Text("sk-...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            visualTransformation = if (apiKeyVisible) VisualTransformation.None else PasswordVisualTransformation(),
                            trailingIcon = {
                                IconButton(onClick = { apiKeyVisible = !apiKeyVisible }) {
                                    Icon(
                                        if (apiKeyVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                                        "显示/隐藏"
                                    )
                                }
                            },
                            colors = OutlinedTextFieldDefaults.colors(
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                            )
                        )
                    }

                    // 4. 模型名称
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                "模型名称",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline
                            )
                            TextButton(
                                onClick = { viewModel.refreshModels() },
                                enabled = baseUrl.isNotBlank() && apiKey.isNotBlank() && !state.isFetchingModels,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                            ) {
                                Icon(
                                    Icons.Filled.Refresh,
                                    contentDescription = "刷新模型列表",
                                    modifier = Modifier.size(16.dp),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "刷新列表",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                        Spacer(Modifier.height(4.dp))
                        if (isModelManualInput) {
                            OutlinedTextField(
                                value = selectedModel,
                                onValueChange = {
                                    selectedModel = it
                                    viewModel.onModelSelected(it)
                                },
                                placeholder = { Text("请输入模型名称") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(8.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                )
                            )
                        } else {
                            Box {
                                OutlinedTextField(
                                    value = selectedModel.ifEmpty { "请先配置 URL 和 Key" },
                                    onValueChange = { },
                                    readOnly = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { modelDropdownExpanded = state.availableModels.isNotEmpty() },
                                    shape = RoundedCornerShape(8.dp),
                                    trailingIcon = {
                                        if (state.isFetchingModels) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.dp
                                            )
                                        } else {
                                            Icon(Icons.Filled.KeyboardArrowDown, "展开")
                                        }
                                    },
                                    colors = OutlinedTextFieldDefaults.colors(
                                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                                    )
                                )
                                DropdownMenu(
                                    expanded = modelDropdownExpanded && state.availableModels.isNotEmpty(),
                                    onDismissRequest = { modelDropdownExpanded = false },
                                    modifier = Modifier.fillMaxWidth(0.9f)
                                ) {
                                    state.availableModels.forEach { model ->
                                        DropdownMenuItem(
                                            text = { Text(model) },
                                            onClick = {
                                                selectedModel = model
                                                viewModel.onModelSelected(model)
                                                modelDropdownExpanded = false
                                            },
                                            leadingIcon = if (model == selectedModel) {
                                                { Icon(Icons.Filled.CheckCircle, "已选", tint = MaterialTheme.colorScheme.primary) }
                                            } else null
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 5. 连接测试结果
                    state.connectionTestResult?.let { result ->
                        when (result) {
                            is ConnectionTestResult.Success -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.CheckCircle,
                                        "成功",
                                        tint = MaterialTheme.colorScheme.secondary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        "连接成功，可用模型 ${result.modelCount} 个",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.secondary
                                    )
                                }
                            }
                            is ConnectionTestResult.Failure -> {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Error,
                                        "失败",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        result.message,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }

                    // 6. 操作按钮
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                viewModel.testConnection(baseUrl, apiKey)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            enabled = baseUrl.isNotBlank() && apiKey.isNotBlank() && !state.isTestingConnection
                        ) {
                            if (state.isTestingConnection) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            Text("测试连接")
                        }
                        Button(
                            onClick = {
                                viewModel.saveApiConfig(baseUrl, apiKey, selectedModel)
                            },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            enabled = !state.isSaving
                        ) {
                            if (state.isSaving) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary
                                )
                                Spacer(Modifier.width(4.dp))
                            }
                            Text("保存配置")
                        }
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            // App Settings Section
            SectionHeader(title = "应用设置", icon = Icons.Filled.Settings)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // 主题切换
                    SettingItem(
                        icon = Icons.Filled.DarkMode,
                        title = "主题",
                        description = "切换深色和浅色模式",
                        checked = state.darkMode,
                        onCheckedChange = { viewModel.toggleDarkMode() }
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                    )
                    // 通知开关
                    SettingItem(
                        icon = Icons.Filled.Notifications,
                        title = "通知",
                        description = "用餐提醒和 AI 建议",
                        checked = state.notificationsEnabled,
                        onCheckedChange = { viewModel.toggleNotifications() }
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            // About Section
            SectionHeader(title = "关于", icon = Icons.Filled.Info)
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // 版本号
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "版本",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Text(
                            "2.4.0-stable",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.outline
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
                    )

                    // 服务条款
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { /* TODO: Terms of Service */ },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "服务条款",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }

                    // 隐私政策
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { /* TODO: Privacy Policy */ },
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            "隐私政策",
                            style = MaterialTheme.typography.bodyLarge
                        )
                        Icon(
                            Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.outline
                        )
                    }
                }
            }

            Spacer(Modifier.height(32.dp))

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
                        onConfirm = {
                            val newAge = it.toFloatOrNull()?.toInt()?.coerceIn(1, 120) ?: profile.age
                            viewModel.updateUserProfile(profile.copy(age = newAge))
                            currentEdit = null
                        },
                        onDismiss = { currentEdit = null }
                    )

                    EditTarget.HEIGHT -> NumberEditDialog(
                        title = "身高",
                        value = "%.1f".format(profile.heightCm),
                        unit = "cm",
                        onConfirm = {
                            val newHeight = it.toFloatOrNull()?.coerceIn(50f, 300f) ?: profile.heightCm
                            viewModel.updateUserProfile(profile.copy(heightCm = newHeight))
                            currentEdit = null
                        },
                        onDismiss = { currentEdit = null }
                    )

                    EditTarget.WEIGHT -> NumberEditDialog(
                        title = "体重",
                        value = "%.1f".format(profile.weightKg),
                        unit = "kg",
                        onConfirm = {
                            val newWeight = it.toFloatOrNull()?.coerceIn(20f, 500f) ?: profile.weightKg
                            viewModel.updateUserProfile(profile.copy(weightKg = newWeight))
                            currentEdit = null
                        },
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
        }
    }
}

@Composable
private fun SectionWithAvatar(
    title: String,
    onEditClick: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column {
        // 标题栏和头像
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                title,
                style = MaterialTheme.typography.titleLarge
            )
            Box {
                // 头像占位符
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .border(
                            2.dp,
                            MaterialTheme.colorScheme.primaryContainer,
                            CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Person,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                // 编辑按钮
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .offset(x = 4.dp, y = 4.dp)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primary)
                        .padding(2.dp)
                ) {
                    Icon(
                        Icons.Filled.Edit,
                        "编辑",
                        tint = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(16.dp))

        // 内容
        content()
    }
}

@Composable
private fun ProfileSection(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.outline
        )
        content()
    }
}

@Composable
private fun GridTagCard(
    title: String,
    tags: List<String>,
    modifier: Modifier = Modifier,
    onEditClick: () -> Unit = {}
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    tags.forEach { tag ->
                        Surface(
                            color = if (tags.size > 1 || tag != "未设置" && tag != "无")
                                MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                            else
                                MaterialTheme.colorScheme.surfaceContainerHighest,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                tag,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                style = MaterialTheme.typography.bodySmall,
                                color = if (tags.size > 1 || tag != "未设置" && tag != "无")
                                    MaterialTheme.colorScheme.primary
                                else
                                    MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
            Icon(
                Icons.Filled.Edit,
                contentDescription = "编辑",
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier
                    .size(18.dp)
                    .clickable(onClick = onEditClick)
            )
        }
    }
}

@Composable
private fun InfoCard(
    label: String,
    value: String,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.clickable(onClick = onEditClick),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
                Text(
                    value,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Icon(
                Icons.Filled.Edit,
                contentDescription = "编辑",
                tint = MaterialTheme.colorScheme.outline,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun TagListCard(
    tags: List<String>,
    onEditClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            1.dp,
            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                tags.forEach { tag ->
                    Surface(
                        color = if (tags.size > 1 || tag != "None")
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f)
                        else
                            MaterialTheme.colorScheme.surfaceContainerHighest,
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            tag,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (tags.size > 1 || tag != "None")
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            IconButton(
                onClick = onEditClick,
                modifier = Modifier.size(20.dp)
            ) {
                Icon(
                    Icons.Filled.Edit,
                    contentDescription = "编辑",
                    tint = MaterialTheme.colorScheme.outline
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector) {
    Row(
        modifier = Modifier.padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp)
        )
        Text(
            title,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
private fun SettingItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Icon(
                icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.outline
            )
            Column {
                Text(
                    title,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    description,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange
        )
    }
}
