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
import androidx.compose.foundation.shape.RoundedCornerShape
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
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.logic.ProgressStats
import com.darkxwn.labtrack.domain.model.DisciplineProgressBarMode
import com.darkxwn.labtrack.domain.model.ProgressDefenseDisplayMode
import com.darkxwn.labtrack.domain.model.WorkItem
import com.darkxwn.labtrack.domain.model.WorkStatus

@Composable
fun OverallProgressWidgetCard(
    stats: ProgressStats,
    disciplineCount: Int,
    displayMode: ProgressDefenseDisplayMode,
    modifier: Modifier = Modifier
) {
    val readyColors = statusColors(WorkStatus.READY_TO_DEFEND)
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val submittedArcColor = MaterialTheme.colorScheme.primary
    val readyArcColor = readyColors.first

    val submittedTarget = stats.submittedFraction
    val readyTarget = if (displayMode == ProgressDefenseDisplayMode.RING_SEGMENT) {
        stats.readyFraction
    } else {
        0f
    }

    val animatedSubmitted by animateFloatAsState(
        targetValue = submittedTarget,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "statusRingSubmitted"
    )
    val animatedReady by animateFloatAsState(
        targetValue = readyTarget,
        animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing),
        label = "statusRingReady"
    )

    val cardShape = RoundedCornerShape(22.dp)

    // Bottom "Ready to defend" tab is always shown; the setting only controls whether
    // ready-to-defend works are also drawn as an amber segment on the ring.
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(readyColors.second)
            .animateContentSize()
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = cardShape,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.Bottom,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(R.string.status_submitted_label_widget),
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = 18.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        fontSize = 25.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                ) {
                                    append(stats.submitted.toString())
                                }
                                withStyle(
                                    SpanStyle(
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.72f)
                                    )
                                ) {
                                    append(" / ${stats.total}")
                                }
                            }
                        )
                    }

                    // Compact category breakdown directly under "Submitted" as submitted / total
                    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                        CategoryRatioRow(
                            label = stringResource(R.string.category_courseworks),
                            submitted = stats.courseworkSubmitted,
                            total = stats.courseworkTotal
                        )
                        CategoryRatioRow(
                            label = stringResource(R.string.category_labs),
                            submitted = stats.labSubmitted,
                            total = stats.labTotal
                        )
                        CategoryRatioRow(
                            label = stringResource(R.string.category_practices),
                            submitted = stats.practiceSubmitted,
                            total = stats.practiceTotal
                        )
                        CategoryRatioRow(
                            label = stringResource(R.string.category_other),
                            submitted = stats.otherSubmitted,
                            total = stats.otherTotal
                        )
                    }

                    if (stats.total == 0) {
                        Text(
                            text = stringResource(R.string.home_progress_subtitle_empty),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(
                    modifier = Modifier.size(92.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.size(92.dp)) {
                        val strokePx = 9.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        val topLeft = Offset(inset, inset)

                        val remaining = (1f - animatedSubmitted - animatedReady).coerceAtLeast(0f)
                        val rawSegments = buildList<Pair<Float, Color>> {
                            if (animatedSubmitted > 0.002f) add(animatedSubmitted to submittedArcColor)
                            if (animatedReady > 0.002f) add(animatedReady to readyArcColor)
                            if (remaining > 0.002f) add(remaining to trackColor)
                        }

                        if (rawSegments.isEmpty()) {
                            drawArc(
                                color = trackColor,
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        } else if (rawSegments.size == 1) {
                            drawArc(
                                color = rawSegments.first().second,
                                startAngle = -90f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        } else {
                            val radiusPx = (arcSize.width / 2f).coerceAtLeast(1f)
                            val capHalfDeg = Math.toDegrees((strokePx / 2.0) / radiusPx).toFloat()
                            val gapDeg = (capHalfDeg * 2f) + 6f
                            val totalGap = gapDeg * rawSegments.size
                            val usableSweep = (360f - totalGap).coerceAtLeast(0f)
                            val minSegSweep = 6f

                            val rawWeights = rawSegments.map { it.first.coerceAtLeast(0f) }
                            val weightSum = rawWeights.sum().coerceAtLeast(0.0001f)
                            val initialSweeps = rawWeights.map { (it / weightSum) * usableSweep }
                            val deficit = initialSweeps.sumOf { (minSegSweep - it).coerceAtLeast(0f).toDouble() }.toFloat()
                            val adjustable = initialSweeps.filter { it > minSegSweep }
                            val adjustableExcess = adjustable.sumOf { (it - minSegSweep).toDouble() }.toFloat().coerceAtLeast(0.0001f)

                            val finalSweeps = initialSweeps.map { s ->
                                if (s <= minSegSweep) {
                                    minSegSweep
                                } else {
                                    val share = (s - minSegSweep) / adjustableExcess
                                    (s - deficit * share).coerceAtLeast(minSegSweep)
                                }
                            }

                            var startAngle = -90f
                            rawSegments.forEachIndexed { idx, (_, color) ->
                                val sweep = finalSweeps[idx]
                                drawArc(
                                    color = color,
                                    startAngle = startAngle + gapDeg / 2f,
                                    sweepAngle = sweep,
                                    useCenter = false,
                                    topLeft = topLeft,
                                    size = arcSize,
                                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                                )
                                startAngle += sweep + gapDeg
                            }
                        }
                    }

                    Text(
                        text = "${stats.submittedPercent}%",
                        style = MaterialTheme.typography.titleLarge.copy(fontSize = 20.sp),
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.home_progress_ready_chip_label),
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = readyColors.third
            )
            Text(
                text = stats.readyToDefend.toString(),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = readyColors.third
            )
        }
    }
}

@Composable
private fun CategoryRatioRow(
    label: String,
    submitted: Int,
    total: Int,
    modifier: Modifier = Modifier
) {
    val active = total > 0
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.5.sp),
            color = if (active) {
                MaterialTheme.colorScheme.onSurfaceVariant
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = "$submitted / $total",
            style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
            fontWeight = FontWeight.SemiBold,
            color = if (active) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            },
            maxLines = 1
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
    works: List<WorkItem> = emptyList(),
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
            drawRoundRect(color = trackColor, size = size, cornerRadius = radius)
            return@Canvas
        }

        if (mode == DisciplineProgressBarMode.PER_WORK) {
            if (works.isNotEmpty()) {
                val ordered = works.sortedWith(compareBy<WorkItem>({ it.orderIndex }, { it.id }))
                val count = ordered.size.coerceAtMost(30)
                val gapPx = if (count <= 1) 0f else if (count <= 12) 4.dp.toPx() else 2.5.dp.toPx()
                val totalGap = gapPx * (count - 1)
                val segWidth = ((size.width - totalGap) / count).coerceAtLeast(2f)

                var x = 0f
                for (i in 0 until count) {
                    val status = ordered[i].status
                    val color = when (status) {
                        WorkStatus.SUBMITTED -> submittedColor
                        WorkStatus.READY_TO_DEFEND -> readyColor
                        WorkStatus.NOT_SUBMITTED -> trackColor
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
            }
        } else {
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
