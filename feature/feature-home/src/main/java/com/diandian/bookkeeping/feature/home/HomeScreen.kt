package com.diandian.bookkeeping.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.common.AmountUtils
import com.diandian.bookkeeping.core.common.DateUtils
import com.diandian.bookkeeping.core.model.BillItemUiModel
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.ui.component.AppBillListRow
import com.diandian.bookkeeping.core.ui.component.BrandHeader
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContentWidth
import com.diandian.bookkeeping.core.ui.component.topSafeDrawingPadding
import com.diandian.bookkeeping.core.ui.theme.AppColors
import com.diandian.bookkeeping.core.ui.theme.MonoAmountFontFamily
import com.diandian.bookkeeping.core.ui.theme.appOutlineVariant
import com.diandian.bookkeeping.core.ui.theme.appPageBackgroundEnd
import com.diandian.bookkeeping.core.ui.theme.appPageBackgroundStart
import com.diandian.bookkeeping.core.ui.theme.appPageSurface
import com.diandian.bookkeeping.core.ui.theme.appTintedSurface
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun HomeScreen(
    onNavigateToBill: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onBillItemClick: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val monthLabel by viewModel.monthLabel.collectAsStateWithLifecycle()
    val canNavigateNext by viewModel.canNavigateNext.collectAsStateWithLifecycle()
    val monthlyExpense by viewModel.monthlyExpense.collectAsStateWithLifecycle()
    val monthlyIncome by viewModel.monthlyIncome.collectAsStateWithLifecycle()
    val billItems by viewModel.billItems.collectAsStateWithLifecycle()
    val isAmountVisible by viewModel.isAmountVisible.collectAsStateWithLifecycle()

    HomeContent(
        monthLabel = monthLabel,
        monthlyExpense = monthlyExpense,
        monthlyIncome = monthlyIncome,
        billItems = billItems,
        isAmountVisible = isAmountVisible,
        canNavigateNext = canNavigateNext,
        onPreviousMonth = viewModel::onPreviousMonth,
        onNextMonth = viewModel::onNextMonth,
        onToggleAmountVisibility = viewModel::toggleAmountVisibility,
        onNavigateToBill = onNavigateToBill,
        onNavigateToSearch = onNavigateToSearch,
        onBillItemClick = onBillItemClick,
        modifier = modifier,
    )
}

private data class LedgerHomePalette(
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val heroStart: Color,
    val heroEnd: Color,
    val heroOutline: Color,
    val heroText: Color,
    val heroMutedText: Color,
    val cardColor: Color,
    val cardBorder: Color,
    val sectionTitle: Color,
    val subtleText: Color,
    val accountChip: Color,
    val accountText: Color,
    val accent: Color,
    val divider: Color,
)

private data class HomeBillSection(
    val date: LocalDate,
    val items: List<BillItemUiModel>,
)

