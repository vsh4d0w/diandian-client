package com.diandian.bookkeeping.feature.account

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.common.AmountUtils
import com.diandian.bookkeeping.core.model.Account
import com.diandian.bookkeeping.core.ui.component.IconMapper
import com.diandian.bookkeeping.core.ui.component.MappedIcon
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold
import com.diandian.bookkeeping.core.ui.component.SettingsActionRow
import com.diandian.bookkeeping.core.ui.theme.AccountNature
import com.diandian.bookkeeping.core.ui.theme.accountIconColors
import com.diandian.bookkeeping.core.ui.theme.accountNatureForIcon
import com.diandian.bookkeeping.feature.account.component.AccountDialog

@Composable
fun AccountScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountViewModel = hiltViewModel(),
) {
    val accounts by viewModel.accounts.collectAsStateWithLifecycle()
    val computedBalances by viewModel.computedBalances.collectAsStateWithLifecycle()
    val showAddDialog by viewModel.showAddDialog.collectAsStateWithLifecycle()
    val showEditDialog by viewModel.showEditDialog.collectAsStateWithLifecycle()
    val showDeleteDialog by viewModel.showDeleteDialog.collectAsStateWithLifecycle()
    val editingAccount by viewModel.editingAccount.collectAsStateWithLifecycle()
    val deleteError by viewModel.deleteError.collectAsStateWithLifecycle()
    val totalBalance = accounts.sumOf { account -> computedBalances[account.id] ?: account.balance }

    SecondaryPageScaffold(
        title = "账户管理",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        showTitle = false,
    ) { padding ->
        ResponsivePageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 760.dp,
            topPadding = 10.dp,
        ) {
            AccountSummaryCard(
                accountCount = accounts.size,
                totalBalance = totalBalance,
            )

            ResponsiveSectionCard(
                title = "账户列表",
                headerTrailingContent = {
                    TextButton(onClick = viewModel::onShowAddDialog) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "新增账户",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("新增账户")
                    }
                },
            ) {
                if (accounts.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Text(
                            text = "空空如也",
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        TextButton(onClick = viewModel::onShowAddDialog) {
                            Text("立即新增账户")
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        accounts.forEach { account ->
                            AccountListRow(
                                account = account,
                                computedBalance = computedBalances[account.id],
                                onEdit = { viewModel.onShowEditDialog(account) },
                                onDelete = { viewModel.onShowDeleteDialog(account) },
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AccountDialog(
            title = "新增账户",
            onConfirm = { name, icon, balance -> viewModel.addAccount(name, icon, balance) },
            onDismiss = viewModel::onDismissAddDialog,
        )
    }

    if (showEditDialog && editingAccount != null) {
        AccountDialog(
            title = "编辑账户",
            initialName = editingAccount!!.name,
            initialIcon = editingAccount!!.icon,
            initialBalance = editingAccount!!.balance,
            onConfirm = { name, icon, balance -> viewModel.updateAccount(name, icon, balance) },
            onDismiss = viewModel::onDismissEditDialog,
        )
    }

    if (showDeleteDialog && editingAccount != null) {
        AlertDialog(
            onDismissRequest = viewModel::onDismissDeleteDialog,
            title = { Text("删除账户") },
            text = {
                Column {
                    Text("确定要删除「${editingAccount!!.name}」吗？")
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
                TextButton(onClick = viewModel::deleteAccount) {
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
private fun AccountSummaryCard(
    accountCount: Int,
    totalBalance: Long,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalArrangement = Arrangement.spacedBy(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                MappedIcon(
                    iconName = "account_balance_wallet",
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "账户总览",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                    )
                    AccountSummaryBadge(value = "$accountCount", label = "账户数")
                }
                Text(
                    text = AmountUtils.toDisplayString(totalBalance),
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
        }
    }
}

@Composable
private fun AccountListRow(
    account: Account,
    computedBalance: Long?,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val displayBalance = computedBalance ?: account.balance
    val accountNature = accountNatureForIcon(account.icon)
    val iconColors = accountIconColors(account.icon)

    SettingsActionRow(
        title = account.name,
        subtitle = "${accountNatureLabel(accountNature)} · ${IconMapper.getIconLabel(account.icon)}",
        modifier = modifier.fillMaxWidth(),
        onClick = onEdit,
        leadingContainerColor = iconColors.containerColor,
        leadingContentColor = iconColors.contentColor,
        leadingContent = {
            MappedIcon(
                iconName = account.icon,
                contentDescription = account.name,
                preserveOriginalColorsForDrawable = iconColors.preserveOriginalColorsForDrawable,
            )
        },
        trailingContent = {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = AmountUtils.toDisplayString(displayBalance),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.End,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AccountInlineAction(
                        icon = Icons.Filled.Edit,
                        contentDescription = "编辑",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        onClick = onEdit,
                    )
                    AccountInlineAction(
                        icon = Icons.Filled.Delete,
                        contentDescription = "删除",
                        tint = MaterialTheme.colorScheme.error,
                        onClick = onDelete,
                    )
                }
            }
        },
    )
}

@Composable
private fun AccountInlineAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .size(34.dp)
            .background(
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.46f),
                shape = CircleShape,
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            modifier = Modifier.size(18.dp),
            tint = tint,
        )
    }
}

@Composable
private fun AccountSummaryBadge(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.1f),
        ),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
            )
        }
    }
}

private fun accountNatureLabel(accountNature: AccountNature): String = when (accountNature) {
    AccountNature.NORMAL -> "日常资金"
    AccountNature.CREDIT -> "信用账户"
    AccountNature.PAYMENT_PLATFORM -> "支付平台"
    AccountNature.INVESTMENT -> "投资理财"
    AccountNature.PREPAID -> "储值卡类"
    AccountNature.DEBT -> "债务往来"
}
