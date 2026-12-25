/*
 * Copyright (C) 2026 AxionOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.axion.axionparts.ui.screens

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BorderStyle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.compose.color.ColorPickerDialog
import com.android.axion.compose.preferences.ClickablePreference
import com.android.axion.compose.preferences.ListPreference
import com.android.axion.compose.preferences.PreferenceGroup
import com.android.axion.compose.preferences.SettingsType
import com.android.axion.compose.preferences.SliderPreference
import com.android.axion.compose.preferences.SwitchPreference
import com.android.axion.compose.preferences.rememberSettingBoolean
import com.android.axion.compose.preferences.rememberSettingInt
import com.android.axion.compose.preferences.rememberSettingsFlow
import kotlin.math.roundToInt

/*
 * Axion extras: switches for features that only had Settings keys so far.
 * Layout, order and titles follow Lunaris' Singularity app (branch 16.2) where it has the page:
 *  - Tile rim: res/xml/modular_qs_rim.xml (Settings.Secure ax_qs_tile_rim_*, LunarisQsRimOption)
 *  - Notifications: res/xml/lunaris_settings_notifications.xml + the lite_lunaris glass keys
 *  - Power menu: res/xml/power_menu.xml (style list) + the lite_lunaris power menu keys
 *  - Lock screen: the lock screen notification keys of the lun_stack kit
 * Every key, default and range is the one SystemUI reads.
 */

// Tile rim (LunarisQsRimOption, Settings.Secure).
private const val RIM_ENABLED = "ax_qs_tile_rim_enabled"
private const val RIM_NOTIFICATIONS = "ax_qs_tile_rim_notifications"
private const val RIM_THICKNESS = "ax_qs_tile_rim_thickness_tenths"
private const val RIM_INTENSITY = "ax_qs_tile_rim_intensity"
private const val RIM_RADIUS = "ax_qs_tile_rim_radius"
private const val RIM_COLOR_MODE = "ax_qs_tile_rim_color_mode"
private const val RIM_START_COLOR = "ax_qs_tile_rim_start_color"
private const val RIM_END_COLOR = "ax_qs_tile_rim_end_color"
private const val RIM_GRADIENT_DIRECTION = "ax_qs_tile_rim_gradient_direction"
private const val RIM_DEFAULT_START_COLOR = 0xFFFFFFFF.toInt()
private const val RIM_DEFAULT_END_COLOR = 0xFF80BFFF.toInt()
private const val RIM_SOLID = 0
private const val RIM_LINEAR = 1
private const val RIM_SWEEP = 2

// Notifications (lite_lunaris, Settings.Secure unless noted).
private const val NOTIF_BLUR = "lunaris_notif_blur"
private const val NOTIF_BLUR_RADIUS = "system_blur_radius"
private const val NOTIF_ROW_TRANSPARENCY = "notification_row_transparency"
private const val NOTIF_ROW_TRANSPARENCY_LS = "notification_row_transparency_lockscreen"
private const val NOTIF_RIM = "lunaris_notif_rim"
private const val NOTIF_ROW_COLOR = "lunaris_shade_row_color"
private const val NOTIF_USE_APP_ICONS = "notification_use_app_icons" // Settings.System
private const val NOTIF_REPLY_BLUR_FIX = "headsup_reply_blur_fix"

// Power menu (lite_lunaris, Settings.Secure).
private const val POWER_MENU = "lunaris_power_menu"
private const val POWER_MENU_STYLE = "power_menu_style"
private const val POWER_MENU_SIZE = "power_menu_size"
private const val POWER_MENU_BLUR = "power_menu_blur_enabled" // Settings.System, default 1
private const val POWER_MENU_STYLE_GRID = 0
private const val POWER_MENU_STYLE_SLIDER = 1
/** List value only: lunaris_power_menu = 0 gives Axion's own (legacy) power menu. */
private const val POWER_MENU_CHOICE_LEGACY = -1

