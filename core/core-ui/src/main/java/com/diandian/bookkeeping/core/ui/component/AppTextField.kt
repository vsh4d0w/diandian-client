package com.diandian.bookkeeping.core.ui.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.diandian.bookkeeping.core.ui.theme.appAccentOutline

@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    readOnly: Boolean = false,
    singleLine: Boolean = false,
    minLines: Int = 1,
    maxLines: Int = if (singleLine) 1 else Int.MAX_VALUE,
    isError: Boolean = false,
    label: (@Composable (() -> Unit))? = null,
    placeholder: (@Composable (() -> Unit))? = null,
    supportingText: (@Composable (() -> Unit))? = null,
    leadingIcon: (@Composable (() -> Unit))? = null,
    trailingIcon: (@Composable (() -> Unit))? = null,
    textStyle: TextStyle = MaterialTheme.typography.bodyLarge,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val focused by interactionSource.collectIsFocusedAsState()
    val colorScheme = MaterialTheme.colorScheme

    val containerColor by animateColorAsState(
        targetValue = when {
            !enabled -> colorScheme.surfaceVariant.copy(alpha = 0.22f).compositeOver(colorScheme.surface)
            focused -> colorScheme.primary.copy(alpha = 0.06f).compositeOver(colorScheme.surface)
            else -> colorScheme.surfaceVariant.copy(alpha = 0.18f).compositeOver(colorScheme.surface)
        },
        label = "appTextFieldContainerColor",
    )
    val borderColor by animateColorAsState(
        targetValue = when {
            isError -> colorScheme.error
            focused -> appAccentOutline(
                accent = colorScheme.primary,
                lightAlpha = 0.7f,
                darkAlpha = 0.92f,
            )
            else -> colorScheme.outlineVariant.copy(alpha = 0.7f)
        },
        label = "appTextFieldBorderColor",
    )
    val textColor = if (enabled) colorScheme.onSurface else colorScheme.onSurface.copy(alpha = 0.5f)
    val labelColor = when {
        isError -> colorScheme.error
        focused -> colorScheme.primary
        else -> colorScheme.onSurfaceVariant
    }
    val placeholderColor = colorScheme.onSurfaceVariant.copy(alpha = 0.78f)
    val iconColor = if (enabled) {
        if (focused && !isError) colorScheme.primary else colorScheme.onSurfaceVariant
    } else {
        colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
    }
    val shape = RoundedCornerShape(22.dp)
    val mergedTextStyle = MaterialTheme.typography.bodyLarge.merge(textStyle)

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        label?.let {
            CompositionLocalProvider(
                LocalContentColor provides labelColor,
                LocalTextStyle provides MaterialTheme.typography.labelLarge,
                content = {
                    Box(modifier = Modifier.padding(horizontal = 4.dp)) {
                        it()
                    }
                },
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(shape)
                .background(containerColor)
                .border(width = 1.dp, color = borderColor, shape = shape)
                .padding(horizontal = 18.dp, vertical = 16.dp),
        ) {
            BasicTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = if (singleLine) 24.dp else 84.dp),
                enabled = enabled,
                readOnly = readOnly,
                singleLine = singleLine,
                minLines = minLines,
                maxLines = maxLines,
                textStyle = mergedTextStyle.copy(color = textColor),
                cursorBrush = SolidColor(if (isError) colorScheme.error else colorScheme.primary),
                visualTransformation = visualTransformation,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                interactionSource = interactionSource,
                decorationBox = { innerTextField ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = if (singleLine) Alignment.CenterVertically else Alignment.Top,
                    ) {
                        leadingIcon?.let {
                            CompositionLocalProvider(LocalContentColor provides iconColor) {
                                Box(
                                    modifier = Modifier.padding(top = if (singleLine) 0.dp else 2.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    it()
                                }
                            }
                        }

                        Box(
                            modifier = Modifier.weight(1f),
                        ) {
                            if (value.isEmpty()) {
                                placeholder?.let {
                                    CompositionLocalProvider(
                                        LocalContentColor provides placeholderColor,
                                        LocalTextStyle provides mergedTextStyle,
                                    ) {
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            it()
                                        }
                                    }
                                }
                            }
                            innerTextField()
                        }

                        trailingIcon?.let {
                            CompositionLocalProvider(LocalContentColor provides iconColor) {
                                Box(
                                    modifier = Modifier.padding(top = if (singleLine) 0.dp else 2.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    it()
                                }
                            }
                        }
                    }
                },
            )
        }

        supportingText?.let {
            CompositionLocalProvider(
                LocalContentColor provides if (isError) colorScheme.error else colorScheme.onSurfaceVariant,
                LocalTextStyle provides MaterialTheme.typography.bodySmall,
                content = {
                    Box(modifier = Modifier.padding(horizontal = 4.dp)) {
                        it()
                    }
                },
            )
        }
    }
}

@Composable
fun AppTextFieldLabel(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        modifier = modifier,
        style = MaterialTheme.typography.labelLarge,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}
