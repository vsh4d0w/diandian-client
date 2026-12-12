package com.diandian.bookkeeping.feature.bill.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.diandian.bookkeeping.core.model.Label

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LabelSelector(
    labels: List<Label>,
    selectedLabelIds: Set<Long>,
    onLabelToggled: (Long) -> Unit,
    onNewLabel: (String) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary,
) {
    var showNewLabelDialog by remember { mutableStateOf(false) }
    val colorScheme = MaterialTheme.colorScheme

    FlowRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        labels.forEach { label ->
            val isSelected = label.id in selectedLabelIds
            val bgColor = if (isSelected) accentColor.copy(alpha = 0.15f) else colorScheme.surfaceVariant.copy(alpha = 0.5f)
            val borderColor = if (isSelected) accentColor.copy(alpha = 0.5f) else colorScheme.outlineVariant.copy(alpha = 0.5f)
            val textColor = if (isSelected) accentColor else colorScheme.onSurfaceVariant

            Text(
                text = label.name,
                style = MaterialTheme.typography.labelMedium,
                color = textColor,
                modifier = Modifier
                    .clip(RoundedCornerShape(999.dp))
                    .background(bgColor)
                    .border(1.dp, borderColor, RoundedCornerShape(999.dp))
                    .clickable { onLabelToggled(label.id) }
                    .padding(horizontal = 12.dp, vertical = 7.dp),
            )
        }

        Icon(
            imageVector = Icons.Filled.Add,
            contentDescription = "新建标签",
            tint = colorScheme.onSurfaceVariant,
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(colorScheme.surfaceVariant.copy(alpha = 0.5f))
                .border(1.dp, colorScheme.outlineVariant.copy(alpha = 0.5f), RoundedCornerShape(999.dp))
                .clickable { showNewLabelDialog = true }
                .padding(6.dp)
                .align(Alignment.CenterVertically),
        )
    }

    if (showNewLabelDialog) {
        NewLabelDialog(
            onConfirm = { name ->
                showNewLabelDialog = false
                onNewLabel(name)
            },
            onDismiss = { showNewLabelDialog = false },
        )
    }
}

@Composable
private fun NewLabelDialog(
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var text by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("新建标签") },
        text = {
            TextField(
                value = text,
                onValueChange = { text = it },
                placeholder = { Text("输入标签名称") },
                singleLine = true,
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (text.isNotBlank()) onConfirm(text.trim()) },
                enabled = text.isNotBlank(),
            ) {
                Text("确定")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("取消")
            }
        },
    )
}
