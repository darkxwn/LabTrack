package com.darkxwn.labtrack.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.logic.NotificationScheduleCalculator
import com.darkxwn.labtrack.domain.logic.TimeFormat
import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.NotificationTimeMode
import com.darkxwn.labtrack.domain.model.NotifyTime
import com.darkxwn.labtrack.domain.model.NotifyTimeDefaults
import com.darkxwn.labtrack.domain.model.QuietHoursBehavior
import com.darkxwn.labtrack.ui.components.LabTrackDropdownCapsule
import com.darkxwn.labtrack.ui.components.LabTrackDropdownOption
import com.darkxwn.labtrack.ui.components.LabTrackSegmentedControl
import com.darkxwn.labtrack.ui.components.LabTrackSubmenuScreen

private sealed interface RuleTimePickerTarget {
    data object BeforeDay : RuleTimePickerTarget
    data class ManualSlot(val index: Int) : RuleTimePickerTarget
    data object RuleMorning : RuleTimePickerTarget
    data object RuleEvening : RuleTimePickerTarget
    data object QuietStart : RuleTimePickerTarget
    data object QuietEnd : RuleTimePickerTarget
}

private enum class OffsetDialogTarget {
    QUIET_HOURS,
    BEFORE_CLASS,
    AFTER_CLASS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationRulesScreen(
    settings: AppSettings,
    onNotifyDaysBeforeChange: (Int) -> Unit,
    onBeforeDayNotifyTimeChange: (Int, Int) -> Unit,
    onNotificationTimeModeChange: (NotificationTimeMode) -> Unit,
    onManualNotifyCountChange: (Int) -> Unit,
    onManualNotifyTimeChange: (Int, NotifyTime) -> Unit,
    onRuleNotifyMorningChange: (Boolean) -> Unit,
    onRuleNotifyMorningTimeChange: (Int, Int) -> Unit,
    onRuleNotifyEveningChange: (Boolean) -> Unit,
    onRuleNotifyEveningTimeChange: (Int, Int) -> Unit,
    onRuleNotifyBeforeClassChange: (Boolean) -> Unit,
    onRuleBeforeClassOffsetMinutesChange: (Int) -> Unit,
    onRuleNotifyAfterClassChange: (Boolean) -> Unit,
    onRuleAfterClassOffsetMinutesChange: (Int) -> Unit,
    onQuietHoursEnabledChange: (Boolean) -> Unit,
    onQuietHoursRangeChange: (Int, Int, Int, Int) -> Unit,
    onQuietHoursBehaviorChange: (QuietHoursBehavior) -> Unit,
    onQuietHoursOffsetMinutesChange: (Int) -> Unit,
    onTestNotificationClick: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activePicker by remember { mutableStateOf<RuleTimePickerTarget?>(null) }
    var offsetDialogTarget by remember { mutableStateOf<OffsetDialogTarget?>(null) }
    var modeMenuExpanded by remember { mutableStateOf(false) }

    LabTrackSubmenuScreen(
        title = stringResource(R.string.settings_notification_rules),
        liquidGlassLevel = settings.liquidGlassLevel,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Reminders BEFORE the class day (days ahead + single convenient time)
            RuleSectionTitle(stringResource(R.string.notification_before_day_section))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                val daysBefore = settings.notifyDaysBefore.coerceIn(
                    NotifyTimeDefaults.MIN_DAYS_BEFORE,
                    NotifyTimeDefaults.MAX_DAYS_BEFORE
                )
                val beforeTimeEnabled = daysBefore > 0
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Event, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.notification_days_before_title),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = when (daysBefore) {
                                    0 -> stringResource(R.string.notification_days_before_zero_hint)
                                    1 -> stringResource(R.string.notification_days_before_one_hint)
                                    else -> stringResource(R.string.notification_days_before_many_hint, daysBefore)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        CompactStepper(
                            value = daysBefore,
                            min = NotifyTimeDefaults.MIN_DAYS_BEFORE,
                            max = NotifyTimeDefaults.MAX_DAYS_BEFORE,
                            onChange = onNotifyDaysBeforeChange
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (beforeTimeEnabled) 1f else 0.42f)
                            .clickable(enabled = beforeTimeEnabled, role = Role.Button) {
                                activePicker = RuleTimePickerTarget.BeforeDay
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Schedule, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.notification_before_day_time_title),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = stringResource(R.string.notification_before_day_time_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = TimeFormat.formatTime(settings.beforeDayNotifyHour, settings.beforeDayNotifyMinute),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 2. Reminders ON the class day (Manual / By rules)
            RuleSectionTitle(stringResource(R.string.notification_on_day_section))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    val modeOptions = listOf(
                        LabTrackDropdownOption(
                            value = NotificationTimeMode.MANUAL,
                            label = stringResource(R.string.notification_mode_manual)
                        ),
                        LabTrackDropdownOption(
                            value = NotificationTimeMode.RULES,
                            label = stringResource(R.string.notification_mode_rules)
                        )
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.small)
                            .clickable(role = Role.DropdownList) { modeMenuExpanded = true }
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.notification_time_mode_label),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        LabTrackDropdownCapsule(
                            options = modeOptions,
                            selected = settings.notificationTimeMode,
                            onSelect = onNotificationTimeModeChange,
                            expanded = modeMenuExpanded,
                            onExpandedChange = { modeMenuExpanded = it }
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )

                    AnimatedContent(
                        targetState = settings.notificationTimeMode,
                        transitionSpec = { fadeIn() togetherWith fadeOut() },
                        label = "notificationTimeMode"
                    ) { mode ->
                        if (mode == NotificationTimeMode.MANUAL) {
                            val manualCount = settings.manualNotifyCount.coerceIn(
                                NotifyTimeDefaults.MIN_MANUAL_COUNT,
                                NotifyTimeDefaults.MAX_MANUAL_COUNT
                            )
                            val slots = remember(settings.manualNotifyTimes, manualCount) {
                                NotifyTimeDefaults.normalizeManualTimes(settings.manualNotifyTimes).take(manualCount)
                            }
                            val timeFontSize = when (manualCount) {
                                1 -> 20.sp
                                2 -> 18.sp
                                3 -> 17.sp
                                else -> 15.sp
                            }
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = stringResource(R.string.add_work_count_label),
                                        style = MaterialTheme.typography.bodyLarge,
                                        fontWeight = FontWeight.Medium
                                    )
                                    CompactStepper(
                                        value = manualCount,
                                        min = NotifyTimeDefaults.MIN_MANUAL_COUNT,
                                        max = NotifyTimeDefaults.MAX_MANUAL_COUNT,
                                        onChange = onManualNotifyCountChange
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    slots.forEachIndexed { idx, notifyTime ->
                                        Surface(
                                            onClick = { activePicker = RuleTimePickerTarget.ManualSlot(idx) },
                                            shape = RoundedCornerShape(14.dp),
                                            color = MaterialTheme.colorScheme.primaryContainer,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            Text(
                                                text = TimeFormat.formatTime(notifyTime.hour, notifyTime.minute),
                                                style = MaterialTheme.typography.titleMedium.copy(fontSize = timeFontSize),
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Clip,
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 4.dp, vertical = 13.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        } else {
                            val scheduleEnabled = settings.classScheduleEnabled
                            Column(modifier = Modifier.fillMaxWidth()) {
                                RuleTimeSwitchRow(
                                    icon = Icons.Rounded.WbSunny,
                                    title = stringResource(R.string.notification_rule_morning),
                                    hour = settings.ruleNotifyMorningHour,
                                    minute = settings.ruleNotifyMorningMinute,
                                    checked = settings.ruleNotifyMorning,
                                    onCheckedChange = onRuleNotifyMorningChange,
                                    onTimeClick = { activePicker = RuleTimePickerTarget.RuleMorning }
                                )
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                RuleTimeSwitchRow(
                                    icon = Icons.Rounded.NightsStay,
                                    title = stringResource(R.string.notification_rule_evening),
                                    hour = settings.ruleNotifyEveningHour,
                                    minute = settings.ruleNotifyEveningMinute,
                                    checked = settings.ruleNotifyEvening,
                                    onCheckedChange = onRuleNotifyEveningChange,
                                    onTimeClick = { activePicker = RuleTimePickerTarget.RuleEvening }
                                )
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                RuleOffsetSwitchRow(
                                    icon = Icons.Rounded.Schedule,
                                    title = stringResource(R.string.notification_rule_before_class),
                                    subtitle = if (scheduleEnabled) {
                                        stringResource(
                                            R.string.notification_rule_before_class_offset_desc,
                                            formatOffsetMinutes(settings.ruleBeforeClassOffsetMinutes)
                                        )
                                    } else {
                                        stringResource(R.string.notification_rule_requires_schedule)
                                    },
                                    offsetText = formatOffsetMinutes(settings.ruleBeforeClassOffsetMinutes),
                                    checked = scheduleEnabled && settings.ruleNotifyBeforeClass,
                                    enabled = scheduleEnabled,
                                    onCheckedChange = onRuleNotifyBeforeClassChange,
                                    onOffsetClick = { offsetDialogTarget = OffsetDialogTarget.BEFORE_CLASS }
                                )
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                RuleOffsetSwitchRow(
                                    icon = Icons.Rounded.Schedule,
                                    title = stringResource(R.string.notification_rule_after_class),
                                    subtitle = if (scheduleEnabled) {
                                        stringResource(
                                            R.string.notification_rule_after_class_offset_desc,
                                            formatOffsetMinutes(settings.ruleAfterClassOffsetMinutes)
                                        )
                                    } else {
                                        stringResource(R.string.notification_rule_requires_schedule)
                                    },
                                    offsetText = formatOffsetMinutes(settings.ruleAfterClassOffsetMinutes),
                                    checked = scheduleEnabled && settings.ruleNotifyAfterClass,
                                    enabled = scheduleEnabled,
                                    onCheckedChange = onRuleNotifyAfterClassChange,
                                    onOffsetClick = { offsetDialogTarget = OffsetDialogTarget.AFTER_CLASS }
                                )
                            }
                        }
                    }
                }
            }

            // 3. Quiet hours
            RuleSectionTitle(stringResource(R.string.notification_quiet_hours_section))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    RuleSwitchRow(
                        icon = Icons.Rounded.DoNotDisturbOn,
                        title = stringResource(R.string.notification_quiet_hours_title),
                        subtitle = stringResource(R.string.notification_quiet_hours_desc),
                        checked = settings.quietHoursEnabled,
                        onCheckedChange = onQuietHoursEnabledChange
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (settings.quietHoursEnabled) 1f else 0.42f)
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        QuietTimeEndpointCard(
                            label = stringResource(R.string.notification_quiet_from),
                            hour = settings.quietHoursStartHour,
                            minute = settings.quietHoursStartMinute,
                            enabled = settings.quietHoursEnabled,
                            onClick = { activePicker = RuleTimePickerTarget.QuietStart },
                            modifier = Modifier.weight(1f)
                        )
                        QuietTimeEndpointCard(
                            label = stringResource(R.string.notification_quiet_to),
                            hour = settings.quietHoursEndHour,
                            minute = settings.quietHoursEndMinute,
                            enabled = settings.quietHoursEnabled,
                            onClick = { activePicker = RuleTimePickerTarget.QuietEnd },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    val targetTime = NotificationScheduleCalculator.previewAdjustedTime(
                        settings.quietHoursStartHour,
                        settings.quietHoursStartMinute,
                        settings.quietHoursEndHour,
                        settings.quietHoursEndMinute,
                        settings.quietHoursBehavior,
                        settings.quietHoursOffsetMinutes
                    )
                    val targetTimeText = TimeFormat.formatTime(targetTime.hour, targetTime.minute)
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .alpha(if (settings.quietHoursEnabled) 1f else 0.42f)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = stringResource(R.string.notification_quiet_behavior_label),
                            style = MaterialTheme.typography.labelLarge
                        )
                        LabTrackSegmentedControl(
                            options = listOf(
                                QuietHoursBehavior.BEFORE to stringResource(R.string.notification_quiet_before),
                                QuietHoursBehavior.AFTER to stringResource(R.string.notification_quiet_after)
                            ),
                            selected = settings.quietHoursBehavior,
                            onSelect = onQuietHoursBehaviorChange,
                            enabled = settings.quietHoursEnabled
                        )
                        Text(
                            text = stringResource(
                                if (settings.quietHoursBehavior == QuietHoursBehavior.BEFORE) {
                                    R.string.notification_quiet_before_hint
                                } else {
                                    R.string.notification_quiet_after_hint
                                },
                                targetTimeText
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    RuleOffsetValueRow(
                        label = stringResource(
                            if (settings.quietHoursBehavior == QuietHoursBehavior.BEFORE) {
                                R.string.notification_quiet_offset_before_label
                            } else {
                                R.string.notification_quiet_offset_after_label
                            }
                        ),
                        valueText = formatOffsetMinutes(settings.quietHoursOffsetMinutes),
                        enabled = settings.quietHoursEnabled,
                        onClick = { offsetDialogTarget = OffsetDialogTarget.QUIET_HOURS }
                    )
                }
            }

            // 4. Preview / test notification button
            RuleSectionTitle(stringResource(R.string.notification_preview_section))
            FilledTonalButton(
                onClick = onTestNotificationClick,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(
                    imageVector = Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = stringResource(R.string.notification_test_button),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }

    activePicker?.let { target ->
        val (initialHour, initialMinute) = when (target) {
            RuleTimePickerTarget.BeforeDay -> settings.beforeDayNotifyHour to settings.beforeDayNotifyMinute
            is RuleTimePickerTarget.ManualSlot -> {
                val slot = NotifyTimeDefaults.normalizeManualTimes(settings.manualNotifyTimes)
                    .getOrNull(target.index) ?: NotifyTime(9, 0)
                slot.hour to slot.minute
            }
            RuleTimePickerTarget.RuleMorning -> settings.ruleNotifyMorningHour to settings.ruleNotifyMorningMinute
            RuleTimePickerTarget.RuleEvening -> settings.ruleNotifyEveningHour to settings.ruleNotifyEveningMinute
            RuleTimePickerTarget.QuietStart -> settings.quietHoursStartHour to settings.quietHoursStartMinute
            RuleTimePickerTarget.QuietEnd -> settings.quietHoursEndHour to settings.quietHoursEndMinute
        }
        val pickerState = rememberTimePickerState(
            initialHour = initialHour.coerceIn(0, 23),
            initialMinute = initialMinute.coerceIn(0, 59),
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { activePicker = null },
            title = { Text(stringResource(R.string.dialog_select_time_title)) },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        when (target) {
                            RuleTimePickerTarget.BeforeDay ->
                                onBeforeDayNotifyTimeChange(pickerState.hour, pickerState.minute)
                            is RuleTimePickerTarget.ManualSlot ->
                                onManualNotifyTimeChange(target.index, NotifyTime(pickerState.hour, pickerState.minute))
                            RuleTimePickerTarget.RuleMorning ->
                                onRuleNotifyMorningTimeChange(pickerState.hour, pickerState.minute)
                            RuleTimePickerTarget.RuleEvening ->
                                onRuleNotifyEveningTimeChange(pickerState.hour, pickerState.minute)
                            RuleTimePickerTarget.QuietStart ->
                                onQuietHoursRangeChange(pickerState.hour, pickerState.minute, settings.quietHoursEndHour, settings.quietHoursEndMinute)
                            RuleTimePickerTarget.QuietEnd ->
                                onQuietHoursRangeChange(settings.quietHoursStartHour, settings.quietHoursStartMinute, pickerState.hour, pickerState.minute)
                        }
                        activePicker = null
                    }
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { activePicker = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    offsetDialogTarget?.let { target ->
        when (target) {
            OffsetDialogTarget.QUIET_HOURS -> MinutesOffsetDialog(
                title = stringResource(
                    if (settings.quietHoursBehavior == QuietHoursBehavior.BEFORE) {
                        R.string.notification_quiet_offset_before_label
                    } else {
                        R.string.notification_quiet_offset_after_label
                    }
                ),
                initialMinutes = settings.quietHoursOffsetMinutes,
                maxMinutes = 360,
                presets = listOf(0, 5, 15, 30, 60, 120),
                onConfirm = {
                    onQuietHoursOffsetMinutesChange(it)
                    offsetDialogTarget = null
                },
                onDismiss = { offsetDialogTarget = null }
            )
            OffsetDialogTarget.BEFORE_CLASS -> MinutesOffsetDialog(
                title = stringResource(R.string.notification_quiet_offset_before_label),
                initialMinutes = settings.ruleBeforeClassOffsetMinutes,
                maxMinutes = 180,
                presets = listOf(5, 10, 15, 30, 45, 60),
                onConfirm = {
                    onRuleBeforeClassOffsetMinutesChange(it)
                    offsetDialogTarget = null
                },
                onDismiss = { offsetDialogTarget = null }
            )
            OffsetDialogTarget.AFTER_CLASS -> MinutesOffsetDialog(
                title = stringResource(R.string.notification_quiet_offset_after_label),
                initialMinutes = settings.ruleAfterClassOffsetMinutes,
                maxMinutes = 180,
                presets = listOf(5, 10, 15, 30, 45, 60),
                onConfirm = {
                    onRuleAfterClassOffsetMinutesChange(it)
                    offsetDialogTarget = null
                },
                onDismiss = { offsetDialogTarget = null }
            )
        }
    }
}

@Composable
private fun CompactStepper(
    value: Int,
    min: Int,
    max: Int,
    onChange: (Int) -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        FilledTonalIconButton(
            onClick = { if (value > min) onChange(value - 1) },
            enabled = value > min,
            modifier = Modifier.size(34.dp)
        ) {
            Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
        }
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.width(24.dp)
        )
        FilledTonalIconButton(
            onClick = { if (value < max) onChange(value + 1) },
            enabled = value < max,
            modifier = Modifier.size(34.dp)
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun RuleTimeSwitchRow(
    icon: ImageVector,
    title: String,
    hour: Int,
    minute: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onTimeClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(14.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            onClick = onTimeClick,
            enabled = checked,
            shape = RoundedCornerShape(10.dp),
            color = if (checked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Text(
                text = TimeFormat.formatTime(hour, minute),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (checked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun RuleOffsetSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    offsetText: String,
    checked: Boolean,
    enabled: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    onOffsetClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.42f)
            .clickable(enabled = enabled, role = Role.Switch) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Surface(
            onClick = onOffsetClick,
            enabled = enabled && checked,
            shape = RoundedCornerShape(10.dp),
            color = if (enabled && checked) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Text(
                text = offsetText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled && checked) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange, enabled = enabled)
    }
}

@Composable
private fun RuleSectionTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun RuleOffsetValueRow(label: String, valueText: String, enabled: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.42f)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
        Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceContainerHigh) {
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
}

@Composable
private fun formatOffsetMinutes(minutes: Int): String {
    val clamped = minutes.coerceIn(0, 360)
    val h = clamped / 60
    val m = clamped % 60
    return when {
        h > 0 && m > 0 -> stringResource(R.string.notification_quiet_offset_hm, h, m)
        h > 0 -> stringResource(R.string.notification_quiet_offset_h, h)
        else -> stringResource(R.string.notification_quiet_offset_m, m)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MinutesOffsetDialog(
    title: String,
    initialMinutes: Int,
    maxMinutes: Int,
    presets: List<Int>,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var minutes by remember { mutableIntStateOf(initialMinutes.coerceIn(0, maxMinutes)) }
    var textInput by remember { mutableStateOf(minutes.toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    presets.forEach { preset ->
                        FilterChip(
                            selected = minutes == preset,
                            onClick = {
                                minutes = preset
                                textInput = preset.toString()
                            },
                            label = { Text(formatOffsetMinutes(preset)) }
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FilledTonalIconButton(
                        onClick = {
                            val updated = (minutes - 5).coerceIn(0, maxMinutes)
                            minutes = updated
                            textInput = updated.toString()
                        },
                        enabled = minutes > 0
                    ) { Icon(Icons.Rounded.Remove, contentDescription = null) }
                    OutlinedTextField(
                        value = textInput,
                        onValueChange = { raw ->
                            val digits = raw.filter { it.isDigit() }.take(3)
                            textInput = digits
                            digits.toIntOrNull()?.let { minutes = it.coerceIn(0, maxMinutes) }
                        },
                        label = { Text(stringResource(R.string.notification_offset_minutes_input, maxMinutes)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalIconButton(
                        onClick = {
                            val updated = (minutes + 5).coerceIn(0, maxMinutes)
                            minutes = updated
                            textInput = updated.toString()
                        },
                        enabled = minutes < maxMinutes
                    ) { Icon(Icons.Rounded.Add, contentDescription = null) }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm((textInput.toIntOrNull() ?: minutes).coerceIn(0, maxMinutes)) }) {
                Text(stringResource(R.string.action_confirm))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

@Composable
private fun RuleSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Switch) { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
            Text(text = subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}

@Composable
private fun QuietTimeEndpointCard(
    label: String,
    hour: Int,
    minute: Int,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedCard(onClick = onClick, enabled = enabled, modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(text = label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = TimeFormat.formatTime(hour, minute), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
        }
    }
}
