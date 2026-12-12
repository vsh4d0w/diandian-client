package com.diandian.bookkeeping.feature.statistics

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.diandian.bookkeeping.core.common.AmountUtils
import com.diandian.bookkeeping.core.model.BillType
import com.diandian.bookkeeping.core.model.MonthlyAmount
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberBottom
import com.patrykandpatrick.vico.compose.cartesian.axis.rememberStart
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.core.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.core.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.core.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.core.cartesian.data.columnSeries

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnnualStatisticsContent(
    yearLabel: String,
    annualExpense: Long,
    annualIncome: Long,
    selectedType: BillType,
    monthlyTotals: List<MonthlyAmount>,
    onPreviousYear: () -> Unit,
    onNextYear: () -> Unit,
    onTypeChanged: (BillType) -> Unit,
    modifier: Modifier = Modifier,
) {
    val configuration = LocalConfiguration.current
    val summaryItemsPerRow = if (configuration.screenWidthDp < 360) 2 else 3

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 24.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(onClick = onPreviousYear) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "上一年")
            }
            Text(
                text = yearLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
            )
            IconButton(onClick = onNextYear) {
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "下一年")
            }
        }

        val annualBalance = annualIncome - annualExpense
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            maxItemsInEachRow = summaryItemsPerRow,
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            SummaryItem(
                label = "年度支出",
                amount = AmountUtils.toDisplayString(annualExpense),
                amountColor = MaterialTheme.colorScheme.error,
            )
            SummaryItem(
                label = "年度收入",
                amount = AmountUtils.toDisplayString(annualIncome),
                amountColor = MaterialTheme.colorScheme.primary,
            )
            SummaryItem(
                label = "年度结余",
                amount = AmountUtils.toDisplayString(annualBalance),
            )
        }

        val selectedIndex = if (selectedType == BillType.EXPENSE) 0 else 1
        TabRow(selectedTabIndex = selectedIndex) {
            Tab(selected = selectedIndex == 0, onClick = { onTypeChanged(BillType.EXPENSE) }, text = { Text("支出") })
            Tab(selected = selectedIndex == 1, onClick = { onTypeChanged(BillType.INCOME) }, text = { Text("收入") })
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (monthlyTotals.isEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 60.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(Icons.Filled.BarChart, contentDescription = null, modifier = Modifier.size(64.dp), tint = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(16.dp))
                Text("暂无数据", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            ) {
                Text(
                    text = "月度对比",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 16.dp, top = 16.dp),
                )
                MonthlyBarChart(
                    monthlyTotals = monthlyTotals,
                    modifier = Modifier.fillMaxWidth().height(240.dp).padding(16.dp),
                )
            }
        }
    }
}

@Composable
private fun SummaryItem(
    label: String,
    amount: String,
    amountColor: Color = MaterialTheme.colorScheme.onSurface,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = amount,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = amountColor,
        )
    }
}

@Composable
private fun MonthlyBarChart(
    monthlyTotals: List<MonthlyAmount>,
    modifier: Modifier = Modifier,
) {
    val monthMap = monthlyTotals.associate { it.month to it.amount }
    val yValues = (1..12).map { month -> (monthMap[month] ?: 0L).toFloat() / 100f }
    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(monthlyTotals) {
        modelProducer.runTransaction {
            columnSeries { series(yValues) }
        }
    }

    CartesianChartHost(
        chart = rememberCartesianChart(
            rememberColumnCartesianLayer(),
            startAxis = VerticalAxis.rememberStart(),
            bottomAxis = HorizontalAxis.rememberBottom(
                valueFormatter = { _, value, _ -> "${value.toInt() + 1}月" },
            ),
        ),
        modelProducer = modelProducer,
        modifier = modifier,
    )
}
