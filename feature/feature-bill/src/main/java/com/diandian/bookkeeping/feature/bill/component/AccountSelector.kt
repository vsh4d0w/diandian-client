package com.diandian.bookkeeping.feature.bill.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.diandian.bookkeeping.core.model.Account
import com.diandian.bookkeeping.core.ui.component.IconAvatar
import com.diandian.bookkeeping.core.ui.theme.accountIconColors

@Composable
fun AccountSelector(
    accounts: List<Account>,
    selectedAccountId: Long,
    onAccountSelected: (Long) -> Unit,
    modifier: Modifier = Modifier,
    showEmptyOption: Boolean = false,
    emptyOptionLabel: String = "未选择",
    accentColor: Color? = null,
    compact: Boolean = false,
) {
    val resolvedAccentColor = accentColor ?: MaterialTheme.colorScheme.primary
    val horizontalPadding = if (compact) 0.dp else 4.dp
    val spacing = if (compact) 8.dp else 10.dp

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
        if (showEmptyOption) {
            item(key = "empty-option") {
                EmptyAccountOption(
                    label = emptyOptionLabel,
                    selected = selectedAccountId <= 0L,
                    accentColor = resolvedAccentColor,
                    onClick = { onAccountSelected(-1L) },
                )
            }
        }
        items(
            items = accounts,
            key = { it.id },
        ) { account ->
            val isSelected = account.id == selectedAccountId
            AccountOptionCard(
                account = account,
                selected = isSelected,
                accentColor = resolvedAccentColor,
                onClick = { onAccountSelected(account.id) },
                compact = compact,
            )
        }
    }
}

@Composable
private fun EmptyAccountOption(
    label: String,
    selected: Boolean,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (selected) accentColor.copy(alpha = 0.12f) else MaterialTheme.colorScheme.surface,
            )
            .border(
                width = 1.dp,
                color = if (selected) accentColor.copy(alpha = 0.3f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
                shape = RoundedCornerShape(20.dp),
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(accentColor.copy(alpha = 0.12f)),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) accentColor else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun AccountOptionCard(
    account: Account,
    selected: Boolean,
    accentColor: Color,
    compact: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val iconColors = accountIconColors(account.icon)
    val containerColor = if (selected) {
        accentColor.copy(alpha = 0.12f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val borderColor = if (selected) {
        accentColor.copy(alpha = 0.3f)
    } else {
        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
    }

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(containerColor)
            .border(width = 1.dp, color = borderColor, shape = RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(
                horizontal = if (compact) 12.dp else 14.dp,
                vertical = if (compact) 10.dp else 12.dp,
            ),
        horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        IconAvatar(
            iconName = account.icon,
            contentDescription = account.name,
            modifier = Modifier.size(if (compact) 42.dp else 46.dp),
            containerColor = iconColors.containerColor,
            contentColor = iconColors.contentColor,
            iconSize = if (compact) 18.dp else 20.dp,
            preserveOriginalColorsForDrawable = iconColors.preserveOriginalColorsForDrawable,
        )
        Text(
            text = account.name,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
            color = if (selected) accentColor else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
