/*
 * Copyright (C) 2026 AxionOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.axion.axionparts.ui.screens

import android.text.format.DateFormat
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Circle
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.compose.color.ColorPickerDialog
import com.android.axion.compose.dialog.AxAlertDialog
import com.android.axion.compose.preferences.ClickablePreference
import com.android.axion.compose.preferences.ListPreference
import com.android.axion.compose.preferences.PreferenceGroup
import com.android.axion.compose.preferences.SettingsType
import com.android.axion.compose.preferences.SliderPreference
import com.android.axion.compose.preferences.SwitchPreference
import com.android.axion.compose.preferences.rememberSettingBoolean
import com.android.axion.compose.preferences.rememberSettingInt
import com.android.axion.compose.preferences.rememberSettingString
import com.android.axion.compose.preferences.rememberSettingsFlow
import java.util.Date
import kotlin.math.roundToInt

// Same keys, values and defaults as the Lunaris status bar clock (Singularity's
// status_bar_clock.xml and clock_chip_settings.xml) that SystemUI reads.
private const val KEY_SECONDS = "status_bar_clock_seconds"
private const val KEY_PERIOD_SEPARATOR = "status_bar_clock_period_separator"
private const val KEY_BOLD = "status_bar_clock_bold"
private const val KEY_DATE_DISPLAY = "status_bar_clock_date_display"
private const val KEY_DATE_POSITION = "status_bar_clock_date_position"
private const val KEY_DATE_STYLE = "status_bar_clock_date_style"
private const val KEY_DATE_FORMAT = "status_bar_clock_date_format"
private const val KEY_CHIP = "statusbar_clock_chip"
private const val KEY_CHIP_START = "statusbar_clock_chip_gradient_start_color"
private const val KEY_CHIP_END = "statusbar_clock_chip_gradient_end_color"
private const val KEY_CHIP_ANGLE = "statusbar_clock_chip_gradient_angle"
private const val KEY_CHIP_MASK_TEXT = "statusbar_clock_chip_gradient_mask_text"

private const val DATE_STYLE_LOWERCASE = 1
private const val DATE_STYLE_UPPERCASE = 2
private const val DEFAULT_DATE_FORMAT = "EEE"
private const val CUSTOM_DATE_FORMAT = "custom"

/** The last chip style: the colors, the angle and the text style below belong to it. */
private const val CHIP_CUSTOM_GRADIENT = 13

// The SystemUI defaults of the custom gradient (HomeStatusBarViewBinder).
private const val DEFAULT_START_COLOR = 0xFFFF6B6B.toInt()
private const val DEFAULT_END_COLOR = 0xFF4ECDC4.toInt()

private val DATE_FORMATS =
    listOf(
        "dd/MM/yy",
        "MM/dd/yy",
        "yyyy-MM-dd",
        "yyyy-dd-MM",
        "dd-MM-yyyy",
        "MM-dd-yyyy",
        "MMM dd",
        "MMM dd, yyyy",
        "MMMM dd, yyyy",
        "EEE",
        "EEE dd",
        "EEE dd/MM",
        "EEE MM/dd",
        "EEE dd MMM",
        "EEE MMM dd",
        "EEE MMMM dd",
        "EEEE dd/MM",
        "EEEE MM/dd",
    )