@Composable
private fun HomeContent(
    monthLabel: String,
    monthlyExpense: Long,
    monthlyIncome: Long,
    billItems: List<BillItemUiModel>,
    isAmountVisible: Boolean,
    canNavigateNext: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToggleAmountVisibility: () -> Unit,
    onNavigateToBill: () -> Unit,
    onNavigateToSearch: () -> Unit,
    onBillItemClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
) {
    val palette = rememberLedgerHomePalette()
    val sections = remember(billItems) {
        billItems
            .groupBy { it.bill.date.toLocalDate() }
            .map { HomeBillSection(date = it.key, items = it.value) }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(palette.backgroundTop, palette.backgroundBottom),
                ),
            )
            .topSafeDrawingPadding(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 10.dp, bottom = 120.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp),
    ) {
        item {
            ResponsivePageContentWidth {
                BrandHeader(
                    title = "点点记账",
                    startContent = {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = palette.cardColor,
                            border = BorderStroke(1.dp, palette.cardBorder),
                        ) {
                            Text(
                                text = monthLabel,
                                style = MaterialTheme.typography.labelLarge,
                                color = palette.sectionTitle,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                            )
                        }
                    },
                    endContent = {
                        IconButton(
                            onClick = onNavigateToSearch,
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(palette.cardColor),
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Search,
                                contentDescription = "搜索账单",
                                tint = palette.sectionTitle,
                            )
                        }
                    },
                )
            }
        }

        item {
            ResponsivePageContentWidth {
                MonthlyHeroCard(
                    monthlyExpense = monthlyExpense,
                    monthlyIncome = monthlyIncome,
                    isAmountVisible = isAmountVisible,
                    canNavigateNext = canNavigateNext,
                    onPreviousMonth = onPreviousMonth,
                    onNextMonth = onNextMonth,
                    onToggleAmountVisibility = onToggleAmountVisibility,
                    palette = palette,
                )
            }
        }

        if (sections.isEmpty()) {
            item {
                ResponsivePageContentWidth {
                    EmptyLedgerCard(
                        monthLabel = monthLabel,
                        onNavigateToBill = onNavigateToBill,
                        palette = palette,
                    )
                }
            }
        } else {
            items(
                items = sections,
                key = { it.date.toString() },
            ) { section ->
                ResponsivePageContentWidth {
                    DayBillSectionCard(
                        section = section,
                        isAmountVisible = isAmountVisible,
                        onBillItemClick = onBillItemClick,
                        palette = palette,
                    )
                }
            }
        }
    }
}

