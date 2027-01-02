/*
 * Copyright (C) 2025 AxionOS Project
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

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.axionparts.device.PersonalizeSlot
import com.android.axion.axionparts.ui.components.CardRow
import com.android.axion.axionparts.ui.components.FeatureArt
import com.android.axion.axionparts.ui.components.PictureCard
import com.android.axion.axionparts.ui.components.SubPages
import com.android.axion.axionparts.ui.components.WidePictureCard
import com.android.axion.compose.preferences.SettingsType
import com.android.axion.compose.preferences.rememberSettingBoolean
import com.android.axion.compose.preferences.rememberSettingsFlow
import com.android.axion.compose.scaffold.AxionScaffold

@Composable
fun SoundFeaturesScreen(onBackClick: () -> Unit) {
    var volumePanel by rememberSaveable { mutableStateOf(false) }
    val handleBack: () -> Unit = {
        if (volumePanel) {
            volumePanel = false
        } else {
            onBackClick()
        }
    }

    BackHandler(enabled = volumePanel, onBack = handleBack)

    AxionScaffold(
        title =
            stringResource(if (volumePanel) R.string.volume_panel_category else R.string.sound),
        onBackClick = handleBack,
    ) { innerPadding ->
        SubPages(page = volumePanel, isForward = { _, to -> to }, label = "soundPages") { panel ->
            if (panel) {
                VolumePanelContent(modifier = Modifier.padding(innerPadding))
            } else {
                SoundMainContent(
                    modifier = Modifier.padding(innerPadding),
                    onNavigateToVolumePanel = { volumePanel = true },
                )
            }
        }
    }
}

@Composable
private fun SoundMainContent(modifier: Modifier = Modifier, onNavigateToVolumePanel: () -> Unit) {
    val context = LocalContext.current
    val defaultMultiAudio = remember {
        context.resources.getBoolean(
            com.android.internal.R.bool.config_multi_audio_focus_enabled_default
        )
    }
    val flow = rememberSettingsFlow(SettingsType.SYSTEM)
    val appVolumeEnabled by rememberSettingBoolean("show_app_volume", SettingsType.SYSTEM)
    val multiAudioEnabled by
        rememberSettingBoolean(
            "multi_audio_focus_enabled",
            SettingsType.SYSTEM,
            default = defaultMultiAudio,
        )

    Column(
        modifier =
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))
        CardRow {
            PictureCard(
                title = stringResource(R.string.per_app_volume),
                subtitle = stringResource(R.string.per_app_volume_summary),
                art = FeatureArt.APP_VOLUME,
                checked = appVolumeEnabled,
                onClick = { flow.putInt("show_app_volume", if (appVolumeEnabled) 0 else 1) },
                modifier = Modifier.weight(1f),
            )
            PictureCard(
                title = stringResource(R.string.multi_audio_focus),
                subtitle = stringResource(R.string.multi_audio_focus_summary),
                art = FeatureArt.MULTI_AUDIO,
                checked = multiAudioEnabled,
                onClick = {
                    flow.putInt("multi_audio_focus_enabled", if (multiAudioEnabled) 0 else 1)
                },
                modifier = Modifier.weight(1f),
            )
        }
        Spacer(modifier = Modifier.height(12.dp))
        WidePictureCard(
            title = stringResource(R.string.volume_panel_category),
            subtitle = stringResource(R.string.volume_panel_card_summary),
            art = FeatureArt.VOLUME_PANEL,
            onClick = onNavigateToVolumePanel,
        )

        MaintainerPartsSection(slot = PersonalizeSlot.SOUND)

        Spacer(modifier = Modifier.height(32.dp))
    }
}
