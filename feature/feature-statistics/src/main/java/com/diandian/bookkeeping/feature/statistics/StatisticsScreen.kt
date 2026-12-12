package com.diandian.bookkeeping.feature.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.PieChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.common.AmountUtils
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.CategoryStatistic
import com.diandian.bookkeeping.core.model.DailyAmount
import com.diandian.bookkeeping.core.model.LabelStatistic
import com.diandian.bookkeeping.core.model.MonthlyAmount
import com.diandian.bookkeeping.core.ui.component.AmountText
import com.diandian.bookkeeping.core.ui.component.EmptyStateView
import com.diandian.bookkeeping.core.ui.component.IconAvatar
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContentWidth
import com.diandian.bookkeeping.core.ui.component.topSafeDrawingPadding
import com.diandian.bookkeeping.core.ui.theme.AppColors
import com.diandian.bookkeeping.core.ui.theme.MonoAmountFontFamily
import com.diandian.bookkeeping.core.ui.theme.appStatisticsAccentSurface
import com.diandian.bookkeeping.core.ui.theme.appStatisticsChartGuide
import com.diandian.bookkeeping.core.ui.theme.appStatisticsChipTrack
import com.diandian.bookkeeping.core.ui.theme.appOutlineVariant
import com.diandian.bookkeeping.core.ui.theme.appPageBackgroundEnd
import com.diandian.bookkeeping.core.ui.theme.appPageBackgroundStart
import com.diandian.bookkeeping.core.ui.theme.appPageSurface
import com.diandian.bookkeeping.core.ui.theme.billTypeIconColors
import kotlin.math.max

