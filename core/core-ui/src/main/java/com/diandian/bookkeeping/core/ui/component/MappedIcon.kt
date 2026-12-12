package com.diandian.bookkeeping.core.ui.component

import android.graphics.Paint
import android.graphics.Typeface
import androidx.compose.foundation.Canvas
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.isSpecified
import kotlin.math.min

private const val DRAWABLE_ICON_SCALE = 1.15f

@Composable
fun MappedIcon(
    iconName: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    tint: Color = LocalContentColor.current,
    textStyle: TextStyle = MaterialTheme.typography.titleMedium,
    preserveOriginalColorsForDrawable: Boolean = false,
) {
    val textIcon = IconMapper.getTextIconGlyph(iconName)
    if (textIcon != null) {
        val textIconModifier = if (contentDescription != null) {
            modifier.semantics { this.contentDescription = contentDescription }
        } else {
            modifier
        }
        Canvas(modifier = textIconModifier) {
            val minDimension = min(size.width, size.height)
            if (minDimension <= 0f) return@Canvas

            val requestedTextSize = if (textStyle.fontSize.isSpecified) {
                textStyle.fontSize.toPx()
            } else {
                minDimension * 0.7f
            }
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = tint.toArgb()
                textAlign = Paint.Align.CENTER
                isSubpixelText = true
                textSize = min(requestedTextSize, minDimension * 0.9f)
                typeface = Typeface.create(
                    Typeface.DEFAULT,
                    if ((textStyle.fontWeight ?: FontWeight.Medium).weight >= FontWeight.SemiBold.weight) {
                        Typeface.BOLD
                    } else {
                        Typeface.NORMAL
                    },
                )
            }
            val maxTextWidth = minDimension * 0.78f
            val maxTextHeight = minDimension * 0.78f
            val measuredWidth = paint.measureText(textIcon).coerceAtLeast(1f)
            val initialFontMetrics = paint.fontMetrics
            val measuredHeight = (initialFontMetrics.descent - initialFontMetrics.ascent).coerceAtLeast(1f)
            val scale = min(
                1f,
                min(
                    maxTextWidth / measuredWidth,
                    maxTextHeight / measuredHeight,
                ),
            )
            if (scale < 1f) {
                paint.textSize *= scale
            }

            val fontMetrics = paint.fontMetrics
            val baseline = size.height / 2f - (fontMetrics.ascent + fontMetrics.descent) / 2f

            drawContext.canvas.nativeCanvas.drawText(
                textIcon,
                size.width / 2f,
                baseline,
                paint,
            )
        }
    } else {
        when (val resolvedIcon = IconMapper.getResolvedIcon(iconName)) {
            is ResolvedIcon.Drawable -> Icon(
                painter = painterResource(id = resolvedIcon.resId),
                contentDescription = contentDescription,
                modifier = modifier.graphicsLayer(
                    scaleX = DRAWABLE_ICON_SCALE,
                    scaleY = DRAWABLE_ICON_SCALE,
                ),
                tint = if (preserveOriginalColorsForDrawable) Color.Unspecified else tint,
            )
            is ResolvedIcon.Vector -> Icon(
                imageVector = resolvedIcon.imageVector,
                contentDescription = contentDescription,
                modifier = modifier,
                tint = tint,
            )
        }
    }
}
