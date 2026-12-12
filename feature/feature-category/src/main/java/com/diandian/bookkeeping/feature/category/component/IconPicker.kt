package com.diandian.bookkeeping.feature.category.component

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.diandian.bookkeeping.core.ui.component.GroupedIconPicker
import com.diandian.bookkeeping.core.ui.component.IconMapper

@Composable
fun IconPicker(
    selectedIcon: String,
    onIconSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    GroupedIconPicker(
        groups = IconMapper.getCategoryIconGroups(),
        selectedIcon = selectedIcon,
        onIconSelected = onIconSelected,
        modifier = modifier,
    )
}