@Composable
fun StatisticsScreen(
    modifier: Modifier = Modifier,
    viewModel: StatisticsViewModel = hiltViewModel(),
) {
    val selectedTab by viewModel.selectedTab.collectAsStateWithLifecycle()
    val monthLabel by viewModel.monthLabel.collectAsStateWithLifecycle()
    val totalExpense by viewModel.totalExpense.collectAsStateWithLifecycle()
    val totalIncome by viewModel.totalIncome.collectAsStateWithLifecycle()
    val recentThirtyDayAverage by viewModel.recentThirtyDayAverage.collectAsStateWithLifecycle()
    val selectedType by viewModel.selectedType.collectAsStateWithLifecycle()
    val categoryStats by viewModel.categoryStats.collectAsStateWithLifecycle()
    val labelStats by viewModel.labelStats.collectAsStateWithLifecycle()
    val dailyTotals by viewModel.dailyTotals.collectAsStateWithLifecycle()
    val daysInMonth by viewModel.daysInMonth.collectAsStateWithLifecycle()
    val yearLabel by viewModel.yearLabel.collectAsStateWithLifecycle()
    val annualExpense by viewModel.annualExpense.collectAsStateWithLifecycle()
    val annualIncome by viewModel.annualIncome.collectAsStateWithLifecycle()
    val monthlyTotals by viewModel.monthlyTotals.collectAsStateWithLifecycle()
    val palette = rememberStatisticsPalette()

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
                StatisticsHeroCard(
                    periodLabel = if (selectedTab == StatisticsTab.MONTHLY) monthLabel else yearLabel,
                    selectedTab = selectedTab,
                    selectedType = selectedType,
                    onPrevious = if (selectedTab == StatisticsTab.MONTHLY) viewModel::onPreviousMonth else viewModel::onPreviousYear,
                    onNext = if (selectedTab == StatisticsTab.MONTHLY) viewModel::onNextMonth else viewModel::onNextYear,
                    onTypeChanged = viewModel::onTypeChanged,
                    onTabChanged = viewModel::onTabChanged,
                    palette = palette,
                )
            }
        }

        when (selectedTab) {
            StatisticsTab.MONTHLY -> {
                item {
                    ResponsivePageContentWidth {
                        MonthlyOverviewCard(
                            totalExpense = totalExpense,
                            totalIncome = totalIncome,
                            recentThirtyDayAverage = recentThirtyDayAverage,
                            selectedType = selectedType,
                            palette = palette,
                        )
                    }
                }

                if (categoryStats.isEmpty() && dailyTotals.isEmpty()) {
                    item {
                        ResponsivePageContentWidth {
                            EmptyStatisticsCard(
                                title = "这个月还没有可统计的数据",
                                description = "新增账单后，这里会自动展示日趋势和分类占比。",
                                palette = palette,
                            )
                        }
                    }
                } else {
                    if (dailyTotals.isNotEmpty()) {
                        item {
                            ResponsivePageContentWidth {
                                TrendSectionCard(
                                    dailyTotals = dailyTotals,
                                    daysInMonth = daysInMonth,
                                    selectedType = selectedType,
                                    palette = palette,
                                )
                            }
                        }
                    }

                    if (categoryStats.isNotEmpty()) {
                        item {
                            ResponsivePageContentWidth {
                                CategoryRatioCard(
                                    categoryStats = categoryStats,
                                    palette = palette,
                                )
                            }
                        }
                        item {
                            ResponsivePageContentWidth {
                                CategoryBreakdownCard(
                                    categoryStats = categoryStats,
                                    selectedType = selectedType,
                                    palette = palette,
                                )
                            }
                        }
                    }

                    if (labelStats.isNotEmpty()) {
                        item {
                            ResponsivePageContentWidth {
                                LabelRankingCard(
                                    labelStats = labelStats,
                                    selectedType = selectedType,
                                    palette = palette,
                                )
                            }
                        }
                    }
                }
            }

            StatisticsTab.ANNUAL -> {
                item {
                    ResponsivePageContentWidth {
                        AnnualOverviewCard(
                            annualExpense = annualExpense,
                            annualIncome = annualIncome,
                            selectedType = selectedType,
                            palette = palette,
                        )
                    }
                }

                if (monthlyTotals.isEmpty()) {
                    item {
                        ResponsivePageContentWidth {
                            EmptyStatisticsCard(
                                title = "这个年份还没有可统计的数据",
                                description = "切换到其他年份或先新增账单，就能看到全年走势。",
                                palette = palette,
                            )
                        }
                    }
                } else {
                    item {
                        ResponsivePageContentWidth {
                            AnnualTrendCard(
                                monthlyTotals = monthlyTotals,
                                selectedType = selectedType,
                                palette = palette,
                            )
                        }
                    }
                    item {
                        ResponsivePageContentWidth {
                            AnnualHighlightCard(
                                monthlyTotals = monthlyTotals,
                                selectedType = selectedType,
                                palette = palette,
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class StatisticsPalette(
    val backgroundTop: Color,
    val backgroundBottom: Color,
    val card: Color,
    val cardBorder: Color,
    val sectionTitle: Color,
    val bodyText: Color,
    val subtleText: Color,
    val chipTrack: Color,
    val chipSelected: Color,
    val chipSelectedText: Color,
    val chartGuide: Color,
    val accentSurface: Color,
    val accentText: Color,
)

@Composable
private fun StatisticsHeroCard(
    periodLabel: String,
    selectedTab: StatisticsTab,
    selectedType: BillType,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onTypeChanged: (BillType) -> Unit,
    onTabChanged: (StatisticsTab) -> Unit,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(palette.accentSurface)
                    .padding(horizontal = 8.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onPrevious) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "上一周期",
                        tint = palette.sectionTitle,
                    )
                }
                Text(
                    text = periodLabel,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = palette.sectionTitle,
                )
                IconButton(onClick = onNext) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "下一周期",
                        tint = palette.sectionTitle,
                    )
                }
            }

            SegmentedControlRow(
                labels = listOf("支出", "收入"),
                selectedIndex = if (selectedType == BillType.EXPENSE) 0 else 1,
                onSelectedIndexChange = { index ->
                    onTypeChanged(if (index == 0) BillType.EXPENSE else BillType.INCOME)
                },
                palette = palette,
            )

            SegmentedControlRow(
                labels = listOf("月", "年"),
                selectedIndex = if (selectedTab == StatisticsTab.MONTHLY) 0 else 1,
                onSelectedIndexChange = { index ->
                    onTabChanged(if (index == 0) StatisticsTab.MONTHLY else StatisticsTab.ANNUAL)
                },
                palette = palette,
            )
        }
    }
}

