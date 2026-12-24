package com.darkxwn.labtrack.ui.screens

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Colorize
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.model.AnimationSpeedRange
import com.darkxwn.labtrack.domain.model.AppFont
import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.AppThemeMode
import com.darkxwn.labtrack.domain.model.BaseAccentColor
import com.darkxwn.labtrack.domain.model.BottomBarAnimationStyle
import com.darkxwn.labtrack.domain.model.BottomBarStyle
import com.darkxwn.labtrack.domain.model.FontScaleRange
import com.darkxwn.labtrack.domain.model.LiquidGlassLevel
import com.darkxwn.labtrack.domain.model.PaletteStyle
import com.darkxwn.labtrack.domain.model.ScreenAnimationStyle
import com.darkxwn.labtrack.ui.components.ColorPickerDialog
import com.darkxwn.labtrack.ui.components.LabTrackDropdownCapsule
import com.darkxwn.labtrack.ui.components.LabTrackDropdownOption
import com.darkxwn.labtrack.ui.components.LabTrackSegmentedControl
import com.darkxwn.labtrack.ui.components.LabTrackSubmenuScreen
import com.darkxwn.labtrack.ui.theme.fontFamilyFor
import com.darkxwn.labtrack.ui.theme.rememberWallpaperSeedColorArgb
import kotlin.math.roundToInt

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ThemeSettingsScreen(
    settings: AppSettings,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onPureBlackChange: (Boolean) -> Unit,
    onUseDynamicColorChange: (Boolean) -> Unit,
    onSelectWallpaperSeedColor: () -> Unit,
    onSelectAccentColor: (Long) -> Unit,
    onAddCustomAccentColor: (Long) -> Unit,
    onRemoveCustomAccentColor: (Long) -> Unit,
    onPaletteStyleChange: (PaletteStyle) -> Unit,
    onAppFontChange: (AppFont) -> Unit,
    onUseSystemFontScaleChange: (Boolean) -> Unit,
    onFontScalePercentChange: (Int) -> Unit,
    onBottomBarStyleChange: (BottomBarStyle) -> Unit,
    onLiquidGlassLevelChange: (LiquidGlassLevel) -> Unit,
    onScreenAnimationStyleChange: (ScreenAnimationStyle) -> Unit,
    onBottomBarAnimationStyleChange: (BottomBarAnimationStyle) -> Unit,
    onAnimationSpeedPercentChange: (Int) -> Unit,
    systemAnimationsDisabled: Boolean = false,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showColorPicker by remember { mutableStateOf(false) }
    var fontMenuExpanded by remember { mutableStateOf(false) }
    val wallpaperSeedArgb = rememberWallpaperSeedColorArgb()

    LabTrackSubmenuScreen(
        title = stringResource(R.string.settings_theme_screen_title),
        liquidGlassLevel = settings.liquidGlassLevel,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            ExternalSectionTitle(stringResource(R.string.theme_section_appearance))
            ThemeOptionCard {
                LabTrackSegmentedControl(
                    options = listOf(
                        AppThemeMode.SYSTEM to stringResource(R.string.theme_auto),
                        AppThemeMode.LIGHT to stringResource(R.string.theme_light),
                        AppThemeMode.DARK to stringResource(R.string.theme_dark)
                    ),
                    selected = settings.themeMode,
                    onSelect = onThemeModeChange
                )
            }

            ExternalSectionTitle(stringResource(R.string.theme_section_pure_black))
            ThemeOptionCard {
                LabTrackSegmentedControl(
                    options = listOf(
                        false to stringResource(R.string.theme_black_standard),
                        true to stringResource(R.string.theme_black_pure)
                    ),
                    selected = settings.pureBlack,
                    onSelect = onPureBlackChange
                )
            }

            ExternalSectionTitle(stringResource(R.string.theme_section_color))
            ThemeOptionCard {
                val supportsDynamicColor = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
                val manualColorEnabled = !supportsDynamicColor || !settings.useDynamicColor

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    if (supportsDynamicColor) {
                        var sourceMenuExpanded by remember { mutableStateOf(false) }
                        val sourceOptions = listOf(
                            LabTrackDropdownOption(true, stringResource(R.string.theme_color_source_wallpaper)),
                            LabTrackDropdownOption(false, stringResource(R.string.theme_color_source_custom))
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(MaterialTheme.shapes.small)
                                .clickable(role = Role.DropdownList) { sourceMenuExpanded = true }
                                .padding(horizontal = 4.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.theme_color_source_label),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            LabTrackDropdownCapsule(
                                options = sourceOptions,
                                selected = settings.useDynamicColor,
                                onSelect = onUseDynamicColorChange,
                                expanded = sourceMenuExpanded,
                                onExpandedChange = { sourceMenuExpanded = it }
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    }

                    FlowRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (manualColorEnabled) 1f else 0.38f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (wallpaperSeedArgb != null) {
                            WallpaperAccentSwatchCircle(
                                argb = wallpaperSeedArgb,
                                selected = settings.useWallpaperSeedColor,
                                enabled = manualColorEnabled,
                                onSelect = onSelectWallpaperSeedColor
                            )
                        }
                        BaseAccentColor.entries.forEach { preset ->
                            AccentSwatchCircle(
                                argb = preset.argb,
                                selected = (!settings.useWallpaperSeedColor || wallpaperSeedArgb == null) &&
                                    settings.accentColorArgb == preset.argb,
                                enabled = manualColorEnabled,
                                removable = false,
                                onSelect = { onSelectAccentColor(preset.argb) },
                                onRemove = {}
                            )
                        }
                        settings.customAccentColors.forEach { customArgb ->
                            AccentSwatchCircle(
                                argb = customArgb,
                                selected = (!settings.useWallpaperSeedColor || wallpaperSeedArgb == null) &&
                                    settings.accentColorArgb == customArgb,
                                enabled = manualColorEnabled,
                                removable = true,
                                onSelect = { onSelectAccentColor(customArgb) },
                                onRemove = { onRemoveCustomAccentColor(customArgb) }
                            )
                        }
                        AddAccentSwatchButton(
                            enabled = manualColorEnabled,
                            onClick = { showColorPicker = true }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

                    var paletteMenuExpanded by remember { mutableStateOf(false) }
                    val paletteOptions = listOf(
                        LabTrackDropdownOption(PaletteStyle.VIBRANT, stringResource(R.string.palette_style_vibrant)),
                        LabTrackDropdownOption(PaletteStyle.TINTED, stringResource(R.string.palette_style_tinted)),
                        LabTrackDropdownOption(PaletteStyle.SOFT, stringResource(R.string.palette_style_soft)),
                        LabTrackDropdownOption(PaletteStyle.MONOCHROME, stringResource(R.string.palette_style_monochrome))
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (manualColorEnabled) 1f else 0.38f)
                            .clip(MaterialTheme.shapes.small)
                            .clickable(enabled = manualColorEnabled, role = Role.DropdownList) { paletteMenuExpanded = true }
                            .padding(horizontal = 4.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.theme_palette_style_label),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        LabTrackDropdownCapsule(
                            options = paletteOptions,
                            selected = settings.paletteStyle,
                            onSelect = onPaletteStyleChange,
                            expanded = paletteMenuExpanded && manualColorEnabled,
                            onExpandedChange = { paletteMenuExpanded = it },
                            enabled = manualColorEnabled
                        )
                    }
                }
            }

            ExternalSectionTitle(stringResource(R.string.theme_section_font))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                val fontOptions = listOf(
                    LabTrackDropdownOption(AppFont.SYSTEM, stringResource(R.string.font_system), fontFamily = fontFamilyFor(AppFont.SYSTEM)),
                    LabTrackDropdownOption(AppFont.ROBOTO, stringResource(R.string.font_roboto), fontFamily = fontFamilyFor(AppFont.ROBOTO)),
                    LabTrackDropdownOption(AppFont.INTER, stringResource(R.string.font_inter), fontFamily = fontFamilyFor(AppFont.INTER)),
                    LabTrackDropdownOption(AppFont.NUNITO_SANS, stringResource(R.string.font_nunito_sans), fontFamily = fontFamilyFor(AppFont.NUNITO_SANS))
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(role = Role.DropdownList) { fontMenuExpanded = true }
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Rounded.TextFields, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(14.dp))
                    Text(
                        text = stringResource(R.string.theme_section_font),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    LabTrackDropdownCapsule(
                        options = fontOptions,
                        selected = settings.appFont,
                        onSelect = onAppFontChange,
                        expanded = fontMenuExpanded,
                        onExpandedChange = { fontMenuExpanded = it }
                    )
                }
            }

            ExternalSectionTitle(stringResource(R.string.theme_section_font_scale))
            ThemeOptionCard {
                val minScale = FontScaleRange.MIN_PERCENT.toFloat()
                val maxScale = FontScaleRange.MAX_PERCENT.toFloat()
                val stepSize = FontScaleRange.STEP_PERCENT
                val systemPercent = (LocalDensity.current.fontScale * 100f).roundToInt()
                var sliderPercent by remember(settings.fontScalePercent) {
                    mutableFloatStateOf(FontScaleRange.clamp(settings.fontScalePercent).toFloat())
                }
                val displayedPercent = if (settings.useSystemFontScale) systemPercent else sliderPercent.roundToInt()

                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    LabTrackSegmentedControl(
                        options = listOf(
                            true to stringResource(R.string.font_scale_system),
                            false to stringResource(R.string.font_scale_custom)
                        ),
                        selected = settings.useSystemFontScale,
                        onSelect = onUseSystemFontScaleChange
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.font_scale_size_label),
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (settings.useSystemFontScale) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$displayedPercent%",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (settings.useSystemFontScale) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = if (settings.useSystemFontScale) FontScaleRange.clamp(systemPercent).toFloat() else FontScaleRange.clamp(sliderPercent.roundToInt()).toFloat(),
                            onValueChange = { raw ->
                                sliderPercent = FontScaleRange.clamp(
                                    ((raw - minScale) / stepSize).roundToInt() * stepSize + FontScaleRange.MIN_PERCENT
                                ).toFloat()
                            },
                            onValueChangeFinished = {
                                val target = FontScaleRange.clamp(sliderPercent.roundToInt())
                                if (target != settings.fontScalePercent) onFontScalePercentChange(target)
                            },
                            enabled = !settings.useSystemFontScale,
                            valueRange = minScale..maxScale,
                            steps = 7,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${FontScaleRange.MIN_PERCENT}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text("${FontScaleRange.MAX_PERCENT}%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
            }

            ExternalSectionTitle(stringResource(R.string.theme_section_bottom_bar))
            ThemeOptionCard {
                LabTrackSegmentedControl(
                    options = listOf(
                        BottomBarStyle.PINNED to stringResource(R.string.theme_bar_pinned),
                        BottomBarStyle.FLOATING to stringResource(R.string.theme_bar_floating)
                    ),
                    selected = settings.bottomBarStyle,
                    onSelect = onBottomBarStyleChange
                )
            }

            ExternalSectionTitle(stringResource(R.string.theme_section_liquid_glass))
            ThemeOptionCard {
                LabTrackSegmentedControl(
                    options = listOf(
                        LiquidGlassLevel.NONE to stringResource(R.string.theme_glass_none),
                        LiquidGlassLevel.STANDARD to stringResource(R.string.theme_glass_standard),
                        LiquidGlassLevel.MAXIMUM to stringResource(R.string.theme_glass_maximum)
                    ),
                    selected = settings.liquidGlassLevel,
                    onSelect = onLiquidGlassLevelChange
                )
            }

            ExternalSectionTitle(stringResource(R.string.theme_section_animations))
            ThemeOptionCard {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    val effectiveScreenAnim = if (systemAnimationsDisabled) ScreenAnimationStyle.NONE else settings.screenAnimationStyle
                    val effectiveBottomBarAnim = if (systemAnimationsDisabled) BottomBarAnimationStyle.NONE else settings.bottomBarAnimationStyle
                    ThemeDropdownRow(
                        label = stringResource(R.string.theme_screen_animation_label),
                        options = listOf(
                            ScreenAnimationStyle.NONE to stringResource(R.string.screen_anim_none),
                            ScreenAnimationStyle.SLIDE to stringResource(R.string.screen_anim_slide),
                            ScreenAnimationStyle.FADE to stringResource(R.string.screen_anim_fade),
                            ScreenAnimationStyle.SPRING to stringResource(R.string.screen_anim_spring)
                        ),
                        selected = effectiveScreenAnim,
                        enabled = !systemAnimationsDisabled,
                        onSelect = onScreenAnimationStyleChange
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
                    ThemeDropdownRow(
                        label = stringResource(R.string.theme_bottom_bar_animation_label),
                        options = listOf(
                            BottomBarAnimationStyle.NONE to stringResource(R.string.bottom_bar_anim_none),
                            BottomBarAnimationStyle.SLIDE to stringResource(R.string.bottom_bar_anim_slide),
                            BottomBarAnimationStyle.FADE to stringResource(R.string.bottom_bar_anim_fade),
                            BottomBarAnimationStyle.SPRING to stringResource(R.string.bottom_bar_anim_spring)
                        ),
                        selected = effectiveBottomBarAnim,
                        enabled = !systemAnimationsDisabled,
                        onSelect = onBottomBarAnimationStyleChange
                    )
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))

                    val speedEnabled = !systemAnimationsDisabled && (
                        settings.screenAnimationStyle != ScreenAnimationStyle.NONE ||
                            settings.bottomBarAnimationStyle != BottomBarAnimationStyle.NONE
                        )
                    val minSpeed = AnimationSpeedRange.MIN_PERCENT.toFloat()
                    val maxSpeed = AnimationSpeedRange.MAX_PERCENT.toFloat()
                    val speedStep = AnimationSpeedRange.STEP_PERCENT
                    var speedSliderPercent by remember(settings.animationSpeedPercent) {
                        mutableFloatStateOf(AnimationSpeedRange.clamp(settings.animationSpeedPercent).toFloat())
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = stringResource(R.string.theme_animation_speed_label),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                                color = if (speedEnabled) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = AnimationSpeedRange.formatMultiplier(speedSliderPercent.roundToInt()),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = if (speedEnabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Slider(
                            value = AnimationSpeedRange.clamp(speedSliderPercent.roundToInt()).toFloat(),
                            onValueChange = { raw ->
                                speedSliderPercent = AnimationSpeedRange.clamp(
                                    ((raw - minSpeed) / speedStep).roundToInt() * speedStep + AnimationSpeedRange.MIN_PERCENT
                                ).toFloat()
                            },
                            onValueChangeFinished = {
                                val target = AnimationSpeedRange.clamp(speedSliderPercent.roundToInt())
                                if (target != settings.animationSpeedPercent) onAnimationSpeedPercentChange(target)
                            },
                            enabled = speedEnabled,
                            valueRange = minSpeed..maxSpeed,
                            steps = 5,
                            modifier = Modifier.fillMaxWidth()
                        )
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(AnimationSpeedRange.formatMultiplier(AnimationSpeedRange.MIN_PERCENT), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(AnimationSpeedRange.formatMultiplier(AnimationSpeedRange.MAX_PERCENT), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                    if (systemAnimationsDisabled) {
                        Text(
                            text = stringResource(R.string.theme_animation_system_disabled_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
        }
    }

    if (showColorPicker) {
        ColorPickerDialog(
            initialColorArgb = settings.accentColorArgb,
            onDismiss = { showColorPicker = false },
            onConfirm = { pickedArgb ->
                showColorPicker = false
                onAddCustomAccentColor(pickedArgb)
            }
        )
    }
}

@Composable
private fun ExternalSectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )
}

@Composable
private fun <T> ThemeDropdownRow(
    label: String,
    options: List<Pair<T, String>>,
    selected: T,
    onSelect: (T) -> Unit,
    enabled: Boolean = true
) {
    var expanded by remember { mutableStateOf(false) }
    val dropdownOptions = remember(options) {
        options.map { (value, optionLabel) -> LabTrackDropdownOption(value, optionLabel) }
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.42f)
            .clip(MaterialTheme.shapes.small)
            .clickable(enabled = enabled, role = Role.DropdownList) { expanded = true }
            .padding(horizontal = 4.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(12.dp))
        LabTrackDropdownCapsule(
            options = dropdownOptions,
            selected = selected,
            onSelect = onSelect,
            expanded = expanded && enabled,
            onExpandedChange = { expanded = it },
            enabled = enabled
        )
    }
}

@Composable
private fun ThemeOptionCard(content: @Composable () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
        Box(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            content()
        }
    }
}

@Composable
private fun WallpaperAccentSwatchCircle(
    argb: Long,
    selected: Boolean,
    enabled: Boolean,
    onSelect: () -> Unit
) {
    val swatchColor = Color(argb)
    val checkTint = if (swatchColor.luminance() > 0.52f) Color(0xFF111413) else Color.White
    val ringColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    val label = stringResource(R.string.theme_wallpaper_seed_cd)

    Box(modifier = Modifier.size(44.dp)) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) ringColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    shape = CircleShape
                )
                .padding(3.dp)
                .clip(CircleShape)
                .background(swatchColor)
                .semantics { contentDescription = label }
                .clickable(enabled = enabled, role = Role.Button, onClick = onSelect),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    tint = checkTint,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(18.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Rounded.Colorize,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(11.dp)
            )
        }
    }
}

