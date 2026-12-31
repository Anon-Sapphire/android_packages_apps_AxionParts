/*
 * Copyright (C) 2026 kenway214
 * Copyright (C) 2026 AxionOS Project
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

@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.android.axion.axionparts.ui.screens

import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import android.util.Log
import androidx.compose.animation.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.compose.applist.AppEntry
import com.android.axion.compose.applist.AppFilter
import com.android.axion.compose.applist.rememberFilteredAppList
import com.android.axion.compose.dialog.AxAlertDialog
import com.android.axion.compose.preferences.ExpressiveSwitch
import com.android.axion.compose.scaffold.AxionScaffold
import kotlinx.coroutines.*
import org.json.JSONArray
import org.json.JSONObject

private const val TAG = "AdvancedSpoof"

// Read by com.android.internal.util.axion.AdvancedAppSpoofUtils when an app process starts.
private const val ADVANCED_SPOOF_ENABLED_KEY = "advanced_app_spoof_enabled"
private const val ADVANCED_SPOOF_CONFIG_KEY = "advanced_app_spoof_config"

private data class SpoofPreset(val key: String, val label: String)

// Keys must match the GPU_PRESETS / CPU_PRESETS of AdvancedAppSpoofUtils.
private val GPU_PRESETS =
    listOf(
        SpoofPreset("adreno840", "Adreno 840 · Snapdragon 8 Elite Gen 5"),
        SpoofPreset("adreno830", "Adreno 830 · Snapdragon 8 Elite"),
        SpoofPreset("adreno750", "Adreno 750 · Snapdragon 8 Gen 3"),
        SpoofPreset("adreno740", "Adreno 740 · Snapdragon 8 Gen 2"),
        SpoofPreset("adreno730", "Adreno 730 · Snapdragon 8 Gen 1"),
        SpoofPreset("adreno720", "Adreno 720 · Snapdragon 7s Gen 3"),
        SpoofPreset("mali_g925", "Mali-G925 Immortalis · Dimensity 9400"),
        SpoofPreset("mali_g920", "Mali-G920 Immortalis · Dimensity 9400+"),
        SpoofPreset("mali_g720", "Mali-G720 Immortalis · Dimensity 9300"),
        SpoofPreset("mali_g715", "Mali-G715 Immortalis · Dimensity 9200+"),
        SpoofPreset("maleoon920", "Maleoon 920 · Kirin 9020"),
        SpoofPreset("maleoon910", "Maleoon 910 · Kirin 9010"),
        SpoofPreset("apple_a18pro", "Apple A18 Pro GPU"),
    )

private val CPU_PRESETS =
    listOf(
        SpoofPreset("sd8elite", "Snapdragon 8 Elite (SM8750)"),
        SpoofPreset("sd8gen3", "Snapdragon 8 Gen 3 (SM8650)"),
        SpoofPreset("dimensity9400", "Dimensity 9400 (MT6989)"),
        SpoofPreset("kirin9020", "Kirin 9020"),
        SpoofPreset("kirin9030pro", "Kirin 9030 Pro"),
    )

data class AdvancedSpoofApp(
    val packageName: String,
    val appName: String,
    val gpu: String,
    val cpu: String,
)

private fun presetLabel(presets: List<SpoofPreset>, key: String): String? =
    presets.firstOrNull { it.key == key }?.label

@Composable
fun AdvancedSpoofScreen(onBackClick: (() -> Unit)? = null, showTopBar: Boolean = true) {
    if (showTopBar) {
        AxionScaffold(
            title = stringResource(R.string.advanced_spoof_title),
            onBackClick = { onBackClick?.invoke() },
        ) { innerPadding ->
            AdvancedSpoofContent(modifier = Modifier.padding(innerPadding))
        }
    } else {
        AdvancedSpoofContent(modifier = Modifier)
    }
}

@Composable
fun AdvancedSpoofContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var loaded by remember { mutableStateOf(false) }
    var enabled by remember { mutableStateOf(false) }
    var apps by remember { mutableStateOf(listOf<AdvancedSpoofApp>()) }
    var showAddDialog by remember { mutableStateOf(false) }
    var editingApp by remember { mutableStateOf<AdvancedSpoofApp?>(null) }
    var deleteTarget by remember { mutableStateOf<AdvancedSpoofApp?>(null) }

    fun save() {
        val snapshotEnabled = enabled
        val snapshotApps = apps
        scope.launch {
            withContext(Dispatchers.IO) {
                saveAdvancedSpoofConfig(context, snapshotEnabled, snapshotApps)
            }
        }
    }

    LaunchedEffect(Unit) {
        val result = withContext(Dispatchers.IO) { loadAdvancedSpoofConfig(context) }
        enabled = result.first
        apps = result.second
        loaded = true
    }

    if (showAddDialog) {
        AdvancedSpoofAppDialog(
            existing = null,
            configuredPackages = apps.map { it.packageName }.toSet(),
            onDismiss = { showAddDialog = false },
            onConfirm = { app ->
                apps = (apps.filter { it.packageName != app.packageName } + app)
                    .sortedBy { it.appName.lowercase() }
                save()
                showAddDialog = false
            },
        )
    }

    editingApp?.let { current ->
        AdvancedSpoofAppDialog(
            existing = current,
            configuredPackages = emptySet(),
            onDismiss = { editingApp = null },
            onConfirm = { updated ->
                apps = apps.map { if (it.packageName == updated.packageName) updated else it }
                save()
                editingApp = null
            },
        )
    }

    deleteTarget?.let { target ->
        AxAlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text(stringResource(R.string.remove_game_title)) },
            text = { Text(stringResource(R.string.remove_game_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        apps = apps.filter { it.packageName != target.packageName }
                        save()
                        deleteTarget = null
                    }
                ) {
                    Text(stringResource(R.string.remove), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    Column(
        modifier =
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Surface(
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Box(
                        modifier =
                            Modifier.size(48.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Default.Speed,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(28.dp),
                        )
                    }

                    Spacer(modifier = Modifier.width(16.dp))

                    Column {
                        Text(
                            text = stringResource(R.string.advanced_spoof_title),
                            style = MaterialTheme.typography.titleLargeEmphasized,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text =
                                if (enabled) stringResource(R.string.apps_configured, apps.size)
                                else stringResource(R.string.disabled),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                ExpressiveSwitch(
                    checked = enabled,
                    onCheckedChange = {
                        if (loaded) {
                            enabled = it
                            save()
                        }
                    },
                )
            }
        }

        Text(
            text = stringResource(R.string.advanced_spoof_note),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 12.dp),
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = { showAddDialog = true },
            enabled = loaded,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(stringResource(R.string.add_app))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (apps.isNotEmpty()) {
            Text(
                text = stringResource(R.string.configured_apps),
                style = MaterialTheme.typography.labelMediumEmphasized,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
            )

            apps.forEach { app ->
                AdvancedSpoofCard(
                    app = app,
                    onEdit = { editingApp = app },
                    onDelete = { deleteTarget = app },
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
        } else if (loaded) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Icon(
                        Icons.Default.Speed,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = stringResource(R.string.no_apps_configured),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        text = stringResource(R.string.advanced_spoof_empty_summary),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun AdvancedSpoofCard(app: AdvancedSpoofApp, onEdit: () -> Unit, onDelete: () -> Unit) {
    val stock = stringResource(R.string.advanced_spoof_stock)
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surfaceBright,
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier =
                        Modifier.size(40.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.tertiary),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        Icons.Default.Memory,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onTertiary,
                        modifier = Modifier.size(24.dp),
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = app.appName,
                        style = MaterialTheme.typography.titleMediumEmphasized,
                    )
                    Text(
                        text = app.packageName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    SpoofValueRow(
                        label = stringResource(R.string.advanced_spoof_gpu),
                        value = presetLabel(GPU_PRESETS, app.gpu) ?: stock,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    SpoofValueRow(
                        label = stringResource(R.string.advanced_spoof_cpu),
                        value = presetLabel(CPU_PRESETS, app.cpu) ?: stock,
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                OutlinedButton(onClick = onDelete, modifier = Modifier.weight(1f)) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.remove))
                }

                FilledTonalButton(onClick = onEdit, modifier = Modifier.weight(1f)) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.edit))
                }
            }
        }
    }
}

@Composable
private fun SpoofValueRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.primary,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

/**
 * Adds an app ([existing] == null: pick the app first) or edits the presets of [existing].
 */
