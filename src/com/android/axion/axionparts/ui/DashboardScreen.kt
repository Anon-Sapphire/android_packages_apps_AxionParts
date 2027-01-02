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

@file:OptIn(
    ExperimentalMaterial3Api::class,
    ExperimentalMaterial3ExpressiveApi::class,
)

package com.android.axion.axionparts.ui

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.provider.Settings
import android.text.format.DateFormat
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.android.axion.axionparts.R
import com.android.axion.axionparts.device.PersonalizeSlot
import com.android.axion.axionparts.device.rememberDeviceParts
import com.android.axion.axionparts.ui.components.*
import com.android.axion.axionparts.ui.screens.*
import com.android.axion.axionparts.ui.screens.routines.RoutinesScreen
import com.android.axion.axionparts.ui.theme.MaxContentWidth
import com.android.axion.compose.navigation.AxRouteAnimatedContent
import com.android.axion.compose.navigation.rememberAxRouteNavigator
import com.android.axion.compose.preferences.*
import com.android.axion.compose.scaffold.AxionScaffold
import com.android.axion.compose.scaffold.LocalScaffoldEmbedded
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun DashboardScreen(
    initialDetailScreen: String? = null,
    showTopBar: Boolean = true,
) {
    val activity = LocalContext.current as? Activity
    val windowSizeClass = rememberWindowSizeClass()
    val isDualPane = rememberIsDualPane()
    val effectiveDualPane = isDualPane && !LocalScaffoldEmbedded.current

    var appPickerTitleRes by rememberSaveable { mutableStateOf(R.string.select_apps) }
    var appPickerSelectedApps by rememberSaveable { mutableStateOf<Set<String>>(emptySet()) }
    var appPickerSettingKey by rememberSaveable { mutableStateOf(ESSENTIAL_APP_LIST_KEY) }
    var appPickerMaxSelection by rememberSaveable { mutableStateOf<Int?>(null) }
    var appPickerMaxSelectionMessageRes by rememberSaveable { mutableStateOf<Int?>(null) }
    var appPickerFilterTypeName by rememberSaveable {
        mutableStateOf(AppFilterType.LAUNCHABLE_USER_ONLY.name)
    }
    var appPickerExcludedPackages by rememberSaveable { mutableStateOf<Set<String>>(emptySet()) }
    val detailNavigator = rememberAxRouteNavigator(initialRoute = initialDetailScreen)
    val currentDetailScreen = detailNavigator.route
    val dashboardScrollState = rememberLazyListState()

    fun navigateToDetail(screen: String) {
        detailNavigator.navigateTo(screen)
    }

    fun navigateToNestedDetail(screen: String) {
        detailNavigator.navigateToNested(screen)
    }

    fun navigateToAppPicker(
        titleRes: Int,
        selectedApps: Set<String>,
        settingKey: String,
        maxSelection: Int? = null,
        maxSelectionMessageRes: Int? = null,
        filterType: AppFilterType = AppFilterType.LAUNCHABLE_USER_ONLY,
        excludedPackages: Set<String> = emptySet(),
    ) {
        appPickerTitleRes = titleRes
        appPickerSelectedApps = selectedApps
        appPickerSettingKey = settingKey
        appPickerMaxSelection = maxSelection
        appPickerMaxSelectionMessageRes = maxSelectionMessageRes
        appPickerFilterTypeName = filterType.name
        appPickerExcludedPackages = excludedPackages
        navigateToNestedDetail("app_picker")
    }

    fun closeDetail() {
        if (!detailNavigator.goBack()) {
            activity?.finish()
        }
    }

    val appPickerCallback: (Set<String>) -> Unit = { selectedApps ->
        navigateToAppPicker(
            titleRes = R.string.select_essential_apps,
            selectedApps = selectedApps,
            settingKey = ESSENTIAL_APP_LIST_KEY,
        )
    }

    if (currentDetailScreen != null) {
        BackHandler { closeDetail() }
    }

    if (effectiveDualPane) {
        TwoPaneLayout(
            windowSizeClass = windowSizeClass,
            listPane = {
                DashboardContent(
                    scrollState = dashboardScrollState,
                    onNavigateToDetail = { navigateToDetail(it) },
                )
            },
            detailPane = {
                Box(
                    modifier =
                        Modifier.fillMaxSize()
                            .background(MaterialTheme.colorScheme.surfaceContainer)
                ) {
                    if (currentDetailScreen != null) {
                        DetailPaneContent(
                            screen = currentDetailScreen!!,
                            onClose = { closeDetail() },
                            onNavigateToDetail = { navigateToNestedDetail(it) },
                            onNavigateToAppPicker = appPickerCallback,
                            onNavigateToManagedAppPicker = ::navigateToAppPicker,
                            appPickerTitleRes = appPickerTitleRes,
                            appPickerSelectedApps = appPickerSelectedApps,
                            appPickerSettingKey = appPickerSettingKey,
                            appPickerMaxSelection = appPickerMaxSelection,
                            appPickerMaxSelectionMessageRes = appPickerMaxSelectionMessageRes,
                            appPickerFilterTypeName = appPickerFilterTypeName,
                            appPickerExcludedPackages = appPickerExcludedPackages,
                        )
                    } else {
                        EmptyDetailPane()
                    }
                }
            },
            showDetailPane = currentDetailScreen != null,
            modifier = Modifier.fillMaxSize(),
        )
    } else {
        AxRouteAnimatedContent(
            targetRoute = currentDetailScreen,
            isForward = detailNavigator.isForward,
            label = "detailTransition",
        ) { detailScreen ->
            if (detailScreen != null) {
                DetailScreen(
                    screen = detailScreen,
                    onBackClick = { closeDetail() },
                    onNavigateToDetail = { navigateToNestedDetail(it) },
                    onNavigateToAppPicker = appPickerCallback,
                    onNavigateToManagedAppPicker = ::navigateToAppPicker,
                    appPickerTitleRes = appPickerTitleRes,
                    appPickerSelectedApps = appPickerSelectedApps,
                    appPickerSettingKey = appPickerSettingKey,
                    appPickerMaxSelection = appPickerMaxSelection,
                    appPickerMaxSelectionMessageRes = appPickerMaxSelectionMessageRes,
                    appPickerFilterTypeName = appPickerFilterTypeName,
                    appPickerExcludedPackages = appPickerExcludedPackages,
                )
            } else {
                DashboardContent(
                    scrollState = dashboardScrollState,
                    onNavigateToDetail = { navigateToDetail(it) },
                    showTopBar = showTopBar,
                )
            }
        }
    }
}