@Composable
private fun AccentSwatchCircle(
    argb: Long,
    selected: Boolean,
    enabled: Boolean,
    removable: Boolean,
    onSelect: () -> Unit,
    onRemove: () -> Unit
) {
    val swatchColor = Color(argb)
    val checkTint = if (swatchColor.luminance() > 0.52f) Color(0xFF111413) else Color.White
    val ringColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent

    Box(modifier = Modifier.size(44.dp)) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .border(
                    width = if (selected) 2.5.dp else 1.dp,
                    color = if (selected) ringColor else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                    shape = CircleShape
                )
                .padding(3.dp)
                .clip(CircleShape)
                .background(swatchColor)
                .clickable(enabled = enabled, role = Role.Button, onClick = onSelect),
            contentAlignment = Alignment.Center
        ) {
            if (selected) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = checkTint, modifier = Modifier.size(18.dp))
            }
        }
        if (removable) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(18.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .border(1.dp, MaterialTheme.colorScheme.outlineVariant, CircleShape)
                    .clickable(enabled = enabled, role = Role.Button, onClick = onRemove),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_delete), tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(11.dp))
            }
        }
    }
}

@Composable
private fun AddAccentSwatchButton(enabled: Boolean, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Rounded.Add, contentDescription = stringResource(R.string.color_picker_title), tint = MaterialTheme.colorScheme.onSurface)
    }
}
