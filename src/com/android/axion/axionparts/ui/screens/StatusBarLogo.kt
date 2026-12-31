/*
 * Copyright (C) 2024-2026 Lunaris AOSP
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

import android.content.Context
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.util.Log
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.compose.dialog.AxAlertDialog
import com.android.axion.compose.preferences.ClickablePreference
import com.android.axion.compose.preferences.ListPreference
import com.android.axion.compose.preferences.PreferenceGroup
import com.android.axion.compose.preferences.SettingsType
import com.android.axion.compose.preferences.SystemSettingSwitch
import com.android.axion.compose.preferences.rememberSettingBoolean
import com.android.axion.compose.preferences.rememberSettingInt
import com.android.axion.compose.preferences.rememberSettingsFlow
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/*
 * Status bar logo ported from Lunaris Singularity. Keys, values and the order of the styles are the
 * ones LogoImage in SystemUI reads from Settings.System.
 */
private const val TAG = "StatusBarLogo"
private const val KEY_LOGO = "status_bar_logo"
private const val KEY_POSITION = "status_bar_logo_position"
private const val KEY_STYLE = "status_bar_logo_style"
private const val KEY_COLOR = "status_bar_logo_color"
private const val KEY_CUSTOM_COLOR = "status_bar_logo_color_picker"
private const val KEY_CUSTOM_IMAGE = "status_bar_logo_custom_image_uri"

private const val STYLE_CUSTOM_IMAGE = 33
private const val COLOR_CUSTOM = 2
private const val CUSTOM_COLOR_DEFAULT = 0xff1a73e8.toInt()

private const val IMAGE_DIR = "/sdcard/Axion/statusbar_logo"
private const val IMAGE_PREFIX = "STATUSBAR_LOGO_IMAGE"
private const val IMAGE_SIZE = 64

private class LogoStyle(val title: Int, val icon: Int?)

private val LOGO_STYLES =
    listOf(
        LogoStyle(R.string.status_bar_logo_style_android, R.drawable.ic_android_logo),
        LogoStyle(R.string.status_bar_logo_style_adidas, R.drawable.ic_adidas),
        LogoStyle(R.string.status_bar_logo_style_alien, R.drawable.ic_alien),
        LogoStyle(R.string.status_bar_logo_style_apple, R.drawable.ic_apple_logo),
        LogoStyle(R.string.status_bar_logo_style_avengers, R.drawable.ic_avengers),
        LogoStyle(R.string.status_bar_logo_style_batman, R.drawable.ic_batman),
        LogoStyle(R.string.status_bar_logo_style_batman_tdk, R.drawable.ic_batman_tdk),
        LogoStyle(R.string.status_bar_logo_style_beats, R.drawable.ic_beats),
        LogoStyle(R.string.status_bar_logo_style_biohazard, R.drawable.ic_biohazard),
        LogoStyle(R.string.status_bar_logo_style_blackberry, R.drawable.ic_blackberry),
        LogoStyle(R.string.status_bar_logo_style_cannabis, R.drawable.ic_cannabis),
        LogoStyle(R.string.status_bar_logo_style_emoticon_cool, R.drawable.ic_emoticon_cool),
        LogoStyle(R.string.status_bar_logo_style_emoticon_devil, R.drawable.ic_emoticon_devil),
        LogoStyle(R.string.status_bar_logo_style_fire, R.drawable.ic_fire),
        LogoStyle(R.string.status_bar_logo_style_heart, R.drawable.ic_heart),
        LogoStyle(R.string.status_bar_logo_style_nike, R.drawable.ic_nike),
        LogoStyle(R.string.status_bar_logo_style_pacman, R.drawable.ic_pac_man),
        LogoStyle(R.string.status_bar_logo_style_puma, R.drawable.ic_puma),
        LogoStyle(R.string.status_bar_logo_style_rog, R.drawable.ic_rog),
        LogoStyle(R.string.status_bar_logo_style_spiderman, R.drawable.ic_spiderman),
        LogoStyle(R.string.status_bar_logo_style_superman, R.drawable.ic_superman),
        LogoStyle(R.string.status_bar_logo_style_windows, R.drawable.ic_windows),
        LogoStyle(R.string.status_bar_logo_style_xbox, R.drawable.ic_xbox),
        LogoStyle(R.string.status_bar_logo_style_ghost, R.drawable.ic_ghost),
        LogoStyle(R.string.status_bar_logo_style_ninja, R.drawable.ic_ninja),
        LogoStyle(R.string.status_bar_logo_style_robot, R.drawable.ic_robot),
        LogoStyle(R.string.status_bar_logo_style_ironman, R.drawable.ic_ironman),
        LogoStyle(R.string.status_bar_logo_style_captain_america, R.drawable.ic_captain_america),
        LogoStyle(R.string.status_bar_logo_style_flash, R.drawable.ic_flash),
        LogoStyle(R.string.status_bar_logo_style_tux, R.drawable.ic_tux_logo),
        LogoStyle(R.string.status_bar_logo_style_ubuntu, R.drawable.ic_ubuntu_logo),
        LogoStyle(R.string.status_bar_logo_style_mint, R.drawable.ic_mint_logo),
        LogoStyle(R.string.status_bar_logo_style_amogus, R.drawable.ic_amogus),
        LogoStyle(R.string.status_bar_logo_style_custom_image, null),
    )

