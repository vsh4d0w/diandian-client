package com.diandian.bookkeeping.core.ui.component

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.diandian.bookkeeping.core.ui.theme.BrandTitleStyle

@Composable
fun BrandHeader(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    startContent: (@Composable RowScope.() -> Unit)? = null,
    endContent: (@Composable RowScope.() -> Unit)? = null,
) {
    SubcomposeLayout(
        modifier = modifier.fillMaxWidth(),
    ) { constraints ->
        val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
        val startPlaceables = subcompose("start") {
            if (startContent != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = startContent,
                )
            }
        }.map { measurable ->
            measurable.measure(looseConstraints)
        }
        val endPlaceables = subcompose("end") {
            if (endContent != null) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    content = endContent,
                )
            }
        }.map { measurable ->
            measurable.measure(looseConstraints)
        }

        val startWidth = startPlaceables.maxOfOrNull { it.width } ?: 0
        val endWidth = endPlaceables.maxOfOrNull { it.width } ?: 0
        val sideWidth = maxOf(startWidth, endWidth).coerceAtMost(constraints.maxWidth / 3)
        val centerWidth = (constraints.maxWidth - sideWidth * 2).coerceAtLeast(0)

        val centerPlaceables = subcompose("center") {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = title,
                    style = BrandTitleStyle,
                    color = MaterialTheme.colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                subtitle?.let {
                    Text(
                        text = it,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }.map { measurable ->
            measurable.measure(
                looseConstraints.copy(
                    minWidth = centerWidth,
                    maxWidth = centerWidth,
                ),
            )
        }

        val headerHeight = listOf(
            startPlaceables.maxOfOrNull { it.height } ?: 0,
            endPlaceables.maxOfOrNull { it.height } ?: 0,
            centerPlaceables.maxOfOrNull { it.height } ?: 0,
        ).maxOrNull() ?: 0

        layout(constraints.maxWidth, headerHeight) {
            startPlaceables.forEach { placeable ->
                placeable.placeRelative(
                    x = 0,
                    y = (headerHeight - placeable.height) / 2,
                )
            }
            centerPlaceables.forEach { placeable ->
                placeable.placeRelative(
                    x = sideWidth,
                    y = (headerHeight - placeable.height) / 2,
                )
            }
            endPlaceables.forEach { placeable ->
                placeable.placeRelative(
                    x = constraints.maxWidth - placeable.width,
                    y = (headerHeight - placeable.height) / 2,
                )
            }
        }
    }
}
