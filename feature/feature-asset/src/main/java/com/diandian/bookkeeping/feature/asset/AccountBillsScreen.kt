package com.diandian.bookkeeping.feature.asset

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.ui.component.AppBillListRow
import com.diandian.bookkeeping.core.ui.component.AppTextField
import com.diandian.bookkeeping.core.ui.component.AppTextFieldLabel
import com.diandian.bookkeeping.core.ui.component.EmptyStateView
import com.diandian.bookkeeping.core.ui.component.ResponsiveLazyPageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContentWidth
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold

@Composable
fun AccountBillsScreen(
    onNavigateBack: () -> Unit,
    onBillItemClick: (Long) -> Unit,
    onAddBill: () -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: AccountBillsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val accountName = uiState.account?.name ?: "账户账单"

    SecondaryPageScaffold(
        title = accountName,
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        floatingActionButton = {
            if (uiState.account != null) {
                FloatingActionButton(
                    onClick = onAddBill,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = "记一笔",
                    )
                }
            }
        },
    ) { padding ->
        ResponsiveLazyPageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 760.dp,
            topPadding = 10.dp,
            bottomPadding = 88.dp,
        ) {
            item {
                ResponsivePageContentWidth {
                    ResponsiveSectionCard {
                        AppTextField(
                            value = uiState.keyword,
                            onValueChange = viewModel::onSearchKeywordChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                AppTextFieldLabel(text = "搜索账单")
                            },
                            placeholder = { Text("输入关键词搜索本账户账单") },
                            leadingIcon = {
                                Icon(Icons.Filled.Search, contentDescription = null)
                            },
                            trailingIcon = {
                                if (uiState.keyword.isNotEmpty()) {
                                    IconButton(onClick = viewModel::clearSearchKeyword) {
                                        Icon(Icons.Filled.Clear, contentDescription = "清除")
                                    }
                                }
                            },
                            singleLine = true,
                        )
                    }
                }
            }

            if (uiState.account != null) {
                item {
                    ResponsivePageContentWidth {
                        AccountBillsResultHeader(
                            totalCount = uiState.totalCount,
                            resultCount = uiState.bills.size,
                            isSearching = uiState.keyword.isNotBlank(),
                        )
                    }
                }
            }

            when {
                uiState.account == null -> {
                    item {
                        ResponsivePageContentWidth {
                            EmptyStateView(
                                message = "未找到该账户",
                                modifier = Modifier.padding(vertical = 20.dp),
                            )
                        }
                    }
                }

                uiState.totalCount == 0 -> {
                    item {
                        ResponsivePageContentWidth {
                            EmptyStateView(
                                message = "该账户下暂无相关账单",
                                modifier = Modifier.padding(vertical = 20.dp),
                            )
                        }
                    }
                }

                uiState.bills.isEmpty() -> {
                    item {
                        ResponsivePageContentWidth {
                            EmptyStateView(
                                message = "没有找到匹配的账单",
                                icon = Icons.Filled.Search,
                                modifier = Modifier.padding(vertical = 20.dp),
                            )
                        }
                    }
                }

                else -> {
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
    }
}

@Composable
private fun AccountBillsResultHeader(
    totalCount: Int,
    resultCount: Int,
    isSearching: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = "相关账单",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = if (isSearching) "找到 $resultCount 条 · 共 $totalCount 条" else "共 $totalCount 条",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