@Composable
private fun SegmentedControlRow(
    labels: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(999.dp))
            .background(palette.chipTrack)
            .selectableGroup()
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) palette.chipSelected else Color.Transparent)
                    .border(
                        border = if (selected) BorderStroke(0.dp, Color.Transparent)
                        else BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.45f)),
                        shape = RoundedCornerShape(999.dp),
                    )
                    .padding(vertical = 10.dp)
                    .selectable(
                        selected = selected,
                        onClick = { onSelectedIndexChange(index) },
                        role = Role.Tab,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (selected) palette.chipSelectedText else palette.sectionTitle,
                )
            }
        }
    }
}

@Composable
private fun MonthlyOverviewCard(
    totalExpense: Long,
    totalIncome: Long,
    recentThirtyDayAverage: Long,
    selectedType: BillType,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    val compact = LocalConfiguration.current.screenWidthDp < 390
    val selectedTotal = if (selectedType == BillType.EXPENSE) totalExpense else totalIncome
    val balance = totalIncome - totalExpense
    val accentColor = statisticsAccentFor(selectedType)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (compact) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatisticsMetricCard(
                        title = if (selectedType == BillType.EXPENSE) "支出金额" else "收入金额",
                        amount = AmountUtils.toDisplayString(selectedTotal),
                        accentColor = accentColor,
                        palette = palette,
                    )
                    StatisticsMetricCard(
                        title = if (selectedType == BillType.EXPENSE) "日均支出" else "日均收入",
                        amount = AmountUtils.toDisplayString(recentThirtyDayAverage),
                        accentColor = palette.sectionTitle,
                        palette = palette,
                    )
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatisticsMetricCard(
                        title = if (selectedType == BillType.EXPENSE) "支出金额" else "收入金额",
                        amount = AmountUtils.toDisplayString(selectedTotal),
                        accentColor = accentColor,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                    StatisticsMetricCard(
                        title = if (selectedType == BillType.EXPENSE) "日均支出" else "日均收入",
                        amount = AmountUtils.toDisplayString(recentThirtyDayAverage),
                        accentColor = palette.sectionTitle,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniSummaryChip(
                    label = "支出",
                    amount = AmountUtils.toDisplayString(totalExpense),
                    amountColor = statisticsAccentFor(BillType.EXPENSE),
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                MiniSummaryChip(
                    label = "收入",
                    amount = AmountUtils.toDisplayString(totalIncome),
                    amountColor = statisticsAccentFor(BillType.INCOME),
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                MiniSummaryChip(
                    label = "结余",
                    amount = AmountUtils.toDisplayString(balance),
                    amountColor = if (balance >= 0) palette.sectionTitle else statisticsAccentFor(BillType.EXPENSE),
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun StatisticsMetricCard(
    title: String,
    amount: String,
    accentColor: Color,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = accentColor.copy(alpha = 0.12f),
        ),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.18f)),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.labelLarge,
                color = palette.subtleText,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = amount,
                style = MaterialTheme.typography.titleLarge.copy(fontFamily = MonoAmountFontFamily),
                fontWeight = FontWeight.Bold,
                color = accentColor,
            )
        }
    }
}

@Composable
private fun MiniSummaryChip(
    label: String,
    amount: String,
    amountColor: Color,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(palette.accentSurface)
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.subtleText,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = amount,
            style = MaterialTheme.typography.titleSmall.copy(fontFamily = MonoAmountFontFamily),
            fontWeight = FontWeight.Bold,
            color = amountColor,
            maxLines = 1,
        )
    }
}

