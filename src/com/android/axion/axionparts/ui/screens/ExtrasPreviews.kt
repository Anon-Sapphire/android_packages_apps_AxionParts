/*
 * Copyright (C) 2027 AxionOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.axion.axionparts.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.axionparts.ui.components.WallpaperPreview
import com.android.axion.axionparts.ui.components.drawCovering
import com.android.axion.axionparts.ui.components.drawGlass
import com.android.axion.axionparts.ui.components.drawLabel
import kotlin.math.abs

/*
 * The pictures at the top of the Axion extras pages. SystemUI's own painters are not available to
 * this app, so they show what an option does, not every pixel of it. None of them uses a live blur.
 */

private fun DrawScope.pill(
    color: Color,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    alpha: Float = 1f,
) = drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(minOf(w, h) / 2), alpha = alpha)

internal enum class RimColors {
    SOLID,
    LINEAR,
    SWEEP,
}

/** [radius] is negative for fully round tiles. */
@Composable
internal fun TileRimPreview(
    enabled: Boolean,
    colors: RimColors,
    start: Color,
    end: Color,
    intensity: Float,
    thickness: Dp,
    glowDepth: Dp,
    glow: Float,
    radius: Int,
) {
    WallpaperPreview(height = 140.dp) { pictures ->
        val gap = 14.dp.toPx()
        val edge = 32.dp.toPx()
        val tile = Size((size.width - 2 * edge - gap) / 2, 54.dp.toPx())
        val round =
            if (radius < 0) tile.height / 2 else minOf(radius.dp.toPx(), tile.height / 2)
        for (i in 0..1) {
            val at = Offset(edge + i * (tile.width + gap), (size.height - tile.height) / 2)
            val fill =
                if (i == 0) Color.White.copy(alpha = .2f) else Color.Black.copy(alpha = .35f)
            drawGlass(pictures, at, tile, round, tint = fill, rim = Color.Transparent)
            if (!enabled) continue

            val brush =
                when (colors) {
                    RimColors.SOLID -> Brush.linearGradient(listOf(start, start))
                    RimColors.LINEAR ->
                        Brush.linearGradient(
                            listOf(start, end), at, at + Offset(tile.width, tile.height),
                        )
                    RimColors.SWEEP ->
                        Brush.sweepGradient(
                            listOf(start, end, start),
                            at + Offset(tile.width / 2, tile.height / 2),
                        )
                }
            fun ring(width: Float, alpha: Float) {
                if (width <= 0f || alpha <= 0f) return
                drawRoundRect(
                    brush,
                    at + Offset(width / 2, width / 2),
                    Size(tile.width - width, tile.height - width),
                    CornerRadius((round - width / 2).coerceAtLeast(0f)),
                    alpha = alpha.coerceAtMost(1f),
                    style = Stroke(width),
                )
            }
            val depth = minOf(glowDepth.toPx(), tile.height / 2 - 1)
            for (step in 1..GLOW_STEPS) {
                ring(depth * step / GLOW_STEPS, glow * intensity / GLOW_STEPS * 1.6f)
            }
            ring(thickness.toPx().coerceIn(1f, tile.height / 2 - 1), intensity)
        }
    }
}

private const val GLOW_STEPS = 6

/** [darkness] and [notificationDarkness] are negative for the look of the ROM. */
@Composable
internal fun ShadePreview(
    blur: Boolean,
    darkness: Int,
    notificationDarkness: Int,
    shadeColor: Color?,
    notificationColor: Color?,
) {
    val accent = MaterialTheme.colorScheme.primary
    WallpaperPreview(height = 190.dp) { pictures ->
        if (blur && pictures != null) drawCovering(pictures.blurred)
        val shade = if (darkness < 0) .35f else darkness.coerceAtMost(100) / 100f
        drawRect(shadeColor ?: Color.Black, alpha = shade)

        val edge = 20.dp.toPx()
        val gap = 10.dp.toPx()
        val tile = (size.width - 2 * edge - gap) / 2
        val high = 40.dp.toPx()
        pill(accent, edge, edge, tile, high)
        pill(Color.White, edge + tile + gap, edge, tile, high, .2f)
        pill(Color.White, edge, edge + high + gap, size.width - 2 * edge, 26.dp.toPx(), .2f)

        val top = edge + high + 2 * gap + 26.dp.toPx()
        val behind =
            if (notificationDarkness < 0) 0f else notificationDarkness.coerceAtMost(100) / 100f
        drawRect(
            notificationColor ?: Color.Black,
            Offset(0f, top),
            Size(size.width, size.height - top),
            alpha = behind,
        )
        val card = Size(size.width - 2 * edge, size.height - top - 2 * gap)
        drawRoundRect(
            Color.White,
            Offset(edge, top + gap),
            card,
            CornerRadius(16.dp.toPx()),
            alpha = .22f,
        )
        pill(Color.White, edge + 16.dp.toPx(), top + gap + card.height * .3f, tile, 4.dp.toPx())
        pill(
            Color.White, edge + 16.dp.toPx(), top + gap + card.height * .6f, tile * 1.4f,
            4.dp.toPx(), .6f,
        )
    }
}

