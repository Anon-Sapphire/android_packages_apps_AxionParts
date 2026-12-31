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
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.BorderStyle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.SmartButton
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
import com.android.axion.compose.preferences.rememberSettingFloat
import com.android.axion.compose.preferences.rememberSettingInt
import com.android.axion.compose.preferences.rememberSettingString
import com.android.axion.compose.preferences.rememberSettingsFlow
import kotlin.math.roundToInt

/*
 * Axion extras: switches for features that only had Settings keys so far.
 * Layout, order and titles follow Lunaris' Singularity app (branch 16.2) where it has the page:
 *  - Tile rim: res/xml/modular_qs_rim.xml (Settings.Secure ax_qs_tile_rim_*, LunarisQsRimOption)
 *  - Notifications: res/xml/lunaris_settings_notifications.xml + the lite_lunaris glass keys
 *  - Power menu: res/xml/power_menu.xml (style list) + the lite_lunaris power menu keys
 *  - Lock screen: the lock screen notification keys of the lun_stack kit, plus the shortcut
 *    gesture of res/xml/lunaris_settings_lock_screen.xml (cbc40eed)
 *  - System blur: res/xml/system_blur_settings.xml (Settings.Global ax_blur_*), dialogs and toasts
 *  - Animations: dialog_bounce_animation of res/xml/lunaris_settings_themes.xml (71aeb95f)
 *  - Buttons: the bezel category of res/xml/lunaris_settings_button.xml (4f555a68, 0ac065fa)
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
// Modular QS tile background gradient (AxQsSettingsRepository, Settings.Secure, default 0), the
// first two switches of Lunaris' res/xml/modular_qs_tile_background.xml.
private const val TILE_BG_GRADIENT = "ax_qs_tile_bg_gradient_enabled"
private const val TILE_BG_GRADIENT_NOTIFICATIONS = "ax_qs_tile_bg_gradient_notifications"

// Shade look of Lunaris (Settings.System). -1: the look of the ROM.
private const val SHADE_BLUR = "qs_blur_enabled"
private const val SHADE_SCRIM_ALPHA = "shade_scrim_alpha"
private const val NOTIF_SCRIM_ALPHA = "notification_scrim_alpha"
private const val SHADE_COLOR_ENABLED = "custom_shade_color_enabled"
private const val SHADE_COLOR = "custom_shade_color"
private const val NOTIF_SCRIM_COLOR_ENABLED = "custom_notif_scrim_color_enabled"
private const val NOTIF_SCRIM_COLOR = "custom_notif_scrim_color"
private const val SHADE_DEFAULT_COLOR = 0xFF101418.toInt()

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
// Lunaris Singularity 1a46b23e: Moto compact design, only with compact (minimalism) on.
private const val LS_MOTO_COMPACT = "lock_screen_moto_compact_notifications"
private const val LS_COMPACT = "lock_screen_notification_minimalism" // default 1
private const val LS_BOTTOM_ANCHORED = "lock_screen_notifications_bottom_anchored"
private const val LS_ANCHOR_POSITION = "lock_screen_notifications_anchor_position" // System

// Lock screen stack style (SystemUI LockscreenNotificationStack, Settings.Secure int). Unset gives
// iOS; 3 keeps the Lunaris deck.
private const val LS_STACK_STYLE = "ax_ls_stack_style"
private const val LS_STACK_STYLE_DECK = 0
private const val LS_STACK_STYLE_FAN = 1
private const val LS_STACK_STYLE_PILE = 2
private const val LS_STACK_STYLE_LUNARIS = 3
private const val LS_STACK_STYLE_IOS = 4

// Lock screen shortcuts (Settings.Secure, a string: 0 hold, 1 single tap, 2 swipe).
private const val LS_SHORTCUT_GESTURE = "keyguard_affordance_single_tap"

// Glass rim on Axion blur surfaces (SystemUI AxBlurRimController, Settings.Global).
private const val BLUR_TINT_ENABLED = "ax_blur_tint_override_enabled"
private const val BLUR_TINT_MODE = "ax_blur_tint_override_mode"
private const val BLUR_TINT_COLOR = "ax_blur_tint_override_color"
private const val BLUR_TINT_DEFAULT_COLOR = 0xFF448AFF.toInt()
private const val BLUR_TINT_ACCENT = 0
private const val BLUR_TINT_SECONDARY = 1
private const val BLUR_TINT_CUSTOM = 2
private const val BLUR_RADIUS_ENABLED = "ax_blur_radius_override_enabled"
private const val DIALOG_BLUR = "dialog_blur_enabled" // Settings.System, default 1
private const val TOAST_BLUR = "toast_blur_enabled" // Settings.System, default 1
private const val BLUR_RIM_ENABLED = "ax_blur_rim_enabled"
private const val BLUR_RIM_STYLE = "ax_blur_rim_style"
private const val BLUR_RIM_COLOR = "ax_blur_rim_color"
private const val BLUR_RIM_DEFAULT_COLOR = 0xFFFFFFFF.toInt()
private const val BLUR_RIM_STYLE_CLASSIC = 0
private const val BLUR_RIM_STYLE_DIRECTIONAL = 1
private const val BLUR_RIM_STYLE_LIQUID = 2

// Dialog and toast bounce (Settings.System, on by default).
private const val DIALOG_BOUNCE = "dialog_bounce_animation"

// Button bezel animation (SystemUI ButtonBezelEffect, Settings.Secure, off by default).
private const val BEZEL_ENABLED = "button_bezel_enabled"
private const val BEZEL_POWER_ON_LEFT = "power_bezel_on_left"

/** The pages of Axion extras. */
internal enum class AxionExtrasPage {
    RIM,
    SHADE,
    NOTIFICATIONS,
    POWER_MENU,
    LOCK_SCREEN,
    BLUR_RIM,
    ANIMATIONS,
    BUTTONS,
}

