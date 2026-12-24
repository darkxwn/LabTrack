package com.darkxwn.labtrack.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.logic.ProgressStats
import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.DisciplineProgressBarMode
import com.darkxwn.labtrack.domain.model.ProgressDefenseDisplayMode
import com.darkxwn.labtrack.ui.components.DisciplineLinearProgressBar
import com.darkxwn.labtrack.ui.components.LabTrackSegmentedControl
import com.darkxwn.labtrack.ui.components.LabTrackSubmenuScreen
import com.darkxwn.labtrack.ui.components.OverallProgressWidgetCard

@Composable
fun InterfaceSettingsScreen(
    settings: AppSettings,
    stats: ProgressStats,
    disciplineCount: Int,
    onProgressDefenseModeChange: (ProgressDefenseDisplayMode) -> Unit,
    onDisciplineProgressBarModeChange: (DisciplineProgressBarMode) -> Unit,
    onNavigateBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Use real stats when available; otherwise show a realistic sample so the preview is always meaningful.
    val previewStats = if (stats.total > 0) stats else ProgressStats(
        total = 10,
        submitted = 5,
        readyToDefend = 2,
        notSubmitted = 3
    )
    val previewDisciplineCount = if (stats.total > 0) disciplineCount else 3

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

            Text(
                text = stringResource(R.string.interface_section_discipline_bar),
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
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.interface_preview_sample_subject),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "50%",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    DisciplineLinearProgressBar(
                        submitted = 4,
                        ready = 2,
                        total = 8,
                        mode = settings.disciplineProgressBarMode,
                        height = 9.dp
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
            }
        }
    }
}
