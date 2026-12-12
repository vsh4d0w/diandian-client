package com.diandian.bookkeeping.feature.bill.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
fun NumericKeyboard(
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    onConfirmClick: () -> Unit,
    confirmEnabled: Boolean,
    accentColor: Color,
    compactMode: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val keyRows = listOf(
        listOf("7", "8", "9"),
        listOf("4", "5", "6"),
        listOf("1", "2", "3"),
        listOf("0", ".", "00"),
    )
    val spacing = if (compactMode) 8.dp else 8.dp
    val defaultKeyHeight = if (compactMode) 48.dp else 52.dp
    val maxKeyboardHeight = screenHeight * 0.34f
    val maxKeyHeight = ((maxKeyboardHeight - (spacing * 3)) / 4).coerceAtLeast(42.dp)
    val keyHeight = minOf(defaultKeyHeight, maxKeyHeight)
    val keyboardHeight = (keyHeight * 4) + (spacing * 3)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 12.dp, top = 4.dp, end = 12.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(spacing),
    ) {
        Column(
            modifier = Modifier
                .weight(3f)
                .height(keyboardHeight),
            verticalArrangement = Arrangement.spacedBy(spacing),
        ) {
            keyRows.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(spacing),
                ) {
                    row.forEach { key ->
                        KeyboardKey(
                            key = key,
                            keyHeight = keyHeight,
                            compactMode = compactMode,
                            modifier = Modifier.weight(1f),
                            onClick = { onDigitClick(key) },
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .height(keyboardHeight),
            verticalArrangement = Arrangement.spacedBy(spacing),
        ) {
            KeyboardKey(
                key = "backspace",
                keyHeight = keyHeight,
                compactMode = compactMode,
                modifier = Modifier.fillMaxWidth(),
                onClick = onBackspaceClick,
            )
            ConfirmKey(
                accentColor = accentColor,
                compactMode = compactMode,
                enabled = confirmEnabled,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                onClick = onConfirmClick,
            )
        }
    }
}

@Composable
private fun KeyboardKey(
    key: String,
    keyHeight: Dp,
    compactMode: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(keyHeight)
            .clip(RoundedCornerShape(if (compactMode) 18.dp else 22.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.72f),
                shape = RoundedCornerShape(if (compactMode) 18.dp else 22.dp),
            )
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (key == "backspace") {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Backspace,
                contentDescription = "退格",
                tint = MaterialTheme.colorScheme.onSurface,
            )
        } else {
            Text(
                text = key,
                style = if (compactMode) {
                    MaterialTheme.typography.titleLarge
                } else {
                    MaterialTheme.typography.headlineSmall
                },
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun ConfirmKey(
    accentColor: Color,
    compactMode: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val contentColor = if (accentColor.luminance() > 0.55f) Color(0xFF102030) else Color.White
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(if (compactMode) 20.dp else 24.dp))
            .background(accentColor.copy(alpha = if (enabled) 1f else 0.56f))
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = "完成",
            style = if (compactMode) {
                MaterialTheme.typography.titleMedium
            } else {
                MaterialTheme.typography.headlineSmall
            },
            fontWeight = FontWeight.SemiBold,
            color = contentColor.copy(alpha = if (enabled) 1f else 0.78f),
        )
    }
}
