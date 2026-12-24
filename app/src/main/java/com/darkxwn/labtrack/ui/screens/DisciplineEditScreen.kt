package com.darkxwn.labtrack.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.model.AppLanguage
import com.darkxwn.labtrack.domain.model.BaseAccentColor
import com.darkxwn.labtrack.domain.model.Discipline
import com.darkxwn.labtrack.domain.model.DisciplineWithWorks
import com.darkxwn.labtrack.domain.model.LiquidGlassLevel
import com.darkxwn.labtrack.domain.model.PairTimeSlot
import com.darkxwn.labtrack.domain.model.ScheduleSlot
import com.darkxwn.labtrack.domain.model.WeekParity
import com.darkxwn.labtrack.domain.model.WorkItem
import com.darkxwn.labtrack.domain.model.WorkStatus
import com.darkxwn.labtrack.domain.model.WorkType
import com.darkxwn.labtrack.ui.components.CircularGlassIconButton
import com.darkxwn.labtrack.ui.components.LabTrackSegmentedControl
import com.darkxwn.labtrack.ui.components.LabTrackSubmenuScreen
import com.darkxwn.labtrack.ui.components.dayOfWeekShortLabel
import com.darkxwn.labtrack.ui.components.scheduleSlotText
import com.darkxwn.labtrack.ui.components.statusColors
import com.darkxwn.labtrack.ui.components.workStatusLabel
import com.darkxwn.labtrack.ui.components.workTypeDefaultPrefix
import com.darkxwn.labtrack.ui.components.workTypeLabel
import java.util.UUID