@Composable
private fun TrendSectionCard(
    dailyTotals: List<DailyAmount>,
    daysInMonth: Int,
    selectedType: BillType,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    val accentColor = statisticsAccentFor(selectedType)
    val peakDay = dailyTotals.maxByOrNull { it.amount }
    val activeDays = dailyTotals.count { it.amount > 0L }
    val activeDayAverage = if (activeDays > 0) dailyTotals.sumOf { it.amount } / activeDays else 0L

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "收支趋势",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.sectionTitle,
                    )
                }

                peakDay?.let {
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "峰值 ${it.dayOfMonth} 日",
                            style = MaterialTheme.typography.labelLarge,
                            color = palette.subtleText,
                        )
                        Text(
                            text = AmountUtils.toDisplayString(it.amount),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                        )
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniSummaryChip(
                    label = "有记录天数",
                    amount = "$activeDays 天",
                    amountColor = palette.sectionTitle,
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                MiniSummaryChip(
                    label = if (selectedType == BillType.EXPENSE) "活跃日均支出" else "活跃日均收入",
                    amount = AmountUtils.toDisplayString(activeDayAverage),
                    amountColor = accentColor,
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
            }

            TrendLineChart(
                dailyTotals = dailyTotals,
                daysInMonth = daysInMonth,
                lineColor = accentColor,
                guideColor = palette.chartGuide,
                fillColor = accentColor.copy(alpha = 0.20f),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp),
            )
        }
    }
}

@Composable
private fun TrendLineChart(
    dailyTotals: List<DailyAmount>,
    daysInMonth: Int,
    lineColor: Color,
    guideColor: Color,
    fillColor: Color,
    modifier: Modifier = Modifier,
) {
    val values = remember(dailyTotals, daysInMonth) {
        FloatArray(daysInMonth.coerceAtLeast(1)).also { result ->
            dailyTotals.forEach { total ->
                val index = (total.dayOfMonth - 1).coerceIn(result.indices)
                result[index] = total.amount.toFloat() / 100f
            }
        }
    }
    val maxValue = remember(values) { values.maxOrNull()?.takeIf { it > 0f } ?: 1f }
    val axisLabels = remember(daysInMonth) {
        listOf(
            1,
            max(1, daysInMonth / 4),
            max(1, daysInMonth / 2),
            max(1, daysInMonth * 3 / 4),
            daysInMonth,
        ).distinct()
    }

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .semantics {
                    contentDescription = buildTrendChartDescription(dailyTotals, daysInMonth)
                },
        ) {
            val chartTop = 14.dp.toPx()
            val chartBottom = size.height - 18.dp.toPx()
            val chartLeft = 8.dp.toPx()
            val chartRight = size.width - 8.dp.toPx()
            val chartHeight = chartBottom - chartTop
            val chartWidth = chartRight - chartLeft
            val pointGap = if (values.size == 1) 0f else chartWidth / (values.size - 1)

            repeat(5) { index ->
                val y = chartTop + chartHeight * index / 4f
                drawLine(
                    color = guideColor,
                    start = androidx.compose.ui.geometry.Offset(chartLeft, y),
                    end = androidx.compose.ui.geometry.Offset(chartRight, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            val linePath = Path()
            val fillPath = Path()

            values.forEachIndexed { index, value ->
                val x = chartLeft + pointGap * index
                val ratio = (value / maxValue).coerceIn(0f, 1f)
                val y = chartBottom - chartHeight * ratio

                if (index == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, chartBottom)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }

            fillPath.lineTo(chartRight, chartBottom)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(fillColor, Color.Transparent),
                    startY = chartTop,
                    endY = chartBottom,
                ),
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                ),
            )

            values.forEachIndexed { index, value ->
                if (value <= 0f && index != values.lastIndex) return@forEachIndexed
                if (index % max(1, values.size / 7) != 0 && index != values.lastIndex) return@forEachIndexed
                val x = chartLeft + pointGap * index
                val ratio = (value / maxValue).coerceIn(0f, 1f)
                val y = chartBottom - chartHeight * ratio
                drawCircle(color = Color.White, radius = 4.5.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, y))
                drawCircle(color = lineColor, radius = 3.dp.toPx(), center = androidx.compose.ui.geometry.Offset(x, y))
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            axisLabels.forEach { day ->
                Text(
                    text = day.toString().padStart(2, '0'),
                    style = MaterialTheme.typography.labelSmall,
                    color = guideColor.copy(alpha = 0.95f),
                )
            }
        }
    }
}

@Composable
private fun CategoryRatioCard(
    categoryStats: List<CategoryStatistic>,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    val totalAmount = categoryStats.sumOf { it.totalAmount }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column {
                    Text(
                        text = "分类占比",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.sectionTitle,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.accentSurface)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "${categoryStats.size} 类",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.sectionTitle,
                    )
                }
            }

            DonutChart(
                data = categoryStats.take(6),
                totalAmount = totalAmount,
                strokeWidth = 20.dp,
            )
        }
    }
}

