package com.recipe.ai.ui.settings.components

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
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Checkbox(
                    checked = isSelected,
                    onCheckedChange = {
                        tempSelected = if (isSelected) tempSelected - option
                                       else tempSelected + option
                    }
                )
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