@Composable
private fun DashboardContent(
    scrollState: LazyListState,
    onNavigateToDetail: (String) -> Unit,
    showTopBar: Boolean = true,
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val deviceExtras by rememberDeviceParts(PersonalizeSlot.DEVICE_EXTRAS)

    AxionScaffold(
        title = stringResource(R.string.personalizations),
        onBackClick = { activity?.finish() },
        showTopBar = showTopBar,
    ) { innerPadding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val containerWidth = maxWidth
            val containerHeight = maxHeight

            val isCompactWidth = containerWidth < 360.dp
            val isCompactHeight = containerHeight < 480.dp

            val horizontalPadding =
                when {
                    isCompactWidth -> 16.dp
                    containerWidth < 600.dp -> 20.dp
                    else -> 24.dp
                }

            val cardSpacing = if (isCompactWidth) 8.dp else 12.dp

            val heroHeight =
                when {
                    isCompactHeight -> (containerHeight * 0.55f).coerceIn(200.dp, 240.dp)
                    isCompactWidth -> 280.dp
                    containerWidth < 420.dp -> 320.dp
                    else -> 356.dp
                }

            val visualsHeight =
                when {
                    isCompactHeight -> 96.dp
                    isCompactWidth -> 106.dp
                    else -> 120.dp
                }

            val featuresHeight =
                when {
                    isCompactHeight -> 108.dp
                    isCompactWidth -> 116.dp
                    else -> 122.dp
                }

            val clockSize =
                ((containerWidth - horizontalPadding * 2 - cardSpacing) / 2 * 0.33f)
                    .coerceIn(36.dp, 64.dp)

            var revealPlayed by rememberSaveable { mutableStateOf(false) }
            val scaleIn = remember { Animatable(if (revealPlayed) 1f else 0.94f) }
            val alphaIn = remember { Animatable(if (revealPlayed) 1f else 0f) }
            LaunchedEffect(revealPlayed) {
                if (!revealPlayed) {
                    val scaleJob = launch {
                        scaleIn.animateTo(1f, tween(260, easing = FastOutSlowInEasing))
                    }
                    val alphaJob = launch {
                        alphaIn.animateTo(1f, tween(180, easing = FastOutSlowInEasing))
                    }
                    scaleJob.join()
                    alphaJob.join()
                    revealPlayed = true
                }
            }
            val revealModifier = Modifier.graphicsLayer {
                scaleX = scaleIn.value
                scaleY = scaleIn.value
                alpha = alphaIn.value
            }

            LazyColumn(
                state = scrollState,
                modifier =
                    Modifier.widthIn(max = MaxContentWidth)
                        .fillMaxWidth()
                        .fillMaxHeight(),
                contentPadding = PaddingValues(horizontal = horizontalPadding, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(cardSpacing),
            ) {
                item(key = "hero") {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(heroHeight).then(revealModifier),
                        horizontalArrangement = Arrangement.spacedBy(cardSpacing),
                    ) {
                        LockscreenCard(
                            title = stringResource(R.string.lockscreen),
                            subtitle = stringResource(R.string.lockscreen_subtitle),
                            clockSize = clockSize,
                            onClick = { onNavigateToDetail("lockscreen") },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        )
                        Column(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            verticalArrangement = Arrangement.spacedBy(cardSpacing),
                        ) {
                            VisualCard(
                                title = stringResource(R.string.themes),
                                subtitle = stringResource(R.string.themes_subtitle),
                                onClick = {
                                    val intent =
                                        Intent().apply {
                                            component =
                                                ComponentName(
                                                    "com.android.axion.axthemestore",
                                                    "com.android.axion.axthemestore.MainActivity",
                                                )
                                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                        }
                                    context.startActivity(intent)
                                },
                                modifier = Modifier.fillMaxWidth().weight(1f),
                            ) {
                                FeaturePicture(FeatureArt.THEMES, Modifier.fillMaxSize())
                            }
                            VisualCard(
                                title = stringResource(R.string.ui_features),
                                subtitle = stringResource(R.string.ui_features_subtitle),
                                onClick = { onNavigateToDetail("ui_features") },
                                modifier = Modifier.fillMaxWidth().weight(1f),
                            ) {
                                FeaturePicture(FeatureArt.UI_FEATURES, Modifier.fillMaxSize())
                            }
                        }
                    }
                }

                item(key = "visuals") {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(visualsHeight).then(revealModifier),
                        horizontalArrangement = Arrangement.spacedBy(cardSpacing),
                    ) {
                        VisualCard(
                            title = stringResource(R.string.sound),
                            onClick = { onNavigateToDetail("sound") },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        ) {
                            FeaturePicture(FeatureArt.SOUND, Modifier.fillMaxSize())
                        }
                        VisualCard(
                            title = stringResource(R.string.gestures),
                            onClick = { onNavigateToDetail("gestures") },
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                        ) {
                            FeaturePicture(FeatureArt.GESTURES, Modifier.fillMaxSize())
                        }
                    }
                }

                item(key = "features") {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(featuresHeight).then(revealModifier),
                        horizontalArrangement = Arrangement.spacedBy(cardSpacing),
                    ) {
                        DashboardCard(
                            title = stringResource(R.string.routines),
                            icon = Icons.Filled.AutoMode,
                            onClick = { onNavigateToDetail("routines") },
                            tone = MaterialTheme.colorScheme.primaryContainer,
                            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        DashboardCard(
                            title = stringResource(R.string.essentials),
                            icon = Icons.Filled.Workspaces,
                            onClick = { onNavigateToDetail("essentials") },
                            tone = MaterialTheme.colorScheme.tertiaryContainer,
                            iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        DashboardCard(
                            title = stringResource(R.string.performance),
                            icon = Icons.Filled.Bolt,
                            onClick = { onNavigateToDetail("performance") },
                            tone = MaterialTheme.colorScheme.secondaryContainer,
                            iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                item(key = "extraFeatures") {
                    Row(
                        modifier = Modifier.fillMaxWidth().height(featuresHeight).then(revealModifier),
                        horizontalArrangement = Arrangement.spacedBy(cardSpacing),
                    ) {
                        DashboardCard(
                            title = stringResource(R.string.multitasking),
                            icon = Icons.Filled.Splitscreen,
                            onClick = { onNavigateToDetail("multitasking") },
                            tone = MaterialTheme.colorScheme.secondaryContainer,
                            iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        DashboardCard(
                            title = stringResource(R.string.ax_bravia_engine),
                            icon = Icons.Filled.Palette,
                            onClick = { onNavigateToDetail("bravia_engine") },
                            tone = MaterialTheme.colorScheme.primaryContainer,
                            iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                        DashboardCard(
                            title = stringResource(R.string.diagnostics),
                            icon = Icons.Filled.Analytics,
                            onClick = {
                                val intent =
                                    Intent().apply {
                                        component =
                                            ComponentName(
                                                "com.axion.diagnostics",
                                                "com.axion.diagnostics.DiagnosticsActivity",
                                            )
                                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                                    }
                                context.startActivity(intent)
                            },
                            tone = MaterialTheme.colorScheme.tertiaryContainer,
                            iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                            modifier = Modifier.weight(1f),
                        )
                    }
                }

                if (deviceExtras.isNotEmpty()) {
                    item(key = "deviceExtras") {
                        DeviceExtrasDashboardBanner(
                            entries = deviceExtras,
                            onOpenHub = { onNavigateToDetail("device_extras") },
                            modifier = Modifier.then(revealModifier),
                        )
                    }
                }

                item(key = "navigationBars") {
                    Spacer(
                        modifier =
                            Modifier.height(20.dp)
                                .windowInsetsPadding(WindowInsets.navigationBars)
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailScreen(
    screen: String,
    onBackClick: () -> Unit,
    onNavigateToDetail: (String) -> Unit = {},
    onNavigateToAppPicker: (Set<String>) -> Unit = {},
    onNavigateToManagedAppPicker: BackgroundAppPickerNavigator = { _, _, _, _, _, _, _ -> },
    appPickerTitleRes: Int = R.string.select_apps,
    appPickerSelectedApps: Set<String> = emptySet(),
    appPickerSettingKey: String = ESSENTIAL_APP_LIST_KEY,
    appPickerMaxSelection: Int? = null,
    appPickerMaxSelectionMessageRes: Int? = null,
    appPickerFilterTypeName: String = AppFilterType.LAUNCHABLE_USER_ONLY.name,
    appPickerExcludedPackages: Set<String> = emptySet(),
) {
    when (screen) {
        "lockscreen" -> LockscreenFeaturesScreen(onBackClick = onBackClick)
        "ui_features" -> UIFeaturesScreen(onBackClick = onBackClick)
        "sound" -> SoundFeaturesScreen(onBackClick = onBackClick)
        "gestures" -> GesturesScreen(onBackClick = onBackClick)
        "trickystore" -> TrickyStoreScreen(onBackClick = onBackClick)
        "playintegrityfix" -> PlayIntegrityFixScreen(onBackClick = onBackClick)
        "appspoofing", "gamespoofing" -> AppSpoofingScreen(onBackClick = onBackClick)
        "advancedspoof" -> AdvancedSpoofScreen(onBackClick = onBackClick)
        "pcmode" -> PcModeScreen(onBackClick = onBackClick)
        "routines" -> RoutinesScreen(onBackClick = onBackClick)
        "performance" ->
            PerformanceScreen(
                onBackClick = onBackClick,
                onNavigateToDetail = onNavigateToDetail,
            )
        "background_manager" ->
            BackgroundManagerScreen(
                onBackClick = onBackClick,
                onNavigateToAppPicker = onNavigateToManagedAppPicker,
            )
        "kernel_manager" -> KernelManagerScreen(onBackClick = onBackClick)
        "ram_plus" -> RamPlusScreen(onBackClick = onBackClick)
        "app_optimization" -> AppOptimizationScreen(onBackClick = onBackClick)
        "app_picker" ->
            ManagedAppPickerScreen(
                titleRes = appPickerTitleRes,
                selectedApps = appPickerSelectedApps,
                settingKey = appPickerSettingKey,
                maxSelection = appPickerMaxSelection,
                maxSelectionMessageRes = appPickerMaxSelectionMessageRes,
                filterTypeName = appPickerFilterTypeName,
                excludedPackages = appPickerExcludedPackages,
                onBackClick = onBackClick,
            )
        "bravia_engine" -> AxBraviaEngineScreen(onBackClick = onBackClick)
        "dynamic_bar" -> DynamicBarScreen(onBackClick = onBackClick)
        "essentials" ->
            EssentialsScreen(
                onBackClick = onBackClick,
                onNavigateToAppPicker = onNavigateToAppPicker,
            )
        "multitasking" -> MultitaskingScreen(onBackClick = onBackClick)
        "dual_apps" -> DualAppsScreen(onBackClick = onBackClick)
        "device_extras" -> DeviceExtrasScreen(onBackClick = onBackClick)
    }
}

@Composable
private fun DetailPaneContent(
    screen: String,
    onClose: () -> Unit,
    onNavigateToDetail: (String) -> Unit = {},
    onNavigateToAppPicker: (Set<String>) -> Unit = {},
    onNavigateToManagedAppPicker: BackgroundAppPickerNavigator = { _, _, _, _, _, _, _ -> },
    appPickerTitleRes: Int = R.string.select_apps,
    appPickerSelectedApps: Set<String> = emptySet(),
    appPickerSettingKey: String = ESSENTIAL_APP_LIST_KEY,
    appPickerMaxSelection: Int? = null,
    appPickerMaxSelectionMessageRes: Int? = null,
    appPickerFilterTypeName: String = AppFilterType.LAUNCHABLE_USER_ONLY.name,
    appPickerExcludedPackages: Set<String> = emptySet(),
) {
    when (screen) {
        "lockscreen" -> LockscreenFeaturesScreen(onBackClick = onClose)
        "ui_features" -> UIFeaturesScreen(onBackClick = onClose)
        "sound" -> SoundFeaturesScreen(onBackClick = onClose)
        "gestures" -> GesturesScreen(onBackClick = onClose)
        "trickystore" -> TrickyStoreScreen(onBackClick = onClose)
        "playintegrityfix" -> PlayIntegrityFixScreen(onBackClick = onClose)
        "appspoofing", "gamespoofing" -> AppSpoofingScreen(onBackClick = onClose)
        "advancedspoof" -> AdvancedSpoofScreen(onBackClick = onClose)
        "pcmode" -> PcModeScreen(onBackClick = onClose)
        "routines" -> RoutinesScreen(onBackClick = onClose)
        "performance" ->
            PerformanceScreen(
                onBackClick = onClose,
                onNavigateToDetail = onNavigateToDetail,
            )
        "background_manager" ->
            BackgroundManagerScreen(
                onBackClick = onClose,
                onNavigateToAppPicker = onNavigateToManagedAppPicker,
            )
        "kernel_manager" -> KernelManagerScreen(onBackClick = onClose)
        "ram_plus" -> RamPlusScreen(onBackClick = onClose)
        "app_picker" ->
            ManagedAppPickerScreen(
                titleRes = appPickerTitleRes,
                selectedApps = appPickerSelectedApps,
                settingKey = appPickerSettingKey,
                maxSelection = appPickerMaxSelection,
                maxSelectionMessageRes = appPickerMaxSelectionMessageRes,
                filterTypeName = appPickerFilterTypeName,
                excludedPackages = appPickerExcludedPackages,
                onBackClick = onClose,
            )
        "bravia_engine" -> AxBraviaEngineScreen(onBackClick = onClose)
        "dynamic_bar" -> DynamicBarScreen(onBackClick = onClose)
        "essentials" ->
            EssentialsScreen(
                onBackClick = onClose,
                onNavigateToAppPicker = onNavigateToAppPicker,
            )
        "multitasking" -> MultitaskingScreen(onBackClick = onClose)
        "dual_apps" -> DualAppsScreen(onBackClick = onClose)
        "device_extras" -> DeviceExtrasScreen(onBackClick = onClose)
    }
}

@Composable
private fun ManagedAppPickerScreen(
    titleRes: Int,
    selectedApps: Set<String>,
    settingKey: String,
    maxSelection: Int?,
    maxSelectionMessageRes: Int?,
    filterTypeName: String,
    excludedPackages: Set<String>,
    onBackClick: () -> Unit,
) {
    val context = LocalContext.current
    val maxSelectionMessage =
        maxSelectionMessageRes?.let { resId ->
            maxSelection?.let { stringResource(resId, it) } ?: stringResource(resId)
        }

    val filterType = runCatching { AppFilterType.valueOf(filterTypeName) }
        .getOrDefault(AppFilterType.LAUNCHABLE_USER_ONLY)

    AppPickerScreen(
        title = stringResource(titleRes),
        selectedApps = selectedApps,
        onBackClick = onBackClick,
        onAppsSelected = { apps ->
            Settings.Secure.putString(context.contentResolver, settingKey, apps.joinToString(","))
            onBackClick()
        },
        maxSelection = maxSelection,
        maxSelectionMessage = maxSelectionMessage,
        filterType = filterType,
        excludedPackages = excludedPackages,
    )
}

/** The lock screen in small: the wallpaper with the date and the time on it. */
@Composable
private fun LockscreenCard(
    title: String,
    subtitle: String,
    clockSize: Dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val density = LocalDensity.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by
        animateFloatAsState(
            targetValue = if (isPressed) 0.97f else 1f,
            animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec(),
            label = "scale",
        )
    val picture = rememberWallpaperPictures()?.sharp
    val (date, time) = rememberDateAndTime()

    Box(
        modifier =
            modifier
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(RoundedCornerShape(28.dp))
                .drawWithCache {
                    val fallback =
                        Brush.linearGradient(
                            listOf(colors.primaryContainer, colors.tertiaryContainer)
                        )
                    val shade =
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.25f),
                            0.35f to Color.Transparent,
                            0.6f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.7f),
                        )
                    onDrawBehind {
                        if (picture != null) drawCovering(picture) else drawRect(fallback)
                        drawRect(shade)
                    }
                }
                .clickable(
                    interactionSource = interactionSource,
                    indication = null,
                    onClick = onClick,
                )
    ) {
        // Part of the picture: it stays as large as the card, whatever the font size is.
        Column(
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                text = date,
                fontSize = with(density) { (clockSize * 0.22f).toSp() },
                lineHeight = with(density) { (clockSize * 0.3f).toSp() },
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                maxLines = 1,
            )
            Text(
                text = time,
                fontSize = with(density) { clockSize.toSp() },
                lineHeight = with(density) { (clockSize * 1.1f).toSp() },
                fontWeight = FontWeight.Bold,
                letterSpacing = (-0.04f).em,
                color = Color.White,
                maxLines = 1,
                softWrap = false,
            )
        }
        Row(
            modifier =
                Modifier.align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmallEmphasized.copy(fontSize = 15.5.sp),
                    color = Color.White,
                    maxLines = 1,
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 2,
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

/** Changes with the minute while the card is shown. */
@Composable
private fun rememberDateAndTime(): Pair<String, String> {
    val context = LocalContext.current
    val now by
        produceState(System.currentTimeMillis()) {
            while (true) {
                delay(60_000 - System.currentTimeMillis() % 60_000)
                value = System.currentTimeMillis()
            }
        }
    return remember(now, context) {
        val locale = Locale.getDefault()
        val day = DateFormat.getBestDateTimePattern(locale, "EEEdMMMM")
        val hour = if (DateFormat.is24HourFormat(context)) "HH:mm" else "h:mm"
        val date = Date(now)
        SimpleDateFormat(day, locale).format(date) to SimpleDateFormat(hour, locale).format(date)
    }
}

@Composable
private fun EmptyDetailPane() {
    val colors = MaterialTheme.colorScheme
    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier =
                    Modifier.size(72.dp)
                        .clip(CircleShape)
                        .background(colors.primaryContainer.copy(alpha = 0.5f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.TouchApp,
                    contentDescription = null,
                    modifier = Modifier.size(36.dp),
                    tint = colors.primary,
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            Text(
                text = stringResource(R.string.personalizations),
                style = MaterialTheme.typography.titleMediumEmphasized,
                color = colors.onSurface,
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Select a feature to configure",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant.copy(alpha = 0.8f),
            )
        }
    }
}
