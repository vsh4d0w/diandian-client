package com.diandian.bookkeeping.feature.category

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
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
import com.diandian.bookkeeping.core.ui.theme.AppColors
import com.diandian.bookkeeping.core.ui.theme.categoryAccentColor

/**
 * 分类管理：一级分类默认收起，仅保留名称与二级数量；
 * 新增、编辑、排序、删除收进单个「更多」菜单，展开后才显示二级分类。
 */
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

    SecondaryPageScaffold(
        title = "分类管理",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    ) { padding ->
        ResponsivePageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 760.dp,
            topPadding = 10.dp,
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
                if (categories.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = "暂无分类",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = { viewModel.onShowAddDialog() }) {
                            Text("新增分类")
                        }
                    }
                } else {
                    Column {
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
                            if (index != primaryCategories.lastIndex) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                )
                            }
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
    var menuExpanded by remember { mutableStateOf(false) }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpanded)
                .padding(vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            CategoryIconBadge(
                iconName = category.icon,
                contentDescription = category.name,
                colors = iconColors,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                )
                Text(
                    text = if (children.isEmpty()) "暂无二级分类" else "${children.size} 个二级分类",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Box {
                IconButton(
                    onClick = { menuExpanded = true },
                    modifier = Modifier.size(36.dp),
                ) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "「${category.name}」更多操作",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp),
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false },
                ) {
                    DropdownMenuItem(
                        text = { Text("新增二级分类") },
                        onClick = {
                            menuExpanded = false
                            onAddChild()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("上移") },
                        enabled = !isFirst,
                        onClick = {
                            menuExpanded = false
                            onMoveUp()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("下移") },
                        enabled = !isLast,
                        onClick = {
                            menuExpanded = false
                            onMoveDown()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("编辑") },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("删除", color = MaterialTheme.colorScheme.error) },
                        onClick = {
                            menuExpanded = false
                            onDelete()
                        },
                    )
                }
            }
            Icon(
                imageVector = Icons.Filled.ExpandMore,
                contentDescription = if (expanded) "收起" else "展开",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier
                    .size(22.dp)
                    .rotate(if (expanded) 180f else 0f),
            )
        }

        if (expanded) {
            if (children.isEmpty()) {
                Text(
                    text = "暂无二级分类",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 54.dp, top = 2.dp, bottom = 4.dp),
                )
            } else {
                Column(
                    modifier = Modifier.padding(start = 54.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    children.forEachIndexed { index, child ->
                        CategoryChildRow(
                            category = child,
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
            TextButton(
                onClick = onAddChild,
                modifier = Modifier.padding(start = 42.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.Add,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("新增二级分类")
            }
        }
    }
}

@Composable
private fun CategoryChildRow(
    category: Category,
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
    var menuExpanded by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CategoryIconBadge(
            iconName = category.icon,
            contentDescription = category.name,
            colors = iconColors,
            size = 30.dp,
            iconSize = 17.dp,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = category.name,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f),
        )
        Box {
            IconButton(
                onClick = { menuExpanded = true },
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    imageVector = Icons.Filled.MoreVert,
                    contentDescription = "「${category.name}」更多操作",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(18.dp),
                )
            }
            DropdownMenu(
                expanded = menuExpanded,
                onDismissRequest = { menuExpanded = false },
            ) {
                DropdownMenuItem(
                    text = { Text("编辑") },
                    onClick = {
                        menuExpanded = false
                        onEdit()
                    },
                )
                DropdownMenuItem(
                    text = { Text("上移") },
                    enabled = !isFirst,
                    onClick = {
                        menuExpanded = false
                        onMoveUp()
                    },
                )
                DropdownMenuItem(
                    text = { Text("下移") },
                    enabled = !isLast,
                    onClick = {
                        menuExpanded = false
                        onMoveDown()
                    },
                )
                DropdownMenuItem(
                    text = { Text("删除", color = MaterialTheme.colorScheme.error) },
                    onClick = {
                        menuExpanded = false
                        onDelete()
                    },
                )
            }
        }
    }
}

@Composable
private fun CategoryIconBadge(
    iconName: String,
    contentDescription: String?,
    colors: CategoryRowIconColors,
    size: Dp = 42.dp,
    iconSize: Dp = 22.dp,
) {
    Box(
        modifier = Modifier
            .size(size)
            .background(colors.containerColor, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        MappedIcon(
            iconName = iconName,
            contentDescription = contentDescription,
            modifier = Modifier.size(iconSize),
            tint = colors.contentColor,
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

private data class CategoryRowIconColors(
    val containerColor: Color,
    val contentColor: Color,
)