@Composable
fun StatusBarLogoPreferences() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val systemFlow = rememberSettingsFlow(SettingsType.SYSTEM)
    val enabled by rememberSettingBoolean(KEY_LOGO, SettingsType.SYSTEM, false)
    val position by rememberSettingInt(KEY_POSITION, SettingsType.SYSTEM, 0)
    val style by rememberSettingInt(KEY_STYLE, SettingsType.SYSTEM, 0)
    val color by rememberSettingInt(KEY_COLOR, SettingsType.SYSTEM, 0)
    val customColor by
        rememberSettingInt(KEY_CUSTOM_COLOR, SettingsType.SYSTEM, CUSTOM_COLOR_DEFAULT)
    var showStyles by remember { mutableStateOf(false) }
    var showColors by remember { mutableStateOf(false) }

    val imagePicker =
        rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
            if (uri != null) {
                scope.launch {
                    val path = withContext(Dispatchers.IO) { saveLogoImage(context, uri) }
                    if (path != null) {
                        systemFlow.putString(KEY_CUSTOM_IMAGE, path)
                    } else {
                        Toast.makeText(
                                context,
                                R.string.status_bar_logo_custom_image_failed,
                                Toast.LENGTH_SHORT,
                            )
                            .show()
                    }
                }
            }
        }

    PreferenceGroup(title = stringResource(R.string.status_bar_logo_title)) {
        item {
            SystemSettingSwitch(
                settingKey = KEY_LOGO,
                title = stringResource(R.string.status_bar_logo_title),
                summary = stringResource(R.string.status_bar_logo_summary),
                defaultValue = false,
            )
        }
    }

    AnimatedVisibility(
        visible = enabled,
        enter = expandVertically() + fadeIn(),
        exit = shrinkVertically() + fadeOut(),
    ) {
        val styleName =
            stringResource((LOGO_STYLES.getOrNull(style) ?: LOGO_STYLES.first()).title)
        val pickImage = style == STYLE_CUSTOM_IMAGE
        val pickColor = color == COLOR_CUSTOM
        Column {
            Spacer(Modifier.height(12.dp))
            PreferenceGroup {
                item {
                    ListPreference(
                        title = stringResource(R.string.status_bar_logo_position_title),
                        options =
                            listOf(
                                "0" to stringResource(R.string.status_bar_logo_position_left),
                                "1" to stringResource(R.string.status_bar_logo_position_right),
                            ),
                        value = position.toString(),
                        onValueChange = { systemFlow.putInt(KEY_POSITION, it.toInt()) },
                    )
                }
                item {
                    ClickablePreference(
                        title = stringResource(R.string.status_bar_logo_style_title),
                        summary = styleName,
                        icon = Icons.Default.Tune,
                        onClick = { showStyles = true },
                    )
                }
                if (pickImage) {
                    item {
                        ClickablePreference(
                            title = stringResource(R.string.status_bar_logo_custom_image_title),
                            summary =
                                stringResource(R.string.status_bar_logo_custom_image_pick_summary),
                            icon = Icons.Default.Tune,
                            onClick = { imagePicker.launch("image/*") },
                        )
                    }
                }
                item {
                    ListPreference(
                        title = stringResource(R.string.status_bar_logo_color_title),
                        options =
                            listOf(
                                "0" to stringResource(R.string.status_bar_logo_color_default),
                                "1" to stringResource(R.string.status_bar_logo_color_accent),
                                "2" to stringResource(R.string.status_bar_logo_color_custom),
                            ),
                        value = color.toString(),
                        onValueChange = { systemFlow.putInt(KEY_COLOR, it.toInt()) },
                    )
                }
                if (pickColor) {
                    item {
                        ClickablePreference(
                            title = stringResource(R.string.status_bar_logo_color_custom),
                            summary = String.format(Locale.US, "#%06X", customColor and 0xffffff),
                            icon = Icons.Default.Tune,
                            onClick = { showColors = true },
                        )
                    }
                }
            }
        }
    }

    if (showStyles) {
        LogoStyleDialog(
            selected = style,
            onSelect = {
                showStyles = false
                systemFlow.putInt(KEY_STYLE, it)
            },
            onDismiss = { showStyles = false },
        )
    }
    if (showColors) {
        LogoColorDialog(
            initial = customColor,
            onSelect = {
                showColors = false
                systemFlow.putInt(KEY_CUSTOM_COLOR, it)
            },
            onDismiss = { showColors = false },
        )
    }
}

