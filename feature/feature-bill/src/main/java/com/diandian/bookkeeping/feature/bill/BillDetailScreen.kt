package com.diandian.bookkeeping.feature.bill

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.common.DateUtils
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.ui.component.AmountText
import com.diandian.bookkeeping.core.ui.component.IconAvatar
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsivePageHeader
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold
import com.diandian.bookkeeping.core.ui.theme.billTypeIconColors

@Composable
fun BillDetailScreen(
    onNavigateBack: () -> Unit,
    onNavigateToEdit: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: BillDetailViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isDeleted) {
        if (uiState.isDeleted) onNavigateBack()
    }

    var showDeleteDialog by remember { mutableStateOf(false) }

    val bill = uiState.bill
    val category = uiState.category
    val categoryDisplayName = uiState.categoryDisplayName
    val account = uiState.account
    val targetAccount = uiState.targetAccount

    SecondaryPageScaffold(
        title = "账单详情",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        showTitle = false,
        bottomBar = {
            if (bill != null) {
                BillDetailActionBar(
                    onDeleteClick = { showDeleteDialog = true },
                    onEditClick = { onNavigateToEdit(bill.id) },
                )
            }
        },
    ) { padding ->
        ResponsivePageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 720.dp,
            topPadding = 10.dp,
        ) {
            if (bill == null) {
                ResponsivePageHeader(
                    title = "账单详情",
                    subtitle = "正在读取账单、分类和账户信息",
                    badge = "加载中",
                )
                ResponsiveSectionCard(
                    title = "请稍候",
                    subtitle = "数据准备完成后会显示完整记录内容",
                ) {
                    Text(
                        text = "正在加载账单详情。",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            } else {
                ResponsivePageHeader(
                    title = categoryDisplayName ?: if (bill.type == BillType.TRANSFER) "转账" else "账单详情",
                    subtitle = DateUtils.formatDateTime(bill.date),
                    badge = billTypeLabel(bill.type),
                )

                BillOverviewCard(
                    categoryName = categoryDisplayName,
                    categoryIcon = category?.icon,
                    amount = bill.amount,
                    billType = bill.type,
                    accountName = account?.name,
                    targetAccountName = targetAccount?.name,
                )

                ResponsiveSectionCard(
                    title = "记录信息",
                    subtitle = "核对类型、账户和时间等基础信息",
                ) {
                    DetailRow(label = "类型", value = billTypeLabel(bill.type))
                    if (categoryDisplayName != null) {
                        DetailRow(label = "分类", value = categoryDisplayName)
                    }
                    if (bill.type == BillType.TRANSFER) {
                        account?.let {
                            DetailRow(label = "转出账户", value = it.name)
                        }
                        targetAccount?.let {
                            DetailRow(label = "转入账户", value = it.name)
                        }
                    } else {
                        account?.let {
                            DetailRow(label = "账户", value = it.name)
                        }
                        DetailRow(
                            label = "收支统计",
                            value = if (bill.excludeFromIncomeExpense) "不计入收支" else "计入收支",
                        )
                    }
                    DetailRow(label = "日期", value = DateUtils.formatDateTime(bill.date))
                }

                if (!bill.note.isNullOrBlank()) {
                    ResponsiveSectionCard(
                        title = "备注",
                        subtitle = "本次记录的补充说明",
                    ) {
                        Text(
                            text = bill.note!!,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("确认删除") },
            text = { Text("确定要删除这笔账单吗？删除后无法恢复。") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteBill()
                        showDeleteDialog = false
                    },
                ) { Text("删除", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("取消") }
            },
        )
    }
}

@Composable
private fun BillOverviewCard(
    categoryName: String?,
    categoryIcon: String?,
    amount: Long,
    billType: BillType,
    accountName: String?,
    targetAccountName: String?,
    modifier: Modifier = Modifier,
) {
    val iconColors = billTypeIconColors(billType)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (!categoryName.isNullOrBlank() && !categoryIcon.isNullOrBlank()) {
                    IconAvatar(
                        iconName = categoryIcon,
                        contentDescription = categoryName,
                        modifier = Modifier.size(56.dp),
                        containerColor = iconColors.containerColor,
                        contentColor = iconColors.contentColor,
                        iconSize = 28.dp,
                        textStyle = MaterialTheme.typography.titleLarge,
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text(
                        text = categoryName ?: "未分类账单",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold,
                    )
                    Text(
                        text = billAccountSummary(
                            billType = billType,
                            accountName = accountName,
                            targetAccountName = targetAccountName,
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            AmountText(
                amount = amount,
                type = billType.value,
                style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
            )
        }
    }
}

@Composable
private fun BillDetailActionBar(
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 2.dp,
        shadowElevation = 4.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onDeleteClick,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error,
                ),
            ) {
                Icon(Icons.Filled.Delete, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("删除")
            }
            Button(
                onClick = onEditClick,
                modifier = Modifier.weight(1f),
            ) {
                Icon(Icons.Filled.Edit, contentDescription = null)
                Spacer(modifier = Modifier.width(4.dp))
                Text("编辑")
            }
        }
    }
}

@Composable
private fun DetailRow(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.width(72.dp),
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.End,
        )
    }
}

private fun billTypeLabel(billType: BillType): String = when (billType) {
    BillType.EXPENSE -> "支出"
    BillType.INCOME -> "收入"
    BillType.TRANSFER -> "转账"
}

private fun billAccountSummary(
    billType: BillType,
    accountName: String?,
    targetAccountName: String?,
): String = when (billType) {
    BillType.EXPENSE -> accountName?.let { "从 $it 支出" } ?: "暂未关联账户"
    BillType.INCOME -> accountName?.let { "入账到 $it" } ?: "暂未关联账户"
    BillType.TRANSFER -> when {
        !accountName.isNullOrBlank() && !targetAccountName.isNullOrBlank() -> "$accountName 转入 $targetAccountName"
        !accountName.isNullOrBlank() -> "从 $accountName 转出"
        else -> "转账记录"
    }
}