@Composable
private fun MonthlyHeroCard(
    monthlyExpense: Long,
    monthlyIncome: Long,
    isAmountVisible: Boolean,
    canNavigateNext: Boolean,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToggleAmountVisibility: () -> Unit,
    palette: LedgerHomePalette,
    modifier: Modifier = Modifier,
) {
    val balance = monthlyIncome - monthlyExpense
    val swipeThresholdPx = with(LocalDensity.current) { 56.dp.toPx() }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(32.dp))
            .background(palette.heroStart)
            .border(BorderStroke(1.dp, palette.heroOutline), RoundedCornerShape(32.dp))
            .pointerInput(canNavigateNext) {
                var totalDrag = 0f
                detectHorizontalDragGestures(
                    onHorizontalDrag = { change, dragAmount ->
                        totalDrag += dragAmount
                        change.consume()
                    },
                    onDragCancel = {
                        totalDrag = 0f
                    },
                    onDragEnd = {
                        when {
                            totalDrag >= swipeThresholdPx -> onPreviousMonth()
                            totalDrag <= -swipeThresholdPx && canNavigateNext -> onNextMonth()
                        }
                        totalDrag = 0f
                    },
                )
            },
    ) {
        val compactWidth = maxWidth < 360.dp
        val contentPadding = if (compactWidth) 18.dp else 22.dp
        val amountStyle = if (compactWidth) {
            MaterialTheme.typography.headlineMedium.copy(fontFamily = MonoAmountFontFamily)
        } else {
            MaterialTheme.typography.headlineLarge.copy(fontFamily = MonoAmountFontFamily)
        }

        Column(
            modifier = Modifier.padding(contentPadding),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "账单概览",
                    style = if (compactWidth) MaterialTheme.typography.titleLarge else MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = palette.heroText,
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = palette.heroText.copy(alpha = 0.12f),
                ) {
                    Text(
                        text = "左右滑动切换",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.heroText.copy(alpha = 0.88f),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                IconButton(
                    onClick = onToggleAmountVisibility,
                    modifier = Modifier.size(34.dp),
                ) {
                    Icon(
                        imageVector = if (isAmountVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                        contentDescription = if (isAmountVisible) "隐藏金额" else "显示金额",
                        tint = palette.heroText,
                    )
                }
            }

            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "当月支出",
                    style = MaterialTheme.typography.bodyMedium,
                    color = palette.heroMutedText,
                )
                Text(
                    text = homeAmountText(monthlyExpense, isAmountVisible),
                    style = amountStyle,
                    fontWeight = FontWeight.Bold,
                    color = Color.Black,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (compactWidth) 8.dp else 10.dp),
            ) {
                HeroMetricCard(
                    label = "收入",
                    amount = homeAmountText(monthlyIncome, isAmountVisible),
                    amountColor = AppColors.IncomeGreen,
                    palette = palette,
                    compact = compactWidth,
                    modifier = Modifier.weight(1f),
                )
                HeroMetricCard(
                    label = "结余",
                    amount = homeAmountText(balance, isAmountVisible),
                    amountColor = Color.Black,
                    palette = palette,
                    compact = compactWidth,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun HeroMetricCard(
    label: String,
    amount: String,
    amountColor: Color,
    palette: LedgerHomePalette,
    compact: Boolean,
    modifier: Modifier = Modifier,
) {
    val labelStyle = if (compact) {
        MaterialTheme.typography.labelSmall
    } else {
        MaterialTheme.typography.labelMedium
    }
    val amountStyle = if (compact) {
        MaterialTheme.typography.titleSmall.copy(fontFamily = MonoAmountFontFamily)
    } else {
        MaterialTheme.typography.titleMedium.copy(fontFamily = MonoAmountFontFamily)
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(22.dp),
        color = palette.heroText.copy(alpha = 0.08f),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (compact) 12.dp else 14.dp,
                    vertical = if (compact) 10.dp else 12.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = label,
                style = labelStyle,
                color = palette.heroText.copy(alpha = 0.76f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = amount,
                style = amountStyle,
                fontWeight = FontWeight.Bold,
                color = amountColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DayBillSectionCard(
    section: HomeBillSection,
    isAmountVisible: Boolean,
    onBillItemClick: (Long) -> Unit,
    palette: LedgerHomePalette,
    modifier: Modifier = Modifier,
) {
    val dayExpense = section.items
        .filter { it.bill.type == BillType.EXPENSE && !it.bill.excludeFromIncomeExpense }
        .sumOf { it.bill.amount }
    val dayIncome = section.items
        .filter { it.bill.type == BillType.INCOME && !it.bill.excludeFromIncomeExpense }
        .sumOf { it.bill.amount }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.cardColor),
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 18.dp, top = 18.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = section.date.homePrimaryLabel(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.sectionTitle,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = section.date.homeSecondaryLabel(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.subtleText,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    if (dayIncome > 0) {
                        Text(
                            text = "收入 ${homeAmountText(dayIncome, isAmountVisible)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = AppColors.IncomeGreen,
                        )
                    }
                    if (dayExpense > 0) {
                        Text(
                            text = "支出 ${homeAmountText(dayExpense, isAmountVisible)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = AppColors.ExpenseNeutral,
                        )
                    }
                }
            }

            section.items.forEachIndexed { index, billItem ->
                BillListRow(
                    billItem = billItem,
                    isAmountVisible = isAmountVisible,
                    onClick = { onBillItemClick(billItem.bill.id) },
                )
                if (index < section.items.lastIndex) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .height(1.dp)
                            .background(palette.divider),
                    )
                }
            }
        }
    }
}

@Composable
private fun BillListRow(
    billItem: BillItemUiModel,
    isAmountVisible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primaryText = billItem.bill.note?.takeIf { it.isNotBlank() } ?: defaultBillPrimaryText(billItem)
    val secondaryText = buildString {
        if (primaryText != billItem.categoryName && billItem.categoryName.isNotBlank()) {
            append(billItem.categoryName)
        }
        val timeText = DateUtils.formatTime(billItem.bill.date)
        if (isNotEmpty()) append(" · ")
        append(timeText)
    }

    AppBillListRow(
        modifier = modifier
            .fillMaxWidth(),
        billType = billItem.bill.type,
        iconName = billItem.categoryIcon,
        primaryText = primaryText,
        secondaryText = secondaryText,
        amount = billItem.bill.amount,
        isAmountVisible = isAmountVisible,
        accountName = billItem.accountName,
        showExcludeFromIncomeExpenseBadge = billItem.bill.excludeFromIncomeExpense,
        labels = billItem.labels,
        semanticsDescription = buildHomeBillRowDescription(
            billItem = billItem,
            isAmountVisible = isAmountVisible,
            primaryText = primaryText,
            secondaryText = secondaryText,
        ),
        onClick = onClick,
    )
}

@Composable
private fun EmptyLedgerCard(
    monthLabel: String,
    onNavigateToBill: () -> Unit,
    palette: LedgerHomePalette,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.cardColor),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 22.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier.widthIn(max = 280.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(palette.accountChip),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "+",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = palette.accountText,
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "$monthLabel 暂无账单",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = palette.sectionTitle,
                    textAlign = TextAlign.Center,
                )
                Spacer(modifier = Modifier.height(18.dp))
                Button(
                    onClick = onNavigateToBill,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = palette.accent,
                        contentColor = palette.sectionTitle,
                    ),
                    shape = RoundedCornerShape(999.dp),
                ) {
                    Text(
                        text = "现在记一笔",
                        fontWeight = FontWeight.SemiBold,
                    )
                }
            }
        }
    }
}

