package com.diandian.bookkeeping.feature.account.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.diandian.bookkeeping.core.common.AmountUtils
import com.diandian.bookkeeping.core.ui.component.AccountIconPicker
import com.diandian.bookkeeping.core.ui.component.AppTextField
import com.diandian.bookkeeping.core.ui.component.AppTextFieldLabel
import com.diandian.bookkeeping.core.ui.component.IconAvatar
import com.diandian.bookkeeping.core.ui.component.IconMapper
import com.diandian.bookkeeping.core.ui.theme.accountIconColors

@Composable
fun AccountDialog(
    title: String,
    initialName: String = "",
    initialIcon: String = "cash_account",
    initialBalance: Long = 0L,
    onConfirm: (name: String, icon: String, balance: Long) -> Unit,
    onDismiss: () -> Unit,
) {
    var name by remember { mutableStateOf(initialName) }
    var selectedIcon by remember { mutableStateOf(initialIcon.ifBlank { "cash_account" }) }
    var balanceText by remember { mutableStateOf(if (initialBalance == 0L) "" else AmountUtils.toYuanString(initialBalance)) }
    val previewBalance = AmountUtils.toLong(balanceText)
    val trimmedName = name.trim()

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
                    label = { AppTextFieldLabel("账户名称") },
                    placeholder = { Text("例如：招商储蓄卡") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                AppTextField(
                    value = balanceText,
                    onValueChange = { balanceText = it },
                    label = { AppTextFieldLabel("余额") },
                    placeholder = { Text("0.00") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                AccountPreviewCard(
                    name = trimmedName,
                    icon = selectedIcon,
                    previewBalance = previewBalance,
                )
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "选择图标",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text(
                        text = "按账户用途分组展示，和账户页展示保持一致",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                AccountIconPicker(
                    groups = IconMapper.getAccountIconGroups(),
                    selectedIcon = selectedIcon,
                    onIconSelected = { selectedIcon = it },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val balance = if (balanceText.isBlank()) 0L else AmountUtils.toLong(balanceText)
                    onConfirm(trimmedName, selectedIcon, balance)
                },
                enabled = trimmedName.isNotBlank(),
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
private fun AccountPreviewCard(
    name: String,
    icon: String,
    previewBalance: Long,
    modifier: Modifier = Modifier,
) {
    val iconColors = accountIconColors(icon)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            androidx.compose.foundation.layout.Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                IconAvatar(
                    iconName = icon,
                    contentDescription = name.ifBlank { "账户图标预览" },
                    modifier = Modifier.size(52.dp),
                    containerColor = iconColors.containerColor,
                    contentColor = iconColors.contentColor,
                    iconSize = 26.dp,
                    textStyle = MaterialTheme.typography.titleMedium,
                    preserveOriginalColorsForDrawable = iconColors.preserveOriginalColorsForDrawable,
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = name.ifBlank { "未命名账户" },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                    Text(
                        text = "当前图标：${IconMapper.getIconLabel(icon)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.74f),
                    )
                }
            }

            Text(
                text = "预设余额 ${AmountUtils.toDisplayString(previewBalance)}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}
