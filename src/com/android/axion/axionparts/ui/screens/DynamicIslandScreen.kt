/*
 * Copyright (C) 2025-2026 AxionOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.axion.axionparts.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.compose.preferences.ListPreference
import com.android.axion.compose.preferences.PreferenceGroup
import com.android.axion.compose.preferences.SettingsType
import com.android.axion.compose.preferences.SwitchPreference
import com.android.axion.compose.preferences.SystemSettingSlider
import com.android.axion.compose.preferences.SystemSettingSwitch
import com.android.axion.compose.preferences.rememberSettingBoolean
import com.android.axion.compose.preferences.rememberSettingInt
import com.android.axion.compose.preferences.rememberSettingString
import com.android.axion.compose.preferences.rememberSettingsFlow
import org.json.JSONObject

/*
 * Settings for the Dynamic Island ported from Lunaris. All keys live in Settings.System and the
 * defaults below match the defaults SystemUI uses when a key is unset (Lunaris defaults).
 */
private const val KEY_ISLAND_ENABLED = "status_bar_show_dynamic_island"
private const val KEY_PREFIX = "status_bar_dynamic_island_"
private const val KEY_LUNARIS_BAR_JSON = "status_bar_lunaris_bar"
private const val KEY_LIQUID_ENABLED = "heads_up_liquid_island"
private const val KEY_LIQUID_STYLE = "heads_up_liquid_island_style"
private const val KEY_LIQUID_TIMEOUT = "heads_up_liquid_island_timeout"
private const val KEY_LIQUID_HIDE_GAMING = "heads_up_liquid_island_hide_gaming"

private data class IslandToggle(val key: String, val title: Int, val summary: Int, val default: Boolean)

private val GENERAL_TOGGLES = listOf(
    IslandToggle("lockscreen", R.string.dynamic_island_lockscreen, R.string.dynamic_island_lockscreen_summary, false),
    IslandToggle("hide_notification_content_on_lockscreen", R.string.dynamic_island_hide_lockscreen_content, R.string.dynamic_island_hide_lockscreen_content_summary, true),
    IslandToggle("disable_in_landscape", R.string.dynamic_island_disable_landscape, R.string.dynamic_island_disable_landscape_summary, false),
    IslandToggle("alternative_animation", R.string.dynamic_island_alt_animation, R.string.dynamic_island_alt_animation_summary, true),
    IslandToggle("alternative_media", R.string.dynamic_island_alt_media, R.string.dynamic_island_alt_media_summary, true),
    IslandToggle("alternative_flashlight", R.string.dynamic_island_alt_flashlight, R.string.dynamic_island_alt_flashlight_summary, true),
)

private val EVENT_TOGGLES = listOf(
    IslandToggle("battery", R.string.dynamic_island_event_battery, R.string.dynamic_island_event_battery_summary, false),
    IslandToggle("unlock", R.string.dynamic_island_event_unlock, R.string.dynamic_island_event_unlock_summary, false),
    IslandToggle("bluetooth", R.string.dynamic_island_event_bluetooth, R.string.dynamic_island_event_bluetooth_summary, false),
    IslandToggle("calls", R.string.dynamic_island_event_calls, R.string.dynamic_island_event_calls_summary, false),
    IslandToggle("notifications", R.string.dynamic_island_event_notifications, R.string.dynamic_island_event_notifications_summary, false),
    IslandToggle("ongoing_activities", R.string.dynamic_island_event_ongoing, R.string.dynamic_island_event_ongoing_summary, false),
    IslandToggle("hotspot", R.string.dynamic_island_event_hotspot, R.string.dynamic_island_event_hotspot_summary, false),
    IslandToggle("vpn", R.string.dynamic_island_event_vpn, R.string.dynamic_island_event_vpn_summary, false),
    IslandToggle("ringer", R.string.dynamic_island_event_ringer, R.string.dynamic_island_event_ringer_summary, false),
    IslandToggle("timer", R.string.dynamic_island_event_timer, R.string.dynamic_island_event_timer_summary, false),
    IslandToggle("audio_recording", R.string.dynamic_island_event_audio_recording, R.string.dynamic_island_event_audio_recording_summary, false),
    IslandToggle("now_playing", R.string.dynamic_island_event_now_playing, R.string.dynamic_island_event_now_playing_summary, false),
    IslandToggle("recent_apps", R.string.dynamic_island_event_recent_apps, R.string.dynamic_island_event_recent_apps_summary, false),
    IslandToggle("weather", R.string.dynamic_island_event_weather, R.string.dynamic_island_event_weather_summary, false),
    IslandToggle("weather_alerts", R.string.dynamic_island_event_weather_alerts, R.string.dynamic_island_event_weather_alerts_summary, false),
    IslandToggle("calendar", R.string.dynamic_island_event_calendar, R.string.dynamic_island_event_calendar_summary, false),
    IslandToggle("steps", R.string.dynamic_island_event_steps, R.string.dynamic_island_event_steps_summary, false),
)

