package com.darkxwn.labtrack.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.logic.TimeFormat
import com.darkxwn.labtrack.domain.logic.WeekParityCalculator
import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.PairTimeSlot
import com.darkxwn.labtrack.domain.model.WeekParity
import com.darkxwn.labtrack.ui.components.LabTrackSegmentedControl
import com.darkxwn.labtrack.ui.components.LabTrackSubmenuScreen
import java.time.LocalDate

private data class EditingPairEndpoint(
    val slot: PairTimeSlot,
    val isStart: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleSettingsScreen(
    settings: AppSettings,
    today: LocalDate,
    onCurrentWeekParityChange: (WeekParity) -> Unit,
    onClassScheduleEnabledChange: (Boolean) -> Unit,
    onUpdateClassPairTime: (PairTimeSlot) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val currentWeekParity = remember(today, settings.weekParityAnchorEpochDay, settings.weekParityAnchor) {
        WeekParityCalculator.parityForDate(today, settings.weekParityAnchorEpochDay, settings.weekParityAnchor)
    }
    var editingEndpoint by remember { mutableStateOf<EditingPairEndpoint?>(null) }

    LabTrackSubmenuScreen(
        title = stringResource(R.string.settings_schedule),
        liquidGlassLevel = settings.liquidGlassLevel,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.settings_current_week),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LabTrackSegmentedControl(
                        options = listOf(
                            WeekParity.UPPER to stringResource(R.string.week_upper),
                            WeekParity.LOWER to stringResource(R.string.week_lower)
                        ),
                        selected = currentWeekParity,
                        onSelect = onCurrentWeekParityChange
                    )
                    Text(
                        text = stringResource(R.string.schedule_settings_week_hint),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Text(
                text = stringResource(R.string.schedule_section_pairs),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Switch) {
                                onClassScheduleEnabledChange(!settings.classScheduleEnabled)
                            }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(14.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.schedule_enable_pairs_title),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = stringResource(R.string.schedule_enable_pairs_desc),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = settings.classScheduleEnabled,
                            onCheckedChange = onClassScheduleEnabledChange
                        )
                    }

                    AnimatedVisibility(visible = settings.classScheduleEnabled) {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            settings.classPairTimes.forEach { slot ->
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 11.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = stringResource(R.string.schedule_pair_short, slot.number),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        PairTimeChip(
                                            text = TimeFormat.formatTime(slot.startHour, slot.startMinute),
                                            onClick = { editingEndpoint = EditingPairEndpoint(slot, isStart = true) }
                                        )
                                        Text(
                                            text = "–",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        PairTimeChip(
                                            text = TimeFormat.formatTime(slot.endHour, slot.endMinute),
                                            onClick = { editingEndpoint = EditingPairEndpoint(slot, isStart = false) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingEndpoint?.let { target ->
        val pickerState = rememberTimePickerState(
            initialHour = if (target.isStart) target.slot.startHour else target.slot.endHour,
            initialMinute = if (target.isStart) target.slot.startMinute else target.slot.endMinute,
            is24Hour = true
        )
        AlertDialog(
            onDismissRequest = { editingEndpoint = null },
            title = {
                Text(
                    stringResource(
                        if (target.isStart) R.string.schedule_pair_start_title else R.string.schedule_pair_end_title,
                        target.slot.number
                    )
                )
            },
            text = { TimePicker(state = pickerState) },
            confirmButton = {
                TextButton(
                    onClick = {
                        val totalMinutes = pickerState.hour * 60 + pickerState.minute
                        val updated = if (target.isStart) {
                            target.slot.copy(startMinutes = totalMinutes)
                        } else {
                            target.slot.copy(endMinutes = totalMinutes)
                        }
                        onUpdateClassPairTime(updated)
                        editingEndpoint = null
                    }
                ) {
                    Text(stringResource(R.string.action_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { editingEndpoint = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun PairTimeChip(
    text: String,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
    }
}
