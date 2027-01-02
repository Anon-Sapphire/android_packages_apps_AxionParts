/*
 * Copyright (C) 2027 AxionOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.axion.axionparts.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.axionparts.ui.components.ChoicePreference
import com.android.axion.axionparts.ui.components.WallpaperPreview
import com.android.axion.axionparts.ui.components.drawCovering
import com.android.axion.axionparts.ui.components.drawGlass
import com.android.axion.axionparts.ui.components.drawLabel
import com.android.axion.compose.preferences.PreferenceGroup
import com.android.axion.compose.preferences.SecureSettingSlider
import com.android.axion.compose.preferences.SecureSettingSwitch
import com.android.axion.compose.preferences.SettingsType
import com.android.axion.compose.preferences.rememberSettingBoolean
import com.android.axion.compose.preferences.rememberSettingInt
import com.android.axion.compose.preferences.rememberSettingString
import com.android.axion.compose.preferences.rememberSettingsFlow

// The keys SystemUI reads. Their names are older than the name of the feature.
private const val KEY_ENABLED = "ax_ios26_bouncer"
private const val KEY_GLASS = "ax_ios26_bouncer_glass"
private const val KEY_SIZE = "ax_ios26_bouncer_key_size"
private const val KEY_DIM = "ax_ios26_bouncer_dim"
private const val KEY_SCRAMBLE = "ax_ios26_bouncer_scramble"

private const val GLASS_CLEAR = "0"
private const val GLASS_LIGHT = "1"
private const val GLASS_DARK = "2"

private const val MIN_KEY_SIZE = 70
private const val MAX_KEY_SIZE = 96
private const val DEFAULT_KEY_SIZE = 93
private const val MAX_DIM = 60
private const val DEFAULT_DIM = 36

/** Dp in the preview for one dp of a key on the lock screen. */
private const val PREVIEW_SCALE = 0.58f

private val DIGITS = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
private val SCRAMBLED_DIGITS = listOf("7", "0", "4", "2", "9", "5", "8", "1", "6", "3")

/** Liquid glass for the PIN, password and pattern screens. */
@Composable
internal fun GlassPasscodeContent(modifier: Modifier = Modifier) {
    val secure = rememberSettingsFlow(SettingsType.SECURE)
    val enabled by rememberSettingBoolean(KEY_ENABLED, SettingsType.SECURE, false)
    val savedGlass by rememberSettingString(KEY_GLASS, SettingsType.SECURE, GLASS_CLEAR)
    val glass =
        if (savedGlass == GLASS_LIGHT || savedGlass == GLASS_DARK) savedGlass else GLASS_CLEAR

    Column(
        modifier =
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        PasscodePreview(enabled, glass)
        Spacer(modifier = Modifier.height(12.dp))

        PreferenceGroup {
            item {
                SecureSettingSwitch(
                    settingKey = KEY_ENABLED,
                    title = stringResource(R.string.ax_ios26_bouncer_use),
                    defaultValue = false,
                )
            }
            item {
                ChoicePreference(
                    title = stringResource(R.string.ax_ios26_bouncer_glass_title),
                    options =
                        listOf(
                            GLASS_CLEAR to stringResource(R.string.ax_ios26_bouncer_glass_clear),
                            GLASS_LIGHT to stringResource(R.string.ax_ios26_bouncer_glass_light),
                            GLASS_DARK to stringResource(R.string.ax_ios26_bouncer_glass_dark),
                        ),
                    value = glass,
                    onValueChange = { secure.putString(KEY_GLASS, it) },
                    enabled = enabled,
                )
            }
            item {
                SecureSettingSlider(
                    settingKey = KEY_SIZE,
                    title = stringResource(R.string.ax_ios26_bouncer_key_size_title),
                    summary = "",
                    min = MIN_KEY_SIZE,
                    max = MAX_KEY_SIZE,
                    defaultValue = DEFAULT_KEY_SIZE,
                    unit = "dp",
                    enabled = enabled,
                )
            }
            item {
                SecureSettingSlider(
                    settingKey = KEY_DIM,
                    title = stringResource(R.string.ax_ios26_bouncer_dim_title),
                    summary = "",
                    min = 0,
                    max = MAX_DIM,
                    defaultValue = DEFAULT_DIM,
                    unit = "%",
                    enabled = enabled,
                )
            }
            item {
                SecureSettingSwitch(
                    settingKey = KEY_SCRAMBLE,
                    title = stringResource(R.string.ax_ios26_bouncer_scramble_title),
                    summary = stringResource(R.string.ax_ios26_bouncer_scramble_summary),
                    defaultValue = false,
                )
            }
        }
        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun PasscodePreview(enabled: Boolean, glass: String) {
    val keySize by rememberSettingInt(KEY_SIZE, SettingsType.SECURE, DEFAULT_KEY_SIZE)
    val dim by rememberSettingInt(KEY_DIM, SettingsType.SECURE, DEFAULT_DIM)
    val scramble by rememberSettingBoolean(KEY_SCRAMBLE, SettingsType.SECURE, false)
    val title = stringResource(R.string.ax_ios26_bouncer_preview_title)
    val measurer = rememberTextMeasurer(cacheSize = 16)
    val tint =
        when {
            !enabled -> Color.Black.copy(alpha = .3f)
            glass == GLASS_LIGHT -> Color.White.copy(alpha = .42f)
            glass == GLASS_DARK -> Color.Black.copy(alpha = .42f)
            else -> Color.White.copy(alpha = .16f)
        }
    val rim = Color.White.copy(alpha = if (enabled) .5f else 0f)
    val digits = if (scramble) SCRAMBLED_DIGITS else DIGITS

    WallpaperPreview(height = 318.dp) { pictures ->
        if (pictures != null) drawCovering(pictures.blurred)
        val darkness = (if (enabled) dim else DEFAULT_DIM).coerceIn(0, MAX_DIM) / 100f
        drawRect(Color.Black, alpha = darkness)

        val middle = size.width / 2
        drawLabel(measurer, title, Offset(middle, 24.dp.toPx()), 14f)
        for (i in 0..3) {
            val dot = Offset(middle + ((i - 1.5f) * 21).dp.toPx(), 49.dp.toPx())
            if (i < 2) drawCircle(Color.White, 5.dp.toPx(), dot)
            else drawCircle(Color.White, 4.5.dp.toPx(), dot, style = Stroke(1.3.dp.toPx()))
        }

        val key = (keySize.coerceIn(MIN_KEY_SIZE, MAX_KEY_SIZE) * PREVIEW_SCALE).dp.toPx()
        digits.forEachIndexed { i, digit ->
            val column = if (i == 9) 1 else i % 3
            val center =
                Offset(middle + ((column - 1) * 76).dp.toPx(), (96 + i / 3 * 63).dp.toPx())
            drawGlass(
                // The wallpaper is blurred already, so the keys only need their colour and edge.
                pictures = null,
                topLeft = center - Offset(key / 2, key / 2),
                size = Size(key, key),
                radius = key / 2,
                tint = tint,
                rim = rim,
            )
            drawLabel(measurer, digit, center, 22f)
        }
    }
}