/** [blur] goes from 0 (clear) to 1. */
@Composable
internal fun NotificationsPreview(
    blur: Float,
    translucent: Boolean,
    appIcons: Boolean,
    adaptiveColor: Boolean,
    rim: Boolean,
) {
    val wallpaperColor = MaterialTheme.colorScheme.primaryContainer
    WallpaperPreview(height = 148.dp) { pictures ->
        val edge = 16.dp.toPx()
        val gap = 10.dp.toPx()
        val card = Size(size.width - 2 * edge, (size.height - 2 * edge - gap) / 2)
        val base = if (adaptiveColor) wallpaperColor else Color.White
        val icons = listOf(Color(0xFFFFB25E), Color(0xFF6FD3A2))
        icons.forEachIndexed { i, color ->
            val at = Offset(edge, edge + i * (card.height + gap))
            drawGlass(
                pictures,
                at,
                card,
                20.dp.toPx(),
                tint = base.copy(alpha = if (translucent) .24f else .55f),
                rim = Color.White.copy(alpha = if (rim) .6f else 0f),
                blur = blur,
            )
            val icon = (if (appIcons) 28 else 20).dp.toPx()
            val middle = Offset(at.x + 28.dp.toPx(), at.y + card.height / 2)
            drawRoundRect(
                color,
                middle - Offset(icon / 2, icon / 2),
                Size(icon, icon),
                CornerRadius(if (appIcons) 9.dp.toPx() else icon / 2),
            )
            val x = at.x + 56.dp.toPx()
            pill(Color.White, x, middle.y - 9.dp.toPx(), card.width * .36f, 5.dp.toPx())
            pill(Color.White, x, middle.y + 4.dp.toPx(), card.width * .62f, 5.dp.toPx(), .6f)
        }
    }
}

internal enum class PowerMenuLook {
    SLIDER,
    GRID,
    LEGACY,
}

/** [scale] goes up to 1. */
@Composable
internal fun PowerMenuPreview(look: PowerMenuLook, scale: Float, blur: Boolean) {
    val restart = stringResource(R.string.ax_extras_power_menu_restart)
    val off = stringResource(R.string.ax_extras_power_menu_off)
    val measurer = rememberTextMeasurer(cacheSize = 4)
    WallpaperPreview(height = 232.dp) { pictures ->
        if (blur && pictures != null) drawCovering(pictures.blurred)
        drawRect(Color.Black, alpha = .25f)
        val middle = Offset(size.width / 2, size.height / 2)
        val glass = Color.White.copy(alpha = .2f)
        when (look) {
            PowerMenuLook.SLIDER -> {
                val box = Size(76.dp.toPx(), 202.dp.toPx()) * scale
                val at = middle - Offset(box.width / 2, box.height / 2)
                drawGlass(null, at, box, box.width / 2, tint = glass)
                drawCircle(Color.White, 30.dp.toPx() * scale, middle)
                power(middle, 11.dp.toPx() * scale)
                val text = 12f * scale
                drawLabel(measurer, restart, Offset(middle.x, at.y + 28.dp.toPx() * scale), text)
                val low = at.y + box.height - 28.dp.toPx() * scale
                drawLabel(measurer, off, Offset(middle.x, low), text)
            }
            PowerMenuLook.GRID -> {
                val step = 82.dp.toPx() * scale
                val r = 34.dp.toPx() * scale
                for (i in 0..3) {
                    val at = middle + Offset((i % 2 - .5f) * step, (i / 2 - .5f) * step)
                    val main = i == 0
                    drawCircle(if (main) Color.White else glass, r, at)
                    if (main) power(at, 11.dp.toPx() * scale)
                    else drawCircle(Color.White, 7.dp.toPx() * scale, at, alpha = .8f)
                }
            }
            PowerMenuLook.LEGACY -> {
                val box = Size(84.dp.toPx(), 196.dp.toPx())
                val at = middle - Offset(box.width / 2, box.height / 2)
                drawGlass(null, at, box, 26.dp.toPx(), tint = glass, rim = Color.Transparent)
                for (i in -1..1) {
                    val center = middle + Offset(0f, i * 60.dp.toPx())
                    val key = Size(56.dp.toPx(), 48.dp.toPx())
                    pill(
                        Color.White,
                        center.x - key.width / 2,
                        center.y - key.height / 2,
                        key.width,
                        key.height,
                        if (i == 0) 1f else .28f,
                    )
                    if (i == 0) power(center, 10.dp.toPx())
                }
            }
        }
    }
}

