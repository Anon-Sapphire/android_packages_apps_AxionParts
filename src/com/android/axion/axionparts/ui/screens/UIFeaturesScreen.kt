package com.android.axion.axionparts.ui.screens

import android.content.Intent
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.DynamicFeed
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.SignalCellularAlt
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.dp
import com.android.axion.axionparts.R
import com.android.axion.axionparts.device.PersonalizeSlot
import com.android.axion.axionparts.ui.components.FeatureCard
import com.android.axion.compose.dialog.AxAlertDialog
import com.android.axion.compose.preferences.*
import com.android.axion.compose.scaffold.AxionScaffold

/** A screen that is opened from another one comes after it: the order tells which way to slide. */
private enum class UIFeaturesSubScreen {
    MAIN,
    QUICK_SETTINGS,
    QS_LOOK,
    NOTIFICATION_OPTIONS,
    STATUS_BAR,
    DYNAMIC_BAR,
    DYNAMIC_BAR_GUIDE,
    DYNAMIC_ISLAND,
    AXION_EXTRAS,
    EXTRAS_RIM,
    EXTRAS_SHADE,
    EXTRAS_NOTIFICATIONS,
    EXTRAS_POWER_MENU,
    EXTRAS_LOCK_SCREEN,
    EXTRAS_BLUR_RIM,
    EXTRAS_ANIMATIONS,
    EXTRAS_BUTTONS,
}

