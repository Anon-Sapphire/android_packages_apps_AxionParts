/*
 * Copyright (C) 2027 AxionOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.axion.axionparts.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.axion.axionparts.R
import com.android.axion.compose.preferences.BasePreference
import com.android.axion.compose.preferences.ExpressiveSwitch
import com.android.axion.compose.preferences.LocalPreferencePosition
import com.android.axion.compose.preferences.PreferencePosition
import com.android.axion.compose.preferences.PreferenceTokens
import com.android.axion.compose.preferences.preferenceShape

private val CardShape = RoundedCornerShape(28.dp)
private val PictureShape = RoundedCornerShape(18.dp)

/** A card with a picture of its feature. With [checked] it is a switch, too. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun PictureCard(
    title: String,
    subtitle: String,
    art: FeatureArt,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    pictureHeight: Dp = 112.dp,
    checked: Boolean? = null,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxHeight(),
        shape = CardShape,
        color = colors.surfaceBright,
        onClick = onClick,
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
            FeaturePicture(
                art = art,
                active = checked != false,
                modifier =
                    Modifier.fillMaxWidth()
                        .height(pictureHeight)
                        .clip(PictureShape)
                        .background(colors.surfaceContainerHigh),
            )
            Spacer(modifier = Modifier.height(10.dp))
            CardText(title, subtitle, Modifier.padding(horizontal = 4.dp))
            if (checked != null) {
                Spacer(modifier = Modifier.weight(1f))
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text =
                            stringResource(
                                if (checked) R.string.feature_state_on
                                else R.string.feature_state_off
                            ),
                        style = MaterialTheme.typography.labelMedium,
                        color = if (checked) colors.primary else colors.onSurfaceVariant,
                    )
                    ExpressiveSwitch(checked = checked, onCheckedChange = { onClick() })
                }
            }
            Spacer(modifier = Modifier.height(4.dp))
        }
    }
}

/** Two cards side by side, as high as the higher one. */
@Composable
fun CardRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(IntrinsicSize.Max),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content,
    )
}

