package com.darkxwn.labtrack.ui.screens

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.model.AppLanguage
import com.darkxwn.labtrack.domain.model.BaseAccentColor
import com.darkxwn.labtrack.domain.model.Discipline
import com.darkxwn.labtrack.domain.model.LiquidGlassLevel
import com.darkxwn.labtrack.domain.model.ScheduleSlot
import com.darkxwn.labtrack.domain.model.WeekParity
import com.darkxwn.labtrack.domain.model.WorkItem
import com.darkxwn.labtrack.domain.model.WorkStatus
import com.darkxwn.labtrack.domain.model.WorkType
import com.darkxwn.labtrack.ui.components.CircularGlassIconButton
import com.darkxwn.labtrack.ui.components.ColorPickerDialog
import com.darkxwn.labtrack.ui.components.LabTrackSegmentedControl
import com.darkxwn.labtrack.ui.components.LabTrackSubmenuScreen
import com.darkxwn.labtrack.ui.components.dayOfWeekFullLabel
import com.darkxwn.labtrack.ui.components.dayOfWeekShortLabel
import com.darkxwn.labtrack.ui.components.weekParityLabel
import com.darkxwn.labtrack.ui.components.workTypeDefaultPrefix
import com.darkxwn.labtrack.ui.components.workTypeLabel
import java.util.UUID

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DisciplineEditScreen(
    disciplineId: Long,
    language: AppLanguage,
    liquidGlassLevel: LiquidGlassLevel,
    loadDiscipline: suspend (Long) -> Discipline?,
    onSave: (Discipline, List<WorkItem>?) -> Unit,
    onDelete: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEditing = disciplineId > 0L
    var existingDiscipline by remember { mutableStateOf<Discipline?>(null) }
    var name by remember { mutableStateOf("") }
    var teacher by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var colorArgb by remember { mutableLongStateOf(BaseAccentColor.INDIGO.argb) }
    val schedule = remember { mutableStateListOf<ScheduleSlot>() }
    var showNameError by remember { mutableStateOf(false) }
    var showColorPicker by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Schedule builder state
    var pendingParity by remember { mutableStateOf(WeekParity.UPPER) }
    var pendingDay by remember { mutableIntStateOf(1) }

    // Initial works counts (only for new disciplines)
    var labCount by remember { mutableIntStateOf(0) }
    var courseworkCount by remember { mutableIntStateOf(0) }
    var practiceCount by remember { mutableIntStateOf(0) }
    var otherCount by remember { mutableIntStateOf(0) }

    val labPrefix = workTypeDefaultPrefix(WorkType.LAB)
    val courseworkPrefix = workTypeDefaultPrefix(WorkType.COURSEWORK)
    val practicePrefix = workTypeDefaultPrefix(WorkType.PRACTICE)
    val otherPrefix = workTypeDefaultPrefix(WorkType.OTHER)

    LaunchedEffect(disciplineId) {
        if (isEditing) {
            val loaded = loadDiscipline(disciplineId)
            if (loaded != null) {
                existingDiscipline = loaded
                name = loaded.name
                teacher = loaded.teacher
                note = loaded.note
                colorArgb = loaded.colorArgb
                schedule.clear()
                schedule.addAll(loaded.schedule)
            }
        }
    }

    LabTrackSubmenuScreen(
        title = stringResource(if (isEditing) R.string.editor_discipline_title_edit else R.string.editor_discipline_title_new),
        liquidGlassLevel = liquidGlassLevel,
        onNavigateBack = onNavigateBack,
        actions = {
            if (isEditing) {
                CircularGlassIconButton(
                    icon = Icons.Rounded.Delete,
                    liquidGlassLevel = liquidGlassLevel,
                    onClick = { showDeleteDialog = true },
                    contentDescription = stringResource(R.string.action_delete),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
        bottomBar = {
            Button(
                onClick = {
                    val trimmed = name.trim()
                    if (trimmed.isEmpty()) {
                        showNameError = true
                        return@Button
                    }
                    val base = existingDiscipline ?: Discipline(
                        name = trimmed,
                        colorArgb = colorArgb
                    )
                    val savedDiscipline = base.copy(
                        id = if (isEditing) disciplineId else 0L,
                        name = trimmed,
                        teacher = teacher.trim(),
                        note = note.trim(),
                        colorArgb = colorArgb,
                        schedule = schedule.toList()
                    )
                    val initialWorks: List<WorkItem>? = if (!isEditing) {
                        buildList<WorkItem> {
                            var order = 0
                            repeat(labCount) { idx ->
                                add(
                                    WorkItem(
                                        type = WorkType.LAB,
                                        title = "$labPrefix №${idx + 1}",
                                        orderIndex = order++,
                                        status = WorkStatus.NOT_SUBMITTED
                                    )
                                )
                            }
                            repeat(courseworkCount) { idx ->
                                add(
                                    WorkItem(
                                        type = WorkType.COURSEWORK,
                                        title = if (courseworkCount == 1) courseworkPrefix else "$courseworkPrefix №${idx + 1}",
                                        orderIndex = order++,
                                        status = WorkStatus.NOT_SUBMITTED
                                    )
                                )
                            }
                            repeat(practiceCount) { idx ->
                                add(
                                    WorkItem(
                                        type = WorkType.PRACTICE,
                                        title = "$practicePrefix №${idx + 1}",
                                        orderIndex = order++,
                                        status = WorkStatus.NOT_SUBMITTED
                                    )
                                )
                            }
                            repeat(otherCount) { idx ->
                                add(
                                    WorkItem(
                                        type = WorkType.OTHER,
                                        title = "$otherPrefix №${idx + 1}",
                                        orderIndex = order++,
                                        status = WorkStatus.NOT_SUBMITTED
                                    )
                                )
                            }
                        }
                    } else {
                        null
                    }
                    onSave(savedDiscipline, initialWorks)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = stringResource(R.string.action_save),
                    fontWeight = FontWeight.SemiBold
                )
            }
        },
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it
                            if (showNameError) showNameError = false
                        },
                        label = { Text(stringResource(R.string.field_discipline_name_label)) },
                        placeholder = { Text(stringResource(R.string.field_discipline_name_placeholder)) },
                        isError = showNameError,
                        supportingText = if (showNameError) {
                            { Text(stringResource(R.string.error_discipline_name_required)) }
                        } else null,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = teacher,
                        onValueChange = { teacher = it },
                        label = { Text(stringResource(R.string.field_teacher_label)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text(stringResource(R.string.field_note_label)) },
                        maxLines = 3,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Text(
                text = stringResource(R.string.editor_section_color),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(22.dp)
            ) {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    BaseAccentColor.entries.forEach { preset ->
                        val selected = colorArgb == preset.argb
                        val swatch = Color(preset.argb)
                        val checkTint = if (swatch.luminance() > 0.52f) Color(0xFF111413) else Color.White
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .border(
                                    width = if (selected) 2.5.dp else 1.dp,
                                    color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    shape = CircleShape
                                )
                                .padding(3.dp)
                                .clip(CircleShape)
                                .background(swatch)
                                .clickable(role = Role.Button) { colorArgb = preset.argb },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) {
                                Icon(Icons.Rounded.Check, contentDescription = null, tint = checkTint, modifier = Modifier.size(18.dp))
                            }
                        }
                    }

                    val isCustomSelected = BaseAccentColor.entries.none { it.argb == colorArgb }
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(if (isCustomSelected) Color(colorArgb) else MaterialTheme.colorScheme.surfaceContainerHigh)
                            .border(1.dp, MaterialTheme.colorScheme.outline, CircleShape)
                            .clickable(role = Role.Button) { showColorPicker = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = stringResource(R.string.color_picker_title),
                            tint = if (isCustomSelected && Color(colorArgb).luminance() <= 0.52f) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.editor_section_schedule),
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
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LabTrackSegmentedControl(
                        options = listOf(
                            WeekParity.UPPER to stringResource(R.string.week_upper),
                            WeekParity.LOWER to stringResource(R.string.week_lower),
                            WeekParity.BOTH to stringResource(R.string.week_both)
                        ),
                        selected = pendingParity,
                        onSelect = { pendingParity = it }
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        (1..7).forEach { day ->
                            FilterChip(
                                selected = pendingDay == day,
                                onClick = { pendingDay = day },
                                label = { Text(dayOfWeekShortLabel(day, language)) }
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = {
                            val duplicate = schedule.any { it.weekParity == pendingParity && it.dayOfWeek == pendingDay }
                            if (!duplicate) {
                                schedule.add(
                                    ScheduleSlot(
                                        id = UUID.randomUUID().toString(),
                                        weekParity = pendingParity,
                                        dayOfWeek = pendingDay
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(stringResource(R.string.action_add_schedule_slot))
                    }

                    if (schedule.isNotEmpty()) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            schedule.forEach { slot ->
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 14.dp, end = 4.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = "${dayOfWeekFullLabel(slot.dayOfWeek, language)} • ${weekParityLabel(slot.weekParity)}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = { schedule.remove(slot) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Close,
                                                contentDescription = stringResource(R.string.action_delete),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            if (!isEditing) {
                Text(
                    text = stringResource(R.string.editor_section_initial_works),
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
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        WorkCountStepperRow(
                            label = workTypeLabel(WorkType.LAB),
                            count = labCount,
                            onChange = { labCount = it }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        WorkCountStepperRow(
                            label = workTypeLabel(WorkType.COURSEWORK),
                            count = courseworkCount,
                            onChange = { courseworkCount = it }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        WorkCountStepperRow(
                            label = workTypeLabel(WorkType.PRACTICE),
                            count = practiceCount,
                            onChange = { practiceCount = it }
                        )
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                        WorkCountStepperRow(
                            label = workTypeLabel(WorkType.OTHER),
                            count = otherCount,
                            onChange = { otherCount = it }
                        )
                    }
                }
            }
        }
    }

    if (showColorPicker) {
        ColorPickerDialog(
            initialColorArgb = colorArgb,
            onDismiss = { showColorPicker = false },
            onConfirm = { picked ->
                colorArgb = picked
                showColorPicker = false
            },
            confirmTextRes = R.string.action_confirm
        )
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.dialog_delete_discipline_title)) },
            text = { Text(stringResource(R.string.dialog_delete_discipline_body, name.ifBlank { "—" })) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDelete(disciplineId)
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun WorkCountStepperRow(
    label: String,
    count: Int,
    onChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = FontWeight.Medium
        )
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalIconButton(
                onClick = { if (count > 0) onChange(count - 1) },
                enabled = count > 0,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(26.dp),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
            FilledTonalIconButton(
                onClick = { if (count < 50) onChange(count + 1) },
                enabled = count < 50,
                modifier = Modifier.size(34.dp)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}
