package com.diandian.bookkeeping.feature.entity

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.model.Review
import com.diandian.bookkeeping.core.ui.component.EmptyStateView
import com.diandian.bookkeeping.core.ui.component.ResponsiveLazyPageContainer
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold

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
        title = state.entity?.name ?: "商家详情",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    ) { padding ->
        ResponsiveLazyPageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 760.dp,
            topPadding = 12.dp,
        ) {
            state.entity?.let { entity ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(entity.name, style = MaterialTheme.typography.headlineSmall)
                            Text(
                                listOfNotNull(entity.city, entity.district, entity.address, entity.category)
                                    .joinToString(" · "),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            entity.avgPriceCents?.let {
                                Text(
                                    "人均 ¥%.0f".format(it / 100.0),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                )
                            }
                        }
                    }
                }
            }
            item {
                OutlinedButton(
                    onClick = { showReviewDialog = true },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("写评价")
                }
            }
            state.summary?.let { summary ->
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                "%.1f 分 · %d 条评价".format(summary.avgRating, summary.reviewCount),
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            )
                            summary.avgPricePerPersonCents?.let {
                                Text("人均 ¥%.0f".format(it / 100.0))
                            }
                            if (summary.topTags.isNotEmpty()) {
                                Text("热门标签：" + summary.topTags.joinToString(" / "))
                            }
                        }
                    }
                }
            }
            if (state.reviews.isEmpty() && !state.isLoading) {
                item { EmptyStateView(message = "暂无评价") }
            }
            items(state.reviews, key = { it.id }) { review ->
                ReviewRow(review)
            }
        }
    }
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
                    onValueChange = { content = it },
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
    Card(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row {
                Text("★ %.1f".format(review.overallRating), style = MaterialTheme.typography.titleMedium)
                Text(
                    text = review.visitDate ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(start = 12.dp),
                )
            }
            review.content?.let { Text(it, style = MaterialTheme.typography.bodyMedium) }
            if (review.tags.isNotEmpty()) {
                Text(
                    review.tags.joinToString("  "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
