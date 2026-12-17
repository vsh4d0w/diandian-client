package com.diandian.bookkeeping.feature.entity

import androidx.compose.foundation.background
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
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.model.Entity
import com.diandian.bookkeeping.core.model.Review
import com.diandian.bookkeeping.core.model.ReviewSummary
import com.diandian.bookkeeping.core.ui.component.EmptyStateView
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold
import com.diandian.bookkeeping.core.ui.theme.appHeroSurfaceEnd
import com.diandian.bookkeeping.core.ui.theme.appHeroSurfaceStart

/** M2-03：商家详情（含评价摘要）。 */
@Composable
fun EntityDetailScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntityDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showReviewDialog by remember { mutableStateOf(false) }

    if (showReviewDialog) {
        ReviewDialog(
            isSubmitting = state.isSubmitting,
            onDismiss = { showReviewDialog = false },
            onSubmit = { rating, content, tags ->
                viewModel.submitReview(rating, content, tags)
                showReviewDialog = false
            },
        )
    }

    SecondaryPageScaffold(
        title = "商家详情",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    ) { padding ->
        ResponsivePageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 760.dp,
            topPadding = 12.dp,
        ) {
            val entity = state.entity
            if (entity == null && state.isLoading) {
                Text(
                    text = "正在加载商家信息…",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else if (entity == null) {
                EmptyStateView(title = "无法打开商家", message = state.error ?: "商家不存在")
            } else {
                EntityHeaderCard(entity = entity, summary = state.summary)
                state.message?.let { message ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = viewModel::clearMessage) { Text("知道了") }
                        }
                    }
                }
                ResponsiveSectionCard(
                    title = "用户评价",
                    subtitle = reviewSubtitle(state.summary),
                    headerTrailingContent = {
                        TextButton(onClick = { showReviewDialog = true }) { Text("写评价") }
                    },
                ) {
                    if (state.isLoading) {
                        Text(
                            text = "正在加载评价…",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else if (state.reviews.isEmpty()) {
                        Text(
                            text = "还没有评价，写下第一条真实体验吧。",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    } else {
                        state.reviews.forEachIndexed { index, review ->
                            ReviewRow(review)
                            if (index != state.reviews.lastIndex) {
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EntityHeaderCard(entity: Entity, summary: ReviewSummary?) {
    val price = summary?.avgPricePerPersonCents ?: entity.avgPriceCents
    val tags = (entity.tags + summary?.topTags.orEmpty()).distinct().take(5)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = Brush.linearGradient(listOf(appHeroSurfaceStart(), appHeroSurfaceEnd())),
                shape = RoundedCornerShape(28.dp),
            )
            .padding(22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = entityInitial(entity.name),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = entity.name,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = listOfNotNull(entity.category, entity.city, entity.district)
                        .filter { it.isNotBlank() }
                        .joinToString(" · "),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        if (!entity.address.isNullOrBlank()) {
            Text(
                text = "地址：${entity.address}",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EntityMetric(label = "评分", value = summary?.let { "%.1f".format(it.avgRating) } ?: "—", modifier = Modifier.weight(1f))
            EntityMetric(label = "评价", value = summary?.let { "${it.reviewCount} 条" } ?: "—", modifier = Modifier.weight(1f))
            EntityMetric(label = "人均", value = price?.let { "¥%.0f".format(it / 100.0) } ?: "—", modifier = Modifier.weight(1f))
        }
        if (tags.isNotEmpty()) {
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                tags.forEach { tag ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.7f),
                    ) {
                        Text(
                            text = tag,
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EntityMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.65f), RoundedCornerShape(16.dp))
            .padding(horizontal = 10.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

private fun reviewSubtitle(summary: ReviewSummary?): String {
    if (summary == null || summary.reviewCount == 0) return "暂无评分"
    return "共 %d 条评价".format(summary.reviewCount)
}

@Composable
private fun ReviewDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (Double, String, List<String>) -> Unit,
) {
    var rating by remember { mutableStateOf(5.0) }
    var content by remember { mutableStateOf("") }
    var tagsText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("写评价") },
        text = {
            Column {
                Text("综合评分：%.1f".format(rating))
                Slider(
                    value = rating.toFloat(),
                    onValueChange = { rating = (it * 2).toInt() / 2.0 },
                    valueRange = 1f..5f,
                    steps = 7,
                )
                OutlinedTextField(
                    value = content,
                    onValueChange = { content = it.take(500) },
                    label = { Text("评价内容（选填，≤500 字）") },
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = tagsText,
                    onValueChange = { tagsText = it },
                    label = { Text("标签（用逗号分隔）") },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
        },
        confirmButton = {
            TextButton(
                enabled = !isSubmitting,
                onClick = {
                    onSubmit(
                        rating,
                        content,
                        tagsText.split(',', '，').map { it.trim() }.filter { it.isNotEmpty() },
                    )
                },
            ) { Text(if (isSubmitting) "提交中…" else "提交") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } },
    )
}

@Composable
private fun ReviewRow(review: Review) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "★ %.1f".format(review.overallRating),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
            )
            review.pricePerPersonCents?.let {
                Text(
                    text = "人均 ¥%.0f".format(it / 100.0),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 10.dp),
                )
            }
            Spacer(modifier = Modifier.weight(1f))
            review.visitDate?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        review.content?.takeIf { it.isNotBlank() }?.let {
            Text(it, style = MaterialTheme.typography.bodyMedium)
        }
        if (review.tags.isNotEmpty()) {
            Text(
                text = review.tags.joinToString("  ") { "#$it" },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