@Composable
private fun CategoryBreakdownCard(
    categoryStats: List<CategoryStatistic>,
    selectedType: BillType,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "分类排行",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.sectionTitle,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.accentSurface)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "Top ${minOf(categoryStats.size, 8)}",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.sectionTitle,
                    )
                }
            }

            categoryStats.take(8).forEachIndexed { index, stat ->
                CategoryBreakdownRow(
                    stat = stat,
                    selectedType = selectedType,
                    rank = index + 1,
                    palette = palette,
                )
            }

            if (categoryStats.size > 8) {
                Text(
                    text = "其余 ${categoryStats.size - 8} 个分类已折叠",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.subtleText,
                )
            }
        }
    }
}

@Composable
private fun CategoryBreakdownRow(
    stat: CategoryStatistic,
    selectedType: BillType,
    rank: Int,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    val progressColor = ChartColors[(rank - 1) % ChartColors.size]
    val iconColors = billTypeIconColors(selectedType)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.58f)),
        colors = CardDefaults.cardColors(containerColor = palette.accentSurface),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(progressColor.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "TOP $rank",
                        style = MaterialTheme.typography.labelMedium,
                        color = progressColor,
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                IconAvatar(
                    iconName = stat.categoryIcon,
                    contentDescription = stat.categoryName,
                    modifier = Modifier.size(40.dp),
                    containerColor = iconColors.containerColor,
                    contentColor = iconColors.contentColor,
                    iconSize = 20.dp,
                    textStyle = MaterialTheme.typography.titleMedium,
                )

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stat.categoryName,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.bodyText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "占比 ${(stat.percentage * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.subtleText,
                    )
                }

                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    AmountText(
                        amount = stat.totalAmount,
                        type = selectedType.value,
                        style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Bold),
                    )
                    Text(
                        text = "分类累计",
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.subtleText,
                    )
                }
            }

            LinearProgressIndicator(
                progress = { stat.percentage },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(7.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = progressColor,
                trackColor = palette.cardBorder.copy(alpha = 0.45f),
            )
        }
    }
}

