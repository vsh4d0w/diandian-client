package com.diandian.bookkeeping.feature.bill.component

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.Category
import com.diandian.bookkeeping.core.ui.component.IconMapper
import com.diandian.bookkeeping.core.ui.component.MappedIcon

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryGrid(
    categories: List<Category>,
    billType: BillType,
    selectedCategoryId: Long,
    onCategorySelected: (Long) -> Unit,
    onAddPrimaryCategory: () -> Unit,
    onAddSecondaryCategory: (Long) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color? = null,
) {
    val resolvedAccentColor = accentColor ?: MaterialTheme.colorScheme.primary
    val categoryMap = remember(categories) { categories.associateBy { it.id } }
    val primaryCategories = remember(categories) { categories.filter { it.isPrimary } }
    val secondaryByParent = remember(categories) {
        categories.filter { it.isSecondary }.groupBy { it.parentId }
    }
    val noCategory = remember(billType) { Category.uncategorized(billType) }
    val selectedPrimaryId = remember(selectedCategoryId, categoryMap) {
        when {
            selectedCategoryId == Category.NO_CATEGORY_ID -> Category.NO_CATEGORY_ID
            categoryMap[selectedCategoryId]?.isSecondary == true -> categoryMap[selectedCategoryId]?.parentId ?: Category.NO_CATEGORY_ID
            categoryMap.containsKey(selectedCategoryId) -> selectedCategoryId
            else -> Category.NO_CATEGORY_ID
        }
    }
    val activePrimary = primaryCategories.firstOrNull { it.id == selectedPrimaryId }
    val rootItems = remember(primaryCategories, noCategory) { listOf(noCategory) + primaryCategories }
    val rootSlotCount = remember(rootItems) { ((rootItems.size + 1 + 3) / 4) * 4 }
    val itemGroups = remember(rootItems) {
        rootItems.chunked(4).map { rowItems ->
            rowItems.map { category ->
                CategoryGridItem(
                    kind = CategoryGridItemKind.Category(category),
                )
            }
        }
    }
    val itemGroupsWithAdd = remember(itemGroups, rootSlotCount) {
        val flattened = itemGroups.flatten().toMutableList()
        flattened += CategoryGridItem(kind = CategoryGridItemKind.AddPrimary)
        while (flattened.size < rootSlotCount) {
            flattened += CategoryGridItem(kind = CategoryGridItemKind.Placeholder)
        }
        flattened.chunked(4)
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        itemGroupsWithAdd.forEach { rowItems ->
            val containsActivePrimary = rowItems.any {
                (it.kind as? CategoryGridItemKind.Category)?.category?.id == activePrimary?.id
            }

            RootCategoryRow(
                items = rowItems.map { item ->
                    val category = (item.kind as? CategoryGridItemKind.Category)?.category
                    if (category != null) {
                        item.copy(isSelected = category.id == selectedPrimaryId)
                    } else {
                        item
                    }
                },
                accentColor = resolvedAccentColor,
                onCategorySelected = onCategorySelected,
                onAddPrimaryCategory = onAddPrimaryCategory,
            )

            if (containsActivePrimary && activePrimary != null) {
                SecondaryCategorySection(
                    primaryCategory = activePrimary,
                    secondaryCategories = secondaryByParent[activePrimary.id].orEmpty(),
                    selectedCategoryId = selectedCategoryId,
                    onCategorySelected = onCategorySelected,
                    onAddSecondaryCategory = onAddSecondaryCategory,
                    accentColor = resolvedAccentColor,
                )
            }
        }
    }
}

private data class CategoryGridItem(
    val kind: CategoryGridItemKind,
    val isSelected: Boolean,
) {
    constructor(kind: CategoryGridItemKind) : this(kind = kind, isSelected = false)
}

private sealed interface CategoryGridItemKind {
    data class Category(val category: com.diandian.bookkeeping.core.model.Category) : CategoryGridItemKind
    data object AddPrimary : CategoryGridItemKind
    data object Placeholder : CategoryGridItemKind
}