private fun AxionExtrasPage.subScreen(): UIFeaturesSubScreen =
    when (this) {
        AxionExtrasPage.RIM -> UIFeaturesSubScreen.EXTRAS_RIM
        AxionExtrasPage.SHADE -> UIFeaturesSubScreen.EXTRAS_SHADE
        AxionExtrasPage.NOTIFICATIONS -> UIFeaturesSubScreen.EXTRAS_NOTIFICATIONS
        AxionExtrasPage.POWER_MENU -> UIFeaturesSubScreen.EXTRAS_POWER_MENU
        AxionExtrasPage.LOCK_SCREEN -> UIFeaturesSubScreen.EXTRAS_LOCK_SCREEN
        AxionExtrasPage.BLUR_RIM -> UIFeaturesSubScreen.EXTRAS_BLUR_RIM
        AxionExtrasPage.ANIMATIONS -> UIFeaturesSubScreen.EXTRAS_ANIMATIONS
        AxionExtrasPage.BUTTONS -> UIFeaturesSubScreen.EXTRAS_BUTTONS
    }

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun UIFeaturesScreen(onBackClick: () -> Unit) {
    var currentScreen by rememberSaveable { mutableStateOf(UIFeaturesSubScreen.MAIN) }

    val screenTitle =
        when (currentScreen) {
            UIFeaturesSubScreen.MAIN -> stringResource(R.string.user_interface)
            UIFeaturesSubScreen.QUICK_SETTINGS -> stringResource(R.string.quick_settings)
            UIFeaturesSubScreen.QS_LOOK -> stringResource(R.string.qs_glass_look_title)
            UIFeaturesSubScreen.NOTIFICATION_OPTIONS ->
                stringResource(R.string.notification_options_title)
            UIFeaturesSubScreen.STATUS_BAR -> stringResource(R.string.status_bar)
            UIFeaturesSubScreen.DYNAMIC_BAR -> stringResource(R.string.dynamic_bar)
            UIFeaturesSubScreen.DYNAMIC_BAR_GUIDE -> stringResource(R.string.dynamic_bar_guide_title)
            UIFeaturesSubScreen.DYNAMIC_ISLAND -> stringResource(R.string.dynamic_island)
            UIFeaturesSubScreen.AXION_EXTRAS -> stringResource(R.string.ax_extras_title)
            UIFeaturesSubScreen.EXTRAS_RIM -> stringResource(R.string.ax_extras_rim_title)
            UIFeaturesSubScreen.EXTRAS_SHADE -> stringResource(R.string.ax_extras_shade_title)
            UIFeaturesSubScreen.EXTRAS_NOTIFICATIONS -> stringResource(R.string.ax_extras_notif_title)
            UIFeaturesSubScreen.EXTRAS_POWER_MENU ->
                stringResource(R.string.ax_extras_power_menu_title)
            UIFeaturesSubScreen.EXTRAS_LOCK_SCREEN -> stringResource(R.string.ax_extras_ls_title)
            UIFeaturesSubScreen.EXTRAS_BLUR_RIM -> stringResource(R.string.system_blur_title)
            UIFeaturesSubScreen.EXTRAS_ANIMATIONS -> stringResource(R.string.ax_extras_anim_title)
            UIFeaturesSubScreen.EXTRAS_BUTTONS -> stringResource(R.string.button_bezel_category)
        }

    val handleBack: () -> Unit = {
        when (currentScreen) {
            UIFeaturesSubScreen.MAIN -> onBackClick()
            UIFeaturesSubScreen.QS_LOOK,
            UIFeaturesSubScreen.NOTIFICATION_OPTIONS ->
                currentScreen = UIFeaturesSubScreen.QUICK_SETTINGS
            UIFeaturesSubScreen.EXTRAS_RIM,
            UIFeaturesSubScreen.EXTRAS_SHADE,
            UIFeaturesSubScreen.EXTRAS_NOTIFICATIONS,
            UIFeaturesSubScreen.EXTRAS_POWER_MENU,
            UIFeaturesSubScreen.EXTRAS_LOCK_SCREEN,
            UIFeaturesSubScreen.EXTRAS_BLUR_RIM,
            UIFeaturesSubScreen.EXTRAS_ANIMATIONS,
            UIFeaturesSubScreen.EXTRAS_BUTTONS ->
                currentScreen = UIFeaturesSubScreen.AXION_EXTRAS
            else ->currentScreen = UIFeaturesSubScreen.MAIN
        }
    }

    BackHandler(enabled = currentScreen != UIFeaturesSubScreen.MAIN, onBack = handleBack)

    AxionScaffold(title = screenTitle, onBackClick = handleBack) { innerPadding ->
        val motionScheme = MaterialTheme.motionScheme
        AnimatedContent(
            targetState = currentScreen,
            transitionSpec = {
                val isNavigatingForward = targetState > initialState

                if (isNavigatingForward) {
                    (slideInHorizontally(
                            animationSpec = motionScheme.defaultSpatialSpec(),
                            initialOffsetX = { fullWidth -> fullWidth },
                        ) + fadeIn(animationSpec = motionScheme.defaultEffectsSpec()))
                        .togetherWith(
                            slideOutHorizontally(
                                animationSpec = motionScheme.defaultSpatialSpec(),
                                targetOffsetX = { fullWidth -> -fullWidth / 3 },
                            ) + fadeOut(animationSpec = motionScheme.defaultEffectsSpec())
                        )
                } else {
                    (slideInHorizontally(
                            animationSpec = motionScheme.defaultSpatialSpec(),
                            initialOffsetX = { fullWidth -> -fullWidth / 3 },
                        ) + fadeIn(animationSpec = motionScheme.defaultEffectsSpec()))
                        .togetherWith(
                            slideOutHorizontally(
                                animationSpec = motionScheme.defaultSpatialSpec(),
                                targetOffsetX = { fullWidth -> fullWidth },
                            ) + fadeOut(animationSpec = motionScheme.defaultEffectsSpec())
                        )
                }
            },
            label = "screenTransition",
        ) { screen ->
            when (screen) {
                UIFeaturesSubScreen.MAIN ->
                    UIFeaturesMainContent(
                        modifier = Modifier.padding(innerPadding),
                        onNavigateToQuickSettings = {
                            currentScreen = UIFeaturesSubScreen.QUICK_SETTINGS
                        },
                        onNavigateToStatusBar = { currentScreen = UIFeaturesSubScreen.STATUS_BAR },
                        onNavigateToDynamicBar = { currentScreen = UIFeaturesSubScreen.DYNAMIC_BAR },
                        onNavigateToDynamicIsland = {
                            currentScreen = UIFeaturesSubScreen.DYNAMIC_ISLAND
                        },
                        onNavigateToAxionExtras = {
                            currentScreen = UIFeaturesSubScreen.AXION_EXTRAS
                        },
                    )
                UIFeaturesSubScreen.QUICK_SETTINGS ->
                    QuickSettingsContent(
                        modifier = Modifier.padding(innerPadding),
                        onNavigateToLook = { currentScreen = UIFeaturesSubScreen.QS_LOOK },
                        onNavigateToNotificationOptions = {
                            currentScreen = UIFeaturesSubScreen.NOTIFICATION_OPTIONS
                        },
                    )
                UIFeaturesSubScreen.QS_LOOK ->
                    QsLookContent(modifier = Modifier.padding(innerPadding))
                UIFeaturesSubScreen.NOTIFICATION_OPTIONS ->
                    NotificationOptionsContent(modifier = Modifier.padding(innerPadding))
                UIFeaturesSubScreen.STATUS_BAR ->
                    StatusBarContent(modifier = Modifier.padding(innerPadding))
                UIFeaturesSubScreen.DYNAMIC_BAR ->
                    DynamicBarMainContent(
                        modifier = Modifier.padding(innerPadding),
                        onNavigateToGuide = { currentScreen = UIFeaturesSubScreen.DYNAMIC_BAR_GUIDE },
                    )
                UIFeaturesSubScreen.DYNAMIC_BAR_GUIDE ->
                    DynamicBarGuideContent(modifier = Modifier.padding(innerPadding))
                UIFeaturesSubScreen.DYNAMIC_ISLAND ->
                    DynamicIslandContent(modifier = Modifier.padding(innerPadding))
                UIFeaturesSubScreen.AXION_EXTRAS ->
                    AxionExtrasContent(
                        modifier = Modifier.padding(innerPadding),
                        onOpenPage = { page -> currentScreen = page.subScreen() },
                    )
                UIFeaturesSubScreen.EXTRAS_RIM ->
                    AxionExtrasPageContent(AxionExtrasPage.RIM, Modifier.padding(innerPadding))
                UIFeaturesSubScreen.EXTRAS_SHADE ->
                    AxionExtrasPageContent(AxionExtrasPage.SHADE, Modifier.padding(innerPadding))
                UIFeaturesSubScreen.EXTRAS_NOTIFICATIONS ->
                    AxionExtrasPageContent(
                        AxionExtrasPage.NOTIFICATIONS,
                        Modifier.padding(innerPadding),
                    )
                UIFeaturesSubScreen.EXTRAS_POWER_MENU ->
                    AxionExtrasPageContent(AxionExtrasPage.POWER_MENU, Modifier.padding(innerPadding))
                UIFeaturesSubScreen.EXTRAS_LOCK_SCREEN ->
                    AxionExtrasPageContent(
                        AxionExtrasPage.LOCK_SCREEN,
                        Modifier.padding(innerPadding),
                    )
                UIFeaturesSubScreen.EXTRAS_BLUR_RIM ->
                    AxionExtrasPageContent(AxionExtrasPage.BLUR_RIM, Modifier.padding(innerPadding))
                UIFeaturesSubScreen.EXTRAS_ANIMATIONS ->
                    AxionExtrasPageContent(AxionExtrasPage.ANIMATIONS, Modifier.padding(innerPadding))
                UIFeaturesSubScreen.EXTRAS_BUTTONS ->
                    AxionExtrasPageContent(AxionExtrasPage.BUTTONS, Modifier.padding(innerPadding))
            }
        }
    }
}

