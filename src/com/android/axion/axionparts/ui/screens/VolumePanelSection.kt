/*
 * Copyright (C) 2026 AxionOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.axion.axionparts.ui.screens

import android.app.ActivityManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.axionparts.ui.components.ChoicePreference
import com.android.axion.axionparts.ui.components.FeatureArt
import com.android.axion.axionparts.ui.components.StyleOption
import com.android.axion.axionparts.ui.components.StylePicker
import com.android.axion.axionparts.ui.components.WallpaperPreview
import com.android.axion.axionparts.ui.components.drawGlass
import com.android.axion.compose.dialog.AxAlertDialog
import com.android.axion.compose.preferences.PreferenceGroup
import com.android.axion.compose.preferences.SettingsType
import com.android.axion.compose.preferences.SliderPreference
import com.android.axion.compose.preferences.SwitchPreference
import com.android.axion.compose.preferences.rememberSettingBoolean
import com.android.axion.compose.preferences.rememberSettingInt
import com.android.axion.compose.preferences.rememberSettingsFlow
import kotlin.math.roundToInt

// Same keys, values and defaults as the volume panel in SystemUI and Lunaris' Singularity.
private const val KEY_DIALOG_TYPE = "volume_dialog_type"
private const val KEY_COMPOSE_STYLE = "compose_volume_style"
private const val KEY_COMPACT_PILL = "compose_volume_compact_pill"
private const val KEY_VERTICAL_POSITION = "volume_panel_vertical_position"
private const val KEY_DISMISS_TIMEOUT = "volume_dialog_dismiss_timeout"
private const val KEY_HAPTIC_FEEDBACK = "volume_dialog_haptic_feedback"

private const val TYPE_COMPOSE = 0
private const val TYPE_REDESIGNED = 1
private const val TYPE_STOCK = 2

private const val STYLE_AXION = 0
private const val STYLE_LUNARIS = 1
private const val STYLE_MOTO = 2

private const val DEFAULT_POSITION = 50
private const val DEFAULT_TIMEOUT_MS = 3000
private const val MIN_TIMEOUT_MS = 1000
private const val MAX_TIMEOUT_MS = 10000
private const val TIMEOUT_STEP_MS = 500

private const val SYSTEMUI_PACKAGE = "com.android.systemui"

/** The look and the behaviour of the volume panel, opened from the Sound page. */
@Composable
internal fun VolumePanelContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val system = rememberSettingsFlow(SettingsType.SYSTEM)
    val secure = rememberSettingsFlow(SettingsType.SECURE)

    val dialogType by rememberSettingInt(KEY_DIALOG_TYPE, SettingsType.SYSTEM, TYPE_COMPOSE)
    val composeStyle by rememberSettingInt(KEY_COMPOSE_STYLE, SettingsType.SYSTEM, STYLE_MOTO)
    val compactPill by rememberSettingBoolean(KEY_COMPACT_PILL, SettingsType.SYSTEM, false)
    val hapticFeedback by rememberSettingBoolean(KEY_HAPTIC_FEEDBACK, SettingsType.SECURE, true)
    val savedPosition by
        rememberSettingInt(KEY_VERTICAL_POSITION, SettingsType.SECURE, DEFAULT_POSITION)
    val savedTimeout by
        rememberSettingInt(KEY_DISMISS_TIMEOUT, SettingsType.SECURE, DEFAULT_TIMEOUT_MS)

    // The sliders follow the finger and write the setting when it is let go.
    val position = remember(savedPosition) { mutableFloatStateOf(savedPosition.toFloat()) }
    var timeout by remember(savedTimeout) { mutableFloatStateOf(savedTimeout.toFloat()) }
    var pendingType by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier =
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        VolumePanelPreview(
            type = dialogType,
            compact = compactPill && dialogType == TYPE_COMPOSE,
            position = { position.floatValue },
        )
        Spacer(modifier = Modifier.height(12.dp))
        StylePicker(
            options =
                listOf(
                    StyleOption(
                        TYPE_COMPOSE.toString(),
                        stringResource(R.string.volume_dialog_type_compose),
                        FeatureArt.VOLUME_COMPOSE,
                    ),
                    StyleOption(
                        TYPE_REDESIGNED.toString(),
                        stringResource(R.string.volume_dialog_type_redesigned),
                        FeatureArt.VOLUME_REDESIGNED,
                    ),
                    StyleOption(
                        TYPE_STOCK.toString(),
                        stringResource(R.string.volume_dialog_type_stock),
                        FeatureArt.VOLUME_STOCK,
                    ),
                ),
            value = dialogType.toString(),
            onValueChange = { pendingType = it.toInt() },
        )
        Spacer(modifier = Modifier.height(12.dp))

        PreferenceGroup {
            if (dialogType == TYPE_COMPOSE) {
                item {
                    ChoicePreference(
                        title = stringResource(R.string.compose_volume_style_title),
                        options =
                            listOf(
                                STYLE_AXION.toString() to
                                    stringResource(R.string.compose_volume_style_axion),
                                STYLE_LUNARIS.toString() to
                                    stringResource(R.string.compose_volume_style_lunaris),
                                STYLE_MOTO.toString() to
                                    stringResource(R.string.compose_volume_style_moto),
                            ),
                        value = composeStyle.toString(),
                        onValueChange = { system.putInt(KEY_COMPOSE_STYLE, it.toInt()) },
                    )
                }
                item {
                    SwitchPreference(
                        title = stringResource(R.string.compose_volume_compact_pill_title),
                        summary = stringResource(R.string.compose_volume_compact_pill_summary),
                        checked = compactPill,
                        onCheckedChange = { enabled ->
                            system.putInt(KEY_COMPACT_PILL, if (enabled) 1 else 0)
                        },
                    )
                }
            }
            item {
                SliderPreference(
                    title = stringResource(R.string.volume_panel_vertical_position_title),
                    summary = "",
                    value = position.floatValue,
                    onValueChange = { position.floatValue = it },
                    onValueChangeFinished = {
                        secure.putInt(KEY_VERTICAL_POSITION, position.floatValue.roundToInt())
                    },
                    valueRange = 0f..100f,
                    steps = 99,
                    displayValue = "${position.floatValue.roundToInt()}%",
                    onReset = {
                        position.floatValue = DEFAULT_POSITION.toFloat()
                        secure.putInt(KEY_VERTICAL_POSITION, DEFAULT_POSITION)
                    },
                )
            }
            item {
                SliderPreference(
                    title = stringResource(R.string.volume_dialog_timeout_title),
                    summary = "",
                    value = timeout,
                    onValueChange = { timeout = it },
                    onValueChangeFinished = {
                        secure.putInt(KEY_DISMISS_TIMEOUT, roundTimeout(timeout))
                    },
                    valueRange = MIN_TIMEOUT_MS.toFloat()..MAX_TIMEOUT_MS.toFloat(),
                    steps = (MAX_TIMEOUT_MS - MIN_TIMEOUT_MS) / TIMEOUT_STEP_MS - 1,
                    displayValue =
                        stringResource(
                            R.string.volume_dialog_timeout_value,
                            roundTimeout(timeout) / 1000f,
                        ),
                    onReset = {
                        timeout = DEFAULT_TIMEOUT_MS.toFloat()
                        secure.putInt(KEY_DISMISS_TIMEOUT, DEFAULT_TIMEOUT_MS)
                    },
                )
            }
            item {
                SwitchPreference(
                    title = stringResource(R.string.volume_dialog_haptic_feedback_title),
                    checked = hapticFeedback,
                    onCheckedChange = { enabled ->
                        secure.putInt(KEY_HAPTIC_FEEDBACK, if (enabled) 1 else 0)
                    },
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }

    // SystemUI picks the panel type when it starts, so a new type needs a SystemUI restart.
    pendingType?.let { type ->
        AxAlertDialog(
            onDismissRequest = { pendingType = null },
            title = { Text(stringResource(R.string.qs_glass_restart_title)) },
            text = { Text(stringResource(R.string.volume_dialog_type_restart_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pendingType = null
                        system.putInt(KEY_DIALOG_TYPE, type)
                        context
                            .getSystemService(ActivityManager::class.java)
                            ?.forceStopPackage(SYSTEMUI_PACKAGE)
                    }
                ) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingType = null }) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
        )
    }
}

