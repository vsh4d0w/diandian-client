package com.diandian.bookkeeping.feature.entity

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