private val POPUP_TOGGLES = listOf(
    IslandToggle("media_controls", R.string.dynamic_island_media_controls, R.string.dynamic_island_media_controls_summary, true),
    IslandToggle("redesigned_media", R.string.dynamic_island_redesigned_media, R.string.dynamic_island_redesigned_media_summary, true),
    IslandToggle("lyrics", R.string.dynamic_island_lyrics, R.string.dynamic_island_lyrics_summary, false),
    IslandToggle("screen_recording", R.string.dynamic_island_screen_recording, R.string.dynamic_island_screen_recording_summary, true),
    IslandToggle("alarms", R.string.dynamic_island_alarms, R.string.dynamic_island_alarms_summary, true),
    IslandToggle("flashlight", R.string.dynamic_island_flashlight, R.string.dynamic_island_flashlight_summary, true),
    IslandToggle("stopwatch", R.string.dynamic_island_stopwatch, R.string.dynamic_island_stopwatch_summary, true),
    IslandToggle("live_scores", R.string.dynamic_island_live_scores, R.string.dynamic_island_live_scores_summary, true),
)

/** Values kept inside the JSON blob in [KEY_LUNARIS_BAR_JSON] (Lunaris "LunarisBar" settings). */
private data class JsonToggle(val key: String, val title: Int, val summary: Int, val default: Boolean)

private val STYLE_TOGGLES = listOf(
    JsonToggle("stacked_compact", R.string.dynamic_island_stacked_compact, R.string.dynamic_island_stacked_compact_summary, false),
    JsonToggle("always_visible", R.string.dynamic_island_always_visible, R.string.dynamic_island_always_visible_summary, false),
    JsonToggle("capsule_blur", R.string.dynamic_island_capsule_blur, R.string.dynamic_island_capsule_blur_summary, false),
    JsonToggle("expanded_depth", R.string.dynamic_island_expanded_depth, R.string.dynamic_island_expanded_depth_summary, true),
    JsonToggle("expanded_swipe_dismiss", R.string.dynamic_island_expanded_swipe_dismiss, R.string.dynamic_island_expanded_swipe_dismiss_summary, false),
    JsonToggle("haptics", R.string.dynamic_island_haptics, R.string.dynamic_island_haptics_summary, true),
    JsonToggle("reduce_motion", R.string.dynamic_island_reduce_motion, R.string.dynamic_island_reduce_motion_summary, false),
)

