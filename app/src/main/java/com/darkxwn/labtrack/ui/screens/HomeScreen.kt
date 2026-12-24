package com.darkxwn.labtrack.ui.screens

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DonutLarge
import androidx.compose.material.icons.rounded.SwapHoriz
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.logic.ProgressStats
import com.darkxwn.labtrack.domain.logic.WeekParityCalculator
import com.darkxwn.labtrack.domain.model.AppLanguage
import com.darkxwn.labtrack.domain.model.DisciplineWithWorks
import com.darkxwn.labtrack.domain.model.ProgressDefenseDisplayMode
import com.darkxwn.labtrack.domain.model.WeekParity
import com.darkxwn.labtrack.domain.model.WorkStatus
import com.darkxwn.labtrack.domain.update.AppReleaseInfo
import com.darkxwn.labtrack.ui.MainUiState
import com.darkxwn.labtrack.ui.components.NotificationPermissionBanner
import com.darkxwn.labtrack.ui.components.UpdateAvailableBanner
import com.darkxwn.labtrack.ui.components.formatLocalDate
import com.darkxwn.labtrack.ui.components.resolveSystemLanguageTag
import com.darkxwn.labtrack.ui.components.statusColors
import com.darkxwn.labtrack.ui.components.weekParityLabel
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: MainUiState,
    hasNotificationPermission: Boolean,
    availableUpdate: AppReleaseInfo? = null,
    onRequestNotificationPermission: () -> Unit,
    onOpenUpdateClick: () -> Unit = {},
    onDismissUpdateBanner: () -> Unit = {},
    onToggleProgressMode: () -> Unit = {},
    onToggleWeekParity: () -> Unit = {},
    onDisciplineClick: (Long) -> Unit = {},
    bottomBarClearance: Dp = 0.dp,
    modifier: Modifier = Modifier
) {
    val today = uiState.today
    val settings = uiState.settings
    val currentMonth = YearMonth.from(today)

    var visibleYear by rememberSaveable { mutableIntStateOf(currentMonth.year) }
    var visibleMonthValue by rememberSaveable { mutableIntStateOf(currentMonth.monthValue) }
    var selectedDateEpochDay by rememberSaveable { mutableLongStateOf(today.toEpochDay()) }

    val visibleMonth = remember(visibleYear, visibleMonthValue) {
        YearMonth.of(visibleYear, visibleMonthValue)
    }
    val selectedDate = remember(selectedDateEpochDay) {
        LocalDate.ofEpochDay(selectedDateEpochDay)
    }

    val selectedDayDisciplines = remember(
        uiState.disciplines,
        selectedDate,
        settings.weekParityAnchorEpochDay,
        settings.weekParityAnchor
    ) {
        WeekParityCalculator.disciplinesOnDate(
            items = uiState.disciplines,
            date = selectedDate,
            anchorEpochDay = settings.weekParityAnchorEpochDay,
            anchorParity = settings.weekParityAnchor
        )
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        fontWeight = FontWeight.Bold
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = 8.dp,
                    bottom = 24.dp + bottomBarClearance
                ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (!hasNotificationPermission) {
                NotificationPermissionBanner(
                    onAllowClick = onRequestNotificationPermission
                )
            }

            if (availableUpdate != null) {
                UpdateAvailableBanner(
                    release = availableUpdate,
                    onOpenClick = onOpenUpdateClick,
                    onDismissClick = onDismissUpdateBanner
                )
            }

            OverallProgressWidgetCard(
                stats = uiState.progressStats,
                disciplineCount = uiState.disciplines.size,
                displayMode = settings.progressDefenseDisplayMode,
                onToggleDisplayMode = onToggleProgressMode
            )

            ScheduleCalendarCard(
                visibleMonth = visibleMonth,
                today = today,
                selectedDate = selectedDate,
                disciplines = uiState.disciplines,
                selectedDayDisciplines = selectedDayDisciplines,
                anchorEpochDay = settings.weekParityAnchorEpochDay,
                anchorParity = settings.weekParityAnchor,
                language = settings.language,
                onPreviousMonth = {
                    val prev = visibleMonth.minusMonths(1)
                    visibleYear = prev.year
                    visibleMonthValue = prev.monthValue
                },
                onNextMonth = {
                    val next = visibleMonth.plusMonths(1)
                    visibleYear = next.year
                    visibleMonthValue = next.monthValue
                },
                onJumpToToday = {
                    visibleYear = currentMonth.year
                    visibleMonthValue = currentMonth.monthValue
                    selectedDateEpochDay = today.toEpochDay()
                },
                onSelectDate = { date ->
                    selectedDateEpochDay = date.toEpochDay()
                },
                onToggleWeekParity = onToggleWeekParity,
                onDisciplineClick = onDisciplineClick
            )
        }
    }
}

