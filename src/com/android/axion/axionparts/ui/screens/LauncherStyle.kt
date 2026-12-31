/*
 * Copyright (C) 2026 AxionOS
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.axion.axionparts.ui.screens

import android.content.Context
import android.content.pm.ApplicationInfo
import android.os.PowerManager
import android.os.SystemProperties
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.compose.dialog.AxAlertDialog
import com.android.axion.compose.preferences.BasePreference
import com.android.axion.compose.preferences.ListPreference
import com.android.axion.compose.preferences.PreferenceGroup
import java.io.File

// Same property, values and folder as LauncherChoice in the framework, which reads it at boot.
private const val LAUNCHER_PROPERTY = "persist.sys.ax_launcher"
private const val LAUNCHER_AXION = "axion"
private const val LAUNCHER_LUNARIS = "lunaris"
private const val LUNARIS_APK = "/system_ext/priv-app/LauncherLunaris/LauncherLunaris.apk"
private const val LAUNCHER_PACKAGE = "com.android.launcher3"

/** The choice between the two launchers of the ROM. Shows nothing when there is only one. */
@Composable
internal fun LauncherStyleSection() {
    val context = LocalContext.current
    if (!remember { File(LUNARIS_APK).exists() }) return
    val launcher = remember { launcherInfo(context) }
    // An installed update of the launcher is loaded in place of either launcher of the ROM.
    val isUpdated =
        launcher != null && launcher.flags and ApplicationInfo.FLAG_UPDATED_SYSTEM_APP != 0
    val running =
        if (launcher?.sourceDir == LUNARIS_APK) LAUNCHER_LUNARIS else LAUNCHER_AXION
    var chosen by remember {
        mutableStateOf(
            if (SystemProperties.get(LAUNCHER_PROPERTY) == LAUNCHER_LUNARIS) LAUNCHER_LUNARIS
            else LAUNCHER_AXION
        )
    }
    var showRestartDialog by remember { mutableStateOf(false) }

    Spacer(modifier = Modifier.height(16.dp))
    PreferenceGroup(title = stringResource(R.string.launcher_style_category)) {
        item {
            if (isUpdated) {
                BasePreference(
                    title = stringResource(R.string.launcher_style_title),
                    summary = stringResource(R.string.launcher_style_updated),
                )
            } else {
                ListPreference(
                    title = stringResource(R.string.launcher_style_title),
                    summary =
                        stringResource(
                            if (chosen == running) R.string.launcher_style_summary
                            else R.string.launcher_style_pending
                        ),
                    options =
                        listOf(
                            LAUNCHER_AXION to stringResource(R.string.launcher_style_axion),
                            LAUNCHER_LUNARIS to stringResource(R.string.launcher_style_lunaris),
                        ),
                    value = chosen,
                    onValueChange = { value ->
                        if (value != chosen) {
                            SystemProperties.set(LAUNCHER_PROPERTY, value)
                            chosen = value
                            showRestartDialog = value != running
                        }
                    },
                )
            }
        }
    }

    if (showRestartDialog) {
        AxAlertDialog(
            onDismissRequest = { showRestartDialog = false },
            title = { Text(stringResource(R.string.ram_plus_restart_title)) },
            text = { Text(stringResource(R.string.launcher_style_restart_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRestartDialog = false
                        context.getSystemService(PowerManager::class.java)?.reboot(null)
                    }
                ) {
                    Text(stringResource(R.string.ram_plus_restart_now))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRestartDialog = false }) {
                    Text(stringResource(R.string.ram_plus_restart_later))
                }
            },
        )
    }
}

private fun launcherInfo(context: Context): ApplicationInfo? =
    runCatching { context.packageManager.getApplicationInfo(LAUNCHER_PACKAGE, 0) }.getOrNull()
