package com.diandian.bookkeeping.feature.settings

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.math.max
import kotlin.math.roundToInt

val SupportedAvatarMimeTypes = arrayOf(
    "image/png",
    "image/jpeg",
    "image/webp",
    "image/gif",
    "image/bmp",
    "image/heic",
    "image/heif",
)

const val SupportedAvatarFormatsLabel = "PNG/JPG/JPEG/WEBP/GIF/BMP/HEIC/HEIF"

@Composable
fun ProfileAvatar(
    avatarUri: String?,
    fallbackLabel: String,
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.primaryContainer,
    contentColor: Color = MaterialTheme.colorScheme.onPrimaryContainer,
    textStyle: TextStyle = MaterialTheme.typography.headlineMedium,
) {
    val context = LocalContext.current
    val avatarBitmap by produceState<ImageBitmap?>(initialValue = null, avatarUri) {
        value = loadAvatarBitmap(context, avatarUri)
    }
    val fallbackGlyph = rememberAvatarGlyph(fallbackLabel)

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        when {
            avatarBitmap != null -> {
                Image(
                    bitmap = avatarBitmap!!,
                    contentDescription = "头像",
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }

            fallbackGlyph != null -> {
                Text(
                    text = fallbackGlyph,
                    style = textStyle,
                    fontWeight = FontWeight.Bold,
                    color = contentColor,
                    maxLines = 1,
                )
            }

            else -> {
                Icon(
                    imageVector = Icons.Filled.AccountCircle,
                    contentDescription = "默认头像",
                    tint = contentColor,
                )
            }
        }
    }
}

private fun rememberAvatarGlyph(label: String): String? {
    val trimmed = label.trim()
    if (trimmed.isEmpty()) return null
    val glyphEnd = trimmed.offsetByCodePoints(0, 1)
    val glyph = trimmed.substring(0, glyphEnd)
    return if (glyph.any { it.isLetter() }) {
        glyph.uppercase(Locale.ROOT)
    } else {
        glyph
    }
}

private suspend fun loadAvatarBitmap(context: Context, avatarUri: String?): ImageBitmap? =
    withContext(Dispatchers.IO) {
        if (avatarUri.isNullOrBlank()) return@withContext null
        val uri = runCatching { Uri.parse(avatarUri) }.getOrNull() ?: return@withContext null
        decodeAvatarBitmap(context, uri)?.asImageBitmap()
    }

private fun decodeAvatarBitmap(context: Context, uri: Uri): Bitmap? {
    return runCatching {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                val width = info.size.width
                val height = info.size.height
                val maxEdge = max(width, height)
                if (maxEdge > AVATAR_TARGET_EDGE) {
                    val scale = AVATAR_TARGET_EDGE.toFloat() / maxEdge
                    decoder.setTargetSize(
                        (width * scale).roundToInt().coerceAtLeast(1),
                        (height * scale).roundToInt().coerceAtLeast(1),
                    )
                }
                decoder.isMutableRequired = false
            }
        } else {
            decodeSampledBitmap(context, uri, AVATAR_TARGET_EDGE, AVATAR_TARGET_EDGE)
        }
    }.getOrNull()
}

private fun decodeSampledBitmap(
    context: Context,
    uri: Uri,
    reqWidth: Int,
    reqHeight: Int,
): Bitmap? {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        ?: return null

    val options = BitmapFactory.Options().apply {
        inSampleSize = calculateInSampleSize(bounds, reqWidth, reqHeight)
    }
    return context.contentResolver.openInputStream(uri)?.use {
        BitmapFactory.decodeStream(it, null, options)
    }
}

private fun calculateInSampleSize(
    options: BitmapFactory.Options,
    reqWidth: Int,
    reqHeight: Int,
): Int {
    var inSampleSize = 1
    val height = options.outHeight
    val width = options.outWidth
    if (height <= 0 || width <= 0) return inSampleSize

    while (height / inSampleSize > reqHeight || width / inSampleSize > reqWidth) {
        inSampleSize *= 2
    }
    return inSampleSize.coerceAtLeast(1)
}

private const val AVATAR_TARGET_EDGE = 512
