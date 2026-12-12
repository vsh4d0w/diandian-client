package com.diandian.bookkeeping.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.diandian.bookkeeping.core.model.Category

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryEditorDialog(
    title: String,
    initialName: String = "",
    initialIcon: String = "",
    parentCategories: List<Category> = emptyList(),
    initialParentId: Long = Category.ROOT_PARENT_ID,
    showIconPicker: Boolean = true,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    onConfirm: (name: String, icon: String, parentId: Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedIcon by remember(initialIcon) {
        mutableStateOf(if (IconMapper.isTextIcon(initialIcon)) "" else initialIcon)
    }
    var selectedParentId by remember(initialParentId, parentCategories) {
        mutableStateOf(
            initialParentId.takeIf { parentId ->
                parentId == Category.ROOT_PARENT_ID || parentCategories.any { it.id == parentId }
            } ?: Category.ROOT_PARENT_ID,
        )
    }

    val trimmedName = name.trim()
    val previewName = trimmedName.ifBlank { IconMapper.getIconLabel(selectedIcon.ifBlank { "category" }) }
    val previewIcon = selectedIcon.ifBlank { IconMapper.createTextIcon(previewName) }
    val usingDefaultTextIcon = selectedIcon.isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                AppTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { AppTextFieldLabel("分类名称") },
                    placeholder = { Text("例如：餐饮、工资") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                if (parentCategories.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "分类层级",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            FilterChip(
                                selected = selectedParentId == Category.ROOT_PARENT_ID,
                                onClick = { selectedParentId = Category.ROOT_PARENT_ID },
                                label = { Text("一级分类") },
                            )
                            parentCategories.forEach { parent ->
                                FilterChip(
                                    selected = selectedParentId == parent.id,
                                    onClick = { selectedParentId = parent.id },
                                    label = { Text(parent.name) },
                                )
                            }
                        }
                        Text(
                            text = if (selectedParentId == Category.ROOT_PARENT_ID) {
                                "当前将创建或编辑为一级分类"
                            } else {
                                "当前将归属到「${parentCategories.firstOrNull { it.id == selectedParentId }?.name}」"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                CategoryPreviewCard(
                    name = previewName,
                    previewIcon = previewIcon,
                    usingDefaultTextIcon = usingDefaultTextIcon,
                    parentName = parentCategories.firstOrNull { it.id == selectedParentId }?.name,
                    accentColor = accentColor,
                )
                if (showIconPicker) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(2.dp),
                        ) {
                            Text(
                                text = "图标方案",
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = "可直接使用图标；名称留空时会自动回退为图标名称",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        TextButton(
                            onClick = { selectedIcon = "" },
                            enabled = selectedIcon.isNotBlank(),
                        ) {
                            Text("使用首字")
                        }
                    }
                    GroupedIconPicker(
                        groups = IconMapper.getCategoryIconGroups(),
                        selectedIcon = selectedIcon,
                        onIconSelected = { selectedIcon = it },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    onConfirm(
                        trimmedName,
                        selectedIcon.ifBlank { IconMapper.createTextIcon(previewName) },
                        selectedParentId,
                    )
                },
                enabled = selectedIcon.isNotBlank() || trimmedName.isNotBlank(),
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

@Composable
private fun CategoryPreviewCard(
    name: String,
    previewIcon: String,
    usingDefaultTextIcon: Boolean,
    parentName: String?,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            IconAvatar(
                iconName = previewIcon,
                contentDescription = name.ifBlank { "分类图标预览" },
                modifier = Modifier.size(52.dp),
                containerColor = accentColor.copy(alpha = 0.22f),
                contentColor = accentColor,
                iconSize = 26.dp,
                textStyle = MaterialTheme.typography.titleMedium,
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = name.ifBlank { "未命名分类" },
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                if (!parentName.isNullOrBlank()) {
                    Text(
                        text = "归属一级分类：$parentName",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.74f),
                    )
                }
                Text(
                    text = if (usingDefaultTextIcon) {
                        "当前会使用名称首字作为图标"
                    } else {
                        "名称留空时会回退为：${IconMapper.getIconLabel(previewIcon)}"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.74f),
                )
            }
        }
    }
}