private fun DrawScope.power(center: Offset, r: Float) {
    val ink = Color(0xFF11181C)
    val line = Stroke(r * .24f, cap = StrokeCap.Round)
    val box = Size(r * 2, r * 2)
    drawArc(ink, -55f, 290f, false, center - Offset(r, r), box, style = line)
    drawLine(
        ink,
        center - Offset(0f, r * 1.2f),
        center - Offset(0f, r * .15f),
        r * .24f,
        StrokeCap.Round,
    )
}

/** One glass surface. [strength] goes from 0 (clear) to 1, [rim] from 0 to 1. */
@Composable
internal fun BlurPreview(strength: Float, tint: Color?, rim: Float, rimColor: Color) {
    WallpaperPreview(height = 148.dp) { pictures ->
        val box = Size(size.width * .64f, 84.dp.toPx())
        drawGlass(
            pictures,
            Offset((size.width - box.width) / 2, (size.height - box.height) / 2),
            box,
            26.dp.toPx(),
            tint = tint ?: Color.White.copy(alpha = .16f),
            rim = rimColor.copy(alpha = rimColor.alpha * rim),
            rimWidth = 1.6.dp,
            blur = strength,
        )
    }
}

/** A dialog that lands once when the option is changed. */
@Composable
internal fun BouncePreview(bounce: Boolean) {
    val grow = remember { Animatable(1f) }
    var shown by remember { mutableStateOf(bounce) }
    LaunchedEffect(bounce) {
        if (shown == bounce) return@LaunchedEffect
        shown = bounce
        grow.snapTo(.8f)
        grow.animateTo(1f, spring(if (bounce) .45f else 1f, if (bounce) 380f else 900f))
    }
    WallpaperPreview(height = 204.dp) { pictures ->
        drawRect(Color.Black, alpha = .3f)
        val box = Size(size.width * .56f, 108.dp.toPx())
        val at = Offset((size.width - box.width) / 2, (size.height - box.height) / 2)
        scale(grow.value) {
            drawGlass(pictures, at, box, 28.dp.toPx())
            val x = at.x + 20.dp.toPx()
            pill(Color.White, x, at.y + 20.dp.toPx(), box.width * .48f, 8.dp.toPx())
            pill(Color.White, x, at.y + 42.dp.toPx(), box.width * .8f, 6.dp.toPx(), .6f)
            val button = Size(76.dp.toPx(), 26.dp.toPx())
            pill(
                Color.White,
                at.x + box.width - button.width - 20.dp.toPx(),
                at.y + box.height - button.height - 16.dp.toPx(),
                button.width,
                button.height,
            )
        }
    }
}

/** Where the edge moves in beside the buttons. The positions go from 0 (top) to 1. */
@Composable
internal fun ButtonGlowPreview(
    enabled: Boolean,
    powerOnLeft: Boolean,
    power: Float,
    volume: Float,
    gap: Dp,
) {
    val volumeLabel = stringResource(R.string.button_bezel_volume)
    val powerLabel = stringResource(R.string.button_bezel_power)
    val measurer = rememberTextMeasurer(cacheSize = 4)
    val first = MaterialTheme.colorScheme.primaryContainer
    val second = MaterialTheme.colorScheme.tertiaryContainer
    WallpaperPreview(height = 232.dp) {
        val alpha = if (enabled) 1f else .35f
        val w = 20.dp.toPx()
        val room = 30.dp.toPx()

        fun glow(color: Color, y: Float, h: Float, left: Boolean) {
            val x = if (left) -w else size.width - w
            drawOval(
                Brush.horizontalGradient(
                    listOf(Color.White, color),
                    if (left) w else size.width - w,
                    if (left) 0f else size.width,
                ),
                Offset(x, y - h / 2),
                Size(2 * w, h),
                alpha = alpha,
            )
        }
        fun label(text: String, y: Float, left: Boolean) =
            drawLabel(
                measurer,
                text,
                Offset(if (left) w + 36.dp.toPx() else size.width - w - 36.dp.toPx(), y),
                12f,
                alpha = alpha,
            )

        val volumeY = room + (size.height - 2 * room) * volume
        val half = 30.dp.toPx()
        // The real gap goes up to 100 dp on a screen of 900 dp: a quarter of it here.
        val apart = (half + gap.toPx() / 4) / 2
        glow(first, volumeY - apart, half, false)
        glow(first, volumeY + apart, half, false)
        label(volumeLabel, volumeY, false)

        val powerY = room + (size.height - 2 * room) * power
        glow(second, powerY, 46.dp.toPx(), powerOnLeft)
        // Both on one side can meet: then only the volume keeps its text.
        if (powerOnLeft || abs(powerY - volumeY) > 18.dp.toPx()) {
            label(powerLabel, powerY, powerOnLeft)
        }
    }
}