// Lock screen notifications (lun_stack).
private const val LS_STACKED = "lock_screen_stacked_notifications"
private const val LS_BOTTOM_ANCHORED = "lock_screen_notifications_bottom_anchored"
private const val LS_ANCHOR_POSITION = "lock_screen_notifications_anchor_position" // System

/** The pages of Axion extras. */
internal enum class AxionExtrasPage {
    RIM,
    NOTIFICATIONS,
    POWER_MENU,
    LOCK_SCREEN,
}

/** How a slider shows its value (the units of the Lunaris seek bars). */
private enum class ValueFormat {
    PERCENT,
    TENTH_DP,
    TENTH,
    DEGREES,
    RADIUS,
    PX,
}

/** One integer setting on a slider, written when the finger is let go. */
private class IntSlider(
    val key: String,
    @StringRes val title: Int,
    val default: Int,
    val min: Int,
    val max: Int,
    val format: ValueFormat,
    val type: SettingsType = SettingsType.SECURE,
    @StringRes val summary: Int? = null,
)

// modular_qs_rim.xml, category "Edge and glow".
private val RIM_SHAPE_SLIDERS =
    listOf(
        IntSlider(RIM_THICKNESS, R.string.ax_extras_rim_thickness, 8, 0, 240, ValueFormat.TENTH_DP),
        IntSlider("ax_qs_tile_rim_glow_depth_tenths", R.string.ax_extras_rim_glow_depth, 125, 0, 320, ValueFormat.TENTH_DP),
        IntSlider("ax_qs_tile_rim_glow_opacity", R.string.ax_extras_rim_glow_opacity, 30, 0, 100, ValueFormat.PERCENT),
        IntSlider("ax_qs_tile_rim_top_opacity", R.string.ax_extras_rim_top_opacity, 14, 0, 100, ValueFormat.PERCENT),
        IntSlider("ax_qs_tile_rim_bottom_opacity", R.string.ax_extras_rim_bottom_opacity, 50, 0, 100, ValueFormat.PERCENT),
        IntSlider("ax_qs_tile_rim_side_opacity", R.string.ax_extras_rim_side_opacity, 0, 0, 100, ValueFormat.PERCENT),
        IntSlider("ax_qs_tile_rim_corner_width", R.string.ax_extras_rim_corner_width, 100, 0, 100, ValueFormat.PERCENT),
        IntSlider("ax_qs_tile_rim_corner_opacity", R.string.ax_extras_rim_corner_opacity, 80, 0, 100, ValueFormat.PERCENT),
        IntSlider("ax_qs_tile_rim_corner_taper_tenths", R.string.ax_extras_rim_corner_taper, 68, 1, 100, ValueFormat.TENTH),
        IntSlider("ax_qs_tile_rim_inset_tenths", R.string.ax_extras_rim_inset, 0, 0, 240, ValueFormat.TENTH_DP),
        IntSlider(RIM_RADIUS, R.string.ax_extras_rim_radius, -1, -1, 64, ValueFormat.RADIUS),
    )

// modular_qs_rim.xml, category "Light".
private val RIM_LIGHT_SLIDERS =
    listOf(
        IntSlider(RIM_INTENSITY, R.string.ax_extras_rim_intensity, 75, 0, 100, ValueFormat.PERCENT),
        IntSlider("ax_qs_tile_rim_spread", R.string.ax_extras_rim_spread, 360, 1, 360, ValueFormat.DEGREES),
        IntSlider("ax_qs_tile_rim_direction", R.string.ax_extras_rim_direction, 0, 0, 360, ValueFormat.DEGREES),
    )

// modular_qs_rim.xml, category "Color", after the colours.
private val RIM_GRADIENT_SLIDERS =
    listOf(
        IntSlider(RIM_GRADIENT_DIRECTION, R.string.ax_extras_rim_gradient_rotation, 0, 0, 360, ValueFormat.DEGREES),
        IntSlider("ax_qs_tile_rim_gradient_midpoint", R.string.ax_extras_rim_midpoint, 50, 1, 99, ValueFormat.PERCENT),
    )

