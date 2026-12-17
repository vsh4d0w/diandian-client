package com.diandian.bookkeeping.feature.statistics

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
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
import com.diandian.bookkeeping.core.ui.theme.MonoAmountFontFamily
import com.diandian.bookkeeping.core.ui.theme.appOutlineVariant
import com.diandian.bookkeeping.core.ui.theme.appPageBackgroundEnd
import com.diandian.bookkeeping.core.ui.theme.appPageBackgroundStart
import com.diandian.bookkeeping.core.ui.theme.appPageSurface
import com.diandian.bookkeeping.core.ui.theme.appStatisticsAccentSurface
import com.diandian.bookkeeping.core.ui.theme.appStatisticsChartGuide
import com.diandian.bookkeeping.core.ui.theme.appStatisticsChipTrack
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
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        item {
            ResponsivePageContentWidth {
                StatisticsControlsCard(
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
                        StatisticsSummaryCard(
                            selectedTab = selectedTab,
                            selectedType = selectedType,
                            totalExpense = totalExpense,
                            totalIncome = totalIncome,
                            recentThirtyDayAverage = recentThirtyDayAverage,
                            annualExpense = annualExpense,
                            annualIncome = annualIncome,
                            palette = palette,
                        )
                    }
                }

                if (categoryStats.isEmpty() && dailyTotals.isEmpty()) {
                    item {
                        ResponsivePageContentWidth {
                            EmptyStatisticsCard(
                                title = "这个月还没有可统计的数据",
                                description = "新增账单后，这里会自动展示日趋势和分类排行。",
                                palette = palette,
                            )
                        }
                    }
                } else {
                    if (dailyTotals.isNotEmpty()) {
                        item {
                            ResponsivePageContentWidth {
                                StatisticsTrendCard(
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
                                CategoryStatisticsCard(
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
                                LabelStatisticsCard(
                                    labelStats = labelStats,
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
                        StatisticsSummaryCard(
                            selectedTab = selectedTab,
                            selectedType = selectedType,
                            totalExpense = totalExpense,
                            totalIncome = totalIncome,
                            recentThirtyDayAverage = recentThirtyDayAverage,
                            annualExpense = annualExpense,
                            annualIncome = annualIncome,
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
)

@Composable
private fun StatisticsControlsCard(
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
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onPrevious, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "上一周期",
                        tint = palette.sectionTitle,
                    )
                }
                Text(
                    text = periodLabel,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = palette.sectionTitle,
                )
                IconButton(onClick = onNext, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "下一周期",
                        tint = palette.sectionTitle,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                StatisticsSegment(
                    labels = listOf("支出", "收入"),
                    selectedIndex = if (selectedType == BillType.EXPENSE) 0 else 1,
                    onSelectedIndexChange = { index ->
                        onTypeChanged(if (index == 0) BillType.EXPENSE else BillType.INCOME)
                    },
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                StatisticsSegment(
                    labels = listOf("月", "年"),
                    selectedIndex = if (selectedTab == StatisticsTab.MONTHLY) 0 else 1,
                    onSelectedIndexChange = { index ->
                        onTabChanged(if (index == 0) StatisticsTab.MONTHLY else StatisticsTab.ANNUAL)
                    },
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun StatisticsSegment(
    labels: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(palette.chipTrack)
            .selectableGroup()
            .padding(3.dp),
    ) {
        labels.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(999.dp))
                    .background(if (selected) palette.chipSelected else Color.Transparent)
                    .selectable(
                        selected = selected,
                        onClick = { onSelectedIndexChange(index) },
                        role = Role.Tab,
                    )
                    .padding(vertical = 7.dp),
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
private fun StatisticsSummaryCard(
    selectedTab: StatisticsTab,
    selectedType: BillType,
    totalExpense: Long,
    totalIncome: Long,
    recentThirtyDayAverage: Long,
    annualExpense: Long,
    annualIncome: Long,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    val monthly = selectedTab == StatisticsTab.MONTHLY
    val expense = if (monthly) totalExpense else annualExpense
    val income = if (monthly) totalIncome else annualIncome
    val selectedTotal = if (selectedType == BillType.EXPENSE) expense else income
    val balance = income - expense
    val accentColor = statisticsAccentFor(selectedType)
    val primaryLabel = when {
        monthly && selectedType == BillType.EXPENSE -> "本月支出"
        monthly -> "本月收入"
        selectedType == BillType.EXPENSE -> "本年支出"
        else -> "本年收入"
    }
    val averageLabel = when {
        monthly && selectedType == BillType.EXPENSE -> "近30天日均支出"
        monthly -> "近30天日均收入"
        selectedType == BillType.EXPENSE -> "月均支出"
        else -> "月均收入"
    }
    val averageValue = if (monthly) recentThirtyDayAverage else selectedTotal / 12
    val otherLabel = if (selectedType == BillType.EXPENSE) "收入" else "支出"
    val otherValue = if (selectedType == BillType.EXPENSE) income else expense

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = primaryLabel,
                        style = MaterialTheme.typography.labelLarge,
                        color = palette.subtleText,
                    )
                    Text(
                        text = AmountUtils.toDisplayString(selectedTotal),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = MonoAmountFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = accentColor,
                        maxLines = 1,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = averageLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.subtleText,
                    )
                    Text(
                        text = AmountUtils.toDisplayString(averageValue),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = MonoAmountFontFamily,
                            fontWeight = FontWeight.Bold,
                        ),
                        color = palette.sectionTitle,
                        maxLines = 1,
                    )
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(palette.cardBorder.copy(alpha = 0.55f)),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                SummaryInline(
                    label = otherLabel,
                    value = AmountUtils.toDisplayString(otherValue),
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
                SummaryInline(
                    label = "结余",
                    value = AmountUtils.toDisplayString(balance),
                    palette = palette,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun SummaryInline(
    label: String,
    value: String,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = palette.subtleText,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(
                fontFamily = MonoAmountFontFamily,
                fontWeight = FontWeight.Bold,
            ),
            color = palette.bodyText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun StatisticsTrendCard(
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
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "收支趋势",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.sectionTitle,
                )
                peakDay?.let {
                    Text(
                        text = "峰值 ${it.dayOfMonth} 日 · ${AmountUtils.toDisplayString(it.amount)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor,
                        textAlign = TextAlign.End,
                    )
                }
            }

            if (activeDays > 0) {
                Text(
                    text = "$activeDays 天有记录 · ${if (selectedType == BillType.EXPENSE) "活跃日均支出" else "活跃日均收入"} ${AmountUtils.toDisplayString(activeDayAverage)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.subtleText,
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
                    .height(160.dp),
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
private fun CategoryStatisticsCard(
    categoryStats: List<CategoryStatistic>,
    selectedType: BillType,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "分类排行",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.sectionTitle,
                )
                Text(
                    text = "${categoryStats.size} 类",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.subtleText,
                )
            }

            categoryStats.take(8).forEachIndexed { index, stat ->
                CategoryStatisticsRow(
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
private fun CategoryStatisticsRow(
    stat: CategoryStatistic,
    selectedType: BillType,
    rank: Int,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    val progressColor = ChartColors[(rank - 1) % ChartColors.size]
    val iconColors = billTypeIconColors(selectedType)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = rank.toString(),
                modifier = Modifier.width(18.dp),
                style = MaterialTheme.typography.labelMedium,
                color = palette.subtleText,
            )
            IconAvatar(
                iconName = stat.categoryIcon,
                contentDescription = stat.categoryName,
                modifier = Modifier.size(32.dp),
                containerColor = iconColors.containerColor,
                contentColor = iconColors.contentColor,
                iconSize = 16.dp,
                textStyle = MaterialTheme.typography.bodySmall,
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = stat.categoryName,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = palette.bodyText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Column(horizontalAlignment = Alignment.End) {
                AmountText(
                    amount = stat.totalAmount,
                    type = selectedType.value,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                )
                Text(
                    text = "${(stat.percentage * 100).toInt()}%",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.subtleText,
                )
            }
        }
        LinearProgressIndicator(
            progress = { stat.percentage },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = progressColor,
            trackColor = palette.cardBorder.copy(alpha = 0.45f),
        )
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
    val peak = monthlyTotals.maxByOrNull { it.amount }
    val low = monthlyTotals.minByOrNull { it.amount }

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "月度走势",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.sectionTitle,
                )
                peak?.let {
                    Text(
                        text = "最高 ${it.month} 月 · ${AmountUtils.toDisplayString(it.amount)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = accentColor,
                        textAlign = TextAlign.End,
                    )
                }
            }
            low?.let {
                Text(
                    text = "最低 ${it.month} 月 · ${AmountUtils.toDisplayString(it.amount)} · ${monthlyTotals.size} 个月有数据",
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.subtleText,
                )
            }
            AnnualBarChart(
                monthlyTotals = monthlyTotals,
                barColor = accentColor,
                guideColor = palette.chartGuide,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp),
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
private fun LabelStatisticsCard(
    labelStats: List<LabelStatistic>,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "标签排行",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = palette.sectionTitle,
                )
                Text(
                    text = "${labelStats.size} 个标签",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.subtleText,
                )
            }

            labelStats.take(8).forEachIndexed { index, stat ->
                LabelStatisticsRow(
                    stat = stat,
                    rank = index + 1,
                    palette = palette,
                )
            }
        }
    }
}

@Composable
private fun LabelStatisticsRow(
    stat: LabelStatistic,
    rank: Int,
    palette: StatisticsPalette,
    modifier: Modifier = Modifier,
) {
    val progressColor = ChartColors[(rank - 1) % ChartColors.size]

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = rank.toString(),
                modifier = Modifier.width(18.dp),
                style = MaterialTheme.typography.labelMedium,
                color = palette.subtleText,
            )
            Text(
                text = stat.labelName,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = palette.bodyText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${(stat.percentage * 100).toInt()}%",
                style = MaterialTheme.typography.labelMedium,
                color = palette.subtleText,
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = AmountUtils.toDisplayString(stat.totalAmount),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontFamily = MonoAmountFontFamily,
                    fontWeight = FontWeight.Bold,
                ),
                color = palette.bodyText,
            )
        }
        LinearProgressIndicator(
            progress = { stat.percentage },
            modifier = Modifier
                .fillMaxWidth()
                .height(5.dp)
                .clip(RoundedCornerShape(999.dp)),
            color = progressColor,
            trackColor = palette.cardBorder.copy(alpha = 0.45f),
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
        shape = RoundedCornerShape(24.dp),
        border = BorderStroke(1.dp, palette.cardBorder),
        colors = CardDefaults.cardColors(containerColor = palette.card),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 24.dp),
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
