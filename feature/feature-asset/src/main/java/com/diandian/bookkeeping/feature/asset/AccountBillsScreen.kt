package com.diandian.bookkeeping.feature.asset

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.ui.component.AppBillListRow
import com.diandian.bookkeeping.core.ui.component.EmptyStateView
import com.diandian.bookkeeping.core.ui.component.ResponsiveLazyPageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContentWidth
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold

@Composable
fun AccountBillsScreen(
    onNavigateBack: () -> Unit,
    onBillItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountBillsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val accountName = uiState.account?.name ?: "账户账单"

    SecondaryPageScaffold(
        title = accountName,
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    ) { padding ->
        ResponsiveLazyPageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 760.dp,
            topPadding = 10.dp,
        ) {
            if (uiState.account != null) {
                item {
                    ResponsivePageContentWidth {
                        ResponsiveSectionCard(
                            title = "账户概览",
                        ) {
                            Text(
                                text = "${uiState.bills.size}",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                            Text(
                                text = "相关账单数",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            item {
                ResponsivePageContentWidth {
                    ResponsiveSectionCard(
                        title = "相关账单",
                        subtitle = when {
                            uiState.account == null -> "当前账户不存在或已被删除"
                            uiState.bills.isEmpty() -> "该账户下暂无相关账单"
                            else -> "向下滚动查看全部结果"
                        },
                    ) {
                        when {
                            uiState.account == null -> {
                                EmptyStateView(
                                    message = "未找到该账户",
                                    modifier = Modifier.padding(vertical = 20.dp),
                                )
                            }

                            uiState.bills.isEmpty() -> {
                                EmptyStateView(
                                    message = "该账户下暂无相关账单",
                                    modifier = Modifier.padding(vertical = 20.dp),
                                )
                            }

                            else -> {
                                Text(
                                    text = "点击任意账单可查看详情",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }

            items(uiState.bills, key = { it.bill.id }) { item ->
                ResponsivePageContentWidth {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(24.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    ) {
                        AppBillListRow(
                            billType = item.displayType,
                            iconName = item.categoryIcon,
                            primaryText = item.primaryText,
                            secondaryText = item.secondaryText,
                            amount = item.bill.amount,
                            isAmountVisible = true,
                            accountName = item.accountBadgeText,
                            showExcludeFromIncomeExpenseBadge = item.bill.excludeFromIncomeExpense,
                            labels = item.labels,
                            onClick = { onBillItemClick(item.bill.id) },
                            semanticsDescription = item.semanticsDescription,
                        )
                    }
                }
            }
        }
    }
}
