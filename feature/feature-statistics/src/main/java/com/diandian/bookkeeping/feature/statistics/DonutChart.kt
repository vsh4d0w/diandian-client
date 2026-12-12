package com.diandian.bookkeeping.feature.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.diandian.bookkeeping.core.common.AmountUtils
import com.diandian.bookkeeping.core.model.CategoryStatistic
import kotlin.math.max

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DonutChart(
    data: List<CategoryStatistic>,
    totalAmount: Long,
    modifier: Modifier = Modifier,
    strokeWidth: Dp = 28.dp,
) {
    if (data.isEmpty()) return

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
        ) {
            val compact = maxWidth < 420.dp
            val chartSize = maxWidth.coerceAtMost(220.dp)
            val adaptiveStrokeWidth = (chartSize / 5).coerceIn(18.dp, strokeWidth)
            val legendItems = data.take(if (compact) 6 else 5)

            if (compact) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    DonutRing(
                        data = data,
                        totalAmount = totalAmount,
                        chartSize = chartSize,
                        adaptiveStrokeWidth = adaptiveStrokeWidth,
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        legendItems.forEachIndexed { index, stat ->
                            DonutLegendChip(
                                stat = stat,
                                color = ChartColors[index % ChartColors.size],
                            )
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DonutRing(
                        data = data,
                        totalAmount = totalAmount,
                        chartSize = chartSize,
                        adaptiveStrokeWidth = adaptiveStrokeWidth,
                    )
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        legendItems.forEachIndexed { index, stat ->
                            DonutLegendRow(
                                stat = stat,
                                color = ChartColors[index % ChartColors.size],
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DonutRing(
    data: List<CategoryStatistic>,
    totalAmount: Long,
    chartSize: Dp,
    adaptiveStrokeWidth: Dp,
) {
    val trackColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
    val secondaryTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    val primaryTextColor = MaterialTheme.colorScheme.onSurface

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier.size(chartSize),
    ) {
        Canvas(modifier = Modifier.size(chartSize)) {
            val stroke = adaptiveStrokeWidth.toPx()
            val diameter = size.minDimension
            val topLeft = Offset(stroke / 2, stroke / 2)
            val arcSize = Size(diameter - stroke, diameter - stroke)
            val gapAngle = 2.8f

            drawArc(
                color = trackColor,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )

            var startAngle = -90f
            data.forEachIndexed { index, stat ->
                val sweep = stat.percentage * 360f
                val adjustedSweep = max(0.8f, sweep - gapAngle)
                drawArc(
                    color = ChartColors[index % ChartColors.size],
                    startAngle = startAngle,
                    sweepAngle = adjustedSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
                startAngle += sweep
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = "总计",
                style = MaterialTheme.typography.bodySmall,
                color = secondaryTextColor,
            )
            Text(
                text = AmountUtils.toDisplayString(totalAmount),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = primaryTextColor,
            )
        }
    }
}

@Composable
private fun DonutLegendChip(
    stat: CategoryStatistic,
    color: Color,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stat.categoryName,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun DonutLegendRow(
    stat: CategoryStatistic,
    color: Color,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(color),
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stat.categoryName,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "${(stat.percentage * 100).toInt()}%",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = color,
            )
            Text(
                text = AmountUtils.toDisplayString(stat.totalAmount),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.heightIn(min = 0.dp),
            )
        }
    }
}
