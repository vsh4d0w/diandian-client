package com.diandian.bookkeeping.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.luminance

@Composable
fun appUsesDarkSurface(): Boolean =
    MaterialTheme.colorScheme.surface.luminance() < 0.5f

@Composable
fun appOutlineVariant(
    lightAlpha: Float,
    darkAlpha: Float,
): Color {
    val colorScheme = MaterialTheme.colorScheme
    return colorScheme.outlineVariant.copy(
        alpha = if (appUsesDarkSurface()) darkAlpha else lightAlpha,
    )
}

@Composable
fun appTintedSurface(
    tint: Color,
    lightAlpha: Float,
    darkAlpha: Float,
    base: Color = MaterialTheme.colorScheme.surface,
): Color =
    tint.copy(alpha = if (appUsesDarkSurface()) darkAlpha else lightAlpha)
        .compositeOver(base)

@Composable
fun appAccentOutline(
    accent: Color,
    lightAlpha: Float,
    darkAlpha: Float,
): Color =
    accent.copy(alpha = if (appUsesDarkSurface()) darkAlpha else lightAlpha)

@Composable
fun appPageBackgroundStart(
    lightAlpha: Float = 0.08f,
    darkAlpha: Float = 0.14f,
): Color =
    appTintedSurface(
        tint = MaterialTheme.colorScheme.primary,
        lightAlpha = lightAlpha,
        darkAlpha = darkAlpha,
        base = MaterialTheme.colorScheme.background,
    )

@Composable
fun appPageBackgroundEnd(
    lightAlpha: Float = 0.04f,
    darkAlpha: Float = 0.08f,
): Color =
    appTintedSurface(
        tint = MaterialTheme.colorScheme.tertiary,
        lightAlpha = lightAlpha,
        darkAlpha = darkAlpha,
        base = MaterialTheme.colorScheme.background,
    )

@Composable
fun appPageSurface(
    lightAlpha: Float,
    darkAlpha: Float,
): Color =
    appTintedSurface(
        tint = MaterialTheme.colorScheme.surface,
        lightAlpha = lightAlpha,
        darkAlpha = darkAlpha,
        base = MaterialTheme.colorScheme.background,
    )

@Composable
fun appHeroSurfaceStart(
    lightAlpha: Float = 0.98f,
    darkAlpha: Float = 0.92f,
): Color =
    appTintedSurface(
        tint = MaterialTheme.colorScheme.primaryContainer,
        lightAlpha = lightAlpha,
        darkAlpha = darkAlpha,
    )

@Composable
fun appHeroSurfaceEnd(
    lightAlpha: Float = 0.92f,
    darkAlpha: Float = 0.82f,
): Color =
    appTintedSurface(
        tint = MaterialTheme.colorScheme.tertiaryContainer,
        lightAlpha = lightAlpha,
        darkAlpha = darkAlpha,
    )

/**
 * 参考一刻记账截图采样得到的概览卡纯色背景：
 * 浅色 #E4EE95（账单/资产概览卡的浅橄榄黄），深色用 primaryContainer 深橄榄。
 * 用于「账单概览」「资产概览」两处，替代原来的渐变色。
 */
@Composable
fun appYikeOverviewSurface(): Color =
    if (appUsesDarkSurface()) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        Color(0xFFE4EE95)
    }

@Composable
fun appStatisticsChipTrack(
    lightAlpha: Float = 0.7f,
    darkAlpha: Float = 0.44f,
): Color =
    appTintedSurface(
        tint = MaterialTheme.colorScheme.secondaryContainer,
        lightAlpha = lightAlpha,
        darkAlpha = darkAlpha,
        base = Color.Transparent,
    )

@Composable
fun appStatisticsChartGuide(
    lightAlpha: Float = 0.86f,
    darkAlpha: Float = 0.72f,
): Color =
    appOutlineVariant(
        lightAlpha = lightAlpha,
        darkAlpha = darkAlpha,
    )

@Composable
fun appStatisticsAccentSurface(
    lightAlpha: Float = 0.38f,
    darkAlpha: Float = 0.22f,
): Color =
    appTintedSurface(
        tint = MaterialTheme.colorScheme.primaryContainer,
        lightAlpha = lightAlpha,
        darkAlpha = darkAlpha,
    )
