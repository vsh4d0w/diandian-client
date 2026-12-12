package com.diandian.bookkeeping.feature.home.calendar

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.common.AmountUtils
import com.diandian.bookkeeping.core.model.BillItemUiModel
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.ui.component.AppBillListRow
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.topSafeDrawingPadding
import com.diandian.bookkeeping.core.ui.theme.AppColors

private val WeekdayHeaders = listOf("一", "二", "三", "四", "五", "六", "日")

@Composable
fun CalendarScreen(
    onBillItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CalendarViewModel = hiltViewModel(),
) {
    val monthLabel by viewModel.monthLabel.collectAsStateWithLifecycle()
    val daysInMonth by viewModel.daysInMonth.collectAsStateWithLifecycle()
    val firstDayOffset by viewModel.firstDayOfWeekOffset.collectAsStateWithLifecycle()
    val selectedDay by viewModel.selectedDay.collectAsStateWithLifecycle()
    val todayDay by viewModel.todayDay.collectAsStateWithLifecycle()
    val dailyExpense by viewModel.dailyExpenseTotals.collectAsStateWithLifecycle()
    val dailyIncome by viewModel.dailyIncomeTotals.collectAsStateWithLifecycle()
    val selectedDayBills by viewModel.selectedDayBills.collectAsStateWithLifecycle()

    val colorScheme = MaterialTheme.colorScheme

    ResponsivePageContainer(
        modifier = modifier
            .fillMaxSize()
            .topSafeDrawingPadding(),
        maxContentWidth = 760.dp,
        topPadding = 10.dp,
    ) {
        // Month header with navigation
        CalendarMonthHeader(
            monthLabel = monthLabel,
            onPrevious = viewModel::onPreviousMonth,
            onNext = viewModel::onNextMonth,
            onToday = viewModel::goToToday,
        )

        // Calendar grid card
        ResponsiveSectionCard {
            // Weekday headers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                WeekdayHeaders.forEach { day ->
                    Text(
                        text = day,
                        style = MaterialTheme.typography.labelMedium,
                        color = colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Calendar grid (rows of 7)
            val totalCells = firstDayOffset + daysInMonth
            val rows = (totalCells + 6) / 7

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                for (row in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                    ) {
                        for (col in 0 until 7) {
                            val cellIndex = row * 7 + col
                            val dayNum = cellIndex - firstDayOffset + 1

                            if (dayNum in 1..daysInMonth) {
                                val isSelected = dayNum == selectedDay
                                val isToday = dayNum == todayDay
                                val expenseAmount = dailyExpense[dayNum] ?: 0L
                                val incomeAmount = dailyIncome[dayNum] ?: 0L

                                CalendarDayCell(
                                    day = dayNum,
                                    isSelected = isSelected,
                                    isToday = isToday,
                                    expenseAmount = expenseAmount,
                                    incomeAmount = incomeAmount,
                                    onClick = { viewModel.onDaySelected(dayNum) },
                                    modifier = Modifier.weight(1f),
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Selected day bill list
        if (selectedDayBills.isNotEmpty()) {
            ResponsiveSectionCard(
                title = "${selectedDay}日账单",
                subtitle = "${selectedDayBills.size} 笔记录",
            ) {
                selectedDayBills.forEach { billItem ->
                    AppBillListRow(
                        billType = billItem.bill.type,
                        iconName = billItem.categoryIcon,
                        primaryText = billItem.categoryName,
                        secondaryText = billItem.bill.note ?: "",
                        amount = billItem.bill.amount,
                        isAmountVisible = true,
                        accountName = billItem.accountName,
                        showExcludeFromIncomeExpenseBadge = billItem.bill.excludeFromIncomeExpense,
                        labels = billItem.labels,
                        onClick = { onBillItemClick(billItem.bill.id) },
                    )
                }
            }
        } else {
            ResponsiveSectionCard {
                Text(
                    text = "${selectedDay}日暂无账单记录",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 24.dp),
                )
            }
        }
    }
}

@Composable
private fun CalendarMonthHeader(
    monthLabel: String,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPrevious) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "上个月",
                )
            }
            Text(
                text = monthLabel,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            IconButton(onClick = onNext) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "下个月",
                )
            }
        }
        TextButton(onClick = onToday) {
            Text("今天")
        }
    }
}

@Composable
private fun CalendarDayCell(
    day: Int,
    isSelected: Boolean,
    isToday: Boolean,
    expenseAmount: Long,
    incomeAmount: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val bgColor = when {
        isSelected -> colorScheme.primary
        else -> androidx.compose.ui.graphics.Color.Transparent
    }
    val textColor = when {
        isSelected -> colorScheme.onPrimary
        isToday -> colorScheme.primary
        else -> colorScheme.onSurface
    }
    val fontWeight = if (isToday || isSelected) FontWeight.Bold else FontWeight.Normal
    val hasRecord = expenseAmount > 0L || incomeAmount > 0L

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 2.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = day.toString(),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = fontWeight,
                color = textColor,
            )
        }

        if (hasRecord) {
            val netAmount = incomeAmount - expenseAmount
            val netText = if (netAmount >= 0) {
                "+${AmountUtils.toCompactString(netAmount)}"
            } else {
                AmountUtils.toCompactString(netAmount)
            }
            val netColor = if (isSelected) {
                colorScheme.onPrimary.copy(alpha = 0.8f)
            } else if (netAmount >= 0) {
                AppColors.IncomeGreen
            } else {
                AppColors.ExpenseNeutral
            }

            Text(
                text = netText,
                style = MaterialTheme.typography.labelSmall,
                color = netColor,
                maxLines = 1,
                fontSize = 8.sp,
                lineHeight = 10.sp,
            )
        } else {
            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}