@Composable
private fun UIFeaturesMainContent(
    modifier: Modifier = Modifier,
    onNavigateToQuickSettings: () -> Unit,
    onNavigateToStatusBar: () -> Unit,
    onNavigateToDynamicBar: () -> Unit,
    onNavigateToDynamicIsland: () -> Unit,
    onNavigateToAxionExtras: () -> Unit,
) {
    Column(
        modifier =
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FeatureCard(
                title = stringResource(R.string.status_bar),
                subtitle = stringResource(R.string.status_bar_description),
                icon = Icons.Filled.SignalCellularAlt,
                onClick = onNavigateToStatusBar,
                illustrationColor = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f),
            )
            FeatureCard(
                title = stringResource(R.string.dynamic_bar),
                subtitle = stringResource(R.string.dynamic_bar_summary),
                icon = Icons.Filled.DynamicFeed,
                onClick = onNavigateToDynamicBar,
                illustrationColor = MaterialTheme.colorScheme.tertiaryContainer,
                iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FeatureCard(
                title = stringResource(R.string.dynamic_island),
                subtitle = stringResource(R.string.dynamic_island_summary),
                icon = Icons.Filled.DynamicFeed,
                onClick = onNavigateToDynamicIsland,
                illustrationColor = MaterialTheme.colorScheme.primaryContainer,
                iconTint = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.weight(1f),
            )
            FeatureCard(
                title = stringResource(R.string.quick_settings),
                subtitle = stringResource(R.string.quick_settings_card_summary),
                icon = ImageVector.vectorResource(R.drawable.ic_quick_settings_panel),
                onClick = onNavigateToQuickSettings,
                illustrationColor = MaterialTheme.colorScheme.secondaryContainer,
                iconTint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.weight(1f),
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(modifier = Modifier.fillMaxWidth()) {
            FeatureCard(
                title = stringResource(R.string.ax_extras_title),
                subtitle = stringResource(R.string.ax_extras_summary),
                icon = Icons.Filled.AutoAwesome,
                onClick = onNavigateToAxionExtras,
                illustrationColor = MaterialTheme.colorScheme.tertiaryContainer,
                iconTint = MaterialTheme.colorScheme.onTertiaryContainer,
                modifier = Modifier.weight(1f),
            )
        }

        LauncherStyleSection()

        MaintainerPartsSection(slot = PersonalizeSlot.UI_FEATURES)

        Spacer(modifier = Modifier.height(32.dp))
    }
}

/** Changing the panel design restarts SystemUI: asks first, changes only on OK. */
@Composable
private fun GlassQsSwitch() {
    val context = LocalContext.current
    var style by remember {
        mutableStateOf(
            Settings.System.getInt(context.contentResolver, KEY_QS_STYLE, QS_STYLE_STOCK).let {
                if (it == QS_STYLE_GLASS || it == QS_STYLE_MODULAR) it else QS_STYLE_STOCK
            }
        )
    }
    var pending by remember { mutableStateOf<Int?>(null) }
    // One box for the panel design: Stock, iOS style or Modular (MistQsMode values).
    ListPreference(
        title = stringResource(R.string.qs_style_title),
        summary =
            when (style) {
                QS_STYLE_GLASS -> stringResource(R.string.qs_glass_summary)
                QS_STYLE_MODULAR -> stringResource(R.string.qs_modular_style_summary)
                else -> stringResource(R.string.qs_style_stock_summary)
            },
        options =
            listOf(
                QS_STYLE_STOCK.toString() to stringResource(R.string.qs_style_stock),
                QS_STYLE_GLASS.toString() to stringResource(R.string.qs_glass_title),
                QS_STYLE_MODULAR.toString() to stringResource(R.string.qs_modular_style_title),
            ),
        value = style.toString(),
        onValueChange = { value -> value.toInt().let { if (it != style) pending = it } },
    )
    pending?.let { target ->
        AxAlertDialog(
            onDismissRequest = { pending = null },
            title = { Text(stringResource(R.string.qs_glass_restart_title)) },
            text = { Text(stringResource(R.string.qs_glass_restart_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        pending = null
                        style = target
                        Settings.System.putInt(context.contentResolver, KEY_QS_STYLE, target)
                    }
                ) {
                    Text(stringResource(android.R.string.ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { pending = null }) {
                    Text(stringResource(android.R.string.cancel))
                }
            },
        )
    }
}

// Same key and values as MistQsMode in SystemUI.
private const val KEY_QS_STYLE = "qs_mist_enabled"
private const val QS_STYLE_STOCK = 0
private const val QS_STYLE_MODULAR = 1
private const val QS_STYLE_GLASS = 2

@Composable
private fun QuickSettingsContent(
    modifier: Modifier = Modifier,
    onNavigateToLook: () -> Unit,
    onNavigateToNotificationOptions: () -> Unit,
) {
    Column(
        modifier =
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        PreferenceGroup(title = stringResource(R.string.qs_glass_category)) {
            item { GlassQsSwitch() }
            item {
                ClickablePreference(
                    title = stringResource(R.string.qs_glass_look_title),
                    summary = stringResource(R.string.qs_glass_look_summary),
                    icon = Icons.Default.Tune,
                    onClick = onNavigateToLook,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        QsHeaderClockSection()

        Spacer(modifier = Modifier.height(16.dp))

        PreferenceGroup(title = stringResource(R.string.qs_miui_animation_category)) {
            item {
                SecureSettingSwitch(
                    settingKey = "axion_qs_miui_animation",
                    title = stringResource(R.string.qs_miui_animation_title),
                    summary = stringResource(R.string.qs_miui_animation_summary),
                    defaultValue = false,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        PreferenceGroup(title = stringResource(R.string.notification_shade)) {
            item {
                SecureSettingSwitch(
                    settingKey = "ax_notification_style",
                    title = stringResource(R.string.notification_one_ui_style),
                    summary = stringResource(R.string.notification_one_ui_style_summary),
                    defaultValue = false,
                )
            }
            item {
                ClickablePreference(
                    title = stringResource(R.string.notification_options_title),
                    summary = stringResource(R.string.notification_options_summary),
                    icon = Icons.Default.Tune,
                    onClick = onNavigateToNotificationOptions,
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun QsLookContent(modifier: Modifier = Modifier) {
    Column(
        modifier =
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        PreferenceGroup(title = stringResource(R.string.qs_glass_title)) {
            item {
                SecureSettingSwitch(
                    settingKey = "ax_glass_qs_water",
                    title = stringResource(R.string.qs_glass_water_title),
                    summary = stringResource(R.string.qs_glass_water_summary),
                    defaultValue = true,
                )
            }
            item {
                SecureSettingSwitch(
                    settingKey = "ax_glass_qs_dark",
                    title = stringResource(R.string.qs_glass_dark_title),
                    summary = stringResource(R.string.qs_glass_dark_summary),
                    defaultValue = false,
                )
            }
            item {
                SecureSettingSwitch(
                    settingKey = "ax_glass_qs_blue_accent",
                    title = stringResource(R.string.qs_glass_blue_title),
                    summary = stringResource(R.string.qs_glass_blue_summary),
                    defaultValue = false,
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
private fun NotificationOptionsContent(modifier: Modifier = Modifier) {
    Column(
        modifier =
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        PreferenceGroup(title = stringResource(R.string.notification_shade)) {
            item {
                SecureSettingSwitch(
                    settingKey = "ax_shade_notification_stack",
                    title = stringResource(R.string.shade_notification_stack),
                    summary = stringResource(R.string.shade_notification_stack_summary),
                    defaultValue = false,
                )
            }
            item {
                SecureSettingSwitch(
                    settingKey = "ax_notification_rim",
                    title = stringResource(R.string.notification_rim),
                    summary = stringResource(R.string.notification_rim_summary),
                    defaultValue = false,
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        PreferenceGroup(title = stringResource(R.string.lockscreen_notifications_category)) {
            item {
                SecureSettingSwitch(
                    settingKey = "ax_lockscreen_clear_notifications",
                    title = stringResource(R.string.lockscreen_clear_notifications),
                    summary = stringResource(R.string.lockscreen_clear_notifications_summary),
                    defaultValue = true,
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
    }
}

@Composable
fun StatusBarContent(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    Column(
        modifier =
            modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        PreferenceGroup(title = stringResource(R.string.status_bar_icons)) {
            item {
                ClickablePreference(
                    title = stringResource(R.string.status_bar_tuner),
                    summary = stringResource(R.string.status_bar_tuner_summary),
                    icon = Icons.Default.Tune,
                    showExternalIcon = true,
                    onClick = {
                        val intent =
                            Intent("com.android.settings.action.STATUS_BAR_TUNER").apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                        context.startActivity(intent)
                    },
                )
            }
        }

        StatusBarClockSection()

        Spacer(modifier = Modifier.height(16.dp))

        StatusBarLogoPreferences()

        Spacer(modifier = Modifier.height(32.dp))
    }
}
