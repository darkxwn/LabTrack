package com.darkxwn.labtrack.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.model.AppLanguage
import com.darkxwn.labtrack.domain.model.DisciplineProgressBarMode
import com.darkxwn.labtrack.domain.model.DisciplineTeachersCodec
import com.darkxwn.labtrack.domain.model.DisciplineWithWorks
import com.darkxwn.labtrack.domain.model.PairTimeSlot
import com.darkxwn.labtrack.domain.model.WorkStatus
import com.darkxwn.labtrack.ui.MainUiState
import com.darkxwn.labtrack.ui.components.DisciplineLinearProgressBar
import com.darkxwn.labtrack.ui.components.scheduleSlotText
import com.darkxwn.labtrack.ui.components.statusColors
import com.darkxwn.labtrack.ui.components.workStatusLabel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DisciplinesScreen(
    uiState: MainUiState,
    onAddClick: () -> Unit,
    onDisciplineClick: (Long) -> Unit,
    bottomBarClearance: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val activeDisciplines = remember(uiState.disciplines) {
        uiState.disciplines.filterNot { it.isAllDone }
    }
    val completedDisciplines = remember(uiState.disciplines) {
        uiState.disciplines.filter { it.isAllDone }
    }
    val settings = uiState.settings

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.nav_disciplines),
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    if (uiState.disciplines.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier.padding(end = 16.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.home_progress_disciplines_count, uiState.disciplines.size),
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.padding(bottom = bottomBarClearance)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = stringResource(R.string.action_add_discipline)
                )
            }
        }
    ) { innerPadding ->
        if (uiState.disciplines.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 32.dp)
                    .padding(bottom = bottomBarClearance),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MenuBook,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                    Text(
                        text = stringResource(R.string.empty_disciplines_title),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.empty_disciplines_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 96.dp + bottomBarClearance
                ),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = activeDisciplines,
                    key = { it.discipline.id }
                ) { item ->
                    DisciplineCard(
                        item = item,
                        language = settings.language,
                        progressBarMode = settings.disciplineProgressBarMode,
                        classScheduleEnabled = settings.classScheduleEnabled,
                        classPairTimes = settings.classPairTimes,
                        onClick = { onDisciplineClick(item.discipline.id) }
                    )
                }

                if (completedDisciplines.isNotEmpty()) {
                    item(key = "completed_separator") {
                        val submittedColors = statusColors(WorkStatus.SUBMITTED)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = if (activeDisciplines.isNotEmpty()) 8.dp else 0.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            HorizontalDivider(
                                color = submittedColors.first.copy(alpha = 0.35f),
                                modifier = Modifier.weight(1f)
                            )
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = submittedColors.first,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = stringResource(R.string.disciplines_completed_section),
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = submittedColors.first
                                )
                            }
                            HorizontalDivider(
                                color = submittedColors.first.copy(alpha = 0.35f),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    items(
                        items = completedDisciplines,
                        key = { it.discipline.id }
                    ) { item ->
                        DisciplineCard(
                            item = item,
                            language = settings.language,
                            progressBarMode = settings.disciplineProgressBarMode,
                            classScheduleEnabled = settings.classScheduleEnabled,
                            classPairTimes = settings.classPairTimes,
                            onClick = { onDisciplineClick(item.discipline.id) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DisciplineCard(
    item: DisciplineWithWorks,
    language: AppLanguage,
    progressBarMode: DisciplineProgressBarMode,
    classScheduleEnabled: Boolean,
    classPairTimes: List<PairTimeSlot>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val discipline = item.discipline
    val isDone = item.isAllDone
    val submittedColors = statusColors(WorkStatus.SUBMITTED)
    val readyColors = statusColors(WorkStatus.READY_TO_DEFEND)

    val regularWorks = item.regularWorks
    val courseworkWorks = item.courseworkWorks
    val barWorks = if (regularWorks.isNotEmpty()) regularWorks else item.works
    val barTotal = barWorks.size
    val barSubmitted = barWorks.count { it.status == WorkStatus.SUBMITTED }
    val barReady = barWorks.count { it.status == WorkStatus.READY_TO_DEFEND }

    val teachersSummary = remember(discipline.teacher) {
        DisciplineTeachersCodec.formatCardSummary(discipline.teacher, maxCount = 2, separator = " · ")
    }

    val cardContainerColor = if (isDone) {
        submittedColors.second
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    }
    val titleColor = if (isDone) submittedColors.third else MaterialTheme.colorScheme.onSurface
    val subtextColor = if (isDone) submittedColors.third.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant
    val primaryBarColor = if (isDone) submittedColors.first else MaterialTheme.colorScheme.primary

    Card(
        onClick = onClick,
        colors = CardDefaults.cardColors(containerColor = cardContainerColor),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = discipline.name,
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 19.sp),
                        fontWeight = FontWeight.Bold,
                        color = titleColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (teachersSummary.isNotBlank()) {
                        Text(
                            text = teachersSummary,
                            style = MaterialTheme.typography.bodySmall,
                            color = subtextColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = if (isDone) {
                        submittedColors.first.copy(alpha = 0.2f)
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Text(
                        text = "$barSubmitted / $barTotal",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isDone) submittedColors.third else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            if (regularWorks.isNotEmpty() || courseworkWorks.isEmpty()) {
                DisciplineLinearProgressBar(
                    submitted = barSubmitted,
                    ready = barReady,
                    total = barTotal,
                    mode = progressBarMode,
                    works = barWorks,
                    height = 8.dp,
                    submittedColor = primaryBarColor,
                    trackColor = if (isDone) {
                        submittedColors.first.copy(alpha = 0.2f)
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHighest
                    }
                )

                if (barReady > 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End
                    ) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = readyColors.second
                        ) {
                            Text(
                                text = stringResource(R.string.home_day_ready_badge, barReady),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = readyColors.third,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }

            if (courseworkWorks.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    courseworkWorks.forEach { cw ->
                        val cwColors = statusColors(cw.status)
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (isDone) {
                                submittedColors.first.copy(alpha = 0.16f)
                            } else {
                                cwColors.second
                            },
                            border = if (cw.status == WorkStatus.NOT_SUBMITTED && !isDone) {
                                BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                            } else null
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Assignment,
                                    contentDescription = null,
                                    tint = cwColors.third,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "${cw.title}: ${workStatusLabel(cw.status)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = cwColors.third,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            if (discipline.schedule.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    discipline.schedule.forEach { slot ->
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isDone) {
                                submittedColors.first.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceContainerHigh
                            }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Schedule,
                                    contentDescription = null,
                                    tint = subtextColor,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = scheduleSlotText(
                                        slot = slot,
                                        language = language,
                                        classScheduleEnabled = classScheduleEnabled,
                                        classPairTimes = classPairTimes,
                                        fullDayName = false
                                    ),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = subtextColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
