package com.diandian.bookkeeping.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import com.diandian.bookkeeping.core.model.ColorScheme
import com.diandian.bookkeeping.core.model.ThemeMode

@Composable
fun DiandianTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    colorScheme: ColorScheme = ColorScheme.CHINA_RED,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colors = when (colorScheme) {
        ColorScheme.CHINA_RED -> if (darkTheme) ChinaRedDarkColorScheme else ChinaRedLightColorScheme
        ColorScheme.KLEIN_BLUE -> if (darkTheme) KleinBlueDarkColorScheme else KleinBlueLightColorScheme
        ColorScheme.OLIVE_GREEN -> if (darkTheme) OliveGreenDarkColorScheme else OliveGreenLightColorScheme
        ColorScheme.SCHENBRUNN_YELLOW -> if (darkTheme) SchenbrunnYellowDarkColorScheme else SchenbrunnYellowLightColorScheme
        ColorScheme.JADE_GREEN -> if (darkTheme) JadeGreenDarkColorScheme else JadeGreenLightColorScheme
        ColorScheme.CHERRY_BLOSSOM -> if (darkTheme) CherryBlossomDarkColorScheme else CherryBlossomLightColorScheme
        ColorScheme.MINT -> if (darkTheme) MintDarkColorScheme else MintLightColorScheme
        ColorScheme.GLACIAL_SILVER -> if (darkTheme) GlacialSilverDarkColorScheme else GlacialSilverLightColorScheme
        ColorScheme.DANXIA_ORANGE -> if (darkTheme) DanxiaOrangeDarkColorScheme else DanxiaOrangeLightColorScheme
        ColorScheme.CELADON_BLUE -> if (darkTheme) CeladonBlueDarkColorScheme else CeladonBlueLightColorScheme
    }

    MaterialTheme(
        colorScheme = colors,
        typography = AppTypography,
        content = content
    )
}