/** [position] is read while drawing, so the slider moves the panel without composing anything. */
@Composable
private fun VolumePanelPreview(type: Int, compact: Boolean, position: () -> Float) {
    WallpaperPreview(height = 206.dp) { pictures ->
        fun tube(x: Float, y: Float, w: Float, h: Float, level: Float) {
            val round = CornerRadius(w / 2)
            drawRoundRect(Color.White, Offset(x, y), Size(w, h), round, alpha = .24f)
            clipPath(Path().apply { addRoundRect(RoundRect(x, y, x + w, y + h, round)) }) {
                drawRect(Color.White, Offset(x, y + h * (1 - level)), Size(w, h * level))
            }
        }

        val edge = 16.dp.toPx()
        val gap = 8.dp.toPx()
        val width =
            when {
                compact -> 12.dp.toPx()
                type == TYPE_REDESIGNED -> 108.dp.toPx()
                type == TYPE_STOCK -> 48.dp.toPx()
                else -> 58.dp.toPx()
            }
        val height = (if (compact) 84.dp else 128.dp).toPx()
        val x = size.width - edge - width
        val y = edge + (size.height - 2 * edge - height) * position().coerceIn(0f, 100f) / 100f
        if (compact) {
            tube(x, y, width, height, .62f)
            return@WallpaperPreview
        }
        drawGlass(pictures, Offset(x, y), Size(width, height), minOf(width / 2, 30.dp.toPx()))
        when (type) {
            TYPE_REDESIGNED -> {
                val w = (width - 4 * gap) / 3
                listOf(.4f, .62f, .8f).forEachIndexed { i, level ->
                    tube(x + gap + i * (w + gap), y + gap * 1.5f, w, height - 3 * gap, level)
                }
            }
            TYPE_STOCK -> {
                val line = 5.dp.toPx()
                tube(x + (width - line) / 2, y + 2 * gap, line, height - 4 * gap, .55f)
                val knob = y + 2 * gap + (height - 4 * gap) * .45f
                drawCircle(Color.White, 9.dp.toPx(), Offset(x + width / 2, knob))
            }
            else -> tube(x + gap, y + gap, width - 2 * gap, height - 2 * gap, .62f)
        }
    }
}

private fun roundTimeout(value: Float): Int =
    ((value / TIMEOUT_STEP_MS).roundToInt() * TIMEOUT_STEP_MS).coerceIn(MIN_TIMEOUT_MS, MAX_TIMEOUT_MS)
