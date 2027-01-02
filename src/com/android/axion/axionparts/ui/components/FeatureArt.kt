/*
 * Copyright (C) 2027 AxionOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.axion.axionparts.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** The small pictures on the cards: each one shows what its feature does. */
enum class FeatureArt {
    CLOCK,
    EDGE_LIGHT,
    MEDIA_ART,
    PULSE,
    AOD,
    PASSCODE,
    STATUS_BAR,
    DYNAMIC_BAR,
    DYNAMIC_ISLAND,
    QUICK_SETTINGS,
    GLASS,
    APP_VOLUME,
    MULTI_AUDIO,
    VOLUME_PANEL,
    SHAKE,
    THREE_FINGERS,
    TILE_RIM,
    SHADE,
    NOTIFICATIONS,
    POWER_MENU,
    STACK,
    BOUNCE,
    BUTTON_GLOW,
    THEMES,
    UI_FEATURES,
    SOUND,
    GESTURES,
    VOLUME_COMPOSE,
    VOLUME_REDESIGNED,
    VOLUME_STOCK,
    POWER_GRID,
    POWER_LEGACY,
    STACK_CASCADE,
    STACK_DECK,
    STACK_FAN,
    STACK_PILE,
    STACK_LUNARIS,
}

/** Height of a picture in its own units. They become as large as the picture allows. */
private const val ART_HEIGHT = 112f
private const val ART_WIDTH = 150f
private const val WIDE_ART_WIDTH = 196f

private val WIDE_ART =
    setOf(FeatureArt.THEMES, FeatureArt.UI_FEATURES, FeatureArt.SOUND, FeatureArt.GESTURES)

@Immutable
private data class ArtColors(
    val primary: Color,
    val tertiary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val tertiaryContainer: Color,
    val secondary: Color,
    val surface: Color,
    val track: Color,
    val onSurface: Color,
    val line: Color,
)

/**
 * One still picture, drawn in a single node from plain shapes: no bitmaps, no blur and no
 * animation, so a page full of them costs nothing once it is shown.
 */
@Composable
fun FeaturePicture(art: FeatureArt, modifier: Modifier = Modifier, active: Boolean = true) {
    val scheme = MaterialTheme.colorScheme
    val colors =
        remember(scheme) {
            ArtColors(
                primary = scheme.primary,
                tertiary = scheme.tertiary,
                primaryContainer = scheme.primaryContainer,
                onPrimaryContainer = scheme.onPrimaryContainer,
                tertiaryContainer = scheme.tertiaryContainer,
                secondary = scheme.secondary,
                surface = scheme.surfaceBright,
                track = scheme.surfaceContainerHigh,
                onSurface = scheme.onSurface,
                line = scheme.onSurfaceVariant,
            )
        }
    val measurer = rememberTextMeasurer(cacheSize = 4)
    Canvas(modifier) {
        val width = if (art in WIDE_ART) WIDE_ART_WIDTH else ART_WIDTH
        val unit = minOf(size.height / ART_HEIGHT, size.width / width)
        withTransform({
            translate(size.width / 2, size.height / 2)
            scale(unit, unit, Offset.Zero)
        }) {
            drawArt(art, colors, measurer, if (active) 1f else 0.4f)
        }
    }
}

// ---------------------------------------------------------------- pieces, (0, 0) is the middle

private fun DrawScope.box(
    color: Color,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    radius: Float = minOf(w, h) / 2,
    alpha: Float = 1f,
) = drawRoundRect(color, Offset(x, y), Size(w, h), CornerRadius(radius), alpha = alpha)

private fun DrawScope.box(
    brush: Brush,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    radius: Float = minOf(w, h) / 2,
    alpha: Float = 1f,
) = drawRoundRect(brush, Offset(x, y), Size(w, h), CornerRadius(radius), alpha = alpha)