@Composable
private fun LogoStyleDialog(selected: Int, onSelect: (Int) -> Unit, onDismiss: () -> Unit) {
    AxAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.status_bar_logo_style_title)) },
        text = {
            LazyColumn(modifier = Modifier.heightIn(max = 480.dp)) {
                itemsIndexed(LOGO_STYLES) { index, style ->
                    val tint =
                        if (index == selected) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier =
                            Modifier.fillMaxWidth()
                                .clickable { onSelect(index) }
                                .padding(vertical = 14.dp),
                    ) {
                        if (style.icon != null) {
                            Icon(
                                painter = painterResource(style.icon),
                                contentDescription = null,
                                tint = tint,
                                modifier = Modifier.size(24.dp),
                            )
                        } else {
                            Spacer(Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(24.dp))
                        Text(text = stringResource(style.title), color = tint)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) }
        },
    )
}

@Composable
private fun LogoColorDialog(initial: Int, onSelect: (Int) -> Unit, onDismiss: () -> Unit) {
    val start = remember { FloatArray(3).also { android.graphics.Color.colorToHSV(initial, it) } }
    var hue by remember { mutableFloatStateOf(start[0]) }
    var saturation by remember { mutableFloatStateOf(start[1]) }
    var brightness by remember { mutableFloatStateOf(start[2]) }
    val argb = android.graphics.Color.HSVToColor(floatArrayOf(hue, saturation, brightness))

    AxAlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.status_bar_logo_color_title)) },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.size(40.dp).background(Color(argb), CircleShape))
                    Spacer(Modifier.width(16.dp))
                    Text(String.format(Locale.US, "#%06X", argb and 0xffffff))
                }
                Spacer(Modifier.height(16.dp))
                Text(stringResource(R.string.status_bar_logo_color_hue))
                Slider(value = hue, onValueChange = { hue = it }, valueRange = 0f..360f)
                Text(stringResource(R.string.status_bar_logo_color_saturation))
                Slider(value = saturation, onValueChange = { saturation = it })
                Text(stringResource(R.string.status_bar_logo_color_brightness))
                Slider(value = brightness, onValueChange = { brightness = it })
            }
        },
        confirmButton = {
            TextButton(onClick = { onSelect(argb) }) { Text(stringResource(android.R.string.ok)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(android.R.string.cancel)) }
        },
    )
}

/** Saves a small copy SystemUI can read. The new name makes SystemUI load it again. */
private fun saveLogoImage(context: Context, uri: Uri): String? =
    try {
        val source = ImageDecoder.createSource(context.contentResolver, uri)
        val bitmap =
            ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                decoder.setTargetSize(IMAGE_SIZE, IMAGE_SIZE)
            }
        val dir = File(IMAGE_DIR)
        if (!dir.exists() && !dir.mkdirs()) throw java.io.IOException("Cannot create $dir")
        val old = dir.listFiles { file -> file.name.startsWith(IMAGE_PREFIX) }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val file = File(dir, "${IMAGE_PREFIX}_$stamp.png")
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        old?.forEach { if (it != file) it.delete() }
        file.absolutePath
    } catch (e: Exception) {
        Log.e(TAG, "Cannot save the logo image", e)
        null
    }
