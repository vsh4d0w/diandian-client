package com.diandian.bookkeeping.core.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

private val LightError = Color(0xFFBA1A1A)
private val DarkError = Color(0xFFFFB4AB)
private val LightOnError = Color.White
private val DarkOnError = Color(0xFF690005)

// ── 橄榄绿 (OliveGreen) ──
val OliveGreenLightColorScheme = lightColorScheme(
    primary = Color(0xFF596400),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDEB76),
    onPrimaryContainer = Color(0xFF1A1E00),
    secondary = Color(0xFF5E6145),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3E5C2),
    onSecondaryContainer = Color(0xFF1A1D07),
    tertiary = Color(0xFF3B665B),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFBEECDD),
    onTertiaryContainer = Color(0xFF002019),
    background = Color(0xFFFFFCF3),
    onBackground = Color(0xFF1C1C17),
    surface = Color(0xFFFFFCF3),
    onSurface = Color(0xFF1C1C17),
    surfaceVariant = Color(0xFFE4E3D2),
    onSurfaceVariant = Color(0xFF47483B),
    outline = Color(0xFF78786A),
    outlineVariant = Color(0xFFC8C7B7),
    error = LightError,
    onError = LightOnError,
)

val OliveGreenDarkColorScheme = darkColorScheme(
    primary = Color(0xFFC1CF5D),
    onPrimary = Color(0xFF2E3400),
    primaryContainer = Color(0xFF434B00),
    onPrimaryContainer = Color(0xFFDDEB76),
    secondary = Color(0xFFC7C9A7),
    onSecondary = Color(0xFF2F321A),
    secondaryContainer = Color(0xFF46492F),
    onSecondaryContainer = Color(0xFFE3E5C2),
    tertiary = Color(0xFFA2D0C2),
    onTertiary = Color(0xFF06372D),
    tertiaryContainer = Color(0xFF224E43),
    onTertiaryContainer = Color(0xFFBEECDD),
    background = Color(0xFF1C1C17),
    onBackground = Color(0xFFE5E2DA),
    surface = Color(0xFF1C1C17),
    onSurface = Color(0xFFE5E2DA),
    surfaceVariant = Color(0xFF47483B),
    onSurfaceVariant = Color(0xFFC8C7B7),
    outline = Color(0xFF929283),
    outlineVariant = Color(0xFF47483B),
    error = DarkError,
    onError = DarkOnError,
)

@Immutable
object AppColors {
    val ExpenseNeutral: Color
        @Composable get() = if (MaterialTheme.colorScheme.background.luminance() < 0.5f) Color.White else Color.Black

    val IncomeGreen: Color
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFF7AD9A4) else Color(0xFF247A52)

    val TransferBlue: Color
        @Composable get() = if (isSystemInDarkTheme()) Color(0xFF9BB5FF) else Color(0xFF3157D5)
}
