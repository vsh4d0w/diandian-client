package com.diandian.bookkeeping.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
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

/**
 * 分类编辑弹窗：层级改为下拉选择，去掉大预览卡，直接展示最终效果的轻量预览。
 */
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
    var parentMenuExpanded by remember { mutableStateOf(false) }

    val trimmedName = name.trim()
    val previewName = trimmedName.ifBlank { IconMapper.getIconLabel(selectedIcon.ifBlank { "category" }) }
    val previewIcon = selectedIcon.ifBlank { IconMapper.createTextIcon(previewName) }
    val usingDefaultTextIcon = selectedIcon.isBlank()
    val selectedParentName = parentCategories.firstOrNull { it.id == selectedParentId }?.name

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = title) },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp),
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = "分类层级", style = MaterialTheme.typography.titleSmall)
                        Box {
                            TextButton(onClick = { parentMenuExpanded = true }) {
                                Text(selectedParentName ?: "一级分类")
                                Icon(
                                    imageVector = Icons.Filled.ArrowDropDown,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            DropdownMenu(
                                expanded = parentMenuExpanded,
                                onDismissRequest = { parentMenuExpanded = false },
                            ) {
                                DropdownMenuItem(
                                    text = { Text("一级分类") },
                                    onClick = {
                                        selectedParentId = Category.ROOT_PARENT_ID
                                        parentMenuExpanded = false
                                    },
                                )
                                parentCategories.forEach { parent ->
                                    DropdownMenuItem(
                                        text = { Text(parent.name) },
                                        onClick = {
                                            selectedParentId = parent.id
                                            parentMenuExpanded = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    IconAvatar(
                        iconName = previewIcon,
                        contentDescription = previewName,
                        modifier = Modifier.size(40.dp),
                        containerColor = accentColor.copy(alpha = 0.18f),
                        contentColor = accentColor,
                        iconSize = 20.dp,
                        textStyle = MaterialTheme.typography.titleSmall,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(text = previewName, style = MaterialTheme.typography.titleSmall)
                        Text(
                            text = when {
                                usingDefaultTextIcon -> "使用名称首字作图标"
                                selectedParentName != null -> "归属：$selectedParentName"
                                else -> "图标：${IconMapper.getIconLabel(previewIcon)}"
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (showIconPicker) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(text = "图标", style = MaterialTheme.typography.titleSmall)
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