@Composable
private fun RootCategoryRow(
    items: List<CategoryGridItem>,
    accentColor: Color,
    onCategorySelected: (Long) -> Unit,
    onAddPrimaryCategory: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(modifier = modifier.fillMaxWidth()) {
        val compactGrid = maxWidth < 360.dp
        val horizontalSpacing = if (compactGrid) 4.dp else 6.dp

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(horizontalSpacing),
        ) {
            repeat(4) { index ->
                val item = items.getOrNull(index)
                when (val kind = item?.kind) {
                    null, CategoryGridItemKind.Placeholder -> Spacer(modifier = Modifier.weight(1f))
                    is CategoryGridItemKind.Category -> {
                        CategoryItem(
                            category = kind.category,
                            isSelected = item.isSelected,
                            itemHeight = if (compactGrid) 74.dp else 80.dp,
                            compact = compactGrid,
                            accentColor = accentColor,
                            onClick = { onCategorySelected(kind.category.id) },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    CategoryGridItemKind.AddPrimary -> {
                        AddCategoryItem(
                            label = "新增一级",
                            itemHeight = if (compactGrid) 74.dp else 80.dp,
                            compact = compactGrid,
                            accentColor = accentColor,
                            onClick = onAddPrimaryCategory,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SecondaryCategorySection(
    primaryCategory: Category,
    secondaryCategories: List<Category>,
    selectedCategoryId: Long,
    onCategorySelected: (Long) -> Unit,
    onAddSecondaryCategory: (Long) -> Unit,
    accentColor: Color,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = accentColor.copy(alpha = 0.08f),
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = primaryCategory.name,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                secondaryCategories.forEach { category ->
                    FilterChip(
                        selected = selectedCategoryId == category.id,
                        onClick = { onCategorySelected(category.id) },
                        label = { Text(category.name) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accentColor.copy(alpha = 0.14f),
                            selectedLabelColor = accentColor,
                            selectedLeadingIconColor = accentColor,
                        ),
                    )
                }
                SecondaryActionChip(
                    text = "新增二级",
                    accentColor = accentColor,
                    onClick = { onAddSecondaryCategory(primaryCategory.id) },
                )
            }
        }
    }
}

@Composable
private fun SecondaryActionChip(
    text: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .background(accentColor.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelMedium,
        color = accentColor,
    )
}

@Composable
private fun AddCategoryItem(
    label: String,
    itemHeight: Dp,
    compact: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(itemHeight)
            .clip(RoundedCornerShape(22.dp))
            .background(accentColor.copy(alpha = 0.07f))
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 2.dp else 4.dp, vertical = if (compact) 6.dp else 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(if (compact) 40.dp else 44.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Filled.Add,
                contentDescription = label,
                modifier = Modifier.size(if (compact) 18.dp else 20.dp),
                tint = accentColor,
            )
        }
        Spacer(modifier = Modifier.height(if (compact) 3.dp else 4.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(
                fontSize = if (compact) 10.sp else 11.sp,
                lineHeight = if (compact) 12.sp else 13.sp,
            ),
            fontWeight = FontWeight.Medium,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 22.dp else 26.dp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            color = accentColor,
        )
    }
}

@Composable
private fun CategoryItem(
    category: Category,
    isSelected: Boolean,
    itemHeight: Dp,
    compact: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isTextIcon = IconMapper.isTextIcon(category.icon)
    val iconContainerSize = if (compact) 40.dp else 44.dp
    val iconSize = if (isTextIcon) {
        if (compact) 16.dp else 18.dp
    } else {
        if (compact) 18.dp else 20.dp
    }
    val iconTextStyle = if (isTextIcon) {
        TextStyle(
            fontSize = if (compact) 13.sp else 14.sp,
            lineHeight = if (compact) 13.sp else 14.sp,
            fontWeight = FontWeight.Medium,
        )
    } else {
        MaterialTheme.typography.labelLarge
    }
    val useCompactLabel = needsAdaptiveLabel(category.name)
    val labelStyle = if (useCompactLabel) {
        MaterialTheme.typography.labelSmall.copy(
            fontSize = if (compact) 9.sp else 10.sp,
            lineHeight = if (compact) 11.sp else 12.sp,
        )
    } else {
        MaterialTheme.typography.bodySmall.copy(
            fontSize = if (compact) 10.sp else 11.sp,
            lineHeight = if (compact) 12.sp else 13.sp,
        )
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(itemHeight)
            .clip(RoundedCornerShape(22.dp))
            .background(
                if (isSelected) accentColor.copy(alpha = 0.05f)
                else Color.Transparent,
            )
            .clickable(onClick = onClick)
            .padding(horizontal = if (compact) 2.dp else 4.dp, vertical = if (compact) 6.dp else 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(iconContainerSize)
                .clip(CircleShape)
                .background(
                    if (isSelected) accentColor.copy(alpha = 0.15f)
                    else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.22f),
                ),
            contentAlignment = Alignment.Center,
        ) {
            MappedIcon(
                iconName = category.icon,
                contentDescription = category.name,
                modifier = Modifier.size(iconSize),
                tint = if (isSelected) accentColor
                else MaterialTheme.colorScheme.onSurfaceVariant,
                textStyle = iconTextStyle,
            )
        }
        Spacer(modifier = Modifier.height(if (compact) 3.dp else 4.dp))
        Text(
            text = category.name,
            style = labelStyle,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier
                .fillMaxWidth()
                .height(if (compact) 22.dp else 26.dp),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            color = if (isSelected) accentColor
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

private fun needsAdaptiveLabel(name: String): Boolean {
    val trimmed = name.trim()
    if (trimmed.isEmpty()) return false

    val codePointCount = trimmed.codePointCount(0, trimmed.length)
    val containsAsciiLetterOrDigit = trimmed.any { it.code <= 0x7F && it.isLetterOrDigit() }
    return codePointCount >= 4 || containsAsciiLetterOrDigit
}
