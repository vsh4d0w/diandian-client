package com.diandian.bookkeeping.feature.insight

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.model.MealPeriod
import com.diandian.bookkeeping.core.model.PopulationCategoryStat
import com.diandian.bookkeeping.core.model.PopulationEntityStat
import com.diandian.bookkeeping.core.model.PriceBand

/** M4-03：群体偏好页（城市/月份/餐段/价格带筛选）。 */
@Composable
fun PopulationScreen(
    onNavigateBack: () -> Unit,
    viewModel: PopulationViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) {
            TextButton(onClick = onNavigateBack) { Text("返回") }
            Spacer(modifier = Modifier.width(8.dp))
            Text("群体分析", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = state.city,
                onValueChange = viewModel::onCityChanged,
                label = { Text("城市") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
            OutlinedTextField(
                value = state.month,
                onValueChange = viewModel::onMonthChanged,
                label = { Text("月份") },
                singleLine = true,
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(8.dp))
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(null, MealPeriod.BREAKFAST, MealPeriod.LUNCH, MealPeriod.DINNER, MealPeriod.SUPPER).forEach { meal ->
                FilterChip(
                    selected = state.mealPeriod == meal,
                    onClick = { viewModel.onMealPeriodChanged(meal) },
                    label = { Text(MealPeriod.label(meal)) },
                )
            }
        }
        Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(null, PriceBand.UNDER_30, PriceBand.FROM_30_TO_60, PriceBand.FROM_60_TO_100, PriceBand.OVER_100).forEach { band ->
                FilterChip(
                    selected = state.priceBand == band,
                    onClick = { viewModel.onPriceBandChanged(band) },
                    label = { Text(PriceBand.label(band)) },
                )
            }
        }
        OutlinedButton(onClick = viewModel::refresh, modifier = Modifier.fillMaxWidth()) { Text("查询") }
        when {
            state.isLoading -> CircularProgressIndicator(modifier = Modifier.padding(24.dp))
            state.error != null -> Text(state.error ?: "", color = MaterialTheme.colorScheme.error)
            state.data?.sampleInsufficient == true -> Text("样本不足：该城市/餐段/价格带样本少于 20 用户或 50 笔，暂不展示。")
            else -> LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize().padding(top = 8.dp),
            ) {
                item { Text("分类偏好 TOP", style = MaterialTheme.typography.titleMedium) }
                items(state.data?.categoryStats.orEmpty()) { stat -> CategoryRow(stat) }
                item { Text("商家偏好 TOP", style = MaterialTheme.typography.titleMedium, modifier = Modifier.padding(top = 8.dp)) }
                items(state.data?.entityStats.orEmpty()) { stat -> EntityRow(stat) }
            }
        }
    }
}

@Composable
private fun CategoryRow(stat: PopulationCategoryStat) {
    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Text("分类 #${stat.categoryId} · ${MealPeriod.label(stat.mealPeriod)} · ${PriceBand.label(stat.priceBand)}", fontWeight = FontWeight.Medium)
            Text("订单 ${stat.billCount} 笔 · 用户 ${stat.userCount} 人 · 人均 ¥${"%.1f".format(stat.avgPrice / 100)} · 偏好分 ${"%.3f".format(stat.preferenceScore)}")
        }
    }
}

@Composable
private fun EntityRow(stat: PopulationEntityStat) {
    Card(shape = RoundedCornerShape(12.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            Text(stat.entityName, fontWeight = FontWeight.Medium)
            Text("订单 ${stat.billCount} 笔 · 人均 ¥${"%.1f".format(stat.avgPrice / 100)} · 订单占比 ${"%.1f".format(stat.billShare * 100)}%")
        }
    }
}