@Composable
private fun AnnualOverviewCard(
    annualExpense: Long,
    annualIncome: Long,
    selectedType: BillType,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    val compact = LocalConfiguration.current.screenWidthDp < 390
    val annualBalance = annualIncome - annualExpense
    val selectedTotal = if (selectedType == BillType.EXPENSE) annualExpense else annualIncome
    val monthlyAverage = selectedTotal / 12

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (compact) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatisticsMetricCard(
                        title = if (selectedType == BillType.EXPENSE) "年度支出" else "年度收入",
                        amount = AmountUtils.toDisplayString(selectedTotal),
                        accentColor = statisticsAccentFor(selectedType),
                        palette = palette,
                    )
                    StatisticsMetricCard(
                        title = if (selectedType == BillType.EXPENSE) "月均支出" else "月均收入",
                        amount = AmountUtils.toDisplayString(monthlyAverage),
                        accentColor = palette.sectionTitle,
                        palette = palette,
                    )
                }
            } else {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    StatisticsMetricCard(
                        title = if (selectedType == BillType.EXPENSE) "年度支出" else "年度收入",
                        amount = AmountUtils.toDisplayString(selectedTotal),
                        accentColor = statisticsAccentFor(selectedType),
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                    StatisticsMetricCard(
                        title = if (selectedType == BillType.EXPENSE) "月均支出" else "月均收入",
                        amount = AmountUtils.toDisplayString(monthlyAverage),
                        accentColor = palette.sectionTitle,
                        palette = palette,
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                MiniSummaryChip(
                    label = "支出",
                    amount = AmountUtils.toDisplayString(annualExpense),
                    amountColor = statisticsAccentFor(BillType.EXPENSE),
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                MiniSummaryChip(
                    label = "收入",
                    amount = AmountUtils.toDisplayString(annualIncome),
                    amountColor = statisticsAccentFor(BillType.INCOME),
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                MiniSummaryChip(
                    label = "结余",
                    amount = AmountUtils.toDisplayString(annualBalance),
                    amountColor = if (annualBalance >= 0) palette.sectionTitle else statisticsAccentFor(BillType.EXPENSE),
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun AnnualTrendCard(
    monthlyTotals: List<MonthlyAmount>,
    selectedType: BillType,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    val accentColor = statisticsAccentFor(selectedType)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = "月度走势",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = palette.sectionTitle,
            )
            AnnualBarChart(
                monthlyTotals = monthlyTotals,
                barColor = accentColor,
                guideColor = palette.chartGuide,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(184.dp),
            )
        }
    }
}

@Composable
private fun AnnualBarChart(
    monthlyTotals: List<MonthlyAmount>,
    barColor: Color,
    guideColor: Color,
    modifier: Modifier = Modifier,
) {
    val values = remember(monthlyTotals) {
        FloatArray(12).also { result ->
            monthlyTotals.forEach { total ->
                val index = (total.month - 1).coerceIn(result.indices)
                result[index] = total.amount.toFloat() / 100f
            }
        }
    }
    val maxValue = remember(values) { values.maxOrNull()?.takeIf { it > 0f } ?: 1f }
    val highlightIndex = remember(values) { values.indices.maxByOrNull { values[it] } ?: 0 }

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .semantics {
                    contentDescription = buildAnnualBarChartDescription(monthlyTotals)
                },
        ) {
            val chartTop = 12.dp.toPx()
            val chartBottom = size.height - 24.dp.toPx()
            val chartLeft = 8.dp.toPx()
            val chartRight = size.width - 8.dp.toPx()
            val chartHeight = chartBottom - chartTop
            val chartWidth = chartRight - chartLeft
            val step = chartWidth / values.size
            val barWidth = step * 0.56f

            repeat(4) { index ->
                val y = chartTop + chartHeight * index / 3f
                drawLine(
                    color = guideColor,
                    start = androidx.compose.ui.geometry.Offset(chartLeft, y),
                    end = androidx.compose.ui.geometry.Offset(chartRight, y),
                    strokeWidth = 1.dp.toPx(),
                )
            }

            values.forEachIndexed { index, value ->
                val left = chartLeft + step * index + (step - barWidth) / 2f
                val top = chartBottom - chartHeight * (value / maxValue).coerceIn(0f, 1f)
                drawRoundRect(
                    color = if (index == highlightIndex) barColor else barColor.copy(alpha = 0.34f),
                    topLeft = androidx.compose.ui.geometry.Offset(left, top),
                    size = androidx.compose.ui.geometry.Size(barWidth, chartBottom - top),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(barWidth / 2f, barWidth / 2f),
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            (1..12).forEach { month ->
                Text(
                    text = month.toString(),
                    style = MaterialTheme.typography.labelSmall,
                    color = guideColor.copy(alpha = 0.95f),
                )
            }
        }
    }
}

@Composable
private fun AnnualHighlightCard(
    monthlyTotals: List<MonthlyAmount>,
    selectedType: BillType,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    val peak = monthlyTotals.maxByOrNull { it.amount }
    val low = monthlyTotals.minByOrNull { it.amount }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = if (selectedType == BillType.EXPENSE) "年度高低点" else "年度收入高低点",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = palette.sectionTitle,
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                AnnualHighlightItem(
                    label = "最高月",
                    month = peak?.month ?: 0,
                    amount = peak?.amount ?: 0L,
                    accentColor = statisticsAccentFor(selectedType),
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                AnnualHighlightItem(
                    label = "最低月",
                    month = low?.month ?: 0,
                    amount = low?.amount ?: 0L,
                    accentColor = palette.sectionTitle,
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun AnnualHighlightItem(
    label: String,
    month: Int,
    amount: Long,
    accentColor: Color,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(palette.accentSurface)
            .padding(horizontal = 12.dp, vertical = 12.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = palette.subtleText,
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = if (month > 0) "${month} 月" else "--",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = palette.sectionTitle,
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = AmountUtils.toDisplayString(amount),
            style = MaterialTheme.typography.bodyLarge.copy(fontFamily = MonoAmountFontFamily),
            color = accentColor,
        )
    }
}

@Composable
private fun EmptyStatisticsCard(
    title: String,
    description: String,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EmptyStateView(
                message = title,
                icon = Icons.Filled.PieChart,
                modifier = Modifier.padding(top = 4.dp),
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = palette.subtleText,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun rememberStatisticsPalette(): StatisticsPalette {
    val scheme = MaterialTheme.colorScheme

    return StatisticsPalette(
        backgroundTop = appPageBackgroundStart(),
        backgroundBottom = appPageBackgroundEnd(),
        card = appPageSurface(lightAlpha = 0.98f, darkAlpha = 0.92f),
        cardBorder = appOutlineVariant(lightAlpha = 0.86f, darkAlpha = 0.68f),
        sectionTitle = scheme.onSurface,
        bodyText = scheme.onSurface,
        subtleText = scheme.onSurfaceVariant,
        chipTrack = appStatisticsChipTrack(),
        chipSelected = scheme.primary,
        chipSelectedText = scheme.onPrimary,
        chartGuide = appStatisticsChartGuide(),
        accentSurface = appStatisticsAccentSurface(),
        accentText = scheme.onPrimaryContainer,
    )
}

@Composable
private fun statisticsAccentFor(type: BillType): Color = billTypeIconColors(type).contentColor

private fun buildTrendChartDescription(
    dailyTotals: List<DailyAmount>,
    daysInMonth: Int,
): String {
    if (dailyTotals.isEmpty()) {
        return "当前没有日趋势数据"
    }
    val peak = dailyTotals.maxByOrNull { it.amount }
    val total = dailyTotals.sumOf { it.amount }
    val activeDays = dailyTotals.count { it.amount > 0L }
    val peakText = peak?.let {
        "峰值在 ${it.dayOfMonth} 日，金额 ${AmountUtils.toDisplayString(it.amount)}"
    }.orEmpty()
    return "本月趋势图，共 $daysInMonth 天，有记录的天数 $activeDays，总金额 ${AmountUtils.toDisplayString(total)}。$peakText"
}

private fun buildAnnualBarChartDescription(
    monthlyTotals: List<MonthlyAmount>,
): String {
    if (monthlyTotals.isEmpty()) {
        return "当前没有年度月度走势数据"
    }
    val peak = monthlyTotals.maxByOrNull { it.amount }
    val total = monthlyTotals.sumOf { it.amount }
    val peakText = peak?.let {
        "最高月份是 ${it.month} 月，金额 ${AmountUtils.toDisplayString(it.amount)}"
    }.orEmpty()
    return "年度月度柱状图，共 ${monthlyTotals.size} 个月有数据，总金额 ${AmountUtils.toDisplayString(total)}。$peakText"
}

@Composable
private fun LabelRankingCard(
    labelStats: List<LabelStatistic>,
    selectedType: BillType,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(30.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "标签排行",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = palette.sectionTitle,
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(palette.accentSurface)
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                ) {
                    Text(
                        text = "${labelStats.size} 个标签",
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.sectionTitle,
                    )
                }
            }

            labelStats.take(8).forEachIndexed { index, stat ->
                LabelRankingRow(
                    stat = stat,
                    rank = index + 1,
                    palette = palette,
                )
            }
        }
    }
}

@Composable
private fun LabelRankingRow(
    stat: LabelStatistic,
    rank: Int,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    val progressColor = ChartColors[(rank - 1) % ChartColors.size]

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        border = BorderStroke(1.dp, palette.cardBorder.copy(alpha = 0.58f)),
        colors = CardDefaults.cardColors(containerColor = palette.accentSurface),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(999.dp))
                        .background(progressColor.copy(alpha = 0.16f))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = "TOP $rank",
                        style = MaterialTheme.typography.labelMedium,
                        color = progressColor,
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stat.labelName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${(stat.percentage * 100).toInt()}%",
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.subtleText,
                    )
                }

                Text(
                    text = AmountUtils.toDisplayString(stat.totalAmount),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontFamily = MonoAmountFontFamily,
                        fontWeight = FontWeight.Bold,
                    ),
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(palette.cardBorder.copy(alpha = 0.2f)),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(stat.percentage.coerceIn(0f, 1f))
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(progressColor),
                )
            }
        }
    }
}