/** The same over the whole width, with the picture beside the text. */
@Composable
fun WidePictureCard(
    title: String,
    subtitle: String,
    art: FeatureArt,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = CardShape,
        color = colors.surfaceBright,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            FeaturePicture(
                art = art,
                modifier =
                    Modifier.weight(.45f)
                        .height(112.dp)
                        .clip(PictureShape)
                        .background(colors.surfaceContainerHigh),
            )
            Spacer(modifier = Modifier.width(16.dp))
            CardText(title, subtitle, Modifier.weight(.55f))
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun CardText(title: String, subtitle: String, modifier: Modifier) {
    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleSmallEmphasized.copy(fontSize = 15.5.sp),
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = subtitle,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** A few short choices side by side, for a preference group. */
@Composable
fun ChoicePreference(
    title: String,
    options: List<Pair<String, String>>,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    position: PreferencePosition = LocalPreferencePosition.current,
) {
    val colors = MaterialTheme.colorScheme
    PreferenceBox(title, enabled, position, modifier) {
        Row(
            modifier =
                Modifier.fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(colors.surfaceContainerHigh)
                    .padding(4.dp)
                    .selectableGroup(),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            options.forEach { (key, label) ->
                val selected = key == value
                Box(
                    modifier =
                        Modifier.weight(1f)
                            .heightIn(min = 40.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(if (selected) colors.primary else Color.Transparent)
                            .selectable(
                                selected = selected,
                                enabled = enabled,
                                role = Role.RadioButton,
                                onClick = { if (!selected) onValueChange(key) },
                            )
                            .padding(horizontal = 6.dp, vertical = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (selected) colors.onPrimary else colors.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

class StyleOption(val key: String, val label: String, val art: FeatureArt)

/** Styles to choose from by their pictures. */
@Composable
fun StylePicker(
    options: List<StyleOption>,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    pictureHeight: Dp = 104.dp,
    enabled: Boolean = true,
    container: Color = MaterialTheme.colorScheme.surfaceBright,
) {
    val colors = MaterialTheme.colorScheme
    val small = options.size > 3
    val shape = RoundedCornerShape(if (small) 16.dp else 22.dp)
    Row(
        modifier = modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(if (small) 6.dp else 10.dp),
    ) {
        options.forEach { option ->
            val selected = option.key == value
            Column(
                modifier =
                    Modifier.weight(1f)
                        .clip(shape)
                        .background(if (selected) colors.primaryContainer else container)
                        .then(
                            if (selected) Modifier.border(2.dp, colors.primary, shape) else Modifier
                        )
                        .selectable(
                            selected = selected,
                            enabled = enabled,
                            role = Role.RadioButton,
                            onClick = { if (!selected) onValueChange(option.key) },
                        )
                        .padding(vertical = 8.dp, horizontal = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                FeaturePicture(
                    art = option.art,
                    modifier =
                        if (small) {
                            Modifier.fillMaxWidth().height(pictureHeight)
                        } else {
                            Modifier.fillMaxWidth()
                                .padding(horizontal = 6.dp)
                                .height(pictureHeight)
                                .clip(RoundedCornerShape(16.dp))
                                .background(
                                    if (selected) colors.primary.copy(alpha = .14f)
                                    else colors.surfaceContainerHigh
                                )
                        },
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = option.label,
                    style =
                        if (small) MaterialTheme.typography.labelSmall
                        else MaterialTheme.typography.labelLarge,
                    color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

/** [StylePicker] with a title, as one row of a preference group. */
@Composable
fun StylePickerPreference(
    title: String,
    options: List<StyleOption>,
    value: String,
    onValueChange: (String) -> Unit,
    enabled: Boolean = true,
    position: PreferencePosition = LocalPreferencePosition.current,
) {
    PreferenceBox(title, enabled, position) {
        StylePicker(
            options = options,
            value = value,
            onValueChange = onValueChange,
            pictureHeight = 52.dp,
            container = MaterialTheme.colorScheme.surfaceContainerHigh,
            enabled = enabled,
        )
    }
}

@Composable
private fun PreferenceBox(
    title: String,
    enabled: Boolean,
    position: PreferencePosition,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Column(
        modifier =
            modifier
                .fillMaxWidth()
                .clip(preferenceShape(position))
                .background(MaterialTheme.colorScheme.surfaceBright)
                .padding(
                    horizontal = PreferenceTokens.PaddingHorizontal,
                    vertical = PreferenceTokens.PaddingVertical,
                )
                .alpha(if (enabled) 1f else 0.38f)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Spacer(modifier = Modifier.height(10.dp))
        content()
    }
}

/** A colour setting that shows its colour. */
@Composable
fun ColorPreference(title: String, color: Color, onClick: () -> Unit, enabled: Boolean = true) {
    BasePreference(
        title = title,
        enabled = enabled,
        modifier = Modifier.clickable(enabled = enabled, onClick = onClick),
        widget = {
            Box(
                modifier =
                    Modifier.size(32.dp)
                        .alpha(if (enabled) 1f else 0.38f)
                        .border(1.5.dp, MaterialTheme.colorScheme.outline, CircleShape)
                        .padding(4.dp)
                        .clip(CircleShape)
                        .background(color)
            )
        },
    )
}

/** Slides between a page and the pages behind it. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
fun <T> SubPages(
    page: T,
    isForward: (from: T, to: T) -> Boolean,
    label: String,
    content: @Composable (T) -> Unit,
) {
    val motionScheme = MaterialTheme.motionScheme
    AnimatedContent(
        targetState = page,
        transitionSpec = {
            val forward = isForward(initialState, targetState)
            (slideInHorizontally(motionScheme.defaultSpatialSpec()) { if (forward) it else -it / 3 } +
                    fadeIn(motionScheme.defaultEffectsSpec()))
                .togetherWith(
                    slideOutHorizontally(motionScheme.defaultSpatialSpec()) {
                        if (forward) -it / 3 else it
                    } + fadeOut(motionScheme.defaultEffectsSpec())
                )
        },
        label = label,
    ) {
        content(it)
    }
}