private fun DrawScope.frame(
    color: Color,
    x: Float,
    y: Float,
    w: Float,
    h: Float,
    radius: Float,
    width: Float,
    alpha: Float = 1f,
) =
    drawRoundRect(
        color,
        Offset(x, y),
        Size(w, h),
        CornerRadius(radius),
        style = Stroke(width),
        alpha = alpha,
    )

/** [x] and [y] are the middle of the text. Its size is in units too, not in sp. */
private fun DrawScope.words(
    measurer: TextMeasurer,
    text: String,
    x: Float,
    y: Float,
    size: Float,
    color: Color,
    weight: FontWeight = FontWeight.SemiBold,
    alpha: Float = 1f,
) {
    val layout =
        measurer.measure(
            text = text,
            style = TextStyle(fontSize = size.sp, fontWeight = weight),
            maxLines = 1,
            softWrap = false,
            density = Density(1f, 1f),
        )
    drawText(
        layout,
        color = color,
        topLeft = Offset(x - layout.size.width / 2f, y - layout.size.height / 2f),
        alpha = alpha,
    )
}

private val PHONE = Color(0xFF0A0D12)
private val SUNSET = listOf(Color(0xFFE9845A), Color(0xFFB4467A), Color(0xFF3A2B62))
private val COVER = listOf(Color(0xFFFFD28A), Color(0xFFE2566B))
private val SKY = listOf(Color(0xFF3A4A78), Color(0xFFC9785F), Color(0xFF2B3A5C))

private fun brush(colors: List<Color>, x: Float, y: Float, w: Float, h: Float) =
    Brush.linearGradient(colors, Offset(x, y), Offset(x + w, y + h))

private val PHONE_BOTTOM = ART_HEIGHT / 2 + 16

/** The upper part of a phone that stands behind the lower edge. */
private fun DrawScope.phone(edge: Color, alpha: Float, width: Float = 2f) {
    box(PHONE, -30f, -40f, 60f, PHONE_BOTTOM + 40, 14f, alpha)
    frame(edge, -30f, -40f, 60f, PHONE_BOTTOM + 40, 14f, width, alpha)
}

private fun DrawScope.bars(
    color: Color,
    heights: List<Float>,
    x: Float,
    width: Float,
    gap: Float,
    alpha: Float,
    bottom: Float? = null,
) {
    heights.forEachIndexed { i, h ->
        val y = if (bottom != null) bottom - h else -h / 2
        box(color, x + i * (width + gap), y, width, h, alpha = alpha)
    }
}

/** A tube that is filled from below to [level]. */
private fun DrawScope.tube(
    back: Color,
    fill: Color,
    x: Float,
    w: Float,
    h: Float,
    level: Float,
    alpha: Float,
    y: Float = -h / 2,
) {
    box(back, x, y, w, h, alpha = alpha)
    box(fill, x, y + h * (1 - level), w, h * level, radius = w / 2, alpha = alpha)
}

private fun DrawScope.power(color: Color, x: Float, y: Float, r: Float, alpha: Float) {
    val stroke = Stroke(r * .26f, cap = StrokeCap.Round)
    drawArc(
        color,
        -55f,
        290f,
        false,
        Offset(x - r, y - r),
        Size(r * 2, r * 2),
        alpha,
        stroke,
    )
    drawLine(color, Offset(x, y - r * 1.25f), Offset(x, y - r * .15f), r * .26f, StrokeCap.Round, alpha = alpha)
}

/** A round form with [waves] soft corners. */
private fun flower(x: Float, y: Float, r: Float, waves: Int, depth: Float): Path {
    val path = Path()
    val steps = 72
    for (i in 0..steps) {
        val t = (i * 2 * PI / steps).toFloat()
        val q = r * (1 - depth + depth * cos(waves * t))
        val px = x + q * cos(t)
        val py = y + q * sin(t)
        if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
    }
    path.close()
    return path
}

private fun DrawScope.card(
    color: Color,
    y: Float,
    w: Float,
    alpha: Float,
    h: Float = 26f,
    angle: Float = 0f,
) =
    rotate(angle, Offset(0f, y + h / 2)) {
        box(color, -w / 2, y, w, h, 9f, alpha)
    }

