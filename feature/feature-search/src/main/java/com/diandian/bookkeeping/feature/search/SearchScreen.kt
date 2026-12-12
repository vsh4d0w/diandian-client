package com.diandian.bookkeeping.feature.search

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.common.AmountUtils
import com.diandian.bookkeeping.core.common.DateUtils
import com.diandian.bookkeeping.core.model.BillItemUiModel
import com.diandian.bookkeeping.core.ui.component.AppBillListRow
import com.diandian.bookkeeping.core.ui.component.AppTextField
import com.diandian.bookkeeping.core.ui.component.AppTextFieldLabel
import com.diandian.bookkeeping.core.ui.component.EmptyStateView
import com.diandian.bookkeeping.core.ui.component.ResponsiveLazyPageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContentWidth
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold

@Composable
fun SearchScreen(
    onNavigateBack: () -> Unit,
    onBillItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val keyword by viewModel.keyword.collectAsStateWithLifecycle()
    val searchResults by viewModel.searchResults.collectAsStateWithLifecycle()

    SecondaryPageScaffold(
        title = "搜索账单",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        showTitle = false,
    ) { padding ->
        ResponsiveLazyPageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 760.dp,
            topPadding = 10.dp,
        ) {
            item {
                ResponsivePageContentWidth {
                    ResponsiveSectionCard(
                        headerTrailingContent = if (keyword.isNotBlank()) {
                            {
                                TextButton(onClick = viewModel::clearKeyword) {
                                    Text("清空")
                                }
                            }
                        } else {
                            null
                        },
                    ) {
                        AppTextField(
                            value = keyword,
                            onValueChange = viewModel::onKeywordChange,
                            modifier = Modifier.fillMaxWidth(),
                            label = {
                                AppTextFieldLabel(text = "关键词")
                            },
                            placeholder = { Text("输入关键词搜索账单") },
                            leadingIcon = {
                                Icon(Icons.Filled.Search, contentDescription = null)
                            },
                            trailingIcon = {
                                if (keyword.isNotEmpty()) {
                                    IconButton(onClick = viewModel::clearKeyword) {
                                        Icon(Icons.Filled.Clear, contentDescription = "清除")
                                    }
                                }
                            },
                            singleLine = true,
                        )
                    }
                }
            }

            item {
                ResponsivePageContentWidth {
                    ResponsiveSectionCard(
                        title = "搜索结果",
                        subtitle = if (searchResults.isEmpty()) {
                            if (keyword.isBlank()) {
                                "暂时还没有账单记录"
                            } else {
                                "没有匹配到相关账单"
                            }
                        } else {
                            "共 ${searchResults.size} 条，向下滚动查看全部结果"
                        },
                    ) {
                        if (searchResults.isEmpty()) {
                            EmptyStateView(
                                message = if (keyword.isBlank()) {
                                    "暂无账单记录"
                                } else {
                                    "暂无匹配的搜索结果"
                                },
                                icon = Icons.Filled.Search,
                                modifier = Modifier.padding(vertical = 20.dp),
                            )
                        } else {
                            Text(
                                text = "点击任意账单可查看详情",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }
            }

            items(searchResults, key = { it.bill.id }) { item ->
                ResponsivePageContentWidth {
                    SearchResultItem(
                        billItem = item,
                        onClick = { onBillItemClick(item.bill.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultItem(
    billItem: BillItemUiModel,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        AppBillListRow(
            billType = billItem.bill.type,
            iconName = billItem.categoryIcon,
            primaryText = billItem.categoryName,
            secondaryText = buildSearchResultSecondaryText(billItem),
            amount = billItem.bill.amount,
            isAmountVisible = true,
            accountName = billItem.accountName,
            showExcludeFromIncomeExpenseBadge = billItem.bill.excludeFromIncomeExpense,
            labels = billItem.labels,
            onClick = onClick,
            semanticsDescription = buildSearchResultDescription(billItem),
        )
    }
}

private fun buildSearchResultDescription(billItem: BillItemUiModel): String {
    val notePart = billItem.bill.note
        ?.takeIf { it.isNotBlank() }
        ?.let { "，备注 $it" }
        .orEmpty()
    val excludePart = if (billItem.bill.excludeFromIncomeExpense) "，不计入收支" else ""
    return "${billItem.categoryName}，${AmountUtils.toDisplayString(billItem.bill.amount)}，${DateUtils.formatDateTime(billItem.bill.date)}$notePart$excludePart"
}

private fun buildSearchResultSecondaryText(billItem: BillItemUiModel): String {
    val timeText = DateUtils.formatDateTime(billItem.bill.date)
    val note = billItem.bill.note?.takeIf { it.isNotBlank() }
    return if (note != null) "$note · $timeText" else timeText
}