/** The Lunaris clock and date options, on the Status bar page. */
@Composable
internal fun StatusBarClockSection() {
    val system = rememberSettingsFlow(SettingsType.SYSTEM)

    val seconds by rememberSettingBoolean(KEY_SECONDS, SettingsType.SYSTEM, false)
    val periodSeparator by rememberSettingBoolean(KEY_PERIOD_SEPARATOR, SettingsType.SYSTEM, false)
    val bold by rememberSettingBoolean(KEY_BOLD, SettingsType.SYSTEM, false)
    val dateDisplay by rememberSettingInt(KEY_DATE_DISPLAY, SettingsType.SYSTEM, 0)
    val datePosition by rememberSettingInt(KEY_DATE_POSITION, SettingsType.SYSTEM, 0)
    val dateStyle by rememberSettingInt(KEY_DATE_STYLE, SettingsType.SYSTEM, 0)
    val dateFormat by rememberSettingString(KEY_DATE_FORMAT, SettingsType.SYSTEM, "")
    val chip by rememberSettingInt(KEY_CHIP, SettingsType.SYSTEM, 0)
    val chipStart by rememberSettingInt(KEY_CHIP_START, SettingsType.SYSTEM, DEFAULT_START_COLOR)
    val chipEnd by rememberSettingInt(KEY_CHIP_END, SettingsType.SYSTEM, DEFAULT_END_COLOR)
    val savedAngle by rememberSettingInt(KEY_CHIP_ANGLE, SettingsType.SYSTEM, 0)
    val chipMaskText by rememberSettingInt(KEY_CHIP_MASK_TEXT, SettingsType.SYSTEM, 0)

    var angle by remember(savedAngle) { mutableFloatStateOf(savedAngle.toFloat()) }
    var showCustomFormat by remember { mutableStateOf(false) }
    var pickColorFor by remember { mutableStateOf<String?>(null) }

    val dateShown = dateDisplay > 0
    val currentFormat = dateFormat.ifEmpty { DEFAULT_DATE_FORMAT }
    val now = remember { Date() }
    val formatOptions =
        DATE_FORMATS.map { format ->
            val sample = DateFormat.format(format, now).toString()
            format to
                when (dateStyle) {
                    DATE_STYLE_LOWERCASE -> sample.lowercase()
                    DATE_STYLE_UPPERCASE -> sample.uppercase()
                    else -> sample
                }
        } + (CUSTOM_DATE_FORMAT to stringResource(R.string.status_bar_date_format_custom))

    Spacer(modifier = Modifier.height(16.dp))
    PreferenceGroup(title = stringResource(R.string.status_bar_clock_title)) {
        item {
            SwitchPreference(
                title = stringResource(R.string.status_bar_clock_seconds_title),
                summary = stringResource(R.string.status_bar_clock_seconds_summary),
                checked = seconds,
                onCheckedChange = { system.putInt(KEY_SECONDS, if (it) 1 else 0) },
            )
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.status_bar_clock_period_separator_title),
                summary = stringResource(R.string.status_bar_clock_period_separator_summary),
                checked = periodSeparator,
                onCheckedChange = { system.putInt(KEY_PERIOD_SEPARATOR, if (it) 1 else 0) },
            )
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.status_bar_clock_bold_title),
                summary = stringResource(R.string.status_bar_clock_bold_summary),
                checked = bold,
                onCheckedChange = { system.putInt(KEY_BOLD, if (it) 1 else 0) },
            )
        }
        item {
            ListPreference(
                title = stringResource(R.string.status_bar_date_title),
                options =
                    listOf(
                        "0" to stringResource(R.string.status_bar_date_none),
                        "1" to stringResource(R.string.status_bar_date_small),
                        "2" to stringResource(R.string.status_bar_date_normal),
                    ),
                value = dateDisplay.toString(),
                onValueChange = { system.putInt(KEY_DATE_DISPLAY, it.toInt()) },
            )
        }
        item {
            ListPreference(
                title = stringResource(R.string.clock_date_position),
                options =
                    listOf(
                        "0" to stringResource(R.string.clock_date_left),
                        "1" to stringResource(R.string.clock_date_right),
                    ),
                value = datePosition.toString(),
                onValueChange = { system.putInt(KEY_DATE_POSITION, it.toInt()) },
                enabled = dateShown,
            )
        }
        item {
            ListPreference(
                title = stringResource(R.string.status_bar_date_style),
                options =
                    listOf(
                        "0" to stringResource(R.string.status_bar_date_style_normal),
                        "1" to stringResource(R.string.status_bar_date_style_lowercase),
                        "2" to stringResource(R.string.status_bar_date_style_uppercase),
                    ),
                value = dateStyle.toString(),
                onValueChange = { system.putInt(KEY_DATE_STYLE, it.toInt()) },
                enabled = dateShown,
            )
        }
        item {
            ListPreference(
                title = stringResource(R.string.status_bar_date_format_title),
                summary = currentFormat,
                options = formatOptions,
                value = if (currentFormat in DATE_FORMATS) currentFormat else CUSTOM_DATE_FORMAT,
                onValueChange = { value ->
                    if (value == CUSTOM_DATE_FORMAT) showCustomFormat = true
                    else system.putString(KEY_DATE_FORMAT, value)
                },
                enabled = dateShown,
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    PreferenceGroup(title = stringResource(R.string.statusbar_clock_chip_title)) {
        item {
            ListPreference(
                title = stringResource(R.string.statusbar_clock_chip_title),
                summary = stringResource(R.string.statusbar_clock_chip_summary),
                options =
                    listOf(
                        R.string.clock_chip_disabled,
                        R.string.solid_accent,
                        R.string.outline,
                        R.string.solid_accent_gradient,
                        R.string.solid_gradient,
                        R.string.solid_gradient_corner,
                        R.string.solid_gradient_void,
                        R.string.solid_gradient_neumorph,
                        R.string.solid_gradient_stroke,
                        R.string.solid_accent_transperent,
                        R.string.solid_gradient_light,
                        R.string.solid_gradient_shape,
                        R.string.solid_gradient_void_light,
                        R.string.clock_chip_custom_gradient,
                    ).mapIndexed { index, label -> index.toString() to stringResource(label) },
                value = chip.toString(),
                onValueChange = { system.putInt(KEY_CHIP, it.toInt()) },
            )
        }
        if (chip == CHIP_CUSTOM_GRADIENT) {
            item {
                ClickablePreference(
                    title = stringResource(R.string.clock_chip_gradient_start_color_title),
                    summary = stringResource(R.string.clock_chip_gradient_start_color_summary),
                    onClick = { pickColorFor = KEY_CHIP_START },
                    icon = Icons.Filled.Circle,
                    iconTint = Color(chipStart),
                )
            }
            item {
                ClickablePreference(
                    title = stringResource(R.string.clock_chip_gradient_end_color_title),
                    summary = stringResource(R.string.clock_chip_gradient_end_color_summary),
                    onClick = { pickColorFor = KEY_CHIP_END },
                    icon = Icons.Filled.Circle,
                    iconTint = Color(chipEnd),
                )
            }
            item {
                SliderPreference(
                    title = stringResource(R.string.clock_chip_gradient_angle_title),
                    summary = stringResource(R.string.clock_chip_gradient_angle_summary),
                    value = angle,
                    onValueChange = { angle = it },
                    onValueChangeFinished = { system.putInt(KEY_CHIP_ANGLE, angle.roundToInt()) },
                    valueRange = 0f..360f,
                    steps = 359,
                    displayValue = "${angle.roundToInt()}°",
                    onReset = {
                        angle = 0f
                        system.putInt(KEY_CHIP_ANGLE, 0)
                    },
                )
            }
            item {
                ListPreference(
                    title = stringResource(R.string.clock_chip_gradient_mask_text_title),
                    options =
                        listOf(
                            "0" to stringResource(R.string.clock_chip_gradient_mask_text_default),
                            "1" to stringResource(R.string.clock_chip_gradient_mask_text_mask),
                        ),
                    value = chipMaskText.toString(),
                    onValueChange = { system.putInt(KEY_CHIP_MASK_TEXT, it.toInt()) },
                )
            }
        }
    }

    if (showCustomFormat) {
        var text by remember { mutableStateOf(dateFormat) }
        AxAlertDialog(
            onDismissRequest = { showCustomFormat = false },
            title = { Text(stringResource(R.string.status_bar_date_string_edittext_title)) },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { text = it },
                    singleLine = true,
                    label = { Text(stringResource(R.string.status_bar_date_string_edittext_summary)) },
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (text.isNotEmpty()) system.putString(KEY_DATE_FORMAT, text)
                        showCustomFormat = false
                    }
                ) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCustomFormat = false }) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
        )
    }

    pickColorFor?.let { key ->
        val initial = if (key == KEY_CHIP_START) chipStart else chipEnd
        ColorPickerDialog(
            initialColor = Color(initial),
            onDismiss = { pickColorFor = null },
            onColorSelected = { color ->
                system.putInt(key, color.toArgb())
                pickColorFor = null
            },
        )
    }
}

/** Lunaris QS header clock style (Singularity: qs_header_clock_style, System table). */
@Composable
internal fun QsHeaderClockSection() {
    val system = rememberSettingsFlow(SettingsType.SYSTEM)
    val style by rememberSettingInt("qs_header_clock_style", SettingsType.SYSTEM, 0)
    PreferenceGroup(title = stringResource(R.string.qs_header_clock_style_title)) {
        item {
            ListPreference(
                title = stringResource(R.string.qs_header_clock_style_title),
                options =
                    listOf(
                        "0" to stringResource(R.string.qs_header_style_default),
                        "1" to stringResource(R.string.qs_header_style1),
                        "2" to stringResource(R.string.qs_header_style2),
                        "3" to stringResource(R.string.qs_header_style3),
                        "4" to stringResource(R.string.qs_header_style4),
                    ),
                value = style.toString(),
                onValueChange = { system.putInt("qs_header_clock_style", it.toInt()) },
            )
        }
    }
}