private fun DrawScope.scene(alpha: Float) {
    box(brush(SKY, 0f, -56f, 0f, 112f), -200f, -56f, 400f, 112f, 0f, alpha)
    drawCircle(Color(0xFFFFE6C0), 15f, Offset(60f, 44f), alpha * .9f)
}

private fun DrawScope.drawArt(art: FeatureArt, c: ArtColors, text: TextMeasurer, a: Float) {
    when (art) {
        FeatureArt.CLOCK -> {
            scene(a)
            words(text, "10:24", 0f, 0f, 44f, Color.White, FontWeight.Medium, a)
        }
        FeatureArt.EDGE_LIGHT -> {
            for (i in 12 downTo 1) {
                val g = i * 1.6f
                frame(
                    c.primary, -30 - g / 2, -40 - g / 2, 60 + g, PHONE_BOTTOM + 40 + g, 14 + g / 2,
                    g, a * .06f,
                )
            }
            phone(c.primary, a, 3f)
        }
        FeatureArt.MEDIA_ART -> {
            phone(c.line, a)
            box(brush(SUNSET, -28f, -38f, 56f, 100f), -28.5f, -38.5f, 57f, 120f, 12.5f, a)
            box(brush(COVER, -20f, -22f, 40f, 40f), -20f, -22f, 40f, 40f, 9f, a)
            box(Color.White, -20f, 28f, 28f, 4f, alpha = a)
        }
        FeatureArt.PULSE -> {
            phone(c.line, a)
            bars(
                Color(0xFFD9BDE6), listOf(12f, 22f, 34f, 18f, 42f, 28f, 38f, 20f, 12f),
                -23f, 3.4f, 1.95f, a, bottom = 52f,
            )
        }
        FeatureArt.AOD -> {
            phone(c.line, a)
            words(text, "10", 0f, -14f, 21f, Color.White, FontWeight.Light, a)
            words(text, "24", 0f, 7f, 21f, Color.White, FontWeight.Light, a)
            for (i in -1..1) drawCircle(Color.White, 2f, Offset(i * 8f, 30f), a * .6f)
        }
        FeatureArt.PASSCODE -> {
            scene(a)
            for (row in 0..2) for (column in 0..2) {
                val middle = Offset((column - 1) * 36f, (row - 1) * 33f)
                drawCircle(Color.White, 13.5f, middle, a * .24f)
                drawCircle(Color.White, 13f, middle, a * .6f, Stroke(1f))
                words(
                    text, "${row * 3 + column + 1}", middle.x, middle.y, 12f, Color.White,
                    FontWeight.Medium, a,
                )
            }
        }
        FeatureArt.STATUS_BAR -> {
            box(c.surface, -67f, -22f, 134f, 110f, 16f, a)
            words(text, "10:24", -37f, -3f, 13f, c.onSurface, alpha = a)
            bars(c.primary, listOf(4f, 7f, 10f, 13f), 10f, 3f, 1.8f, a, bottom = 3f)
            box(c.primary, 34f, -8.5f, 21f, 11f, 4f, a * .35f)
            box(c.primary, 34f, -8.5f, 15f, 11f, 4f, a)
        }
        FeatureArt.DYNAMIC_BAR -> {
            box(c.primaryContainer, -47f, -19f, 94f, 38f, alpha = a)
            val ring = Stroke(3.4f, cap = StrokeCap.Round)
            drawCircle(c.onPrimaryContainer, 9f, Offset(-28f, 0f), a * .25f, ring)
            drawArc(
                c.onPrimaryContainer, -90f, 250f, false, Offset(-37f, -9f), Size(18f, 18f), a, ring,
            )
            words(text, "12 min", 14f, 0f, 13f, c.onPrimaryContainer, alpha = a)
        }
        FeatureArt.DYNAMIC_ISLAND -> {
            box(Color.Black, -66f, -20f, 132f, 40f, alpha = a)
            box(brush(COVER, -59f, -13f, 26f, 26f), -59f, -13f, 26f, 26f, 8f, a)
            drawCircle(Color(0xFF1B2530), 5.5f, Offset.Zero, a)
            bars(Color(0xFFFF9D76), listOf(8f, 15f, 11f, 17f, 9f), 29f, 3f, 2.5f, a)
        }
        FeatureArt.QUICK_SETTINGS -> {
            box(c.primary, -66f, -29f, 62f, 28f, alpha = a)
            box(c.tertiaryContainer, 4f, -29f, 62f, 28f, alpha = a)
            box(c.surface, -66f, 7f, 132f, 22f, alpha = a)
            box(c.tertiary, -66f, 7f, 82f, 22f, alpha = a)
        }
        FeatureArt.GLASS -> {
            drawCircle(c.primary, 30f, Offset(-20f, -8f), a)
            drawCircle(c.tertiary, 21f, Offset(30f, 20f), a)
            box(c.surface, -52f, -27f, 104f, 54f, 20f, a * .62f)
            box(
                brush(listOf(Color.White.copy(alpha = .28f), Color.White.copy(alpha = .05f)),
                    -52f, -27f, 104f, 54f),
                -52f, -27f, 104f, 54f, 20f, a,
            )
            frame(Color.White, -51f, -26f, 102f, 52f, 19f, 1.6f, a * .65f)
        }
        FeatureArt.APP_VOLUME -> {
            val fills = listOf(c.primary to .58f, c.tertiary to .34f, c.primaryContainer to .72f)
            fills.forEachIndexed { i, (color, level) ->
                val x = -37.5f + i * 30
                tube(c.surface, color, x, 15f, 64f, level, a, -43f)
                box(color, x, 28f, 15f, 15f, 5f, a)
            }
        }
        FeatureArt.MULTI_AUDIO -> {
            bars(c.primary, listOf(16f, 34f, 24f, 42f, 20f), -58f, 5f, 4f, a)
            box(c.line, -1f, -23f, 2f, 46f, alpha = a * .35f)
            bars(c.tertiary, listOf(26f, 14f, 40f, 22f, 32f), 17f, 5f, 4f, a)
        }
        FeatureArt.VOLUME_PANEL -> {
            tube(c.surface, c.primaryContainer, -49f, 20f, 66f, .38f, a)
            tube(c.surface, c.primary, -17f, 34f, 86f, .62f, a)
            tube(c.surface, c.tertiary, 29f, 20f, 66f, .54f, a)
        }
        FeatureArt.SHAKE -> {
            rotate(13f, Offset.Zero) {
                box(c.primaryContainer, -20f, -36f, 40f, 72f, 10f, a)
                frame(c.primary, -20f, -36f, 40f, 72f, 10f, 3f, a)
                box(c.primary, -6f, 26f, 12f, 3f, alpha = a)
            }
            val arc = Stroke(4f, cap = StrokeCap.Round)
            for (side in listOf(0f, 180f)) {
                val sign = if (side == 0f) 1 else -1
                drawArc(
                    c.tertiary, side - 24f, 48f, false, Offset(sign * 2f - 40, -40f),
                    Size(80f, 80f), a, arc,
                )
                drawArc(
                    c.tertiary, side - 26f, 52f, false, Offset(sign * 2f - 54, -54f),
                    Size(108f, 108f), a, arc,
                )
            }
        }
        FeatureArt.THREE_FINGERS ->
            for (i in -1..1) {
                val end = if (i == 0) 18f else 30f
                box(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, c.primary.copy(alpha = .6f)), end - 62, end,
                    ),
                    i * 34f - 9, end - 62, 18f, 71f, alpha = a,
                )
                drawCircle(c.primary, 12f, Offset(i * 34f, end), a)
            }
        FeatureArt.TILE_RIM -> {
            box(c.surface, -56f, -25f, 112f, 50f, alpha = a)
            for (i in 1..5) {
                frame(
                    Color(0xFF80BFFF), -56f + i, -25f + i, 112f - 2 * i, 50f - 2 * i, 25f - i,
                    2f * i, a * .12f,
                )
            }
            frame(Color.White, -55f, -24f, 110f, 48f, 24f, 2.4f, a)
        }
        FeatureArt.SHADE -> {
            scene(a)
            box(Color(0xCC0B1016), -58f, -80f, 116f, 102f, 18f, a)
            box(c.primary, -46f, -44f, 43f, 19f, alpha = a)
            box(Color.White, 3f, -44f, 43f, 19f, alpha = a * .2f)
            box(Color.White, -46f, -17f, 92f, 15f, alpha = a * .2f)
        }
        FeatureArt.NOTIFICATIONS -> {
            scene(a)
            listOf(Color(0xFFFFB25E), Color(0xFF6FD3A2)).forEachIndexed { i, color ->
                val y = -35f + i * 37
                box(Color.White, -64f, y, 128f, 32f, 12f, a * .24f)
                frame(Color.White, -63.5f, y + .5f, 127f, 31f, 11.5f, 1f, a * .5f)
                box(color, -56f, y + 7, 18f, 18f, 6f, a)
                box(Color.White, -30f, y + 9, 50f, 4f, alpha = a)
                box(Color.White, -30f, y + 19, 82f, 4f, alpha = a * .55f)
            }
        }
        FeatureArt.POWER_MENU -> {
            box(c.surface, -19f, -42f, 38f, 84f, alpha = a)
            drawCircle(c.line, 4f, Offset(0f, -27f), a)
            drawCircle(Color(0xFFEF7B74), 4f, Offset(0f, 27f), a)
            drawCircle(c.primary, 14f, Offset.Zero, a)
            power(c.surface, 0f, 1f, 5.5f, a)
        }
        FeatureArt.STACK -> {
            card(c.tertiary, 5f, 78f, a * .45f, 36f)
            card(c.tertiary, -7f, 94f, a * .7f, 36f)
            card(c.primary, -20f, 110f, a, 38f)
        }
        FeatureArt.BOUNCE -> {
            val path =
                Path().apply {
                    moveTo(-58f, 23f)
                    cubicTo(-42f, 23f, -38f, -27f, -20f, -27f)
                    cubicTo(-2f, -27f, -2f, 7f, 12f, 7f)
                    cubicTo(26f, 7f, 26f, -9f, 38f, -9f)
                    cubicTo(48f, -9f, 50f, -1f, 56f, -1f)
                }
            drawPath(path, c.tertiary, a, Stroke(4f, cap = StrokeCap.Round))
            drawCircle(c.primary, 7f, Offset(58f, -1f), a)
        }
        FeatureArt.BUTTON_GLOW -> {
            box(PHONE, -48f, -44f, 96f, 130f, 20f, a)
            box(
                Brush.horizontalGradient(
                    listOf(c.primary.copy(alpha = 0f), c.primary), 26f, 48f,
                ),
                26f, -20f, 22f, 44f, 11f, a,
            )
            frame(c.line, -48f, -44f, 96f, 130f, 20f, 2f, a)
            box(c.primary, 49f, -13f, 4f, 30f, alpha = a)
        }
        FeatureArt.THEMES -> {
            val colors =
                listOf(
                    c.primary, c.tertiary, c.primaryContainer,
                    c.tertiaryContainer, c.secondary, c.primary,
                )
            val waves = listOf(8 to .07f, 4 to .1f, 6 to .09f, 12 to .05f, 5 to .08f, 3 to .1f)
            waves.forEachIndexed { i, (n, depth) ->
                drawPath(
                    flower((i % 3 - 1) * 62f, (i / 3 - .5f) * 58, 26f, n, depth),
                    colors[i],
                    a * if (i == 5) .6f else 1f,
                )
            }
        }
        FeatureArt.UI_FEATURES -> {
            box(c.primary, -90f, -41f, 86f, 36f, alpha = a)
            box(c.tertiaryContainer, 4f, -41f, 86f, 36f, alpha = a)
            box(c.track, -90f, 5f, 180f, 36f, alpha = a)
            box(c.primaryContainer, -90f, 5f, 112f, 36f, alpha = a)
        }
        FeatureArt.SOUND -> {
            val heights = listOf(28f, 52f, 78f, 104f, 62f, 90f, 48f, 72f, 34f)
            heights.forEachIndexed { i, h ->
                val tall = i == 2 || i == 3 || i == 5
                val color = if (tall) c.tertiary else c.tertiaryContainer
                box(color, -98f + i * 23, -h / 2, 12f, h, alpha = a)
            }
        }
        FeatureArt.GESTURES -> {
            val path =
                Path().apply {
                    moveTo(-78f, 42f)
                    cubicTo(-58f, -12f, -28f, -46f, -12f, 2f)
                    cubicTo(6f, 56f, 32f, 46f, 52f, -4f)
                }
            drawPath(path, c.primary, a, Stroke(12f, cap = StrokeCap.Round))
            drawCircle(c.primary, 26f, Offset(62f, -24f), a)
            drawCircle(c.primaryContainer, 16f, Offset(62f, -24f), a)
        }
        FeatureArt.VOLUME_COMPOSE -> tube(c.surface, c.primary, -14f, 28f, 86f, .62f, a)
        FeatureArt.VOLUME_REDESIGNED -> {
            tube(c.surface, c.tertiary, -30f, 16f, 76f, .4f, a)
            tube(c.surface, c.primary, -8f, 16f, 76f, .62f, a)
            tube(c.surface, c.tertiary, 14f, 16f, 76f, .8f, a)
        }
        FeatureArt.VOLUME_STOCK -> {
            box(c.surface, -18f, -45f, 36f, 90f, alpha = a)
            box(c.line, -2.5f, -32f, 5f, 64f, alpha = a * .5f)
            box(c.primary, -2.5f, -8f, 5f, 40f, alpha = a)
            drawCircle(c.primary, 8.5f, Offset(0f, -8f), a)
        }
        FeatureArt.POWER_GRID ->
            listOf(c.primary, c.tertiary, c.primaryContainer, c.tertiaryContainer)
                .forEachIndexed { i, color ->
                    drawCircle(color, 16f, Offset((i % 2 - .5f) * 42, (i / 2 - .5f) * 42), a)
                }
        FeatureArt.POWER_LEGACY -> {
            box(c.surface, -21f, -43f, 42f, 86f, 13f, a)
            for (i in -1..1) box(c.primary, -12f, i * 25f - 9, 24f, 18f, 9f, a)
        }
        FeatureArt.STACK_CASCADE -> {
            card(c.primary, 10f, 60f, a * .35f)
            card(c.primary, -4f, 70f, a * .6f)
            card(c.primary, -20f, 80f, a, 30f)
        }
        FeatureArt.STACK_DECK -> {
            card(c.primary, -30f, 80f, a * .35f)
            card(c.primary, -16f, 80f, a * .6f)
            card(c.primary, -2f, 80f, a, 30f)
        }
        FeatureArt.STACK_FAN -> {
            card(c.primary, -15f, 78f, a * .35f, 30f, -16f)
            card(c.primary, -15f, 78f, a * .6f, 30f, -6f)
            card(c.primary, -15f, 78f, a, 30f, 5f)
        }
        FeatureArt.STACK_PILE -> {
            card(c.primary, -24f, 78f, a * .35f, 30f, 9f)
            card(c.primary, -16f, 78f, a * .6f, 30f, -6f)
            card(c.primary, -10f, 78f, a, 30f)
        }
        FeatureArt.STACK_LUNARIS -> {
            card(c.primary, 8f, 70f, a * .5f, 30f)
            card(c.primary, -30f, 80f, a, 34f)
        }
    }
}
