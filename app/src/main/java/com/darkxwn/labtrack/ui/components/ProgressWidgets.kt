package com.darkxwn.labtrack.ui.components

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.logic.ProgressStats
import com.darkxwn.labtrack.domain.model.DisciplineProgressBarMode
import com.darkxwn.labtrack.domain.model.ProgressDefenseDisplayMode
import com.darkxwn.labtrack.domain.model.WorkStatus

@Composable
fun OverallProgressWidgetCard(
    stats: ProgressStats,
    disciplineCount: Int,
    displayMode: ProgressDefenseDisplayMode,
    modifier: Modifier = Modifier
) {
    val readyColors = statusColors(WorkStatus.READY_TO_DEFEND)
    val notSubmittedColors = statusColors(WorkStatus.NOT_SUBMITTED)

    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val submittedArcColor = MaterialTheme.colorScheme.primary
    val readyArcColor = readyColors.first

    val fillAnim by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
        label = "segmentedRingReveal"
    )

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = RoundedCornerShape(22.dp),
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                Text(
                    text = stringResource(R.string.home_progress_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (stats.total == 0) {
                        stringResource(R.string.home_progress_subtitle_empty)
                    } else {
                        stringResource(R.string.home_progress_subtitle, stats.submitted, stats.total, disciplineCount)
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    ProgressStatRow(
                        dotColor = submittedArcColor,
                        label = stringResource(R.string.status_submitted),
                        count = stats.submitted
                    )
                    if (displayMode == ProgressDefenseDisplayMode.RING_SEGMENT) {
                        ProgressStatRow(
                            dotColor = readyArcColor,
                            label = stringResource(R.string.status_ready_to_defend),
                            count = stats.readyToDefend
                        )
                    }
                    ProgressStatRow(
                        dotColor = notSubmittedColors.first,
                        label = stringResource(R.string.status_not_submitted),
                        count = stats.notSubmitted
                    )
                }

                Box(
                    modifier = Modifier.size(126.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(126.dp)) {
                        val strokePx = 13.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        val topLeft = Offset(inset, inset)

                        val total = stats.total
                        if (total <= 0) {
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Butt)
                            )
                        } else {
                            // Keep gaps crisp even if there are many works
                            val visualCount = total.coerceAtMost(36)
                            val rawGapDeg = when {
                                visualCount == 1 -> 0f
                                visualCount <= 12 -> 7f
                                visualCount <= 24 -> 4.5f
                                else -> 2.8f
                            }
                            val stepDeg = 360f / visualCount.toFloat()
                            val sweepDeg = (stepDeg - rawGapDeg).coerceAtLeast(1.5f)
                            val useRoundCap = visualCount <= 14 && sweepDeg > 12f
                            val cap = if (useRoundCap) StrokeCap.Butt else StrokeCap.Butt

                            val submittedVisual = if (total == visualCount) {
                                stats.submitted
                            } else {
                                ((stats.submitted.toFloat() / total.toFloat()) * visualCount).toInt()
                            }
                            val readyVisual = if (displayMode == ProgressDefenseDisplayMode.RING_SEGMENT) {
                                if (total == visualCount) {
                                    stats.readyToDefend
                                } else {
                                    ((stats.readyToDefend.toFloat() / total.toFloat()) * visualCount).toInt()
                                }
                            } else {
                                0
                            }

                            for (i in 0 until visualCount) {
                                val startAngle = -90f + i * stepDeg + rawGapDeg / 2f
                                val segColor = when {
                                    i < submittedVisual -> submittedArcColor
                                    i < submittedVisual + readyVisual -> readyArcColor
                                    else -> trackColor
                                }
                                drawArc(
                                    color = segColor,
                                    startAngle = startAngle,
                                    sweepAngle = sweepDeg * fillAnim,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = cap)
                                )
                            }
                        }
                    }

                    Text(
                        text = "${stats.submittedPercent}%",
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 27.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            if (displayMode == ProgressDefenseDisplayMode.BOTTOM_CHIP) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = readyColors.second,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(9.dp)
                                    .clip(CircleShape)
                                    .background(readyColors.first)
                            )
                            Text(
                                text = stringResource(R.string.home_progress_ready_chip_label),
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = readyColors.third
                            )
                        }
                        Text(
                            text = stats.readyToDefend.toString(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = readyColors.third
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgressStatRow(
    dotColor: Color,
    label: String,
    count: Int
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun DisciplineLinearProgressBar(
    submitted: Int,
    ready: Int,
    total: Int,
    mode: DisciplineProgressBarMode,
    modifier: Modifier = Modifier,
    height: Dp = 8.dp,
    submittedColor: Color = MaterialTheme.colorScheme.primary,
    readyColor: Color = statusColors(WorkStatus.READY_TO_DEFEND).first,
    trackColor: Color = MaterialTheme.colorScheme.surfaceContainerHighest
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
    ) {
        val radius = CornerRadius(size.height / 2f, size.height / 2f)
        if (total <= 0) {
            drawRoundRect(
                color = trackColor,
                size = size,
                cornerRadius = radius
            )
            return@Canvas
        }

        if (mode == DisciplineProgressBarMode.PER_WORK) {
            val visualCount = total.coerceAtMost(30)
            val gapPx = if (visualCount <= 1) 0f else if (visualCount <= 12) 4.dp.toPx() else 2.5.dp.toPx()
            val totalGap = gapPx * (visualCount - 1)
            val segWidth = ((size.width - totalGap) / visualCount).coerceAtLeast(2f)

            val submittedVisual = if (total == visualCount) submitted else ((submitted.toFloat() / total) * visualCount).toInt()
            val readyVisual = if (total == visualCount) ready else ((ready.toFloat() / total) * visualCount).toInt()

            var x = 0f
            for (i in 0 until visualCount) {
                val color = when {
                    i < submittedVisual -> submittedColor
                    i < submittedVisual + readyVisual -> readyColor
                    else -> trackColor
                }
                drawRoundRect(
                    color = color,
                    topLeft = Offset(x, 0f),
                    size = Size(segWidth, size.height),
                    cornerRadius = radius
                )
                x += segWidth + gapPx
            }
        } else {
            // STATUS_GROUPS: continuous grouped bars by status
            val gapPx = 2.dp.toPx()
            val submittedFrac = (submitted.toFloat() / total.toFloat()).coerceIn(0f, 1f)
            val readyFrac = (ready.toFloat() / total.toFloat()).coerceIn(0f, 1f - submittedFrac)
            val remainingFrac = (1f - submittedFrac - readyFrac).coerceAtLeast(0f)

            val activeGroups = listOf(
                submittedFrac to submittedColor,
                readyFrac to readyColor,
                remainingFrac to trackColor
            ).filter { it.first > 0.001f }

            val totalGap = gapPx * (activeGroups.size - 1).coerceAtLeast(0)
            val usableWidth = (size.width - totalGap).coerceAtLeast(0f)
            var x = 0f
            activeGroups.forEachIndexed { idx, (frac, color) ->
                val segW = if (idx == activeGroups.lastIndex) {
                    (size.width - x).coerceAtLeast(0f)
                } else {
                    usableWidth * frac
                }
                if (segW > 0f) {
                    drawRoundRect(
                        color = color,
                        topLeft = Offset(x, 0f),
                        size = Size(segW, size.height),
                        cornerRadius = radius
                    )
                }
                x += segW + gapPx
            }
        }
    }
}
