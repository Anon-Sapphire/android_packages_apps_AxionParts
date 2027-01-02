/*
 * Copyright (C) 2027 AxionOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.axion.axionparts.ui.components

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/** The wallpaper in the size of a card, sharp and blurred. */
class WallpaperPictures(val sharp: ImageBitmap, val blurred: ImageBitmap)

/** Read once, away from the main thread, and kept until the wallpaper changes. */
private object WallpaperCache {
    private const val WIDTH = 540
    private const val HEIGHT = 900

    private val lock = Mutex()
    private var id = -1
    @Volatile var pictures: WallpaperPictures? = null
        private set

    suspend fun load(context: Context): WallpaperPictures? =
        withContext(Dispatchers.IO) {
            lock.withLock {
                runCatching {
                        val manager = WallpaperManager.getInstance(context)
                        val current = manager.getWallpaperId(WallpaperManager.FLAG_SYSTEM)
                        if (pictures == null || current != id) {
                            pictures = read(manager)
                            id = current
                        }
                    }
                    .onFailure { pictures = null }
                pictures
            }
        }

    private fun read(manager: WallpaperManager): WallpaperPictures? {
        val full = (manager.drawable as? BitmapDrawable)?.bitmap ?: return null
        val scale = maxOf(WIDTH / full.width.toFloat(), HEIGHT / full.height.toFloat()).coerceAtMost(1f)
        val sharp = full.scaledTo((full.width * scale).roundToInt(), (full.height * scale).roundToInt())
        manager.forgetLoadedWallpaper()
        // Made so small that only its soft colours are left. This is the blur of all previews.
        var soft = sharp
        for (part in listOf(4, 16, 44, 22, 11)) {
            soft = soft.scaledTo(sharp.width / part, sharp.height / part)
        }
        return WallpaperPictures(sharp.asImageBitmap(), soft.asImageBitmap())
    }

    private fun Bitmap.scaledTo(w: Int, h: Int): Bitmap =
        Bitmap.createScaledBitmap(this, w.coerceAtLeast(1), h.coerceAtLeast(1), true)
}

/** Null until the wallpaper is there, and with a live wallpaper. */
@Composable
fun rememberWallpaperPictures(): WallpaperPictures? {
    val context = LocalContext.current.applicationContext
    val pictures by
        produceState(WallpaperCache.pictures, context) { value = WallpaperCache.load(context) }
    return pictures
}

/** A picture of a feature on the wallpaper, at the top of its page. Drawn again on a change only. */
@Composable
fun WallpaperPreview(
    height: Dp,
    modifier: Modifier = Modifier,
    content: DrawScope.(WallpaperPictures?) -> Unit,
) {
    val pictures = rememberWallpaperPictures()
    val scheme = MaterialTheme.colorScheme
    val first = scheme.primaryContainer
    val second = scheme.tertiaryContainer
    Canvas(modifier.fillMaxWidth().height(height).clip(RoundedCornerShape(28.dp))) {
        if (pictures != null) {
            drawCovering(pictures.sharp)
        } else {
            drawRect(Brush.linearGradient(listOf(first, second)))
        }
        content(pictures)
    }
}

/** [image] over the whole area, its middle in the middle. */
fun DrawScope.drawCovering(image: ImageBitmap, alpha: Float = 1f) {
    val scale = maxOf(size.width / image.width, size.height / image.height)
    if (scale <= 0f) return
    val w = (size.width / scale).roundToInt().coerceIn(1, image.width)
    val h = (size.height / scale).roundToInt().coerceIn(1, image.height)
    drawImage(
        image,
        srcOffset = IntOffset((image.width - w) / 2, (image.height - h) / 2),
        srcSize = IntSize(w, h),
        dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
        alpha = alpha,
    )
}

/** Still glass: the blurred wallpaper shows through a round box. Everything in pixels. */
fun DrawScope.drawGlass(
    pictures: WallpaperPictures?,
    topLeft: Offset,
    size: Size,
    radius: Float,
    tint: Color = Color.White.copy(alpha = .2f),
    rim: Color = Color.White.copy(alpha = .5f),
    rimWidth: Dp = 1.2.dp,
    blur: Float = 1f,
    alpha: Float = 1f,
) {
    if (pictures != null && blur > 0f) {
        val path =
            Path().apply { addRoundRect(RoundRect(Rect(topLeft, size), CornerRadius(radius))) }
        clipPath(path) { drawCovering(pictures.blurred, blur * alpha) }
    }
    drawRoundRect(tint, topLeft, size, CornerRadius(radius), alpha = alpha)
    val line = rimWidth.toPx()
    if (line > 0f && rim.alpha > 0f) {
        drawRoundRect(
            rim,
            topLeft + Offset(line / 2, line / 2),
            Size(size.width - line, size.height - line),
            CornerRadius((radius - line / 2).coerceAtLeast(0f)),
            alpha = alpha,
            style = Stroke(line),
        )
    }
}

/** Text around [center] (pixels). [size] is in dp: a picture does not grow with the font size. */
fun DrawScope.drawLabel(
    measurer: TextMeasurer,
    text: String,
    center: Offset,
    size: Float,
    color: Color = Color.White,
    alpha: Float = 1f,
) {
    val layout =
        measurer.measure(
            text = text,
            style = TextStyle(fontSize = size.sp, fontWeight = FontWeight.SemiBold),
            maxLines = 1,
            softWrap = false,
            density = Density(density, 1f),
        )
    val topLeft = Offset(center.x - layout.size.width / 2f, center.y - layout.size.height / 2f)
    drawText(layout, color = color, topLeft = topLeft, alpha = alpha)
}
