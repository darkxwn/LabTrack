package com.darkxwn.labtrack.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.logic.NotificationScheduleCalculator
import com.darkxwn.labtrack.domain.logic.TimeFormat
import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.QuietHoursBehavior
import com.darkxwn.labtrack.ui.components.LabTrackSegmentedControl
import com.darkxwn.labtrack.ui.components.LabTrackSubmenuScreen

private enum class RuleTimePickerTarget {
    DEFAULT_NOTIFY,
    QUIET_START,
    QUIET_END
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationRulesScreen(
    settings: AppSettings,
    onDefaultNotifyTimeChange: (Int, Int) -> Unit,
    onRemindDayBeforeChange: (Boolean) -> Unit,
    onRemindDayOfChange: (Boolean) -> Unit,
    onQuietHoursEnabledChange: (Boolean) -> Unit,
    onQuietHoursRangeChange: (Int, Int, Int, Int) -> Unit,
    onQuietHoursBehaviorChange: (QuietHoursBehavior) -> Unit,
    onQuietHoursOffsetMinutesChange: (Int) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activePicker by remember { mutableStateOf<RuleTimePickerTarget?>(null) }
    var showOffsetDialog by remember { mutableStateOf(false) }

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
            RuleSectionTitle(stringResource(R.string.notification_when_section))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    RuleSwitchRow(
                        icon = Icons.Rounded.Event,
                        title = stringResource(R.string.notification_remind_day_before_title),
                        subtitle = stringResource(R.string.notification_remind_day_before_desc),
                        checked = settings.remindDayBeforeClass,
                        onCheckedChange = onRemindDayBeforeChange
                    )
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    RuleSwitchRow(
                        icon = Icons.Rounded.Today,
                        title = stringResource(R.string.notification_remind_day_of_title),
                        subtitle = stringResource(R.string.notification_remind_day_of_desc),
                        checked = settings.remindDayOfClass,
                        onCheckedChange = onRemindDayOfChange
                    )
                }
            }

            RuleSectionTitle(stringResource(R.string.notification_timing_section))
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)) {
                RuleTimePickerRow(
                    icon = Icons.Rounded.Schedule,
                    title = stringResource(R.string.notification_default_time_title),
                    subtitle = stringResource(R.string.notification_default_time_desc),
                    hour = settings.defaultNotifyHour,
                    minute = settings.defaultNotifyMinute,
                    enabled = true,
                    onClick = { activePicker = RuleTimePickerTarget.DEFAULT_NOTIFY }
                )
            }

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
                            onClick = { activePicker = RuleTimePickerTarget.QUIET_START },
                            modifier = Modifier.weight(1f)
                        )
                        QuietTimeEndpointCard(
                            label = stringResource(R.string.notification_quiet_to),
                            hour = settings.quietHoursEndHour,
                            minute = settings.quietHoursEndMinute,
                            enabled = settings.quietHoursEnabled,
                            onClick = { activePicker = RuleTimePickerTarget.QUIET_END },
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
                        onClick = { showOffsetDialog = true }
                    )
                }
            }
        }
    }

    activePicker?.let { target ->
        val (initialHour, initialMinute) = when (target) {
            RuleTimePickerTarget.DEFAULT_NOTIFY -> settings.defaultNotifyHour to settings.defaultNotifyMinute
            RuleTimePickerTarget.QUIET_START -> settings.quietHoursStartHour to settings.quietHoursStartMinute
            RuleTimePickerTarget.QUIET_END -> settings.quietHoursEndHour to settings.quietHoursEndMinute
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
                            RuleTimePickerTarget.DEFAULT_NOTIFY ->
                                onDefaultNotifyTimeChange(pickerState.hour, pickerState.minute)
                            RuleTimePickerTarget.QUIET_START ->
                                onQuietHoursRangeChange(pickerState.hour, pickerState.minute, settings.quietHoursEndHour, settings.quietHoursEndMinute)
                            RuleTimePickerTarget.QUIET_END ->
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

    if (showOffsetDialog) {
        QuietHoursOffsetDialog(
            initialMinutes = settings.quietHoursOffsetMinutes,
            isBefore = settings.quietHoursBehavior == QuietHoursBehavior.BEFORE,
            onConfirm = {
                onQuietHoursOffsetMinutesChange(it)
                showOffsetDialog = false
            },
            onDismiss = { showOffsetDialog = false }
        )
    }
}

@Composable
private fun RuleSectionTitle(text: String) {
    Text(text = text, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
}

@Composable
private fun RuleTimePickerRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    hour: Int,
    minute: Int,
    enabled: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .alpha(if (enabled) 1f else 0.42f)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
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
        Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.primaryContainer) {
            Text(
                text = TimeFormat.formatTime(hour, minute),
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
        }
    }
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
private fun QuietHoursOffsetDialog(
    initialMinutes: Int,
    isBefore: Boolean,
    onConfirm: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var minutes by remember { mutableIntStateOf(initialMinutes.coerceIn(0, 360)) }
    var textInput by remember { mutableStateOf(minutes.toString()) }
    val presets = listOf(0, 5, 15, 30, 60, 120)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                stringResource(
                    if (isBefore) R.string.notification_quiet_offset_before_label
                    else R.string.notification_quiet_offset_after_label
                )
            )
        },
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
                            val updated = (minutes - 5).coerceIn(0, 360)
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
                            digits.toIntOrNull()?.let { minutes = it.coerceIn(0, 360) }
                        },
                        label = { Text(stringResource(R.string.notification_quiet_offset_minutes_input)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    FilledTonalIconButton(
                        onClick = {
                            val updated = (minutes + 5).coerceIn(0, 360)
                            minutes = updated
                            textInput = updated.toString()
                        },
                        enabled = minutes < 360
                    ) { Icon(Icons.Rounded.Add, contentDescription = null) }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm((textInput.toIntOrNull() ?: minutes).coerceIn(0, 360)) }) {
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