@Composable
private fun rememberLedgerHomePalette(): LedgerHomePalette {
    val colorScheme = MaterialTheme.colorScheme

    return LedgerHomePalette(
        backgroundTop = appPageBackgroundStart(),
        backgroundBottom = appPageBackgroundEnd(),
        heroStart = colorScheme.primaryContainer,
        heroEnd = colorScheme.primaryContainer,
        heroOutline = appOutlineVariant(lightAlpha = 0.82f, darkAlpha = 0.72f),
        heroText = colorScheme.onPrimaryContainer,
        heroMutedText = colorScheme.onPrimaryContainer.copy(alpha = 0.74f),
        cardColor = appPageSurface(lightAlpha = 0.96f, darkAlpha = 0.9f),
        cardBorder = appOutlineVariant(lightAlpha = 0.86f, darkAlpha = 0.68f),
        sectionTitle = colorScheme.onSurface,
        subtleText = colorScheme.onSurfaceVariant,
        accountChip = appTintedSurface(
            tint = colorScheme.secondaryContainer,
            lightAlpha = 0.92f,
            darkAlpha = 0.74f,
            base = Color.Transparent,
        ),
        accountText = colorScheme.onSecondaryContainer,
        accent = colorScheme.primary,
        divider = appOutlineVariant(lightAlpha = 0.5f, darkAlpha = 0.34f),
    )
}

private fun defaultBillPrimaryText(billItem: BillItemUiModel): String = when (billItem.bill.type) {
    BillType.TRANSFER -> "转账"
    else -> billItem.categoryName
}

private fun homeAmountText(amount: Long, isAmountVisible: Boolean): String =
    if (isAmountVisible) AmountUtils.toDisplayString(amount) else "****"

private fun buildHomeBillRowDescription(
    billItem: BillItemUiModel,
    isAmountVisible: Boolean,
    primaryText: String,
    secondaryText: String,
): String {
    val amountText = if (isAmountVisible) AmountUtils.toDisplayString(billItem.bill.amount) else "金额已隐藏"
    val excludeText = if (billItem.bill.excludeFromIncomeExpense) "，不计入收支" else ""
    return "$primaryText，$secondaryText，$amountText$excludeText"
}

private fun Long.toLocalDate(): LocalDate =
    Instant.ofEpochMilli(this).atZone(ZoneId.systemDefault()).toLocalDate()

private fun LocalDate.homePrimaryLabel(): String {
    val today = LocalDate.now()
    return when (this) {
        today -> "今天"
        today.minusDays(1) -> "昨天"
        else -> format(DateTimeFormatter.ofPattern("M月d日"))
    }
}

private fun LocalDate.homeSecondaryLabel(): String {
    val weekday = when (dayOfWeek.value) {
        1 -> "周一"
        2 -> "周二"
        3 -> "周三"
        4 -> "周四"
        5 -> "周五"
        6 -> "周六"
        else -> "周日"
    }
    return if (this == LocalDate.now() || this == LocalDate.now().minusDays(1)) {
        weekday
    } else {
        "${format(DateTimeFormatter.ofPattern("yyyy/MM/dd"))}  $weekday"
    }
}
