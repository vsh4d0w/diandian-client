package com.diandian.bookkeeping.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.diandian.bookkeeping.core.model.ColorScheme
import com.diandian.bookkeeping.core.model.ThemeMode
import com.diandian.bookkeeping.core.ui.component.ResponsivePageContainer
import com.diandian.bookkeeping.core.ui.component.ResponsiveSectionCard
import com.diandian.bookkeeping.core.ui.component.SecondaryPageScaffold
import com.diandian.bookkeeping.core.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeSettingsScreen(
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ThemeSettingsViewModel = hiltViewModel(),
) {
    val currentMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val currentColorScheme by viewModel.colorScheme.collectAsStateWithLifecycle()

    SecondaryPageScaffold(
        title = "主题设置",
        onNavigateBack = onNavigateBack,
        modifier = modifier,
        showTitle = false,
    ) { padding ->
        ResponsivePageContainer(
            modifier = Modifier.padding(padding),
            maxContentWidth = 720.dp,
            topPadding = 10.dp,
        ) { metrics ->
            ThemeHeroCard(
                currentMode = currentMode,
                currentColorScheme = currentColorScheme,
            )

            ResponsiveSectionCard(
                title = "显示模式",
            ) {
                ThemeOption(
                    title = "跟随系统",
                    selected = currentMode == ThemeMode.SYSTEM,
                    onClick = { viewModel.setThemeMode(ThemeMode.SYSTEM) },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                ThemeOption(
                    title = "浅色模式",
                    selected = currentMode == ThemeMode.LIGHT,
                    onClick = { viewModel.setThemeMode(ThemeMode.LIGHT) },
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                ThemeOption(
                    title = "深色模式",
                    selected = currentMode == ThemeMode.DARK,
                    onClick = { viewModel.setThemeMode(ThemeMode.DARK) },
                )
            }

            ResponsiveSectionCard(
                title = "主题配色",
            ) {
                val colorOptionsPerRow = when {
                    metrics.compactWidth -> 2
                    metrics.wideLayout -> 4
                    else -> 3
                }

                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    maxItemsInEachRow = colorOptionsPerRow,
                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    ColorScheme.entries.forEach { scheme ->
                        ColorSchemeOption(
                            name = scheme.displayName,
                            preview = themePreviewPalette(scheme),
                            selected = currentColorScheme == scheme,
                            onClick = { viewModel.setColorScheme(scheme) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeHeroCard(
    currentMode: ThemeMode,
    currentColorScheme: ColorScheme,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(22.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .background(MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.12f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Filled.Palette,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = "当前主题方案",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.72f),
                )
                Text(
                    text = "${modeDisplayName(currentMode)} · ${currentColorScheme.displayName}",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
            }
            Icon(
                imageVector = Icons.Filled.PhoneAndroid,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.88f),
            )
        }
    }
}

@Composable
private fun ThemeOption(
    title: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(
            selected = selected,
            onClick = onClick,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun ColorSchemeOption(
    name: String,
    preview: ThemePreviewPalette,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme

    Column(
        modifier = modifier
            .width(140.dp)
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .background(
                if (selected) {
                    colorScheme.primaryContainer.copy(alpha = 0.24f)
                } else {
                    colorScheme.surfaceVariant.copy(alpha = 0.35f)
                },
            )
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) colorScheme.primary else colorScheme.outlineVariant.copy(alpha = 0.72f),
                shape = RoundedCornerShape(20.dp),
            )
            .padding(vertical = 16.dp, horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ThemeColorDot(color = preview.primary)
            ThemeColorDot(color = preview.secondary)
            ThemeColorDot(color = preview.tertiary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            ThemeColorDot(
                color = preview.primaryContainer,
                size = 18.dp,
                borderColor = preview.primary.copy(alpha = 0.22f),
            )
            ThemeColorDot(
                color = preview.secondaryContainer,
                size = 18.dp,
                borderColor = preview.secondary.copy(alpha = 0.22f),
            )
            ThemeColorDot(
                color = preview.tertiaryContainer,
                size = 18.dp,
                borderColor = preview.tertiary.copy(alpha = 0.22f),
            )
        }
        Box(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = name,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) colorScheme.primary else colorScheme.onSurfaceVariant,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal,
                modifier = Modifier.align(Alignment.Center),
            )
            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .size(24.dp)
                        .clip(CircleShape)
                        .background(colorScheme.primary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Filled.Check,
                        contentDescription = "已选中",
                        tint = colorScheme.onPrimary,
                        modifier = Modifier.size(14.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun ThemeColorDot(
    color: Color,
    modifier: Modifier = Modifier,
    size: androidx.compose.ui.unit.Dp = 22.dp,
    borderColor: Color = Color.Transparent,
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(color)
            .then(
                if (borderColor != Color.Transparent) {
                    Modifier.border(1.dp, borderColor, CircleShape)
                } else {
                    Modifier
                },
            ),
    )
}

private data class ThemePreviewPalette(
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val primaryContainer: Color,
    val secondaryContainer: Color,
    val tertiaryContainer: Color,
)

private fun themePreviewPalette(colorScheme: ColorScheme): ThemePreviewPalette {
    val scheme = when (colorScheme) {
        ColorScheme.CHINA_RED -> ChinaRedLightColorScheme
        ColorScheme.KLEIN_BLUE -> KleinBlueLightColorScheme
        ColorScheme.OLIVE_GREEN -> OliveGreenLightColorScheme
        ColorScheme.SCHENBRUNN_YELLOW -> SchenbrunnYellowLightColorScheme
        ColorScheme.JADE_GREEN -> JadeGreenLightColorScheme
        ColorScheme.CHERRY_BLOSSOM -> CherryBlossomLightColorScheme
        ColorScheme.MINT -> MintLightColorScheme
        ColorScheme.GLACIAL_SILVER -> GlacialSilverLightColorScheme
        ColorScheme.DANXIA_ORANGE -> DanxiaOrangeLightColorScheme
        ColorScheme.CELADON_BLUE -> CeladonBlueLightColorScheme
    }
    return ThemePreviewPalette(
        primary = scheme.primary,
        secondary = scheme.secondary,
        tertiary = scheme.tertiary,
        primaryContainer = scheme.primaryContainer,
        secondaryContainer = scheme.secondaryContainer,
        tertiaryContainer = scheme.tertiaryContainer,
    )
}

private fun modeDisplayName(mode: ThemeMode): String = when (mode) {
    ThemeMode.SYSTEM -> "跟随系统"
    ThemeMode.LIGHT -> "浅色模式"
    ThemeMode.DARK -> "深色模式"
}