/** How a slider shows its value (the units of the Lunaris seek bars). */
private enum class ValueFormat {
    PERCENT,
    TENTH_DP,
    TENTH,
    DEGREES,
    RADIUS,
    PX,
    DP,
    DARKNESS,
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

private val SHADE_SCRIM_SLIDER =
    IntSlider(
        SHADE_SCRIM_ALPHA,
        R.string.ax_extras_shade_darkness,
        -1, -1, 100, ValueFormat.DARKNESS,
        type = SettingsType.SYSTEM,
    )

private val NOTIF_SCRIM_SLIDER =
    IntSlider(
        NOTIF_SCRIM_ALPHA,
        R.string.ax_extras_shade_notif_darkness,
        -1, -1, 100, ValueFormat.DARKNESS,
        type = SettingsType.SYSTEM,
    )

private val LS_ANCHOR_SLIDER =
    IntSlider(
        LS_ANCHOR_POSITION,
        R.string.ax_extras_ls_anchor_position,
        88, 10, 100, ValueFormat.PERCENT,
        type = SettingsType.SYSTEM,
        summary = R.string.ax_extras_ls_anchor_position_summary,
    )

// system_blur_settings.xml, rim category: the same keys, defaults and ranges AxBlurRimController
// reads (Settings.Global). Lunaris shows each list only for its rim style.
private val BLUR_TINT_SLIDERS =
    listOf(
        IntSlider("ax_blur_tint_override_alpha", R.string.system_blur_tint_alpha_title, 50, 0, 100, ValueFormat.PERCENT, SettingsType.GLOBAL),
        IntSlider("ax_blur_light_white", R.string.system_blur_light_white_title, 40, 0, 90, ValueFormat.PERCENT, SettingsType.GLOBAL, R.string.system_blur_light_white_summary),
    )

private val BLUR_RADIUS_SLIDER =
    IntSlider("ax_blur_radius_override_dp", R.string.system_blur_radius_title, 34, 0, 60, ValueFormat.DP, SettingsType.GLOBAL)

private val BLUR_RIM_COMMON_SLIDERS =
    listOf(
        IntSlider("ax_blur_rim_strength", R.string.system_blur_rim_strength_title, 100, 0, 100, ValueFormat.PERCENT, SettingsType.GLOBAL),
    )

private val BLUR_RIM_CLASSIC_SLIDERS =
    listOf(
        IntSlider("ax_blur_rim_top_alpha", R.string.system_blur_rim_top_title, 14, 0, 100, ValueFormat.PERCENT, SettingsType.GLOBAL),
        IntSlider("ax_blur_rim_bottom_alpha", R.string.system_blur_rim_bottom_title, 50, 0, 100, ValueFormat.PERCENT, SettingsType.GLOBAL),
        IntSlider("ax_blur_rim_side_alpha", R.string.system_blur_rim_side_title, 0, 0, 100, ValueFormat.PERCENT, SettingsType.GLOBAL),
        IntSlider("ax_blur_rim_edge_width", R.string.system_blur_rim_width_title, 8, 0, 200, ValueFormat.TENTH_DP, SettingsType.GLOBAL),
        IntSlider("ax_blur_rim_glow_depth", R.string.system_blur_rim_depth_title, 125, 0, 300, ValueFormat.TENTH_DP, SettingsType.GLOBAL),
        IntSlider("ax_blur_rim_glow_alpha", R.string.system_blur_rim_glow_title, 30, 0, 100, ValueFormat.PERCENT, SettingsType.GLOBAL),
        IntSlider("ax_blur_rim_corner_width_scale", R.string.system_blur_rim_corner_width_title, 100, 0, 100, ValueFormat.PERCENT, SettingsType.GLOBAL, R.string.system_blur_rim_corner_width_summary),
        IntSlider("ax_blur_rim_corner_alpha_scale", R.string.system_blur_rim_corner_brightness_title, 80, 0, 100, ValueFormat.PERCENT, SettingsType.GLOBAL),
        IntSlider("ax_blur_rim_corner_taper_power", R.string.system_blur_rim_taper_title, 68, 1, 80, ValueFormat.TENTH, SettingsType.GLOBAL, R.string.system_blur_rim_taper_summary),
    )

private val BLUR_RIM_GLASS_SLIDERS =
    listOf(
        IntSlider("ax_blur_rim_light_angle", R.string.system_blur_rim_light_angle_title, 131, 0, 360, ValueFormat.DEGREES, SettingsType.GLOBAL),
        IntSlider("ax_blur_rim_light_intensity", R.string.system_blur_rim_light_intensity_title, 180, 0, 250, ValueFormat.PERCENT, SettingsType.GLOBAL),
        IntSlider("ax_blur_rim_opposite_intensity", R.string.system_blur_rim_opposite_intensity_title, 120, 0, 250, ValueFormat.PERCENT, SettingsType.GLOBAL),
        IntSlider("ax_blur_rim_light_angle_range", R.string.system_blur_rim_light_angle_range_title, 70, 15, 100, ValueFormat.PERCENT, SettingsType.GLOBAL),
        IntSlider("ax_blur_rim_glass_edge_width", R.string.system_blur_rim_glass_edge_width_title, 80, 10, 240, ValueFormat.TENTH_DP, SettingsType.GLOBAL),
        IntSlider("ax_blur_rim_glass_edge_pow", R.string.system_blur_rim_glass_edge_pow_title, 30, 5, 80, ValueFormat.TENTH, SettingsType.GLOBAL, R.string.system_blur_rim_glass_edge_pow_summary),
    )

private val BLUR_RIM_LIQUID_SLIDERS =
    listOf(
        IntSlider("ax_blur_rim_liquid_refraction", R.string.system_blur_rim_liquid_refraction_title, 100, 0, 200, ValueFormat.PERCENT, SettingsType.GLOBAL, R.string.system_blur_rim_liquid_refraction_summary),
        IntSlider("ax_blur_rim_liquid_bevel_width", R.string.system_blur_rim_liquid_bevel_width_title, 180, 20, 400, ValueFormat.TENTH_DP, SettingsType.GLOBAL),
        IntSlider("ax_blur_rim_liquid_chroma", R.string.system_blur_rim_liquid_chroma_title, 40, 0, 100, ValueFormat.PERCENT, SettingsType.GLOBAL, R.string.system_blur_rim_liquid_chroma_summary),
    )

// lunaris_settings_button.xml, "Button animations" (ButtonBezelEffect defaults and ranges).
private val BEZEL_SLIDERS =
    listOf(
        IntSlider("power_bezel_vertical_position", R.string.power_bezel_vertical_position_title, 40, 0, 100, ValueFormat.PERCENT, summary = R.string.power_bezel_vertical_position_summary),
        IntSlider("volume_bezel_vertical_position", R.string.volume_bezel_vertical_position_title, 50, 0, 100, ValueFormat.PERCENT, summary = R.string.volume_bezel_vertical_position_summary),
        IntSlider("volume_bezel_gap", R.string.volume_bezel_gap_title, 0, 0, 100, ValueFormat.DP, summary = R.string.volume_bezel_gap_summary),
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
                    title = stringResource(R.string.ax_extras_shade_title),
                    summary = stringResource(R.string.ax_extras_shade_summary),
                    icon = Icons.Filled.Palette,
                    onClick = { onOpenPage(AxionExtrasPage.SHADE) },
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
            item {
                ClickablePreference(
                    title = stringResource(R.string.system_blur_title),
                    summary = stringResource(R.string.system_blur_summary),
                    icon = Icons.Filled.BlurOn,
                    onClick = { onOpenPage(AxionExtrasPage.BLUR_RIM) },
                )
            }
            item {
                ClickablePreference(
                    title = stringResource(R.string.ax_extras_anim_title),
                    summary = stringResource(R.string.ax_extras_anim_summary),
                    icon = Icons.Filled.Animation,
                    onClick = { onOpenPage(AxionExtrasPage.ANIMATIONS) },
                )
            }
            item {
                ClickablePreference(
                    title = stringResource(R.string.button_bezel_category),
                    summary = stringResource(R.string.ax_extras_buttons_summary),
                    icon = Icons.Filled.SmartButton,
                    onClick = { onOpenPage(AxionExtrasPage.BUTTONS) },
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
            AxionExtrasPage.SHADE -> ShadePage()
            AxionExtrasPage.NOTIFICATIONS -> NotificationsPage()
            AxionExtrasPage.POWER_MENU -> PowerMenuPage()
            AxionExtrasPage.LOCK_SCREEN -> LockScreenPage()
            AxionExtrasPage.BLUR_RIM -> BlurRimPage()
            AxionExtrasPage.ANIMATIONS -> AnimationsPage()
            AxionExtrasPage.BUTTONS -> ButtonsPage()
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
private fun RimColorPreference(
    settingKey: String,
    @StringRes title: Int,
    default: Int,
    type: SettingsType = SettingsType.SECURE,
    enabled: Boolean = true,
) {
    val settings = rememberSettingsFlow(type)
    val color by rememberSettingInt(settingKey, type, default)
    var pick by remember { mutableStateOf(false) }
    val label = stringResource(title)
    ClickablePreference(
        title = label,
        summary = String.format("#%08X", color),
        onClick = { pick = true },
        enabled = enabled,
    )
    if (pick && enabled) {
        ColorPickerDialog(
            initialColor = Color(color),
            onDismiss = { pick = false },
            onColorSelected = { picked ->
                settings.putInt(settingKey, picked.toArgb())
                pick = false
            },
            title = label,
        )
    }
}

@Composable
private fun ShadePage() {
    val system = rememberSettingsFlow(SettingsType.SYSTEM)
    val blur by rememberSettingBoolean(SHADE_BLUR, SettingsType.SYSTEM, true)
    val shadeColor by rememberSettingBoolean(SHADE_COLOR_ENABLED, SettingsType.SYSTEM, false)
    val notifColor by rememberSettingBoolean(NOTIF_SCRIM_COLOR_ENABLED, SettingsType.SYSTEM, false)

    PreferenceGroup {
        item {
            SwitchPreference(
                title = stringResource(R.string.ax_extras_shade_blur),
                summary = stringResource(R.string.ax_extras_shade_blur_summary),
                checked = blur,
                onCheckedChange = { system.putInt(SHADE_BLUR, if (it) 1 else 0) },
            )
        }
        item { key(SHADE_SCRIM_ALPHA) { IntSliderPreference(SHADE_SCRIM_SLIDER) } }
        item { key(NOTIF_SCRIM_ALPHA) { IntSliderPreference(NOTIF_SCRIM_SLIDER) } }
    }

    Spacer(modifier = Modifier.height(16.dp))
    PreferenceGroup(title = stringResource(R.string.ax_extras_shade_colors)) {
        item {
            SwitchPreference(
                title = stringResource(R.string.ax_extras_shade_color_enabled),
                summary = stringResource(R.string.ax_extras_shade_color_enabled_summary),
                checked = shadeColor,
                onCheckedChange = { system.putInt(SHADE_COLOR_ENABLED, if (it) 1 else 0) },
            )
        }
        if (shadeColor) {
            item {
                RimColorPreference(
                    SHADE_COLOR,
                    R.string.ax_extras_shade_color,
                    SHADE_DEFAULT_COLOR,
                    SettingsType.SYSTEM,
                )
            }
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.ax_extras_shade_notif_color_enabled),
                summary = stringResource(R.string.ax_extras_shade_notif_color_enabled_summary),
                checked = notifColor,
                onCheckedChange = { system.putInt(NOTIF_SCRIM_COLOR_ENABLED, if (it) 1 else 0) },
            )
        }
        if (notifColor) {
            item {
                RimColorPreference(
                    NOTIF_SCRIM_COLOR,
                    R.string.ax_extras_shade_notif_color,
                    SHADE_DEFAULT_COLOR,
                    SettingsType.SYSTEM,
                )
            }
        }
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

    // Lunaris modular_qs_tile_background.xml: the Modular QS tile gradient, also on shade
    // notifications and footer buttons. Both keys are off by default.
    val secure = rememberSettingsFlow(SettingsType.SECURE)
    val tileGradient by rememberSettingBoolean(TILE_BG_GRADIENT, SettingsType.SECURE, false)
    val tileGradientNotifications by
        rememberSettingBoolean(TILE_BG_GRADIENT_NOTIFICATIONS, SettingsType.SECURE, false)
    Spacer(modifier = Modifier.height(16.dp))
    PreferenceGroup(title = stringResource(R.string.modular_qs_tile_bg_title)) {
        item {
            SwitchPreference(
                title = stringResource(R.string.modular_qs_tile_bg_enabled),
                summary = stringResource(R.string.modular_qs_tile_bg_enabled_summary),
                checked = tileGradient,
                onCheckedChange = { secure.putInt(TILE_BG_GRADIENT, if (it) 1 else 0) },
            )
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.modular_qs_tile_bg_notifications),
                summary = stringResource(R.string.modular_qs_tile_bg_notifications_summary),
                checked = tileGradientNotifications,
                onCheckedChange = {
                    secure.putInt(TILE_BG_GRADIENT_NOTIFICATIONS, if (it) 1 else 0)
                },
            )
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
    val savedStackStyle by rememberSettingInt(LS_STACK_STYLE, SettingsType.SECURE, LS_STACK_STYLE_IOS)
    // SystemUI reads unknown values as iOS too.
    val stackStyle =
        if (savedStackStyle in LS_STACK_STYLE_DECK..LS_STACK_STYLE_IOS) savedStackStyle
        else LS_STACK_STYLE_IOS
    val compact by rememberSettingBoolean(LS_COMPACT, SettingsType.SECURE, true)
    val moto by rememberSettingBoolean(LS_MOTO_COMPACT, SettingsType.SECURE, false)

    PreferenceGroup(title = stringResource(R.string.ax_extras_ls_category)) {
        item {
            SwitchPreference(
                title = stringResource(R.string.lock_screen_moto_compact_notifications_title),
                summary =
                    stringResource(
                        if (compact) R.string.lock_screen_moto_compact_notifications_summary
                        else R.string.lock_screen_moto_compact_notifications_disabled_summary
                    ),
                checked = moto,
                enabled = compact,
                onCheckedChange = { secure.putInt(LS_MOTO_COMPACT, if (it) 1 else 0) },
            )
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.ax_extras_ls_stacked),
                summary = stringResource(R.string.ax_extras_ls_stacked_summary),
                checked = stacked,
                onCheckedChange = { secure.putInt(LS_STACKED, if (it) 1 else 0) },
            )
        }
        item {
            ListPreference(
                title = stringResource(R.string.ax_ls_stack_style_title),
                options =
                    listOf(
                        LS_STACK_STYLE_IOS.toString() to stringResource(R.string.ax_ls_stack_style_ios),
                        LS_STACK_STYLE_DECK.toString() to stringResource(R.string.ax_ls_stack_style_deck),
                        LS_STACK_STYLE_FAN.toString() to stringResource(R.string.ax_ls_stack_style_fan),
                        LS_STACK_STYLE_PILE.toString() to stringResource(R.string.ax_ls_stack_style_pile),
                        LS_STACK_STYLE_LUNARIS.toString() to
                            stringResource(R.string.ax_ls_stack_style_lunaris),
                    ),
                value = stackStyle.toString(),
                onValueChange = { secure.putInt(LS_STACK_STYLE, it.toInt()) },
                enabled = stacked,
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

    // Lunaris lock screen page, "Shortcuts": KeyguardQuickAffordancesCombinedViewModel reads the
    // string "1" as single tap, "2" as swipe and anything else as touch & hold.
    val gesture by rememberSettingString(LS_SHORTCUT_GESTURE, SettingsType.SECURE, "0")
    Spacer(modifier = Modifier.height(16.dp))
    PreferenceGroup(title = stringResource(R.string.ax_extras_ls_shortcuts_category)) {
        item {
            ListPreference(
                title = stringResource(R.string.keyguard_affordance_gesture_title),
                options =
                    listOf(
                        "0" to stringResource(R.string.keyguard_affordance_gesture_hold),
                        "1" to stringResource(R.string.keyguard_affordance_gesture_single_tap),
                        "2" to stringResource(R.string.keyguard_affordance_gesture_swipe),
                    ),
                value = if (gesture == "1" || gesture == "2") gesture else "0",
                onValueChange = { secure.putString(LS_SHORTCUT_GESTURE, it) },
            )
        }
    }
}

@Composable
private fun BlurRimPage() {
    val global = rememberSettingsFlow(SettingsType.GLOBAL)
    val enabled by rememberSettingBoolean(BLUR_RIM_ENABLED, SettingsType.GLOBAL, false)
    val savedStyle by rememberSettingInt(BLUR_RIM_STYLE, SettingsType.GLOBAL, BLUR_RIM_STYLE_CLASSIC)
    // AxBlurRimController clamps the style the same way.
    val style = savedStyle.coerceIn(BLUR_RIM_STYLE_CLASSIC, BLUR_RIM_STYLE_LIQUID)

    BlurTintAndRadius()

    Spacer(modifier = Modifier.height(16.dp))

    PreferenceGroup(title = stringResource(R.string.system_blur_rim_category)) {
        item {
            SwitchPreference(
                title = stringResource(R.string.system_blur_rim_title),
                summary = stringResource(R.string.system_blur_rim_summary),
                checked = enabled,
                onCheckedChange = { global.putInt(BLUR_RIM_ENABLED, if (it) 1 else 0) },
            )
        }
        item {
            ListPreference(
                title = stringResource(R.string.system_blur_rim_style_title),
                options =
                    listOf(
                        BLUR_RIM_STYLE_CLASSIC.toString() to
                            stringResource(R.string.system_blur_rim_style_classic),
                        BLUR_RIM_STYLE_DIRECTIONAL.toString() to
                            stringResource(R.string.system_blur_rim_style_directional),
                        BLUR_RIM_STYLE_LIQUID.toString() to
                            stringResource(R.string.system_blur_rim_style_liquid),
                    ),
                value = style.toString(),
                onValueChange = { global.putInt(BLUR_RIM_STYLE, it.toInt()) },
                enabled = enabled,
            )
        }
        item {
            RimColorPreference(
                BLUR_RIM_COLOR,
                R.string.system_blur_rim_color_title,
                BLUR_RIM_DEFAULT_COLOR,
                SettingsType.GLOBAL,
                enabled,
            )
        }
        BLUR_RIM_COMMON_SLIDERS.forEach { slider ->
            item { key(slider.key) { IntSliderPreference(slider, enabled) } }
        }
        val styleSliders =
            when (style) {
                BLUR_RIM_STYLE_LIQUID -> BLUR_RIM_GLASS_SLIDERS + BLUR_RIM_LIQUID_SLIDERS
                BLUR_RIM_STYLE_DIRECTIONAL -> BLUR_RIM_GLASS_SLIDERS
                else -> BLUR_RIM_CLASSIC_SLIDERS
            }
        styleSliders.forEach { slider ->
            item { key(slider.key) { IntSliderPreference(slider, enabled) } }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    BlurWindows()
}

@Composable
private fun BlurTintAndRadius() {
    val global = rememberSettingsFlow(SettingsType.GLOBAL)
    val tint by rememberSettingBoolean(BLUR_TINT_ENABLED, SettingsType.GLOBAL, false)
    val savedMode by rememberSettingInt(BLUR_TINT_MODE, SettingsType.GLOBAL, BLUR_TINT_ACCENT)
    val mode = savedMode.coerceIn(BLUR_TINT_ACCENT, BLUR_TINT_CUSTOM)
    val radius by rememberSettingBoolean(BLUR_RADIUS_ENABLED, SettingsType.GLOBAL, false)

    PreferenceGroup(title = stringResource(R.string.system_blur_tint_category)) {
        item {
            SwitchPreference(
                title = stringResource(R.string.system_blur_tint_title),
                summary = stringResource(R.string.system_blur_tint_summary),
                checked = tint,
                onCheckedChange = { global.putInt(BLUR_TINT_ENABLED, if (it) 1 else 0) },
            )
        }
        item {
            ListPreference(
                title = stringResource(R.string.system_blur_tint_mode_title),
                options =
                    listOf(
                        BLUR_TINT_ACCENT.toString() to
                            stringResource(R.string.system_blur_tint_accent),
                        BLUR_TINT_SECONDARY.toString() to
                            stringResource(R.string.system_blur_tint_secondary),
                        BLUR_TINT_CUSTOM.toString() to
                            stringResource(R.string.system_blur_tint_custom),
                    ),
                value = mode.toString(),
                onValueChange = { global.putInt(BLUR_TINT_MODE, it.toInt()) },
                enabled = tint,
            )
        }
        if (mode == BLUR_TINT_CUSTOM) {
            item {
                RimColorPreference(
                    BLUR_TINT_COLOR,
                    R.string.system_blur_tint_color_title,
                    BLUR_TINT_DEFAULT_COLOR,
                    SettingsType.GLOBAL,
                    tint,
                )
            }
        }
        BLUR_TINT_SLIDERS.forEach { slider ->
            item { key(slider.key) { IntSliderPreference(slider, tint) } }
        }
    }

    Spacer(modifier = Modifier.height(16.dp))
    PreferenceGroup(title = stringResource(R.string.system_blur_radius_category)) {
        item {
            SwitchPreference(
                title = stringResource(R.string.system_blur_radius_enabled_title),
                summary = stringResource(R.string.system_blur_radius_enabled_summary),
                checked = radius,
                onCheckedChange = { global.putInt(BLUR_RADIUS_ENABLED, if (it) 1 else 0) },
            )
        }
        item { key(BLUR_RADIUS_SLIDER.key) { IntSliderPreference(BLUR_RADIUS_SLIDER, radius) } }
    }
}

@Composable
private fun BlurWindows() {
    val system = rememberSettingsFlow(SettingsType.SYSTEM)
    val dialogs by rememberSettingBoolean(DIALOG_BLUR, SettingsType.SYSTEM, true)
    val toasts by rememberSettingBoolean(TOAST_BLUR, SettingsType.SYSTEM, true)

    PreferenceGroup(title = stringResource(R.string.system_blur_windows_category)) {
        item {
            SwitchPreference(
                title = stringResource(R.string.dialog_blur_title),
                summary = stringResource(R.string.dialog_blur_summary),
                checked = dialogs,
                onCheckedChange = { system.putInt(DIALOG_BLUR, if (it) 1 else 0) },
            )
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.toast_blur_title),
                summary = stringResource(R.string.toast_blur_summary),
                checked = toasts,
                onCheckedChange = { system.putInt(TOAST_BLUR, if (it) 1 else 0) },
            )
        }
    }
}

@Composable
private fun AnimationsPage() {
    val system = rememberSettingsFlow(SettingsType.SYSTEM)
    // DialogTransitionAnimator, SystemUIToast and WindowManagerService read 1 when unset.
    val bounce by rememberSettingBoolean(DIALOG_BOUNCE, SettingsType.SYSTEM, true)

    PreferenceGroup(title = stringResource(R.string.ax_extras_anim_title)) {
        item {
            SwitchPreference(
                title = stringResource(R.string.dialog_bounce_animation_title),
                summary = stringResource(R.string.dialog_bounce_animation_summary),
                checked = bounce,
                onCheckedChange = { system.putInt(DIALOG_BOUNCE, if (it) 1 else 0) },
            )
        }
    }
}

@Composable
private fun ButtonsPage() {
    val secure = rememberSettingsFlow(SettingsType.SECURE)
    val enabled by rememberSettingBoolean(BEZEL_ENABLED, SettingsType.SECURE, false)
    val powerOnLeft by rememberSettingBoolean(BEZEL_POWER_ON_LEFT, SettingsType.SECURE, false)

    PreferenceGroup(title = stringResource(R.string.button_bezel_category)) {
        item {
            SwitchPreference(
                title = stringResource(R.string.button_bezel_title),
                summary = stringResource(R.string.button_bezel_summary),
                checked = enabled,
                onCheckedChange = { secure.putInt(BEZEL_ENABLED, if (it) 1 else 0) },
            )
        }
        item {
            SwitchPreference(
                title = stringResource(R.string.power_bezel_on_left_title),
                checked = powerOnLeft,
                onCheckedChange = { secure.putInt(BEZEL_POWER_ON_LEFT, if (it) 1 else 0) },
                enabled = enabled,
            )
        }
        BEZEL_SLIDERS.forEach { slider ->
            item { key(slider.key) { IntSliderPreference(slider, enabled) } }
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
private fun IntSliderPreference(slider: IntSlider, enabled: Boolean = true) {
    val settings = rememberSettingsFlow(slider.type)
    // As a number with a point too: some of these keys are read as a float.
    val savedValue by rememberSettingFloat(slider.key, slider.type, slider.default.toFloat())
    val saved = savedValue.roundToInt()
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
        enabled = enabled,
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
        ValueFormat.DARKNESS ->
            if (value < 0) stringResource(R.string.ax_extras_shade_default)
            else stringResource(R.string.ax_extras_value_percent, value)
        ValueFormat.PX -> stringResource(R.string.ax_extras_value_px, value)
        ValueFormat.DP -> stringResource(R.string.ax_extras_value_dp, value)
        ValueFormat.RADIUS ->
            if (value < 0) stringResource(R.string.ax_extras_rim_match_surface)
            else stringResource(R.string.ax_extras_value_dp, value)
    }
