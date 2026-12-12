package com.diandian.bookkeeping.feature.category

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.Category
import com.diandian.bookkeeping.core.ui.component.CategoryEditorDialog
import com.diandian.bookkeeping.core.ui.component.MappedIcon
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold
import com.diandian.bookkeeping.core.ui.component.SettingsActionRow
import com.diandian.bookkeeping.core.ui.theme.AppColors
import com.diandian.bookkeeping.core.ui.theme.categoryAccentColor

@Composable
fun CategoryScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CategoryViewModel = hiltViewModel(),
) {
    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val showAddDialog by viewModel.showAddDialog.collectAsStateWithLifecycle()
    val addParentId by viewModel.addParentId.collectAsStateWithLifecycle()
    val showEditDialog by viewModel.showEditDialog.collectAsStateWithLifecycle()
    val showDeleteDialog by viewModel.showDeleteDialog.collectAsStateWithLifecycle()
    val editingCategory by viewModel.editingCategory.collectAsStateWithLifecycle()
    val deleteError by viewModel.deleteError.collectAsStateWithLifecycle()
    val expandedPrimaryIds by viewModel.expandedPrimaryIds.collectAsStateWithLifecycle()
    val typeLabel = if (selectedType == BillType.EXPENSE) "支出分类" else "收入分类"
    val primaryCategories = categories.filter { it.isPrimary }
    val secondaryByParent = categories.filter { it.isSecondary }.groupBy { it.parentId }
    val accentColor = categoryAccentColor(selectedType)

    SecondaryPageScaffold(
        title = "分类管理",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        showTitle = false,
    ) { padding ->
        ResponsivePageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 760.dp,
            topPadding = 10.dp,
        ) {
            ResponsiveSectionCard(
                title = typeLabel,
                headerTrailingContent = {
                    TextButton(onClick = { viewModel.onShowAddDialog() }) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "新增分类",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("新增分类")
                    }
                },
            ) {
                val selectedIndex = if (selectedType == BillType.EXPENSE) 0 else 1

                TabRow(selectedTabIndex = selectedIndex) {
                    Tab(
                        selected = selectedIndex == 0,
                        onClick = { viewModel.onTypeChanged(BillType.EXPENSE) },
                        text = { Text("支出") },
                    )
                    Tab(
                        selected = selectedIndex == 1,
                        onClick = { viewModel.onTypeChanged(BillType.INCOME) },
                        text = { Text("收入") },
                    )
                }

                if (categories.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "暂无分类",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = { viewModel.onShowAddDialog() }) {
                            Text("立即新增分类")
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        primaryCategories.forEachIndexed { index, category ->
                            CategoryPrimaryGroup(
                                category = category,
                                children = secondaryByParent[category.id].orEmpty(),
                                billType = selectedType,
                                expanded = category.id in expandedPrimaryIds,
                                isFirst = index == 0,
                                isLast = index == primaryCategories.lastIndex,
                                onToggleExpanded = { viewModel.togglePrimaryExpanded(category.id) },
                                onAddChild = { viewModel.onShowAddDialog(category.id) },
                                onEdit = { viewModel.onShowEditDialog(category) },
                                onDelete = { viewModel.onShowDeleteDialog(category) },
                                onMoveUp = { viewModel.moveCategoryUp(category, categories) },
                                onMoveDown = { viewModel.moveCategoryDown(category, categories) },
                                onEditChild = { viewModel.onShowEditDialog(it) },
                                onDeleteChild = { viewModel.onShowDeleteDialog(it) },
                                onMoveChildUp = { viewModel.moveCategoryUp(it, categories) },
                                onMoveChildDown = { viewModel.moveCategoryDown(it, categories) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        CategoryEditorDialog(
            title = "新增分类",
            parentCategories = primaryCategories,
            initialParentId = addParentId,
            accentColor = categoryAccentColor(selectedType),
            onConfirm = { name, icon, parentId -> viewModel.addCategory(name, icon, parentId) },
            onDismiss = viewModel::onDismissAddDialog,
        )
    }

    if (showEditDialog && editingCategory != null) {
        val canChangeParent = categories.none { it.parentId == editingCategory!!.id }
        CategoryEditorDialog(
            title = "编辑分类",
            initialName = editingCategory!!.name,
            initialIcon = editingCategory!!.icon,
            parentCategories = if (canChangeParent) {
                primaryCategories.filter { it.id != editingCategory!!.id }
            } else {
                emptyList()
            },
            initialParentId = editingCategory!!.parentId,
            accentColor = categoryAccentColor(selectedType),
            onConfirm = { name, icon, parentId -> viewModel.updateCategory(name, icon, parentId) },
            onDismiss = viewModel::onDismissEditDialog,
        )
    }

    if (showDeleteDialog && editingCategory != null) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissDeleteDialog,
            title = { Text("删除分类") },
            text = {
                Column {
                    Text("确定要删除「${editingCategory!!.name}」吗？")
                    if (deleteError != null) {
                        Text(
                            text = deleteError!!,
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = viewModel::deleteCategory) {
                    Text("删除", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = viewModel::onDismissDeleteDialog) {
                    Text("取消")
                }
            },
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryPrimaryGroup(
    category: Category,
    children: List<Category>,
    billType: BillType,
    expanded: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onToggleExpanded: () -> Unit,
    onAddChild: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onEditChild: (Category) -> Unit,
    onDeleteChild: (Category) -> Unit,
    onMoveChildUp: (Category) -> Unit,
    onMoveChildDown: (Category) -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconColors = categoryIconColors(billType)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SettingsActionRow(
            title = category.name,
            subtitle = if (children.isEmpty()) "暂无二级分类" else "${children.size} 个二级分类",
            onClick = onToggleExpanded,
            leadingContainerColor = iconColors.containerColor,
            leadingContentColor = iconColors.contentColor,
            leadingContent = {
                MappedIcon(
                    iconName = category.icon,
                    contentDescription = category.name,
                )
            },
            trailingContent = {
                CategoryCountBadge(count = children.size, accentColor = iconColors.contentColor)
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = if (expanded) "收起" else "展开",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.rotate(if (expanded) 180f else 0f),
                )
            },
        )

        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CategoryActionChip(
                label = "新增二级",
                enabled = true,
                onClick = onAddChild,
                accentColor = iconColors.contentColor,
            )
            CategoryActionChip(
                label = "上移",
                enabled = !isFirst,
                onClick = onMoveUp,
                accentColor = iconColors.contentColor,
            )
            CategoryActionChip(
                label = "下移",
                enabled = !isLast,
                onClick = onMoveDown,
                accentColor = iconColors.contentColor,
            )
            CategoryActionChip(
                label = "编辑",
                enabled = true,
                onClick = onEdit,
                accentColor = iconColors.contentColor,
            )
            CategoryActionChip(
                label = "删除",
                enabled = true,
                onClick = onDelete,
                accentColor = MaterialTheme.colorScheme.error,
            )
        }

        if (expanded) {
            if (children.isEmpty()) {
                Text(
                    text = "展开后暂无可编辑的二级分类",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 4.dp),
                )
            } else {
                Column(
                    modifier = Modifier.padding(start = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    children.forEachIndexed { index, child ->
                        CategoryChildRow(
                            category = child,
                            parentName = category.name,
                            billType = billType,
                            isFirst = index == 0,
                            isLast = index == children.lastIndex,
                            onEdit = { onEditChild(child) },
                            onDelete = { onDeleteChild(child) },
                            onMoveUp = { onMoveChildUp(child) },
                            onMoveDown = { onMoveChildDown(child) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryChildRow(
    category: Category,
    parentName: String,
    billType: BillType,
    isFirst: Boolean,
    isLast: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconColors = categoryIconColors(billType)

    SettingsActionRow(
        title = category.name,
        subtitle = "归属 $parentName",
        modifier = modifier.fillMaxWidth(),
        onClick = onEdit,
        leadingContainerColor = iconColors.containerColor,
        leadingContentColor = iconColors.contentColor,
        leadingContent = {
            MappedIcon(
                iconName = category.icon,
                contentDescription = category.name,
            )
        },
        trailingContent = {
            CategoryInlineAction(
                icon = Icons.Filled.KeyboardArrowUp,
                contentDescription = "上移",
                enabled = !isFirst,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onMoveUp,
            )
            CategoryInlineAction(
                icon = Icons.Filled.KeyboardArrowDown,
                contentDescription = "下移",
                enabled = !isLast,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onMoveDown,
            )
            CategoryInlineAction(
                icon = Icons.Filled.Edit,
                contentDescription = "编辑",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                onClick = onEdit,
            )
            CategoryInlineAction(
                icon = Icons.Filled.Delete,
                contentDescription = "删除",
                tint = MaterialTheme.colorScheme.error,
                onClick = onDelete,
            )
        },
    )
}

@Composable
private fun CategoryCountBadge(
    count: Int,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = accentColor.copy(alpha = 0.12f),
    ) {
        Text(
            text = if (count == 0) "无二级" else "$count 项",
            style = MaterialTheme.typography.labelMedium,
            color = accentColor,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        )
    }
}

@Composable
private fun CategoryInlineAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    enabled: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(34.dp)
            .background(
                color = if (enabled) {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.46f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.24f)
                },
                shape = CircleShape,
            )
            .then(
                if (enabled) Modifier.clickable(onClick = onClick) else Modifier,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(18.dp),
            tint = if (enabled) tint else MaterialTheme.colorScheme.outlineVariant,
        )
    }
}

@Composable
private fun categoryIconColors(type: BillType): CategoryRowIconColors {
    val accentColor = categoryAccentColor(type)
    return CategoryRowIconColors(
        containerColor = accentColor.copy(alpha = 0.14f).compositeOver(MaterialTheme.colorScheme.surface),
        contentColor = if (type == BillType.INCOME) AppColors.IncomeGreen else accentColor,
    )
}

@Composable
private fun CategoryActionChip(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    val containerColor = if (enabled) {
        accentColor.copy(alpha = 0.1f).compositeOver(MaterialTheme.colorScheme.surface)
    } else {
        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.28f)
    }
    val borderColor = if (enabled) accentColor.copy(alpha = 0.22f) else MaterialTheme.colorScheme.outlineVariant
    val textColor = if (enabled) accentColor else MaterialTheme.colorScheme.outline

    Surface(
        modifier = modifier
            .border(1.dp, borderColor, RoundedCornerShape(999.dp))
            .clickable(enabled = enabled, onClick = onClick),
        shape = RoundedCornerShape(999.dp),
        color = containerColor,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = textColor,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp),
        )
    }
}

private data class CategoryRowIconColors(
    val containerColor: Color,
    val contentColor: Color,
)