@Composable
fun DynamicIslandContent(modifier: Modifier = Modifier) {
    val isEnabled by rememberSettingBoolean(KEY_ISLAND_ENABLED, SettingsType.SYSTEM, false)
    val liquidEnabled by rememberSettingBoolean(KEY_LIQUID_ENABLED, SettingsType.SYSTEM, false)
    val systemFlow = rememberSettingsFlow(SettingsType.SYSTEM)
    val islandJson by rememberSettingString(KEY_LUNARIS_BAR_JSON, SettingsType.SYSTEM, "")
    val json = remember(islandJson) {
        try { if (islandJson.isBlank()) JSONObject() else JSONObject(islandJson) }
        catch (_: Exception) { JSONObject() }
    }

    fun putJson(key: String, value: Any) {
        val copy = try { JSONObject(json.toString()) } catch (_: Exception) { JSONObject() }
        copy.put(key, value)
        systemFlow.putString(KEY_LUNARIS_BAR_JSON, copy.toString())
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(8.dp))

        PreferenceGroup {
            item {
                SystemSettingSwitch(
                    settingKey = KEY_ISLAND_ENABLED,
                    title = stringResource(R.string.dynamic_island_enable),
                    summary = stringResource(R.string.dynamic_island_enable_summary),
                    defaultValue = false,
                )
            }
        }

        AnimatedVisibility(
            visible = isEnabled,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut(),
        ) {
            Column {
                Spacer(Modifier.height(20.dp))
                PreferenceGroup(title = stringResource(R.string.dynamic_island_general)) {
                    GENERAL_TOGGLES.forEach { t ->
                        item {
                            SystemSettingSwitch(
                                settingKey = KEY_PREFIX + t.key,
                                title = stringResource(t.title),
                                summary = stringResource(t.summary),
                                defaultValue = t.default,
                            )
                        }
                    }
                    item {
                        SystemSettingSlider(
                            settingKey = KEY_PREFIX + "width_scale",
                            title = stringResource(R.string.dynamic_island_width_scale),
                            summary = stringResource(R.string.dynamic_island_scale_summary),
                            min = 70,
                            max = 140,
                            unit = "%",
                            defaultValue = 100,
                        )
                    }
                    item {
                        SystemSettingSlider(
                            settingKey = KEY_PREFIX + "height_scale",
                            title = stringResource(R.string.dynamic_island_height_scale),
                            summary = stringResource(R.string.dynamic_island_scale_summary),
                            min = 70,
                            max = 140,
                            unit = "%",
                            defaultValue = 100,
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))
                PreferenceGroup(title = stringResource(R.string.dynamic_island_style)) {
                    item {
                        val theme = json.optInt("theme", 0)
                        ListPreference(
                            title = stringResource(R.string.dynamic_island_theme),
                            options = listOf(
                                "0" to stringResource(R.string.dynamic_island_theme_system),
                                "1" to stringResource(R.string.dynamic_island_theme_light),
                                "2" to stringResource(R.string.dynamic_island_theme_dark),
                            ),
                            value = theme.toString(),
                            onValueChange = { putJson("theme", it.toInt()) },
                        )
                    }
                    item {
                        val style = json.optInt("animation_style", 0)
                        ListPreference(
                            title = stringResource(R.string.dynamic_island_animation_style),
                            options = listOf(
                                "0" to stringResource(R.string.dynamic_island_animation_original),
                                "1" to stringResource(R.string.dynamic_island_animation_morph),
                                "2" to stringResource(R.string.dynamic_island_animation_coloros),
                                "3" to stringResource(R.string.dynamic_island_animation_grow),
                            ),
                            value = style.toString(),
                            onValueChange = { putJson("animation_style", it.toInt()) },
                        )
                    }
                    if (json.optInt("animation_style", 0) == 3) {
                        item {
                            ListPreference(
                                title = stringResource(R.string.dynamic_island_morph_media_style),
                                options = listOf(
                                    "0" to stringResource(R.string.dynamic_island_morph_media_standard),
                                    "1" to stringResource(R.string.dynamic_island_morph_media_glow),
                                ),
                                value = json.optInt("morph_media_style", 0).toString(),
                                onValueChange = { putJson("morph_media_style", it.toInt()) },
                            )
                        }
                    }
                    STYLE_TOGGLES.forEach { t ->
                        item {
                            SwitchPreference(
                                title = stringResource(t.title),
                                summary = stringResource(t.summary),
                                checked = json.optBoolean(t.key, t.default),
                                onCheckedChange = { putJson(t.key, it) },
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                PreferenceGroup(title = stringResource(R.string.dynamic_island_events)) {
                    EVENT_TOGGLES.forEach { t ->
                        item {
                            SystemSettingSwitch(
                                settingKey = KEY_PREFIX + t.key,
                                title = stringResource(t.title),
                                summary = stringResource(t.summary),
                                defaultValue = t.default,
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                PreferenceGroup(title = stringResource(R.string.dynamic_island_popups)) {
                    POPUP_TOGGLES.forEach { t ->
                        item {
                            SystemSettingSwitch(
                                settingKey = KEY_PREFIX + t.key,
                                title = stringResource(t.title),
                                summary = stringResource(t.summary),
                                defaultValue = t.default,
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(20.dp))
        PreferenceGroup(title = stringResource(R.string.dynamic_island_liquid)) {
            item {
                SystemSettingSwitch(
                    settingKey = KEY_LIQUID_ENABLED,
                    title = stringResource(R.string.dynamic_island_liquid_enable),
                    summary = stringResource(R.string.dynamic_island_liquid_enable_summary),
                    defaultValue = false,
                )
            }
            item {
                val style by rememberSettingInt(KEY_LIQUID_STYLE, SettingsType.SYSTEM, 0)
                ListPreference(
                    title = stringResource(R.string.dynamic_island_liquid_style),
                    options = listOf(
                        "0" to stringResource(R.string.dynamic_island_liquid_style_blur),
                        "1" to stringResource(R.string.dynamic_island_liquid_style_dark),
                        "2" to stringResource(R.string.dynamic_island_liquid_style_app_icon),
                    ),
                    value = style.toString(),
                    onValueChange = { systemFlow.putInt(KEY_LIQUID_STYLE, it.toInt()) },
                    enabled = liquidEnabled,
                )
            }
            item {
                val timeout by rememberSettingInt(KEY_LIQUID_TIMEOUT, SettingsType.SYSTEM, 0)
                ListPreference(
                    title = stringResource(R.string.dynamic_island_liquid_timeout),
                    options = listOf(
                        "0" to stringResource(R.string.dynamic_island_liquid_timeout_default),
                        "3" to "3 s",
                        "5" to "5 s",
                        "8" to "8 s",
                        "10" to "10 s",
                        "-1" to stringResource(R.string.dynamic_island_liquid_timeout_never),
                    ),
                    value = timeout.toString(),
                    onValueChange = { systemFlow.putInt(KEY_LIQUID_TIMEOUT, it.toInt()) },
                    enabled = liquidEnabled,
                )
            }
            item {
                SystemSettingSwitch(
                    settingKey = KEY_LIQUID_HIDE_GAMING,
                    title = stringResource(R.string.dynamic_island_liquid_hide_gaming),
                    summary = stringResource(R.string.dynamic_island_liquid_hide_gaming_summary),
                    defaultValue = true,
                    enabled = liquidEnabled,
                )
            }
        }

        Spacer(Modifier.height(32.dp))
    }
}
