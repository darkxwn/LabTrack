package com.darkxwn.labtrack.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.model.AppLanguage
import com.darkxwn.labtrack.domain.model.PairTimeSlot
import com.darkxwn.labtrack.domain.model.ScheduleSlot
import com.darkxwn.labtrack.domain.model.WeekParity
import com.darkxwn.labtrack.domain.model.WorkStatus
import com.darkxwn.labtrack.domain.model.WorkType
import com.darkxwn.labtrack.domain.update.AppReleaseInfo
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.Locale

@Composable
fun NotificationPermissionBanner(
    onAllowClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.errorContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.banner_notifications_disabled_title),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    text = stringResource(R.string.banner_notifications_disabled_body),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onErrorContainer
                )
            }
            TextButton(onClick = onAllowClick) {
                Text(
                    text = stringResource(R.string.action_allow),
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
fun UpdateAvailableBanner(
    release: AppReleaseInfo,
    onOpenClick: () -> Unit,
    onDismissClick: () -> Unit
) {
    Card(
        onClick = onOpenClick,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.SystemUpdate,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = stringResource(R.string.update_banner_title, release.tagName),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (release.isPreRelease) {
                        Surface(
                            shape = MaterialTheme.shapes.small,
                            color = MaterialTheme.colorScheme.tertiaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.update_prerelease_badge),
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onTertiaryContainer,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                            )
                        }
                    }
                }
                Text(
                    text = stringResource(R.string.update_banner_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f)
                )
            }
            TextButton(onClick = onOpenClick) {
                Text(
                    text = stringResource(R.string.update_banner_action),
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    fontWeight = FontWeight.Bold
                )
            }
            IconButton(
                onClick = onDismissClick,
                modifier = Modifier.size(32.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = stringResource(R.string.action_cancel),
                    tint = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.75f),
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

fun formatLocalDate(date: LocalDate, language: AppLanguage): String {
    val langTag = language.resolvedLocaleTag(resolveSystemLanguageTag())
    val locale = Locale.forLanguageTag(langTag)
    val pattern = if (langTag == "ru") "d MMMM" else "MMM d"
    return date.format(DateTimeFormatter.ofPattern(pattern, locale))
}

fun dayOfWeekShortLabel(dayOfWeek: Int, language: AppLanguage): String {
    val langTag = language.resolvedLocaleTag(resolveSystemLanguageTag())
    val locale = Locale.forLanguageTag(langTag)
    val raw = DayOfWeek.of(dayOfWeek.coerceIn(1, 7))
        .getDisplayName(TextStyle.SHORT, locale)
        .trimEnd('.')
    return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
}

fun dayOfWeekFullLabel(dayOfWeek: Int, language: AppLanguage): String {
    val langTag = language.resolvedLocaleTag(resolveSystemLanguageTag())
    val locale = Locale.forLanguageTag(langTag)
    val raw = DayOfWeek.of(dayOfWeek.coerceIn(1, 7))
        .getDisplayName(TextStyle.FULL, locale)
    return raw.replaceFirstChar { if (it.isLowerCase()) it.titlecase(locale) else it.toString() }
}

@Composable
fun workStatusLabel(status: WorkStatus): String = stringResource(
    when (status) {
        WorkStatus.NOT_SUBMITTED -> R.string.status_not_submitted
        WorkStatus.READY_TO_DEFEND -> R.string.status_ready_to_defend
        WorkStatus.SUBMITTED -> R.string.status_submitted
    }
)

@Composable
fun workTypeLabel(type: WorkType): String = stringResource(
    when (type) {
        WorkType.LAB -> R.string.work_type_lab
        WorkType.COURSEWORK -> R.string.work_type_coursework
        WorkType.PRACTICE -> R.string.work_type_practice
        WorkType.OTHER -> R.string.work_type_other
    }
)

@Composable
fun workTypeDefaultPrefix(type: WorkType): String = stringResource(
    when (type) {
        WorkType.LAB -> R.string.work_prefix_lab
        WorkType.COURSEWORK -> R.string.work_prefix_coursework
        WorkType.PRACTICE -> R.string.work_prefix_practice
        WorkType.OTHER -> R.string.work_prefix_other
    }
)

@Composable
fun weekParityLabel(parity: WeekParity): String = stringResource(
    when (parity) {
        WeekParity.UPPER -> R.string.week_upper
        WeekParity.LOWER -> R.string.week_lower
        WeekParity.BOTH -> R.string.week_both
    }
)

@Composable
fun scheduleSlotText(
    slot: ScheduleSlot,
    language: AppLanguage,
    classScheduleEnabled: Boolean,
    classPairTimes: List<PairTimeSlot>,
    fullDayName: Boolean = false,
    showPairTime: Boolean = true
): String {
    val day = if (fullDayName) {
        dayOfWeekFullLabel(slot.dayOfWeek, language)
    } else {
        dayOfWeekShortLabel(slot.dayOfWeek, language)
    }
    val parity = weekParityLabel(slot.weekParity)
    val base = if (fullDayName) "$day • $parity" else "$parity • $day"
    if (!classScheduleEnabled || slot.pairNumber == null) return base
    val pairSlot = classPairTimes.firstOrNull { it.number == slot.pairNumber }
    val pairPart = if (showPairTime && pairSlot != null) {
        stringResource(R.string.schedule_pair_with_time, pairSlot.number, pairSlot.formatted())
    } else {
        stringResource(R.string.schedule_pair_short, slot.pairNumber)
    }
    return "$base • $pairPart"
}

@Composable
fun statusColors(status: WorkStatus): Triple<Color, Color, Color> {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    return when (status) {
        WorkStatus.SUBMITTED -> Triple(
            if (isDark) Color(0xFF4FD8A4) else Color(0xFF0E7C66),
            if (isDark) Color(0xFF10382C) else Color(0xFFD6F5EA),
            if (isDark) Color(0xFF7CEBC0) else Color(0xFF0B5D4D)
        )
        WorkStatus.READY_TO_DEFEND -> Triple(
            if (isDark) Color(0xFFF5B851) else Color(0xFFD97706),
            if (isDark) Color(0xFF3E2B0C) else Color(0xFFFEF3C7),
            if (isDark) Color(0xFFFCD38A) else Color(0xFF92400E)
        )
        WorkStatus.NOT_SUBMITTED -> Triple(
            MaterialTheme.colorScheme.outline,
            MaterialTheme.colorScheme.surfaceContainerHighest,
            MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
