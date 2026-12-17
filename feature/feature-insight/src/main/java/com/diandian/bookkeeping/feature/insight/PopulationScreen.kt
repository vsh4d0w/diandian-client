package com.diandian.bookkeeping.feature.insight

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.model.MealPeriod
import com.diandian.bookkeeping.core.model.PopulationCategoryStat
import com.diandian.bookkeeping.core.model.PopulationEntityStat
import com.diandian.bookkeeping.core.model.PriceBand
import com.diandian.bookkeeping.core.ui.component.AppTextField
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold
import com.diandian.bookkeeping.core.ui.theme.appHeroSurfaceEnd
import com.diandian.bookkeeping.core.ui.theme.appHeroSurfaceStart

/** M4-03：群体偏好页（城市/月份/餐段/价格带筛选）。 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PopulationScreen(
    onNavigateBack: () -> Unit,
    onEntityClick: (Long) -> Unit = {},
    modifier: Modifier = Modifier,
    viewModel: PopulationViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    SecondaryPageScaffold(
        title = "群体分析",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    ) { padding ->
        ResponsivePageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 760.dp,
            topPadding = 12.dp,
        ) {
            PopulationIntroCard()
            PopulationFilterCard(
                state = state,
                onCityChanged = viewModel::onCityChanged,
                onMonthChanged = viewModel::onMonthChanged,
                onMealPeriodChanged = viewModel::onMealPeriodChanged,
                onPriceBandChanged = viewModel::onPriceBandChanged,
                onRefresh = viewModel::refresh,
            )

            when {
                state.isLoading -> {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        CircularProgressIndicator(modifier = Modifier.size(22.dp), strokeWidth = 2.dp)
                        Text("正在加载群体偏好…", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                state.error != null -> Text(
                    text = state.error ?: "加载失败",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                )
                state.data == null -> Text(
                    text = "填写城市并点「查询」，查看同城消费偏好。",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                state.data?.sampleInsufficient == true -> PopulationNoticeCard(
                    title = "样本不足，暂不展示",
                    message = "该城市、餐段或价格带的样本少于 20 位用户或 50 笔账单，换个条件试试。",
                )
                state.data?.categoryStats.isNullOrEmpty() && state.data?.entityStats.isNullOrEmpty() -> PopulationNoticeCard(
                    title = "暂无群体数据",
                    message = "这个筛选条件还没有可统计的消费数据，换个城市、月份或筛选组合试试。",
                )
                else -> {
                    val data = state.data ?: return@ResponsivePageContainer
                    PopulationResultSections(
                        state = state,
                        data = data,
                        onEntityClick = onEntityClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun PopulationIntroCard() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(listOf(appHeroSurfaceStart(), appHeroSurfaceEnd())),
                shape = RoundedCornerShape(24.dp),
            )
            .padding(horizontal = 20.dp, vertical = 18.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = "同城消费参考",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Text(
                text = "大家最近更爱吃什么？",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
            Text(
                text = "按城市、月份、餐段和价格带查看同城用户的匿名消费汇总：分类偏好 TOP 告诉你哪些分类更受欢迎，商家偏好 TOP 告诉你哪些店更受欢迎。",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Text(
                text = "仅展示群体统计，不含个人信息；样本不足时不展示。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PopulationFilterCard(
    state: PopulationUiState,
    onCityChanged: (String) -> Unit,
    onMonthChanged: (String) -> Unit,
    onMealPeriodChanged: (String?) -> Unit,
    onPriceBandChanged: (String?) -> Unit,
    onRefresh: () -> Unit,
) {
    ResponsiveSectionCard(
        title = "筛选条件",
        subtitle = "选择月份、餐段或价格带会自动刷新；修改城市后点「查询」。",
    ) {
        AppTextField(
            value = state.city,
            onValueChange = onCityChanged,
            label = { Text("城市") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        FilterGroupLabel("月份")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            (state.months.ifEmpty { listOf(state.month) }).forEach { month ->
                FilterChip(
                    selected = state.month == month,
                    onClick = { onMonthChanged(month) },
                    label = { Text(populationMonthLabel(month)) },
                )
            }
        }
        FilterGroupLabel("餐段")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(null, MealPeriod.BREAKFAST, MealPeriod.LUNCH, MealPeriod.DINNER, MealPeriod.SUPPER).forEach { meal ->
                FilterChip(
                    selected = state.mealPeriod == meal,
                    onClick = { onMealPeriodChanged(meal) },
                    label = { Text(MealPeriod.label(meal)) },
                )
            }
        }
        FilterGroupLabel("价格带")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(null, PriceBand.UNDER_30, PriceBand.FROM_30_TO_60, PriceBand.FROM_60_TO_100, PriceBand.OVER_100).forEach { band ->
                FilterChip(
                    selected = state.priceBand == band,
                    onClick = { onPriceBandChanged(band) },
                    label = { Text(PriceBand.label(band)) },
                )
            }
        }
        Button(onClick = onRefresh, modifier = Modifier.fillMaxWidth()) { Text("查询") }
    }
}

@Composable
private fun FilterGroupLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun PopulationResultSections(
    state: PopulationUiState,
    data: com.diandian.bookkeeping.core.model.PopulationPreferences,
    onEntityClick: (Long) -> Unit,
) {
    if (data.categoryStats.isNotEmpty()) {
        ResponsiveSectionCard(
            title = "分类偏好 TOP",
            subtitle = "${populationMonthLabel(data.month)} · ${data.city} · 偏好分越高越受欢迎",
        ) {
            data.categoryStats.forEachIndexed { index, stat ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                PopulationCategoryRow(
                    stat = stat,
                    rank = index + 1,
                    name = populationCategoryName(stat.categoryId, state.categoryNames),
                )
            }
            Text(
                text = "偏好分综合消费金额、订单量和用户人数，分数越高表示该分类越受欢迎。",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
    if (data.entityStats.isNotEmpty()) {
        ResponsiveSectionCard(
            title = "商家偏好 TOP",
            subtitle = "${populationMonthLabel(data.month)} · ${data.city} · 点一行看商家详情",
        ) {
            data.entityStats.forEachIndexed { index, stat ->
                if (index > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                PopulationEntityRow(stat = stat, rank = index + 1, onClick = { onEntityClick(stat.entityId) })
            }
        }
    }
}

@Composable
private fun PopulationCategoryRow(stat: PopulationCategoryStat, rank: Int, name: String) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        RankBadge(rank)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${MealPeriod.label(stat.mealPeriod)}时段 · ${PriceBand.label(stat.priceBand)} · ${stat.billCount} 笔 · ${stat.userCount} 人",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "人均 ¥%.1f".format(stat.avgPrice / 100.0),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "偏好分 %.2f".format(stat.preferenceScore),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
private fun PopulationEntityRow(stat: PopulationEntityStat, rank: Int, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        RankBadge(rank)
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = stat.entityName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${MealPeriod.label(stat.mealPeriod)}时段 · ${PriceBand.label(stat.priceBand)} · ${stat.billCount} 笔 · ${stat.userCount} 人",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = "人均 ¥%.1f".format(stat.avgPrice / 100.0),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Text(
                text = "订单占比 %.1f%%".format(stat.billShare * 100),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(18.dp),
        )
    }
}

@Composable
private fun RankBadge(rank: Int) {
    Surface(
        modifier = Modifier.size(28.dp),
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = rank.toString(),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
        }
    }
}

@Composable
private fun PopulationNoticeCard(title: String, message: String) {
    ResponsiveSectionCard(title = title) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

internal fun populationMonthLabel(month: String): String {
    val parts = month.split("-")
    if (parts.size != 2) return month
    val monthNumber = parts[1].toIntOrNull() ?: return month
    return "${parts[0]}年${monthNumber}月"
}

internal fun populationCategoryName(categoryId: Long, names: Map<Long, String>): String =
    names[categoryId]?.takeIf { it.isNotBlank() } ?: "分类 #$categoryId"