@Composable
private fun AdvancedSpoofAppDialog(
    existing: AdvancedSpoofApp?,
    configuredPackages: Set<String>,
    onDismiss: () -> Unit,
    onConfirm: (AdvancedSpoofApp) -> Unit,
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredApps by rememberFilteredAppList(searchQuery, AppFilter.ALL, AppFilter.NO_OVERLAYS)
    val availableApps =
        remember(filteredApps, configuredPackages) {
            filteredApps.filter { it.packageName !in configuredPackages }
        }
    var selectedApp by remember { mutableStateOf<AppEntry?>(null) }
    var gpu by remember { mutableStateOf(existing?.gpu ?: "") }
    var cpu by remember { mutableStateOf(existing?.cpu ?: "") }
    val pickingApp = existing == null && selectedApp == null

    AxAlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text =
                    when {
                        existing != null -> stringResource(R.string.edit_app, existing.appName)
                        selectedApp != null -> selectedApp!!.label
                        else -> stringResource(R.string.add_app_title)
                    },
                textAlign = TextAlign.Center,
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (pickingApp) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        label = { Text(stringResource(R.string.search_apps)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.medium,
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    )
                    Column(
                        modifier =
                            Modifier.fillMaxWidth()
                                .height(300.dp)
                                .verticalScroll(rememberScrollState())
                    ) {
                        availableApps.forEach { app ->
                            Surface(
                                modifier = Modifier.fillMaxWidth().clickable { selectedApp = app },
                                color = Color.Transparent,
                                shape = MaterialTheme.shapes.small,
                            ) {
                                Text(
                                    text = app.label,
                                    modifier = Modifier.padding(12.dp),
                                    style = MaterialTheme.typography.bodyMedium,
                                )
                            }
                        }
                    }
                } else {
                    Column(
                        modifier =
                            Modifier.fillMaxWidth()
                                .height(360.dp)
                                .verticalScroll(rememberScrollState())
                    ) {
                        PresetGroup(
                            title = stringResource(R.string.advanced_spoof_gpu),
                            presets = GPU_PRESETS,
                            selected = gpu,
                            onSelect = { gpu = it },
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        PresetGroup(
                            title = stringResource(R.string.advanced_spoof_cpu),
                            presets = CPU_PRESETS,
                            selected = cpu,
                            onSelect = { cpu = it },
                        )
                    }
                }
            }
        },
        confirmButton = {
            if (!pickingApp) {
                TextButton(
                    onClick = {
                        val packageName = existing?.packageName ?: selectedApp!!.packageName
                        val appName = existing?.appName ?: selectedApp!!.label
                        onConfirm(AdvancedSpoofApp(packageName, appName, gpu, cpu))
                    },
                    enabled = gpu.isNotEmpty() || cpu.isNotEmpty(),
                ) {
                    Text(stringResource(if (existing != null) R.string.save else R.string.add))
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
private fun PresetGroup(
    title: String,
    presets: List<SpoofPreset>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelMediumEmphasized,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
    )
    PresetRow(stringResource(R.string.advanced_spoof_stock), selected.isEmpty()) { onSelect("") }
    presets.forEach { preset ->
        PresetRow(preset.label, selected == preset.key) { onSelect(preset.key) }
    }
}

@Composable
private fun PresetRow(label: String, checked: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        color =
            if (checked) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        shape = MaterialTheme.shapes.small,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            RadioButton(selected = checked, onClick = onClick)
            Text(text = label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

private fun loadAdvancedSpoofConfig(context: Context): Pair<Boolean, List<AdvancedSpoofApp>> {
    val resolver = context.contentResolver
    val enabled = Settings.Secure.getInt(resolver, ADVANCED_SPOOF_ENABLED_KEY, 0) == 1
    val json = Settings.Secure.getString(resolver, ADVANCED_SPOOF_CONFIG_KEY)
    if (json.isNullOrEmpty()) return enabled to emptyList()
    val pm = context.packageManager
    val apps = mutableListOf<AdvancedSpoofApp>()
    try {
        val array = JSONArray(json)
        for (i in 0 until array.length()) {
            val entry = array.optJSONObject(i) ?: continue
            val packageName = entry.optString("pkg", "")
            if (packageName.isEmpty()) continue
            val appName =
                try {
                    pm.getApplicationLabel(pm.getApplicationInfo(packageName, 0)).toString()
                } catch (e: PackageManager.NameNotFoundException) {
                    packageName
                }
            apps.add(
                AdvancedSpoofApp(
                    packageName = packageName,
                    appName = appName,
                    gpu = entry.optString("gpu", ""),
                    cpu = entry.optString("cpu", ""),
                )
            )
        }
    } catch (e: Exception) {
        Log.e(TAG, "Unable to parse $ADVANCED_SPOOF_CONFIG_KEY", e)
    }
    return enabled to apps.sortedBy { it.appName.lowercase() }
}

private fun saveAdvancedSpoofConfig(
    context: Context,
    enabled: Boolean,
    apps: List<AdvancedSpoofApp>,
) {
    val array = JSONArray()
    apps.forEach { app ->
        array.put(
            JSONObject().apply {
                put("pkg", app.packageName)
                put("gpu", app.gpu)
                put("cpu", app.cpu)
            }
        )
    }
    val resolver = context.contentResolver
    Settings.Secure.putString(resolver, ADVANCED_SPOOF_CONFIG_KEY, array.toString())
    Settings.Secure.putInt(resolver, ADVANCED_SPOOF_ENABLED_KEY, if (enabled) 1 else 0)
}
