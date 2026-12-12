package com.diandian.bookkeeping.core.ui.component

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.max

data class ResponsivePageMetrics(
    val compactWidth: Boolean,
    val compactHeight: Boolean,
    val wideLayout: Boolean,
)

@Composable
fun ResponsivePageContainer(
    modifier: Modifier = Modifier,
    maxContentWidth: Dp = 760.dp,
    topPadding: Dp? = null,
    bottomPadding: Dp? = null,
    content: @Composable ColumnScope.(ResponsivePageMetrics) -> Unit,
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
    ) {
        val metrics = ResponsivePageMetrics(
            compactWidth = maxWidth < 380.dp,
            compactHeight = maxHeight < 720.dp,
            wideLayout = maxWidth >= 680.dp,
        )
        val horizontalPadding = when {
            maxWidth < 360.dp -> 12.dp
            maxWidth < 600.dp -> 16.dp
            else -> 24.dp
        }
        val defaultVerticalPadding = if (metrics.compactHeight) 12.dp else 20.dp
        val resolvedTopPadding = topPadding ?: defaultVerticalPadding
        val resolvedBottomPadding = bottomPadding ?: defaultVerticalPadding
        val sectionSpacing = if (metrics.compactHeight) 16.dp else 20.dp

        val colorScheme = MaterialTheme.colorScheme
        val gradientStart = colorScheme.primary.copy(alpha = if (metrics.wideLayout) 0.07f else 0.09f)
        val gradientEnd = colorScheme.tertiary.copy(alpha = if (metrics.compactHeight) 0.02f else 0.05f)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            gradientStart.compositeOver(colorScheme.background),
                            gradientEnd.compositeOver(colorScheme.background),
                            colorScheme.background,
                        ),
                    ),
                )
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding)
                .padding(top = resolvedTopPadding, bottom = resolvedBottomPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxContentWidth),
                verticalArrangement = Arrangement.spacedBy(sectionSpacing),
            ) {
                content(metrics)
            }
        }
    }
}

@Composable
fun ResponsiveLazyPageContainer(
    modifier: Modifier = Modifier,
    maxContentWidth: Dp = 760.dp,
    topPadding: Dp? = null,
    bottomPadding: Dp? = null,
    content: LazyListScope.(ResponsivePageMetrics) -> Unit,
) {
    BoxWithConstraints(
        modifier = modifier.fillMaxSize(),
    ) {
        val metrics = ResponsivePageMetrics(
            compactWidth = maxWidth < 380.dp,
            compactHeight = maxHeight < 720.dp,
            wideLayout = maxWidth >= 680.dp,
        )
        val horizontalPadding = when {
            maxWidth < 360.dp -> 12.dp
            maxWidth < 600.dp -> 16.dp
            else -> 24.dp
        }
        val defaultVerticalPadding = if (metrics.compactHeight) 12.dp else 20.dp
        val resolvedTopPadding = topPadding ?: defaultVerticalPadding
        val resolvedBottomPadding = bottomPadding ?: defaultVerticalPadding
        val sectionSpacing = if (metrics.compactHeight) 16.dp else 20.dp

        val colorScheme = MaterialTheme.colorScheme
        val gradientStart = colorScheme.primary.copy(alpha = if (metrics.wideLayout) 0.07f else 0.09f)
        val gradientEnd = colorScheme.tertiary.copy(alpha = if (metrics.compactHeight) 0.02f else 0.05f)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            gradientStart.compositeOver(colorScheme.background),
                            gradientEnd.compositeOver(colorScheme.background),
                            colorScheme.background,
                        ),
                    ),
                ),
            contentPadding = PaddingValues(
                start = horizontalPadding,
                top = resolvedTopPadding,
                end = horizontalPadding,
                bottom = resolvedBottomPadding,
            ),
            verticalArrangement = Arrangement.spacedBy(sectionSpacing),
        ) {
            content(metrics)
        }
    }
}

@Composable
fun ResponsivePageHeader(
    title: String,
    subtitle: String? = null,
    badge: String? = null,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    centerTitle: Boolean = false,
    modifier: Modifier = Modifier,
) {
    if (centerTitle) {
        SubcomposeLayout(
            modifier = modifier.fillMaxWidth(),
        ) { constraints ->
            val looseConstraints = constraints.copy(minWidth = 0, minHeight = 0)
            val trailingPlaceables = subcompose("trailing") {
                when {
                    trailingContent != null -> Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        content = trailingContent,
                    )

                    badge != null -> Badge(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                        )
                    }

                    else -> Unit
                }
            }.map { measurable ->
                measurable.measure(looseConstraints)
            }

            val trailingWidth = trailingPlaceables.maxOfOrNull { it.width } ?: 0
            val trailingHeight = trailingPlaceables.maxOfOrNull { it.height } ?: 0
            val reservedSideWidth = trailingWidth.coerceAtMost(constraints.maxWidth / 3)
            val titleMaxWidth = (constraints.maxWidth - (reservedSideWidth * 2)).coerceAtLeast(0)
            val titlePlaceables = subcompose("title") {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = title,
                        modifier = Modifier.fillMaxWidth(),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center,
                    )
                    subtitle?.let {
                        Text(
                            text = it,
                            modifier = Modifier.fillMaxWidth(),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                        )
                    }
                }
            }.map { measurable ->
                measurable.measure(
                    looseConstraints.copy(
                        minWidth = titleMaxWidth,
                        maxWidth = titleMaxWidth,
                    ),
                )
            }

            val titleHeight = titlePlaceables.maxOfOrNull { it.height } ?: 0
            val height = max(titleHeight, trailingHeight)

            layout(constraints.maxWidth, height) {
                titlePlaceables.forEach { placeable ->
                    placeable.placeRelative(reservedSideWidth, 0)
                }
                trailingPlaceables.forEach { placeable ->
                    placeable.placeRelative(
                        x = constraints.maxWidth - placeable.width,
                        y = (height - placeable.height) / 2,
                    )
                }
            }
        }
        return
    }

    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
            subtitle?.let {
                Text(
                    text = it,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        when {
            trailingContent != null -> Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                content = trailingContent,
            )
            badge != null -> Badge(
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
            ) {
                Text(
                    text = badge,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
                )
            }
        }
    }
}

@Composable
fun ResponsivePageContentWidth(
    modifier: Modifier = Modifier,
    maxContentWidth: Dp = 760.dp,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = maxContentWidth),
        ) {
            content()
        }
    }
}

@Composable
fun ResponsiveSectionCard(
    title: String? = null,
    subtitle: String? = null,
    headerTrailingContent: (@Composable RowScope.() -> Unit)? = null,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f),
    headerLeadingContent: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        border = BorderStroke(1.dp, borderColor),
        colors = CardDefaults.cardColors(
            containerColor = containerColor,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 22.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (title != null || subtitle != null || headerTrailingContent != null || headerLeadingContent != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    headerLeadingContent?.invoke()
                    if (title != null || subtitle != null) {
                        Column(
                            modifier = if (headerTrailingContent != null || headerLeadingContent != null) Modifier.weight(1f) else Modifier,
                            verticalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            title?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                            subtitle?.let {
                                Text(
                                    text = it,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }
                    }
                    headerTrailingContent?.let { trailingContent ->
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            content = trailingContent,
                        )
                    }
                }
            }
            content()
        }
    }
}