@Composable
fun DisciplineEditScreen(
    disciplineId: Long,
    liveItem: DisciplineWithWorks?,
    language: AppLanguage,
    liquidGlassLevel: LiquidGlassLevel,
    classScheduleEnabled: Boolean,
    classPairTimes: List<PairTimeSlot>,
    savedTeachers: List<String>,
    loadDiscipline: suspend (Long) -> Discipline?,
    onSave: (Discipline, List<WorkItem>?) -> Unit,
    onAddWorkBatch: (WorkType, String, Int) -> Unit,
    onSaveWork: (WorkItem) -> Unit,
    onDeleteWork: (Long) -> Unit,
    onDelete: (Long) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEditing = disciplineId > 0L
    var existingDiscipline by remember { mutableStateOf<Discipline?>(null) }
    var name by remember { mutableStateOf("") }
    var teacher by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var showTeacherField by remember { mutableStateOf(false) }
    var showNoteField by remember { mutableStateOf(false) }
    val schedule = remember { mutableStateListOf<ScheduleSlot>() }
    var showNameError by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    // Schedule builder state
    var pendingParity by remember { mutableStateOf(WeekParity.UPPER) }
    var pendingDay by remember { mutableIntStateOf(1) }
    var pendingPairNumber by remember { mutableStateOf<Int?>(null) }

    // Initial works (only for new disciplines): ONE primary type + optional 1 coursework
    var primaryWorkType by remember { mutableStateOf(WorkType.LAB) }
    var primaryWorkCount by remember { mutableIntStateOf(4) }
    var hasCoursework by remember { mutableStateOf(false) }

    val primaryPrefix = workTypeDefaultPrefix(primaryWorkType)
    val courseworkPrefix = workTypeDefaultPrefix(WorkType.COURSEWORK)

    LaunchedEffect(disciplineId) {
        if (isEditing) {
            val loaded = loadDiscipline(disciplineId)
            if (loaded != null) {
                existingDiscipline = loaded
                name = loaded.name
                teacher = loaded.teacher
                note = loaded.note
                showTeacherField = loaded.teacher.isNotBlank()
                showNoteField = loaded.note.isNotBlank()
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
                        colorArgb = BaseAccentColor.DEFAULT_ARGB
                    )
                    val savedDiscipline = base.copy(
                        id = if (isEditing) disciplineId else 0L,
                        name = trimmed,
                        teacher = if (showTeacherField) teacher.trim() else "",
                        note = if (showNoteField) note.trim() else "",
                        schedule = schedule.toList()
                    )
                    val initialWorks: List<WorkItem>? = if (!isEditing) {
                        buildList<WorkItem> {
                            var order = 0
                            repeat(primaryWorkCount) { idx ->
                                add(
                                    WorkItem(
                                        type = primaryWorkType,
                                        title = "$primaryPrefix №${idx + 1}",
                                        orderIndex = order++,
                                        status = WorkStatus.NOT_SUBMITTED
                                    )
                                )
                            }
                            if (hasCoursework) {
                                add(
                                    WorkItem(
                                        type = WorkType.COURSEWORK,
                                        title = courseworkPrefix,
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
                Text(text = stringResource(R.string.action_save), fontWeight = FontWeight.SemiBold)
            }
        },
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Discipline name
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                shape = RoundedCornerShape(22.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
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
                }
            }

            // Separate expandable Teacher block
            EditorExpandableFieldButton(
                expanded = showTeacherField,
                value = teacher,
                icon = Icons.Rounded.Person,
                buttonLabel = stringResource(R.string.action_add_teacher),
                fieldLabel = stringResource(R.string.field_teacher_label),
                singleLine = true,
                suggestions = savedTeachers,
                onExpand = { showTeacherField = true },
                onValueChange = { teacher = it },
                onCollapse = {
                    teacher = ""
                    showTeacherField = false
                }
            )

            // Separate expandable Note block
            EditorExpandableFieldButton(
                expanded = showNoteField,
                value = note,
                icon = Icons.Rounded.EditNote,
                buttonLabel = stringResource(R.string.action_add_note),
                fieldLabel = stringResource(R.string.field_note_label),
                singleLine = false,
                onExpand = { showNoteField = true },
                onValueChange = { note = it },
                onCollapse = {
                    note = ""
                    showNoteField = false
                }
            )

            // Works section (visible BOTH when creating and when editing!)
            Text(
                text = stringResource(if (isEditing) R.string.detail_works_section else R.string.editor_section_initial_works),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            if (!isEditing) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        LabTrackSegmentedControl(
                            options = listOf(
                                WorkType.LAB to stringResource(R.string.work_type_lab_plural),
                                WorkType.PRACTICE to stringResource(R.string.work_type_practice_plural),
                                WorkType.OTHER to stringResource(R.string.work_type_other)
                            ),
                            selected = primaryWorkType,
                            onSelect = { primaryWorkType = it }
                        )

                        WorkCountStepperRow(
                            label = stringResource(R.string.add_work_count_label),
                            count = primaryWorkCount,
                            onChange = { primaryWorkCount = it }
                        )

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Switch) { hasCoursework = !hasCoursework }
                                .padding(vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.editor_has_coursework_label),
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                Text(
                                    text = stringResource(R.string.editor_has_coursework_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(checked = hasCoursework, onCheckedChange = { hasCoursework = it })
                        }
                    }
                }
            } else if (liveItem != null) {
                val regularWorks = liveItem.regularWorks
                val existingPrimaryType = regularWorks.firstOrNull()?.type ?: WorkType.LAB
                val existingPrimaryPrefix = workTypeDefaultPrefix(existingPrimaryType)
                val existingCoursework = liveItem.courseworkWorks.firstOrNull()

                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        regularWorks.forEachIndexed { idx, work ->
                            if (idx > 0) {
                                HorizontalDivider(
                                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                            EditorWorkRowItem(
                                work = work,
                                onDelete = { onDeleteWork(work.id) }
                            )
                        }

                        if (regularWorks.isNotEmpty()) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) {
                                    onAddWorkBatch(existingPrimaryType, existingPrimaryPrefix, 1)
                                }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stringResource(R.string.action_add_work_typed, workTypeLabel(existingPrimaryType)),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Separate Coursework card
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                    shape = RoundedCornerShape(22.dp)
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Switch) {
                                    if (existingCoursework == null) {
                                        onSaveWork(
                                            WorkItem(
                                                disciplineId = liveItem.discipline.id,
                                                disciplineUid = liveItem.discipline.uid,
                                                type = WorkType.COURSEWORK,
                                                title = courseworkPrefix
                                            )
                                        )
                                    } else {
                                        onDeleteWork(existingCoursework.id)
                                    }
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = stringResource(R.string.editor_has_coursework_label),
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = stringResource(R.string.editor_has_coursework_hint),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Switch(
                                checked = existingCoursework != null,
                                onCheckedChange = { checked ->
                                    if (checked && existingCoursework == null) {
                                        onSaveWork(
                                            WorkItem(
                                                disciplineId = liveItem.discipline.id,
                                                disciplineUid = liveItem.discipline.uid,
                                                type = WorkType.COURSEWORK,
                                                title = courseworkPrefix
                                            )
                                        )
                                    } else if (!checked && existingCoursework != null) {
                                        onDeleteWork(existingCoursework.id)
                                    }
                                }
                            )
                        }
                        if (existingCoursework != null) {
                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                            EditorWorkRowItem(
                                work = existingCoursework,
                                onDelete = { onDeleteWork(existingCoursework.id) }
                            )
                        }
                    }
                }
            }

            // Schedule section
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

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        (1..7).forEach { day ->
                            val isSelected = pendingDay == day
                            val shape = RoundedCornerShape(10.dp)
                            val label = dayOfWeekShortLabel(day, language).take(2)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(38.dp)
                                    .clip(shape)
                                    .background(
                                        if (isSelected) MaterialTheme.colorScheme.primary
                                        else MaterialTheme.colorScheme.surfaceContainerHigh
                                    )
                                    .clickable(role = Role.Tab) { pendingDay = day },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    softWrap = false,
                                    overflow = TextOverflow.Clip
                                )
                            }
                        }
                    }

                    if (classScheduleEnabled) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.editor_pair_label),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            PairNumberSegmentedControl(
                                pairNumbers = classPairTimes.map { it.number },
                                selected = pendingPairNumber,
                                onSelect = { pendingPairNumber = it }
                            )
                        }
                    }

                    FilledTonalButton(
                        onClick = {
                            val chosenPair = if (classScheduleEnabled) pendingPairNumber else null
                            val duplicate = schedule.any {
                                it.weekParity == pendingParity &&
                                    it.dayOfWeek == pendingDay &&
                                    it.pairNumber == chosenPair
                            }
                            if (!duplicate) {
                                schedule.add(
                                    ScheduleSlot(
                                        id = UUID.randomUUID().toString(),
                                        weekParity = pendingParity,
                                        dayOfWeek = pendingDay,
                                        pairNumber = chosenPair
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
                                            text = scheduleSlotText(
                                                slot = slot,
                                                language = language,
                                                classScheduleEnabled = classScheduleEnabled,
                                                classPairTimes = classPairTimes,
                                                fullDayName = true
                                            ),
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.weight(1f)
                                        )
                                        IconButton(onClick = { schedule.remove(slot) }) {
                                            Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.action_delete), modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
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
                    Text(stringResource(R.string.action_delete), color = MaterialTheme.colorScheme.error)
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
private fun EditorWorkRowItem(
    work: WorkItem,
    onDelete: () -> Unit
) {
    val colors = statusColors(work.status)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = work.title,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = workTypeLabel(work.type),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            shape = RoundedCornerShape(100.dp),
            color = colors.second
        ) {
            Text(
                text = workStatusLabel(work.status),
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.SemiBold,
                color = colors.third,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
        }
        IconButton(
            onClick = onDelete,
            modifier = Modifier.size(34.dp)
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

@Composable
private fun PairNumberSegmentedControl(
    pairNumbers: List<Int>,
    selected: Int?,
    onSelect: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val options: List<Int?> = listOf(null) + pairNumbers
    val targetIndex = options.indexOf(selected).coerceAtLeast(0)
    val animatedIndex by animateFloatAsState(
        targetValue = targetIndex.toFloat(),
        animationSpec = spring(stiffness = 380f, dampingRatio = 0.88f),
        label = "pairSegmentedIndex"
    )
    val pillColor = MaterialTheme.colorScheme.primary
    val outerShape = RoundedCornerShape(100.dp)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = outerShape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(3.dp)
                .height(IntrinsicSize.Min)
                .drawBehind {
                    val segmentWidth = size.width / options.size
                    val corner = size.height / 2f
                    drawRoundRect(
                        color = pillColor,
                        topLeft = Offset(x = segmentWidth * animatedIndex, y = 0f),
                        size = Size(width = segmentWidth, height = size.height),
                        cornerRadius = CornerRadius(corner, corner)
                    )
                }
        ) {
            options.forEach { number ->
                val isSelected = selected == number
                val contentColor by animateColorAsState(
                    targetValue = if (isSelected) {
                        MaterialTheme.colorScheme.onPrimary
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    animationSpec = tween(durationMillis = 200, easing = FastOutSlowInEasing),
                    label = "pairSegmentColor"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(outerShape)
                        .semantics { this.selected = isSelected }
                        .clickable(role = Role.Tab) { onSelect(number) }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    if (number == null) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.editor_pair_none),
                            tint = contentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text(
                            text = number.toString(),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            color = contentColor,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EditorExpandableFieldButton(
    expanded: Boolean,
    value: String,
    icon: ImageVector,
    buttonLabel: String,
    fieldLabel: String,
    singleLine: Boolean,
    suggestions: List<String> = emptyList(),
    onExpand: () -> Unit,
    onValueChange: (String) -> Unit,
    onCollapse: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        AnimatedVisibility(visible = expanded) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = value,
                    onValueChange = onValueChange,
                    label = { Text(fieldLabel) },
                    singleLine = singleLine,
                    maxLines = if (singleLine) 1 else 3,
                    shape = RoundedCornerShape(14.dp),
                    trailingIcon = {
                        IconButton(onClick = onCollapse) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = stringResource(R.string.action_cancel),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (suggestions.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        suggestions.forEach { suggestion ->
                            InputChip(
                                selected = value.trim().equals(suggestion, ignoreCase = true),
                                onClick = { onValueChange(suggestion) },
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
        if (!expanded) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(role = Role.Button, onClick = onExpand)
                    .padding(horizontal = 16.dp, vertical = 13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}

@Composable
private fun WorkCountStepperRow(
    label: String,
    count: Int,
    onChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilledTonalIconButton(onClick = { if (count > 0) onChange(count - 1) }, enabled = count > 0, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.Remove, contentDescription = null, modifier = Modifier.size(18.dp))
            }
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.width(26.dp),
                textAlign = TextAlign.Center
            )
            FilledTonalIconButton(onClick = { if (count < 50) onChange(count + 1) }, enabled = count < 50, modifier = Modifier.size(34.dp)) {
                Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
            }
        }
    }
}
