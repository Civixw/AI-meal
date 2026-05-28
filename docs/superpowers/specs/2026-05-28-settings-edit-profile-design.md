# 设置页编辑按钮功能 — 设计文档

## 目标

实现设置页 Profile 区域所有编辑按钮的实际编辑与保存功能。

## 当前状态

- `SettingsScreen` 展示用户档案，各处编辑图标调用 `onEditProfile` 回调
- `AppNavigation` 未传入 `onEditProfile`，默认空实现，点击无效
- `SettingsViewModel.updateUserProfile(profile)` 已实现，可通过 Repository 保存到 Room

## 设计

### 交互方式

数字类字段（年龄/身高/体重）使用 AlertDialog，选择类字段使用 Modal Bottom Sheet。

### 编辑目标枚举

```kotlin
enum class EditTarget { GENDER, AGE, HEIGHT, WEIGHT, ACTIVITY,
                         HEALTH_GOAL, RESTRICTIONS, TASTE, CUISINE }
```

Screen 内用 `var currentEdit: EditTarget?` 控制当前显示的编辑器。

### 可编辑字段一览

| 字段 | 类型 | 编辑器 | 选项/范围 |
|------|------|--------|-----------|
| 性别 | 单选 | SingleSelectBottomSheet | 男性/女性/其他 |
| 年龄 | 数字 | NumberEditDialog | 1-120 |
| 身高 | 数字 | NumberEditDialog | 50-300 cm |
| 体重 | 数字 | NumberEditDialog | 20-500 kg |
| 活动量 | 单选 | SingleSelectBottomSheet | 久坐/轻度/中度/高强度 |
| 健康目标 | 单选 | SingleSelectBottomSheet | 减脂/增肌/维持/健康饮食 |
| 忌口/过敏 | 多选 | MultiSelectBottomSheet | 素食/无麸质/乳糖不耐/坚果过敏/海鲜过敏/清真/犹太洁食 |
| 口味偏好 | 多选 | MultiSelectBottomSheet | 辣/甜/咸鲜/清淡/酸甜 |
| 喜欢的菜系 | 多选 | MultiSelectBottomSheet | 亚洲菜/西餐/地中海/川菜/粤菜/日料/韩餐 |

### 组件复用

**SingleSelectBottomSheet**：标题 + 选项列表（选中项显示绿色圆点）→ 点击即保存并关闭

**MultiSelectBottomSheet**：标题 + 标签列表（带 Checkbox）→ 点击确认按钮保存

**NumberEditDialog**：标题 + OutlinedTextField（数字键盘）+ 单位标签 → 确认保存，取消关闭

### 数据流

1. 用户点击编辑图标 → 设置 `currentEdit` 为对应目标
2. 编辑器读取当前 `UserProfile` 对应字段值作为初始值
3. 用户修改并确认 → 调用 `viewModel.updateUserProfile(modifiedProfile)`
4. 保存成功 → 清除 `currentEdit`（编辑器关闭）
5. 保存失败 → 显示 Snackbar 错误提示

### 文件变更

| 文件 | 变更 |
|------|------|
| `ui/settings/SettingsScreen.kt` | 添加 EditTarget 枚举、编辑器组件、显示控制逻辑，移除 `onEditProfile` 参数 |
| `ui/settings/SettingsViewModel.kt` | 无需改动（已有 `updateUserProfile`） |
| `ui/navigation/AppNavigation.kt` | 移除对 SettingsScreen 的 `onEditProfile` 传参（如果有） |

### 编辑器组件（新文件）

| 文件 | 说明 |
|------|------|
| `ui/settings/components/SingleSelectBottomSheet.kt` | 单选底部弹窗 |
| `ui/settings/components/MultiSelectBottomSheet.kt` | 多选底部弹窗 |
| `ui/settings/components/NumberEditDialog.kt` | 数字编辑对话框 |

### 标签选项数据

复用引导页（Onboarding）中已有的选项列表：
- 忌口: `["素食", "无麸质", "乳糖不耐", "坚果过敏", "海鲜过敏", "清真", "犹太洁食"]`
- 口味: `["辣", "甜", "咸鲜", "清淡", "酸甜"]`
- 菜系: `["亚洲菜", "西餐", "地中海", "川菜", "粤菜", "日料", "韩餐"]`

## 不涉及

- 头像编辑（保持占位符）
- 日历按钮功能
- 服务条款/隐私政策链接
