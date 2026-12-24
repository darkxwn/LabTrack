package com.darkxwn.labtrack.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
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
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.model.AppLanguage
import com.darkxwn.labtrack.domain.model.DisciplineProgressBarMode
import com.darkxwn.labtrack.domain.model.DisciplineWithWorks
import com.darkxwn.labtrack.domain.model.LiquidGlassLevel
import com.darkxwn.labtrack.domain.model.PairTimeSlot
import com.darkxwn.labtrack.domain.model.WorkItem
import com.darkxwn.labtrack.domain.model.WorkStatus
import com.darkxwn.labtrack.domain.model.WorkType
import com.darkxwn.labtrack.ui.components.CircularGlassIconButton
import com.darkxwn.labtrack.ui.components.DisciplineLinearProgressBar
import com.darkxwn.labtrack.ui.components.LabTrackSegmentedControl
import com.darkxwn.labtrack.ui.components.LabTrackSubmenuScreen
import com.darkxwn.labtrack.ui.components.scheduleSlotText
import com.darkxwn.labtrack.ui.components.statusColors
import com.darkxwn.labtrack.ui.components.workStatusLabel
import com.darkxwn.labtrack.ui.components.workTypeDefaultPrefix
import com.darkxwn.labtrack.ui.components.workTypeLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisciplineDetailScreen(
    item: DisciplineWithWorks?,
    language: AppLanguage,
    liquidGlassLevel: LiquidGlassLevel,
    progressBarMode: DisciplineProgressBarMode,
    classScheduleEnabled: Boolean,
    classPairTimes: List<PairTimeSlot>,
    onEditClick: () -> Unit,
    onWorkStatusChange: (Long, WorkStatus) -> Unit,
    onSaveWork: (WorkItem) -> Unit,
    onAddWorkBatch: (WorkType, String, Int) -> Unit,
    onDeleteWork: (Long) -> Unit,
    onDeleteDiscipline: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingWork by remember { mutableStateOf<WorkItem?>(null) }
    var showAddWorkDialog by remember { mutableStateOf(false) }
    var showDeleteDisciplineDialog by remember { mutableStateOf(false) }

    LabTrackSubmenuScreen(
        title = item?.discipline?.name ?: stringResource(R.string.nav_disciplines),
        liquidGlassLevel = liquidGlassLevel,
        onNavigateBack = onNavigateBack,
        actions = {
            if (item != null) {
                CircularGlassIconButton(
                    icon = Icons.Rounded.Edit,
                    liquidGlassLevel = liquidGlassLevel,
                    onClick = onEditClick,
                    contentDescription = stringResource(R.string.action_edit)
                )
                Spacer(modifier = Modifier.width(8.dp))
                CircularGlassIconButton(
                    icon = Icons.Rounded.Delete,
                    liquidGlassLevel = liquidGlassLevel,
                    onClick = { showDeleteDisciplineDialog = true },
                    contentDescription = stringResource(R.string.action_delete),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        },
        modifier = modifier
    ) {
        if (item == null) {
            Text(
                text = stringResource(R.string.detail_discipline_not_found),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 24.dp)
            )
            return@LabTrackSubmenuScreen
        }

        val discipline = item.discipline
        val progressPct = if (item.totalCount == 0) 0 else (item.submittedCount * 100) / item.totalCount
        val submittedColors = statusColors(WorkStatus.SUBMITTED)
        val hasAnyDefenseWorks = item.works.any { it.type.supportsReadyToDefend }

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = if (item.isAllDone) submittedColors.second else MaterialTheme.colorScheme.surfaceContainerLow
                ),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (discipline.teacher.isNotBlank()) {
                        Text(
                            text = discipline.teacher,
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (item.isAllDone) submittedColors.third else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    if (discipline.note.isNotBlank()) {
                        Text(
                            text = discipline.note,
                            style = MaterialTheme.typography.bodySmall,
                            color = if (item.isAllDone) submittedColors.third.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.discipline_progress_short, item.submittedCount, item.totalCount),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isAllDone) submittedColors.third else MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$progressPct%",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isAllDone) submittedColors.first else MaterialTheme.colorScheme.primary
                        )
                    }

                    DisciplineLinearProgressBar(
                        submitted = item.submittedCount,
                        ready = item.readyCount,
                        total = item.totalCount,
                        mode = progressBarMode,
                        works = item.works,
                        height = 9.dp,
                        submittedColor = if (item.isAllDone) submittedColors.first else MaterialTheme.colorScheme.primary,
                        trackColor = if (item.isAllDone) {
                            submittedColors.first.copy(alpha = 0.2f)
                        } else {
                            MaterialTheme.colorScheme.surfaceContainerHighest
                        }
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        MiniStatusCounter(
                            status = WorkStatus.SUBMITTED,
                            count = item.submittedCount,
                            onCompletedCard = item.isAllDone,
                            modifier = Modifier.weight(1f)
                        )
                        if (hasAnyDefenseWorks) {
                            MiniStatusCounter(
                                status = WorkStatus.READY_TO_DEFEND,
                                count = item.readyCount,
                                onCompletedCard = item.isAllDone,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        MiniStatusCounter(
                            status = WorkStatus.NOT_SUBMITTED,
                            count = item.notSubmittedCount,
                            onCompletedCard = item.isAllDone,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            if (discipline.schedule.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.detail_schedule_section),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        discipline.schedule.forEach { slot ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = scheduleSlotText(
                                        slot = slot,
                                        language = language,
                                        classScheduleEnabled = classScheduleEnabled,
                                        classPairTimes = classPairTimes,
                                        fullDayName = true
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = stringResource(R.string.detail_works_section),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                FilledTonalButton(onClick = { showAddWorkDialog = true }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(stringResource(R.string.action_add_work))
                }
            }

            if (item.works.isEmpty()) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.detail_works_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(20.dp)
                    )
                }
            } else {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        item.works.forEachIndexed { idx, work ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                            WorkRowItem(
                                work = work,
                                onCycleStatus = { onWorkStatusChange(work.id, work.status.next(work.type)) },
                                onClick = { editingWork = work }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddWorkDialog && item != null) {
        val defaultPrimaryType = item.regularWorks.firstOrNull()?.type ?: WorkType.LAB
        val alreadyHasCoursework = item.courseworkWorks.isNotEmpty()
        AddWorkDialog(
            defaultType = defaultPrimaryType,
            hasCourseworkAlready = alreadyHasCoursework,
            onDismiss = { showAddWorkDialog = false },
            onAddSingle = { type, title, note ->
                onSaveWork(
                    WorkItem(
                        disciplineId = item.discipline.id,
                        disciplineUid = item.discipline.uid,
                        type = type,
                        title = title,
                        note = note
                    )
                )
                showAddWorkDialog = false
            },
            onAddBatch = { type, prefix, count ->
                onAddWorkBatch(type, prefix, count)
                showAddWorkDialog = false
            }
        )
    }

    editingWork?.let { work ->
        EditWorkBottomSheet(
            work = work,
            onDismiss = { editingWork = null },
            onSave = { updated ->
                onSaveWork(updated)
                editingWork = null
            },
            onDelete = {
                onDeleteWork(work.id)
                editingWork = null
            }
        )
    }

    if (showDeleteDisciplineDialog && item != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDisciplineDialog = false },
            title = { Text(stringResource(R.string.dialog_delete_discipline_title)) },
            text = { Text(stringResource(R.string.dialog_delete_discipline_body, item.discipline.name)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDisciplineDialog = false
                        onDeleteDiscipline()
                    }
                ) {
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDisciplineDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun MiniStatusCounter(
    status: WorkStatus,
    count: Int,
    onCompletedCard: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = statusColors(status)
    // Ensure the Submitted capsule always contrasts crisply against the green completed card!
    val bgColor = if (onCompletedCard && status == WorkStatus.SUBMITTED) {
        colors.first.copy(alpha = 0.22f)
    } else if (onCompletedCard) {
        MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.65f)
    } else {
        colors.second
    }
    Surface(shape = RoundedCornerShape(12.dp), color = bgColor, modifier = modifier) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = count.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = colors.third)
            Text(text = workStatusLabel(status), style = MaterialTheme.typography.labelSmall, color = colors.third, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun WorkRowItem(work: WorkItem, onCycleStatus: () -> Unit, onClick: () -> Unit) {
    val colors = statusColors(work.status)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = work.title, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(text = workTypeLabel(work.type), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (work.note.isNotBlank()) {
                    Text(text = "• ${work.note}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Surface(onClick = onCycleStatus, shape = RoundedCornerShape(100.dp), color = colors.second) {
            Text(
                text = workStatusLabel(work.status),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = colors.third,
                maxLines = 1,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AddWorkDialog(
    defaultType: WorkType,
    hasCourseworkAlready: Boolean,
    onDismiss: () -> Unit,
    onAddSingle: (WorkType, String, String) -> Unit,
    onAddBatch: (WorkType, String, Int) -> Unit
) {
    var batchMode by remember { mutableStateOf(true) }
    var selectedType by remember { mutableStateOf(defaultType) }
    var count by remember { mutableIntStateOf(4) }
    var titleInput by remember { mutableStateOf("") }
    var noteInput by remember { mutableStateOf("") }
    val defaultPrefix = workTypeDefaultPrefix(selectedType)
    val allowedTypes = remember(hasCourseworkAlready) {
        if (hasCourseworkAlready) WorkType.PRIMARY_TYPES else WorkType.entries
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.dialog_add_work_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (selectedType != WorkType.COURSEWORK) {
                    LabTrackSegmentedControl(
                        options = listOf(
                            true to stringResource(R.string.add_work_mode_batch),
                            false to stringResource(R.string.add_work_mode_single)
                        ),
                        selected = batchMode,
                        onSelect = { batchMode = it }
                    )
                }
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    allowedTypes.forEach { type ->
                        FilterChip(
                            selected = selectedType == type,
                            onClick = {
                                selectedType = type
                                if (type == WorkType.COURSEWORK) batchMode = false
                            },
                            label = { Text(workTypeLabel(type)) }
                        )
                    }
                }
                if (batchMode && selectedType != WorkType.COURSEWORK) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(text = stringResource(R.string.add_work_count_label), style = MaterialTheme.typography.bodyMedium)
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilledTonalIconButton(onClick = { if (count > 1) count-- }, enabled = count > 1) { Icon(Icons.Rounded.Remove, contentDescription = null) }
                            Text(text = count.toString(), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            FilledTonalIconButton(onClick = { if (count < 50) count++ }, enabled = count < 50) { Icon(Icons.Rounded.Add, contentDescription = null) }
                        }
                    }
                } else {
                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it },
                        label = { Text(stringResource(R.string.field_work_title_label)) },
                        placeholder = { Text(defaultPrefix) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = noteInput,
                        onValueChange = { noteInput = it },
                        label = { Text(stringResource(R.string.field_note_label)) },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (batchMode && selectedType != WorkType.COURSEWORK) {
                        onAddBatch(selectedType, defaultPrefix, count)
                    } else {
                        onAddSingle(selectedType, titleInput.trim().ifEmpty { defaultPrefix }, noteInput.trim())
                    }
                }
            ) { Text(stringResource(R.string.action_add)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EditWorkBottomSheet(
    work: WorkItem,
    onDismiss: () -> Unit,
    onSave: (WorkItem) -> Unit,
    onDelete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(work.id) { mutableStateOf(work.title) }
    var type by remember(work.id) { mutableStateOf(work.type) }
    var status by remember(work.id) { mutableStateOf(work.status.normalizeFor(work.type)) }
    var note by remember(work.id) { mutableStateOf(work.note) }
    val allowedStatuses = remember(type) { WorkStatus.allowedFor(type) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.dialog_edit_work_title),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = workTypeLabel(type),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(
                        imageVector = Icons.Rounded.Delete,
                        contentDescription = stringResource(R.string.action_delete),
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.field_status_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    allowedStatuses.forEach { st ->
                        val isSelected = status == st
                        val colors = statusColors(st)
                        Surface(
                            onClick = { status = st },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) colors.second else MaterialTheme.colorScheme.surfaceContainerHigh,
                            border = if (isSelected) BorderStroke(1.5.dp, colors.first) else null,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = workStatusLabel(st),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) colors.third else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp)
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text(stringResource(R.string.field_work_title_label)) },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text(stringResource(R.string.field_note_label)) },
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                modifier = Modifier.fillMaxWidth()
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.field_work_type_label),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    WorkType.entries.forEach { t ->
                        FilterChip(
                            selected = type == t,
                            onClick = {
                                type = t
                                status = status.normalizeFor(t)
                            },
                            label = { Text(workTypeLabel(t)) }
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onSave(
                        work.copy(
                            title = title.trim().ifEmpty { work.title },
                            type = type,
                            status = status.normalizeFor(type),
                            note = note.trim()
                        )
                    )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = stringResource(R.string.action_save),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
