/*
 * Copyright (C) 2026 AxionOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.axion.axionparts.ui.screens

import android.app.ActivityManager
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.compose.dialog.AxAlertDialog
import com.android.axion.compose.preferences.ListPreference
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

/** The look and the behaviour of the volume panel, on the Sound page. */
@Composable
internal fun VolumePanelSection() {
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
    var position by remember(savedPosition) { mutableFloatStateOf(savedPosition.toFloat()) }
    var timeout by remember(savedTimeout) { mutableFloatStateOf(savedTimeout.toFloat()) }
    var pendingType by remember { mutableStateOf<Int?>(null) }

    Spacer(modifier = Modifier.height(16.dp))
    PreferenceGroup(title = stringResource(R.string.volume_panel_category)) {
        item {
            ListPreference(
                title = stringResource(R.string.volume_dialog_type_title),
                summary = stringResource(R.string.volume_dialog_type_summary),
                options =
                    listOf(
                        TYPE_COMPOSE.toString() to stringResource(R.string.volume_dialog_type_compose),
                        TYPE_REDESIGNED.toString() to
                            stringResource(R.string.volume_dialog_type_redesigned),
                        TYPE_STOCK.toString() to stringResource(R.string.volume_dialog_type_stock),
                    ),
                value = dialogType.toString(),
                onValueChange = { value ->
                    val type = value.toInt()
                    if (type != dialogType) pendingType = type
                },
            )
        }
        if (dialogType == TYPE_COMPOSE) {
            item {
                ListPreference(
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
                    onValueChange = { value -> system.putInt(KEY_COMPOSE_STYLE, value.toInt()) },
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
                summary = stringResource(R.string.volume_panel_vertical_position_summary),
                value = position,
                onValueChange = { position = it },
                onValueChangeFinished = {
                    secure.putInt(KEY_VERTICAL_POSITION, position.roundToInt())
                },
                valueRange = 0f..100f,
                steps = 99,
                displayValue = "${position.roundToInt()}%",
                onReset = {
                    position = DEFAULT_POSITION.toFloat()
                    secure.putInt(KEY_VERTICAL_POSITION, DEFAULT_POSITION)
                },
            )
        }
        item {
            SliderPreference(
                title = stringResource(R.string.volume_dialog_timeout_title),
                summary = stringResource(R.string.volume_dialog_timeout_summary),
                value = timeout,
                onValueChange = { timeout = it },
                onValueChangeFinished = {
                    secure.putInt(KEY_DISMISS_TIMEOUT, roundTimeout(timeout))
                },
                valueRange = MIN_TIMEOUT_MS.toFloat()..MAX_TIMEOUT_MS.toFloat(),
                steps = (MAX_TIMEOUT_MS - MIN_TIMEOUT_MS) / TIMEOUT_STEP_MS - 1,
                displayValue =
                    stringResource(R.string.volume_dialog_timeout_value, roundTimeout(timeout)),
                onReset = {
                    timeout = DEFAULT_TIMEOUT_MS.toFloat()
                    secure.putInt(KEY_DISMISS_TIMEOUT, DEFAULT_TIMEOUT_MS)
                },
            )
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.volume_dialog_haptic_feedback_title),
                summary = stringResource(R.string.volume_dialog_haptic_feedback_summary),
                checked = hapticFeedback,
                onCheckedChange = { enabled ->
                    secure.putInt(KEY_HAPTIC_FEEDBACK, if (enabled) 1 else 0)
                },
            )
        }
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

private fun roundTimeout(value: Float): Int =
    ((value / TIMEOUT_STEP_MS).roundToInt() * TIMEOUT_STEP_MS).coerceIn(MIN_TIMEOUT_MS, MAX_TIMEOUT_MS)