private val NOTIF_BLUR_RADIUS_SLIDER =
    IntSlider(
        NOTIF_BLUR_RADIUS,
        R.string.ax_extras_notif_blur_radius,
        34, 0, 100, ValueFormat.PX,
        summary = R.string.ax_extras_notif_blur_radius_summary,
    )

private val POWER_MENU_SIZE_SLIDER =
    IntSlider(POWER_MENU_SIZE, R.string.ax_extras_power_menu_size, 100, 60, 100, ValueFormat.PERCENT)

private val LS_ANCHOR_SLIDER =
    IntSlider(
        LS_ANCHOR_POSITION,
        R.string.ax_extras_ls_anchor_position,
        88, 10, 100, ValueFormat.PERCENT,
        type = SettingsType.SYSTEM,
        summary = R.string.ax_extras_ls_anchor_position_summary,
    )

/** The Axion extras list: one entry per page. */
@Composable
internal fun AxionExtrasContent(
    modifier: Modifier = Modifier,
    onOpenPage: (AxionExtrasPage) -> Unit,
) {
    ExtrasColumn(modifier) {
        PreferenceGroup {
            item {
                ClickablePreference(
                    title = stringResource(R.string.ax_extras_rim_title),
                    summary = stringResource(R.string.ax_extras_rim_summary),
                    icon = Icons.Filled.BorderStyle,
                    onClick = { onOpenPage(AxionExtrasPage.RIM) },
                )
            }
            item {
                ClickablePreference(
                    title = stringResource(R.string.ax_extras_notif_title),
                    summary = stringResource(R.string.ax_extras_notif_summary),
                    icon = Icons.Filled.Notifications,
                    onClick = { onOpenPage(AxionExtrasPage.NOTIFICATIONS) },
                )
            }
            item {
                ClickablePreference(
                    title = stringResource(R.string.ax_extras_power_menu_title),
                    summary = stringResource(R.string.ax_extras_power_menu_summary),
                    icon = Icons.Filled.PowerSettingsNew,
                    onClick = { onOpenPage(AxionExtrasPage.POWER_MENU) },
                )
            }
            item {
                ClickablePreference(
                    title = stringResource(R.string.ax_extras_ls_title),
                    summary = stringResource(R.string.ax_extras_ls_summary),
                    icon = Icons.Filled.Lock,
                    onClick = { onOpenPage(AxionExtrasPage.LOCK_SCREEN) },
                )
            }
        }
    }
}

/** One page of Axion extras. */
@Composable
internal fun AxionExtrasPageContent(page: AxionExtrasPage, modifier: Modifier = Modifier) {
    ExtrasColumn(modifier) {
        when (page) {
            AxionExtrasPage.RIM -> RimPage()
            AxionExtrasPage.NOTIFICATIONS -> NotificationsPage()
            AxionExtrasPage.POWER_MENU -> PowerMenuPage()
            AxionExtrasPage.LOCK_SCREEN -> LockScreenPage()
        }
    }
}

