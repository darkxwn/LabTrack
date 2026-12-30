package com.darkxwn.labtrack.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.model.AppLanguage
import com.darkxwn.labtrack.domain.model.Discipline
import com.darkxwn.labtrack.domain.model.DisciplineProgressBarMode
import com.darkxwn.labtrack.domain.model.DisciplineTeachersCodec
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
import com.darkxwn.labtrack.ui.components.TeachersMetaBlock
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
    savedTeachers: List<String>,
    onEditClick: () -> Unit,
    onUpdateDisciplineMeta: (Discipline) -> Unit,
    onWorkStatusChange: (Long, WorkStatus) -> Unit,
    onSaveWork: (WorkItem) -> Unit,
    onAddWorkBatch: (WorkType, String, Int) -> Unit,
    onDeleteWork: (Long) -> Unit,
    onDeleteDiscipline: () -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var editingWork by remember { mutableStateOf<WorkItem?>(null) }
    var showAddWorkSheet by remember { mutableStateOf(false) }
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
            // 1. Progress card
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
                        CompactInlineStatusCounter(
                            status = WorkStatus.SUBMITTED,
                            count = item.submittedCount,
                            onCompletedCard = item.isAllDone,
                            modifier = Modifier.weight(1f)
                        )
                        if (hasAnyDefenseWorks) {
                            CompactInlineStatusCounter(
                                status = WorkStatus.READY_TO_DEFEND,
                                count = item.readyCount,
                                onCompletedCard = item.isAllDone,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        CompactInlineStatusCounter(
                            status = WorkStatus.NOT_SUBMITTED,
                            count = item.notSubmittedCount,
                            onCompletedCard = item.isAllDone,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            // 2. Schedule section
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

            // 3. Separate Teachers block (dropdown list + bottom protruding add tab)
            TeachersMetaBlock(
                sectionTitle = stringResource(R.string.detail_teachers_section),
                selectedTeachers = discipline.teachersList,
                savedTeachers = savedTeachers,
                onTeachersChange = { updated ->
                    onUpdateDisciplineMeta(discipline.copy(teacher = DisciplineTeachersCodec.encode(updated)))
                }
            )

            // 4. Separate Note block
            ExpandableMetaBlock(
                sectionTitle = stringResource(R.string.detail_note_section),
                value = discipline.note,
                icon = Icons.Rounded.EditNote,
                addButtonLabel = stringResource(R.string.action_add_note),
                fieldLabel = stringResource(R.string.field_note_label),
                singleLine = false,
                onSaveValue = { updated ->
                    onUpdateDisciplineMeta(discipline.copy(note = updated))
                }
            )

            // 5. Regular works list with full-width "Add work" item underneath
            val regularWorks = item.regularWorks
            val courseworkWorks = item.courseworkWorks
            Text(
                text = stringResource(R.string.detail_works_section),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(20.dp)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    regularWorks.forEachIndexed { idx, work ->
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
                    if (regularWorks.isNotEmpty()) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) { showAddWorkSheet = true }
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = stringResource(R.string.action_add_work),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // 6. Coursework separated in its own card
            if (courseworkWorks.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.work_type_coursework),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        courseworkWorks.forEachIndexed { idx, work ->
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

    if (showAddWorkSheet && item != null) {
        val primaryType = item.regularWorks.firstOrNull()?.type ?: WorkType.LAB
        val existingPrimaryCount = item.works.count { it.type == primaryType }
        val hasCourseworkAlready = item.courseworkWorks.isNotEmpty()
        val primaryPrefix = workTypeDefaultPrefix(primaryType)

        AddWorkBottomSheet(
            primaryType = primaryType,
            existingPrimaryCount = existingPrimaryCount,
            hasCourseworkAlready = hasCourseworkAlready,
            onDismiss = { showAddWorkSheet = false },
            onAddPrimary = { count, customTitle ->
                if (count == 1 && !customTitle.isNullOrBlank()) {
                    onSaveWork(
                        WorkItem(
                            disciplineId = item.discipline.id,
                            disciplineUid = item.discipline.uid,
                            type = primaryType,
                            title = customTitle.trim()
                        )
                    )
                } else {
                    onAddWorkBatch(primaryType, primaryPrefix, count)
                }
                showAddWorkSheet = false
            },
            onAddCoursework = { title ->
                onSaveWork(
                    WorkItem(
                        disciplineId = item.discipline.id,
                        disciplineUid = item.discipline.uid,
                        type = WorkType.COURSEWORK,
                        title = title
                    )
                )
                showAddWorkSheet = false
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
private fun CompactInlineStatusCounter(
    status: WorkStatus,
    count: Int,
    onCompletedCard: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = statusColors(status)
    val bgColor = if (onCompletedCard && status == WorkStatus.SUBMITTED) {
        colors.first.copy(alpha = 0.22f)
    } else if (onCompletedCard) {
        MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.65f)
    } else {
        colors.second
    }
    Surface(shape = RoundedCornerShape(12.dp), color = bgColor, modifier = modifier) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = colors.third
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = workStatusLabel(status),
                style = MaterialTheme.typography.labelSmall,
                color = colors.third,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ExpandableMetaBlock(
    sectionTitle: String,
    value: String,
    icon: ImageVector,
    addButtonLabel: String,
    fieldLabel: String,
    singleLine: Boolean,
    suggestions: List<String> = emptyList(),
    onSaveValue: (String) -> Unit
) {
    var isEditing by remember(value) { mutableStateOf(false) }
    var draft by remember(value) { mutableStateOf(value) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = sectionTitle,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            shape = RoundedCornerShape(18.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (!isEditing && value.isNotBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) {
                                draft = value
                                isEditing = true
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = value,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(
                            onClick = { onSaveValue("") },
                            modifier = Modifier.size(28.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(visible = isEditing) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = draft,
                                onValueChange = { draft = it },
                                label = { Text(fieldLabel) },
                                singleLine = singleLine,
                                maxLines = if (singleLine) 1 else 3,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = {
                                    onSaveValue(draft.trim())
                                    isEditing = false
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Check,
                                    contentDescription = stringResource(R.string.action_save),
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            IconButton(
                                onClick = {
                                    draft = value
                                    isEditing = false
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.action_cancel),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        if (suggestions.isNotEmpty()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                suggestions.forEach { suggestion ->
                                    InputChip(
                                        selected = draft.trim().equals(suggestion, ignoreCase = true),
                                        onClick = { draft = suggestion },
                                        label = {
                                            Text(
                                                text = suggestion,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                if (!isEditing && value.isBlank()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(role = Role.Button) {
                                draft = ""
                                isEditing = true
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = addButtonLabel,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun WorkRowItem(work: WorkItem, onCycleStatus: () -> Unit, onClick: () -> Unit) {
    val colors = statusColors(work.status)
    val haptic = LocalHapticFeedback.current
    val animSpec = tween<androidx.compose.ui.graphics.Color>(durationMillis = 200, easing = FastOutSlowInEasing)

    val containerColor by animateColorAsState(
        targetValue = colors.second,
        animationSpec = animSpec,
        label = "workStatusBg"
    )
    val contentColor by animateColorAsState(
        targetValue = colors.third,
        animationSpec = animSpec,
        label = "workStatusContent"
    )
    val borderColor by animateColorAsState(
        targetValue = when (work.status) {
            WorkStatus.NOT_SUBMITTED -> colors.first.copy(alpha = 0.28f)
            WorkStatus.READY_TO_DEFEND -> colors.first.copy(alpha = 0.45f)
            WorkStatus.SUBMITTED -> colors.first.copy(alpha = 0.45f)
        },
        animationSpec = animSpec,
        label = "workStatusBorder"
    )
    val statusIcon = when (work.status) {
        WorkStatus.NOT_SUBMITTED -> Icons.Rounded.RadioButtonUnchecked
        WorkStatus.READY_TO_DEFEND -> Icons.Rounded.Schedule
        WorkStatus.SUBMITTED -> Icons.Rounded.CheckCircle
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClick = onClick)
            .padding(start = 16.dp, end = 12.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = work.title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = workTypeLabel(work.type),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (work.note.isNotBlank()) {
                    Text(
                        text = "• ${work.note}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Surface(
            onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                onCycleStatus()
            },
            shape = RoundedCornerShape(14.dp),
            color = containerColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier
                .heightIn(min = 42.dp)
                .widthIn(min = 124.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = statusIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = workStatusLabel(work.status),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = contentColor,
                    maxLines = 1,
                    softWrap = false
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddWorkBottomSheet(
    primaryType: WorkType,
    existingPrimaryCount: Int,
    hasCourseworkAlready: Boolean,
    onDismiss: () -> Unit,
    onAddPrimary: (count: Int, customTitle: String?) -> Unit,
    onAddCoursework: (title: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedType by remember { mutableStateOf(primaryType) }
    var count by remember { mutableIntStateOf(1) }
    var customTitle by remember { mutableStateOf("") }

    val primaryPrefix = workTypeDefaultPrefix(primaryType)
    val courseworkTitle = workTypeDefaultPrefix(WorkType.COURSEWORK)

    val previewText = if (selectedType == WorkType.COURSEWORK) {
        courseworkTitle
    } else if (count == 1) {
        customTitle.trim().ifEmpty { "$primaryPrefix №${existingPrimaryCount + 1}" }
    } else {
        "$primaryPrefix №${existingPrimaryCount + 1} – $primaryPrefix №${existingPrimaryCount + count}"
    }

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
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = stringResource(R.string.dialog_add_work_title),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = previewText,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.Medium
                )
            }

            if (!hasCourseworkAlready && primaryType != WorkType.COURSEWORK) {
                LabTrackSegmentedControl(
                    options = listOf(
                        primaryType to workTypeLabel(primaryType),
                        WorkType.COURSEWORK to workTypeLabel(WorkType.COURSEWORK)
                    ),
                    selected = selectedType,
                    onSelect = { selectedType = it }
                )
            }

            if (selectedType != WorkType.COURSEWORK) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.add_work_count_label),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FilledTonalIconButton(
                                onClick = { if (count > 1) count-- },
                                enabled = count > 1,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                            Text(
                                text = count.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(30.dp),
                                textAlign = TextAlign.Center
                            )
                            FilledTonalIconButton(
                                onClick = { if (count < 50) count++ },
                                enabled = count < 50,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }

                AnimatedVisibility(visible = count == 1) {
                    OutlinedTextField(
                        value = customTitle,
                        onValueChange = { customTitle = it },
                        label = { Text(stringResource(R.string.field_work_title_label)) },
                        placeholder = { Text("$primaryPrefix №${existingPrimaryCount + 1}") },
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            Button(
                onClick = {
                    if (selectedType == WorkType.COURSEWORK) {
                        onAddCoursework(courseworkTitle)
                    } else {
                        onAddPrimary(count, if (count == 1) customTitle else null)
                    }
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text(
                    text = stringResource(R.string.action_add),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditWorkBottomSheet(
    work: WorkItem,
    onDismiss: () -> Unit,
    onSave: (WorkItem) -> Unit,
    onDelete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var title by remember(work.id) { mutableStateOf(work.title) }
    var status by remember(work.id) { mutableStateOf(work.status.normalizeFor(work.type)) }
    var note by remember(work.id) { mutableStateOf(work.note) }
    var showNoteField by remember(work.id) { mutableStateOf(work.note.isNotBlank()) }
    val allowedStatuses = remember(work.type) { WorkStatus.allowedFor(work.type) }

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
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        text = workTypeLabel(work.type),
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
                                textAlign = TextAlign.Center,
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

            AnimatedVisibility(visible = showNoteField) {
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(stringResource(R.string.field_note_label)) },
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Text),
                    trailingIcon = {
                        IconButton(
                            onClick = {
                                note = ""
                                showNoteField = false
                            }
                        ) {
                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_cancel), modifier = Modifier.size(18.dp))
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (!showNoteField) {
                Surface(
                    onClick = { showNoteField = true },
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = stringResource(R.string.action_add_note),
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Button(
                onClick = {
                    onSave(
                        work.copy(
                            title = title.trim().ifEmpty { work.title },
                            status = status.normalizeFor(work.type),
                            note = if (showNoteField) note.trim() else ""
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