@Composable
private fun OverallProgressWidgetCard(
    stats: ProgressStats,
    disciplineCount: Int,
    displayMode: ProgressDefenseDisplayMode,
    onToggleDisplayMode: () -> Unit
) {
    val submittedColors = statusColors(WorkStatus.SUBMITTED)
    val readyColors = statusColors(WorkStatus.READY_TO_DEFEND)
    val notSubmittedColors = statusColors(WorkStatus.NOT_SUBMITTED)

    val animatedSubmitted by animateFloatAsState(
        targetValue = stats.submittedFraction,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "overallSubmittedArc"
    )
    val animatedReady by animateFloatAsState(
        targetValue = if (displayMode == ProgressDefenseDisplayMode.RING_SEGMENT) stats.readyFraction else 0f,
        animationSpec = tween(durationMillis = 600, easing = FastOutSlowInEasing),
        label = "overallReadyArc"
    )

    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val submittedArcColor = MaterialTheme.colorScheme.primary
    val readyArcColor = readyColors.first

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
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
                IconButton(
                    onClick = onToggleDisplayMode,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = if (displayMode == ProgressDefenseDisplayMode.RING_SEGMENT) {
                            Icons.Rounded.DonutLarge
                        } else {
                            Icons.Rounded.ViewAgenda
                        },
                        contentDescription = stringResource(R.string.home_progress_toggle_mode_desc),
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Box(
                    modifier = Modifier.size(134.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokePx = 14.dp.toPx()
                        val inset = strokePx / 2f
                        val arcSize = Size(size.width - strokePx, size.height - strokePx)
                        val topLeft = Offset(inset, inset)

                        drawArc(
                            color = trackColor,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokePx, cap = StrokeCap.Round)
                        )

                        if (animatedReady > 0.002f) {
                            val totalSweep = ((animatedSubmitted + animatedReady).coerceAtMost(1f)) * 360f
                            drawArc(
                                color = readyArcColor,
                                startAngle = -90f,
                                sweepAngle = totalSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }

                        if (animatedSubmitted > 0.002f) {
                            drawArc(
                                color = submittedArcColor,
                                startAngle = -90f,
                                sweepAngle = animatedSubmitted * 360f,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokePx, cap = StrokeCap.Round)
                            )
                        }
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${stats.submittedPercent}%",
                            style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.status_submitted_short),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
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
private fun ScheduleCalendarCard(
    visibleMonth: YearMonth,
    today: LocalDate,
    selectedDate: LocalDate,
    disciplines: List<DisciplineWithWorks>,
    selectedDayDisciplines: List<DisciplineWithWorks>,
    anchorEpochDay: Long,
    anchorParity: WeekParity,
    language: AppLanguage,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onJumpToToday: () -> Unit,
    onSelectDate: (LocalDate) -> Unit,
    onToggleWeekParity: () -> Unit,
    onDisciplineClick: (Long) -> Unit
) {
    val langTag = remember(language) { language.resolvedLocaleTag(resolveSystemLanguageTag()) }
    val javaLocale = remember(langTag) { Locale.forLanguageTag(langTag) }
    val monthTitle = remember(visibleMonth, javaLocale) {
        val raw = visibleMonth.atDay(1).format(DateTimeFormatter.ofPattern("LLLL yyyy", javaLocale))
        raw.replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase(javaLocale) else ch.toString() }
    }

    val orderedWeekdays = remember {
        (1..7).map { DayOfWeek.of(it) }
    }

    val dayCells = remember(visibleMonth) {
        val firstOfMonth = visibleMonth.atDay(1)
        val leadingEmpty = firstOfMonth.dayOfWeek.value - 1
        val totalDays = visibleMonth.lengthOfMonth()
        val cells = MutableList<LocalDate?>(leadingEmpty) { null }
        for (day in 1..totalDays) {
            cells += visibleMonth.atDay(day)
        }
        val trailingEmpty = (7 - (cells.size % 7)) % 7
        repeat(trailingEmpty) { cells += null }
        cells.chunked(7)
    }

    val selectedParity = remember(selectedDate, anchorEpochDay, anchorParity) {
        WeekParityCalculator.parityForDate(selectedDate, anchorEpochDay, anchorParity)
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        shape = RoundedCornerShape(22.dp),
        modifier = Modifier
            .fillMaxWidth()
            .animateContentSize()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = monthTitle,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 4.dp)
                )
                if (visibleMonth != YearMonth.from(today) || selectedDate != today) {
                    Surface(
                        onClick = onJumpToToday,
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                        modifier = Modifier.height(32.dp)
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = stringResource(R.string.home_calendar_today),
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1
                            )
                        }
                    }
                }
                IconButton(onClick = onPreviousMonth, modifier = Modifier.size(36.dp)) {
                    Icon(imageVector = Icons.Rounded.ChevronLeft, contentDescription = null)
                }
                IconButton(onClick = onNextMonth, modifier = Modifier.size(36.dp)) {
                    Icon(imageVector = Icons.Rounded.ChevronRight, contentDescription = null)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                orderedWeekdays.forEach { dayOfWeek ->
                    val label = dayOfWeek.getDisplayName(TextStyle.SHORT, javaLocale)
                        .trimEnd('.')
                        .replaceFirstChar { ch -> if (ch.isLowerCase()) ch.titlecase(javaLocale) else ch.toString() }
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                dayCells.forEach { weekRow ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        weekRow.forEach { date ->
                            if (date == null) {
                                Spacer(modifier = Modifier.weight(1f).height(44.dp))
                            } else {
                                val matchingCount = remember(disciplines, date, anchorEpochDay, anchorParity) {
                                    disciplines.count {
                                        WeekParityCalculator.hasClassOnDate(it.discipline, date, anchorEpochDay, anchorParity)
                                    }
                                }
                                val dotCount = matchingCount.coerceAtMost(3)
                                val isToday = date == today
                                val isSelected = date == selectedDate

                                val cellBg = when {
                                    isSelected -> MaterialTheme.colorScheme.primary
                                    isToday -> MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                                    else -> Color.Transparent
                                }
                                val numberColor = when {
                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                    isToday -> MaterialTheme.colorScheme.primary
                                    else -> MaterialTheme.colorScheme.onSurface
                                }
                                val dotColor = when {
                                    isSelected -> MaterialTheme.colorScheme.onPrimary
                                    else -> MaterialTheme.colorScheme.primary
                                }
                                val cellShape = RoundedCornerShape(12.dp)

                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(44.dp)
                                        .clip(cellShape)
                                        .background(cellBg)
                                        .then(
                                            if (isToday && !isSelected) {
                                                Modifier.border(
                                                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary),
                                                    cellShape
                                                )
                                            } else {
                                                Modifier
                                            }
                                        )
                                        .clickable(role = Role.Button) { onSelectDate(date) },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = date.dayOfMonth.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = if (isSelected || isToday || dotCount > 0) FontWeight.Bold else FontWeight.Medium,
                                        color = numberColor,
                                        modifier = Modifier.padding(bottom = if (dotCount > 0) 6.dp else 0.dp)
                                    )
                                    if (dotCount > 0) {
                                        Row(
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(bottom = 5.dp),
                                            horizontalArrangement = Arrangement.spacedBy(2.5.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            repeat(dotCount) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(4.5.dp)
                                                        .clip(CircleShape)
                                                        .background(dotColor)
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

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                modifier = Modifier.padding(top = 4.dp)
            )

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = stringResource(
                                R.string.home_day_classes_title,
                                formatLocalDate(selectedDate, language)
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            onClick = onToggleWeekParity,
                            shape = RoundedCornerShape(100.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = weekParityLabel(selectedParity),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    maxLines = 1
                                )
                                Icon(
                                    imageVector = Icons.Rounded.SwapHoriz,
                                    contentDescription = stringResource(R.string.home_toggle_week_parity_desc),
                                    tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                        }
                    }

                    if (selectedDayDisciplines.isEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CalendarMonth,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = stringResource(R.string.home_day_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            selectedDayDisciplines.forEach { item ->
                                HomeDayDisciplineCard(
                                    item = item,
                                    onClick = { onDisciplineClick(item.discipline.id) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomeDayDisciplineCard(
    item: DisciplineWithWorks,
    onClick: () -> Unit
) {
    val accent = Color(item.discipline.colorArgb)
    val readyColors = statusColors(WorkStatus.READY_TO_DEFEND)

    Surface(
        onClick = onClick,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(accent)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.discipline.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val subtitle = if (item.pendingCount == 0 && item.totalCount > 0) {
                    stringResource(R.string.discipline_all_done)
                } else {
                    stringResource(R.string.discipline_progress_short, item.submittedCount, item.totalCount)
                }
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (item.readyCount > 0) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = readyColors.second
                ) {
                    Text(
                        text = stringResource(R.string.home_day_ready_badge, item.readyCount),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = readyColors.third,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