@Composable
private fun ExtrasColumn(modifier: Modifier, content: @Composable () -> Unit) {
    Column(
        modifier =
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        content()
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun RimPage() {
    val secure = rememberSettingsFlow(SettingsType.SECURE)
    val enabled by rememberSettingBoolean(RIM_ENABLED, SettingsType.SECURE, false)
    val notifications by rememberSettingBoolean(RIM_NOTIFICATIONS, SettingsType.SECURE, false)
    val savedMode by rememberSettingInt(RIM_COLOR_MODE, SettingsType.SECURE, RIM_SOLID)
    val mode = savedMode.coerceIn(RIM_SOLID, RIM_SWEEP)

    RimPreview(enabled, mode)

    Spacer(modifier = Modifier.height(16.dp))
    PreferenceGroup {
        item {
            SwitchPreference(
                title = stringResource(R.string.ax_extras_rim_enabled),
                checked = enabled,
                onCheckedChange = { secure.putInt(RIM_ENABLED, if (it) 1 else 0) },
            )
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.ax_extras_rim_notifications),
                summary = stringResource(R.string.ax_extras_rim_notifications_summary),
                checked = notifications,
                onCheckedChange = { secure.putInt(RIM_NOTIFICATIONS, if (it) 1 else 0) },
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    PreferenceGroup(title = stringResource(R.string.ax_extras_rim_shape_category)) {
        RIM_SHAPE_SLIDERS.forEach { slider ->
            item { key(slider.key) { IntSliderPreference(slider) } }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    PreferenceGroup(title = stringResource(R.string.ax_extras_rim_light_category)) {
        RIM_LIGHT_SLIDERS.forEach { slider ->
            item { key(slider.key) { IntSliderPreference(slider) } }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    PreferenceGroup(title = stringResource(R.string.ax_extras_rim_color_category)) {
        item {
            ListPreference(
                title = stringResource(R.string.ax_extras_rim_color_mode),
                options =
                    listOf(
                        RIM_SOLID.toString() to stringResource(R.string.ax_extras_rim_solid),
                        RIM_LINEAR.toString() to stringResource(R.string.ax_extras_rim_linear),
                        RIM_SWEEP.toString() to stringResource(R.string.ax_extras_rim_sweep),
                    ),
                value = mode.toString(),
                onValueChange = { secure.putInt(RIM_COLOR_MODE, it.toInt()) },
            )
        }
        item { RimColorPreference(RIM_START_COLOR, R.string.ax_extras_rim_color, RIM_DEFAULT_START_COLOR) }
        item {
            RimColorPreference(RIM_END_COLOR, R.string.ax_extras_rim_end_color, RIM_DEFAULT_END_COLOR)
        }
        RIM_GRADIENT_SLIDERS.forEach { slider ->
            item { key(slider.key) { IntSliderPreference(slider) } }
        }
    }
}

/**
 * A simple tile with the rim colour, width, strength and corner radius. Lunaris draws its real rim
 * shader here; SystemUI's painter is not available to this app, so this is only a guide.
 */
@Composable
private fun RimPreview(enabled: Boolean, mode: Int) {
    val thickness by rememberSettingInt(RIM_THICKNESS, SettingsType.SECURE, 8)
    val intensity by rememberSettingInt(RIM_INTENSITY, SettingsType.SECURE, 75)
    val radius by rememberSettingInt(RIM_RADIUS, SettingsType.SECURE, -1)
    val start by rememberSettingInt(RIM_START_COLOR, SettingsType.SECURE, RIM_DEFAULT_START_COLOR)
    val end by rememberSettingInt(RIM_END_COLOR, SettingsType.SECURE, RIM_DEFAULT_END_COLOR)

    val alpha = intensity.coerceIn(0, 100) / 100f
    val startColor = Color(start).copy(alpha = Color(start).alpha * alpha)
    val endColor = Color(end).copy(alpha = Color(end).alpha * alpha)
    val brush =
        when (mode) {
            RIM_LINEAR -> Brush.linearGradient(listOf(startColor, endColor))
            RIM_SWEEP -> Brush.sweepGradient(listOf(startColor, endColor, startColor))
            else -> Brush.linearGradient(listOf(startColor, startColor))
        }
    val shape = RoundedCornerShape(if (radius < 0) 20.dp else radius.coerceAtMost(64).dp)
    val width = (thickness.coerceIn(0, 240) / 10f).coerceAtLeast(if (enabled) 0.5f else 0f).dp
    val label = stringResource(R.string.ax_extras_rim_preview)

    Box(
        modifier =
            Modifier.fillMaxWidth()
                .height(64.dp)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh, shape)
                .then(if (enabled) Modifier.border(width, brush, shape) else Modifier),
        contentAlignment = Alignment.Center,
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
private fun RimColorPreference(settingKey: String, @StringRes title: Int, default: Int) {
    val secure = rememberSettingsFlow(SettingsType.SECURE)
    val color by rememberSettingInt(settingKey, SettingsType.SECURE, default)
    var pick by remember { mutableStateOf(false) }
    val label = stringResource(title)
    ClickablePreference(
        title = label,
        summary = String.format("#%08X", color),
        onClick = { pick = true },
    )
    if (pick) {
        ColorPickerDialog(
            initialColor = Color(color),
            onDismiss = { pick = false },
            onColorSelected = { picked ->
                secure.putInt(settingKey, picked.toArgb())
                pick = false
            },
            title = label,
        )
    }
}

@Composable
private fun NotificationsPage() {
    val system = rememberSettingsFlow(SettingsType.SYSTEM)
    val useAppIcons by rememberSettingBoolean(NOTIF_USE_APP_ICONS, SettingsType.SYSTEM, true)

    PreferenceGroup(title = stringResource(R.string.ax_extras_notif_glass_category)) {
        item { SecureSwitch(NOTIF_BLUR, R.string.ax_extras_notif_blur, R.string.ax_extras_notif_blur_summary) }
        item { key(NOTIF_BLUR_RADIUS) { IntSliderPreference(NOTIF_BLUR_RADIUS_SLIDER) } }
        item {
            SecureSwitch(
                NOTIF_REPLY_BLUR_FIX,
                R.string.ax_extras_notif_reply_fix,
                R.string.ax_extras_notif_reply_fix_summary,
            )
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    // Same keys, titles and order as Lunaris' notification category.
    PreferenceGroup(title = stringResource(R.string.ax_extras_notif_category)) {
        item {
            SecureSwitch(
                NOTIF_ROW_TRANSPARENCY,
                R.string.ax_extras_notif_transparency,
                R.string.ax_extras_notif_transparency_summary,
            )
        }
        item {
            SecureSwitch(
                NOTIF_ROW_TRANSPARENCY_LS,
                R.string.ax_extras_notif_transparency_ls,
                R.string.ax_extras_notif_transparency_ls_summary,
            )
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.ax_extras_notif_app_icons),
                summary = stringResource(R.string.ax_extras_notif_app_icons_summary),
                checked = useAppIcons,
                onCheckedChange = { system.putInt(NOTIF_USE_APP_ICONS, if (it) 1 else 0) },
            )
        }
        item {
            SecureSwitch(
                NOTIF_ROW_COLOR,
                R.string.ax_extras_notif_row_color,
                R.string.ax_extras_notif_row_color_summary,
            )
        }
        item {
            SecureSwitch(NOTIF_RIM, R.string.ax_extras_notif_rim, R.string.ax_extras_notif_rim_summary)
        }
    }
}

@Composable
private fun PowerMenuPage() {
    val secure = rememberSettingsFlow(SettingsType.SECURE)
    val enabled by rememberSettingBoolean(POWER_MENU, SettingsType.SECURE, true)
    val style by rememberSettingInt(POWER_MENU_STYLE, SettingsType.SECURE, POWER_MENU_STYLE_SLIDER)
    val system = rememberSettingsFlow(SettingsType.SYSTEM)
    val blur by rememberSettingBoolean(POWER_MENU_BLUR, SettingsType.SYSTEM, true)
    val choice =
        when {
            !enabled -> POWER_MENU_CHOICE_LEGACY
            style == POWER_MENU_STYLE_GRID -> POWER_MENU_STYLE_GRID
            else -> POWER_MENU_STYLE_SLIDER
        }

    // Like the top of Lunaris' power_menu.xml: one style list (Legacy, Grid, Slider).
    PreferenceGroup {
        item {
            ListPreference(
                title = stringResource(R.string.ax_extras_power_menu_style),
                options =
                    listOf(
                        POWER_MENU_CHOICE_LEGACY.toString() to
                            stringResource(R.string.ax_extras_power_menu_style_legacy),
                        POWER_MENU_STYLE_GRID.toString() to
                            stringResource(R.string.ax_extras_power_menu_style_grid),
                        POWER_MENU_STYLE_SLIDER.toString() to
                            stringResource(R.string.ax_extras_power_menu_style_slider),
                    ),
                value = choice.toString(),
                onValueChange = { value ->
                    val picked = value.toInt()
                    if (picked == POWER_MENU_CHOICE_LEGACY) {
                        secure.putInt(POWER_MENU, 0)
                    } else {
                        secure.putInt(POWER_MENU_STYLE, picked)
                        secure.putInt(POWER_MENU, 1)
                    }
                },
            )
        }
        if (enabled) {
            item { key(POWER_MENU_SIZE) { IntSliderPreference(POWER_MENU_SIZE_SLIDER) } }
            item {
                SwitchPreference(
                    title = stringResource(R.string.ax_extras_power_menu_blur),
                    summary = stringResource(R.string.ax_extras_power_menu_blur_summary),
                    checked = blur,
                    onCheckedChange = { system.putInt(POWER_MENU_BLUR, if (it) 1 else 0) },
                )
            }
        }
    }
}

@Composable
private fun LockScreenPage() {
    val secure = rememberSettingsFlow(SettingsType.SECURE)
    val stacked by rememberSettingBoolean(LS_STACKED, SettingsType.SECURE, false)
    val bottom by rememberSettingBoolean(LS_BOTTOM_ANCHORED, SettingsType.SECURE, false)

    PreferenceGroup(title = stringResource(R.string.ax_extras_ls_category)) {
        item {
            SwitchPreference(
                title = stringResource(R.string.ax_extras_ls_stacked),
                summary = stringResource(R.string.ax_extras_ls_stacked_summary),
                checked = stacked,
                onCheckedChange = { secure.putInt(LS_STACKED, if (it) 1 else 0) },
            )
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.ax_extras_ls_bottom),
                summary = stringResource(R.string.ax_extras_ls_bottom_summary),
                checked = bottom,
                onCheckedChange = { secure.putInt(LS_BOTTOM_ANCHORED, if (it) 1 else 0) },
            )
        }
        if (bottom) {
            item { key(LS_ANCHOR_POSITION) { IntSliderPreference(LS_ANCHOR_SLIDER) } }
        }
    }
}

/** A Settings.Secure switch that is on by default, like every lite_lunaris key. */
@Composable
private fun SecureSwitch(settingKey: String, @StringRes title: Int, @StringRes summary: Int) {
    val secure = rememberSettingsFlow(SettingsType.SECURE)
    val checked by rememberSettingBoolean(settingKey, SettingsType.SECURE, true)
    SwitchPreference(
        title = stringResource(title),
        summary = stringResource(summary),
        checked = checked,
        onCheckedChange = { secure.putInt(settingKey, if (it) 1 else 0) },
    )
}

@Composable
private fun IntSliderPreference(slider: IntSlider) {
    val settings = rememberSettingsFlow(slider.type)
    val saved by rememberSettingInt(slider.key, slider.type, slider.default)
    // The slider follows the finger and writes the setting when it is let go.
    var value by
        remember(saved) { mutableFloatStateOf(saved.coerceIn(slider.min, slider.max).toFloat()) }
    SliderPreference(
        title = stringResource(slider.title),
        summary = slider.summary?.let { stringResource(it) } ?: "",
        value = value,
        onValueChange = { value = it },
        onValueChangeFinished = { settings.putInt(slider.key, value.roundToInt()) },
        valueRange = slider.min.toFloat()..slider.max.toFloat(),
        steps = (slider.max - slider.min - 1).coerceAtLeast(0),
        displayValue = formatValue(slider.format, value.roundToInt()),
        onReset = {
            value = slider.default.toFloat()
            settings.putInt(slider.key, slider.default)
        },
    )
}

@Composable
private fun formatValue(format: ValueFormat, value: Int): String =
    when (format) {
        ValueFormat.PERCENT -> stringResource(R.string.ax_extras_value_percent, value)
        ValueFormat.TENTH_DP -> stringResource(R.string.ax_extras_value_tenth_dp, value / 10f)
        ValueFormat.TENTH -> stringResource(R.string.ax_extras_value_tenth, value / 10f)
        ValueFormat.DEGREES -> stringResource(R.string.ax_extras_value_degrees, value)
        ValueFormat.PX -> stringResource(R.string.ax_extras_value_px, value)
        ValueFormat.RADIUS ->
            if (value < 0) stringResource(R.string.ax_extras_rim_match_surface)
            else stringResource(R.string.ax_extras_value_dp, value)
    }
