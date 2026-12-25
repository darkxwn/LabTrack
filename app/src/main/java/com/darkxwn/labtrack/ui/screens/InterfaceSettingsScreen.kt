package com.darkxwn.labtrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.logic.ProgressStats
import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.CourseworkDisplayMode
import com.darkxwn.labtrack.domain.model.Discipline
import com.darkxwn.labtrack.domain.model.DisciplineProgressBarMode
import com.darkxwn.labtrack.domain.model.DisciplineWithWorks
import com.darkxwn.labtrack.domain.model.ProgressDefenseDisplayMode
import com.darkxwn.labtrack.domain.model.ScheduleSlot
import com.darkxwn.labtrack.domain.model.WeekParity
import com.darkxwn.labtrack.domain.model.WorkItem
import com.darkxwn.labtrack.domain.model.WorkStatus
import com.darkxwn.labtrack.domain.model.WorkType
import com.darkxwn.labtrack.ui.components.LabTrackSegmentedControl
import com.darkxwn.labtrack.ui.components.LabTrackSubmenuScreen
import com.darkxwn.labtrack.ui.components.OverallProgressWidgetCard

@Composable
fun InterfaceSettingsScreen(
    settings: AppSettings,
    stats: ProgressStats,
    disciplineCount: Int,
    sampleDiscipline: DisciplineWithWorks? = null,
    onProgressDefenseModeChange: (ProgressDefenseDisplayMode) -> Unit,
    onDisciplineProgressBarModeChange: (DisciplineProgressBarMode) -> Unit,
    onCourseworkDisplayModeChange: (CourseworkDisplayMode) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Use real stats when available; otherwise show a realistic sample so the preview is always meaningful.
    val previewStats = if (stats.total > 0) stats else ProgressStats(
        total = 10,
        submitted = 5,
        readyToDefend = 2,
        notSubmitted = 3,
        courseworkTotal = 1,
        labTotal = 6,
        practiceTotal = 2,
        otherTotal = 1
    )
    val previewDisciplineCount = if (stats.total > 0) disciplineCount else 3

    val sampleTitle = stringResource(R.string.interface_preview_sample_subject)
    val sampleTeachers = stringResource(R.string.interface_preview_sample_teachers)
    val courseworkTitle = stringResource(R.string.work_prefix_coursework)
    val previewCardItem = remember(sampleDiscipline, sampleTitle, sampleTeachers, courseworkTitle) {
        sampleDiscipline ?: DisciplineWithWorks(
            discipline = Discipline(
                id = -1L,
                name = sampleTitle,
                teacher = sampleTeachers.replace('|', '\n'),
                schedule = listOf(ScheduleSlot(weekParity = WeekParity.UPPER, dayOfWeek = 1, pairNumber = 2))
            ),
            works = listOf(
                WorkItem(id = 1, type = WorkType.LAB, title = "1", orderIndex = 0, status = WorkStatus.SUBMITTED),
                WorkItem(id = 2, type = WorkType.LAB, title = "2", orderIndex = 1, status = WorkStatus.SUBMITTED),
                WorkItem(id = 3, type = WorkType.LAB, title = "3", orderIndex = 2, status = WorkStatus.READY_TO_DEFEND),
                WorkItem(id = 4, type = WorkType.LAB, title = "4", orderIndex = 3, status = WorkStatus.NOT_SUBMITTED),
                WorkItem(id = 5, type = WorkType.LAB, title = "5", orderIndex = 4, status = WorkStatus.SUBMITTED),
                WorkItem(id = 6, type = WorkType.LAB, title = "6", orderIndex = 5, status = WorkStatus.NOT_SUBMITTED),
                WorkItem(id = 7, type = WorkType.COURSEWORK, title = courseworkTitle, orderIndex = 6, status = WorkStatus.NOT_SUBMITTED)
            )
        )
    }

    LabTrackSubmenuScreen(
        title = stringResource(R.string.settings_interface),
        liquidGlassLevel = settings.liquidGlassLevel,
        onNavigateBack = onNavigateBack,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Home progress widget: title -> live preview -> parameters card
            Text(
                text = stringResource(R.string.interface_section_home_progress),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            OverallProgressWidgetCard(
                stats = previewStats,
                disciplineCount = previewDisciplineCount,
                displayMode = settings.progressDefenseDisplayMode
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
                    Text(
                        text = stringResource(R.string.settings_progress_defense_mode),
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.Medium
                    )
                    LabTrackSegmentedControl(
                        options = listOf(
                            ProgressDefenseDisplayMode.RING_SEGMENT to stringResource(R.string.progress_mode_ring_short),
                            ProgressDefenseDisplayMode.BOTTOM_CHIP to stringResource(R.string.progress_mode_chip_short)
                        ),
                        selected = settings.progressDefenseDisplayMode,
                        onSelect = onProgressDefenseModeChange
                    )
                }
            }

            // 2. Discipline card: title -> live real DisciplineCard preview -> parameters card
            Text(
                text = stringResource(R.string.interface_section_discipline_card),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary
            )

            DisciplineCard(
                item = previewCardItem,
                language = settings.language,
                progressBarMode = settings.disciplineProgressBarMode,
                courseworkDisplayMode = settings.courseworkDisplayMode,
                classScheduleEnabled = settings.classScheduleEnabled,
                classPairTimes = settings.classPairTimes,
                onClick = {}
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
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.interface_bar_mode_label),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        LabTrackSegmentedControl(
                            options = listOf(
                                DisciplineProgressBarMode.STATUS_GROUPS to stringResource(R.string.bar_mode_status_groups),
                                DisciplineProgressBarMode.PER_WORK to stringResource(R.string.bar_mode_per_work)
                            ),
                            selected = settings.disciplineProgressBarMode,
                            onSelect = onDisciplineProgressBarModeChange
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = stringResource(R.string.interface_coursework_mode_label),
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        LabTrackSegmentedControl(
                            options = listOf(
                                CourseworkDisplayMode.NONE to stringResource(R.string.coursework_mode_none),
                                CourseworkDisplayMode.CHIP to stringResource(R.string.coursework_mode_chip),
                                CourseworkDisplayMode.PROGRESS_BAR to stringResource(R.string.coursework_mode_bar)
                            ),
                            selected = settings.courseworkDisplayMode,
                            onSelect = onCourseworkDisplayModeChange
                        )
                    }
                }
            }
        }
    }
}
