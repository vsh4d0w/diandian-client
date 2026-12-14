package com.diandian.bookkeeping.feature.entity

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.model.Entity
import com.diandian.bookkeeping.core.ui.component.AppTextField
import com.diandian.bookkeeping.core.ui.component.EmptyStateView
import com.diandian.bookkeeping.core.ui.component.ResponsiveLazyPageContainer
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold

/** M2-03：商家库搜索页。 */
@Composable
fun EntitySearchScreen(
    onNavigateBack: () -> Unit,
    onEntityClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EntitySearchViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    SecondaryPageScaffold(
        title = "商家库",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
    ) { padding ->
        ResponsiveLazyPageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 760.dp,
            topPadding = 12.dp,
        ) {
            item {
                AppTextField(
                    value = state.query,
                    onValueChange = viewModel::onQueryChanged,
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    placeholder = { Text("搜索商家名称或别名") },
                    leadingIcon = {
                        Icon(Icons.Filled.Search, contentDescription = null)
                    },
                )
            }
            if (state.isLoading) {
                item {
                    Row(modifier = Modifier.fillMaxWidth().padding(24.dp)) {
                        CircularProgressIndicator()
                    }
                }
            }
            items(state.results, key = { it.id }) { entity ->
                EntityRow(entity = entity, onClick = { onEntityClick(entity.id) })
            }
            if (!state.isLoading && state.query.isNotBlank() && state.results.isEmpty()) {
                item { EmptyStateView(message = state.error ?: "未找到匹配商家") }
            }
        }
    }
}

@Composable
private fun EntityRow(entity: Entity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row {
                Text(
                    text = entity.name,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
                    modifier = Modifier.weight(1f),
                )
                entity.avgPriceCents?.let { price ->
                    Text(
                        text = "人均 ¥%.0f".format(price / 100.0),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = listOfNotNull(entity.city, entity.district, entity.category).joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
