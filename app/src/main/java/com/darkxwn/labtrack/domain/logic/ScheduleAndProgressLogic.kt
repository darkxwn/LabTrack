package com.darkxwn.labtrack.domain.logic

import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.Discipline
import com.darkxwn.labtrack.domain.model.DisciplineWithWorks
import com.darkxwn.labtrack.domain.model.ScheduleSlot
import com.darkxwn.labtrack.domain.model.WeekParity
import com.darkxwn.labtrack.domain.model.WorkItem
import com.darkxwn.labtrack.domain.model.WorkStatus
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters
import java.time.temporal.WeekFields
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

data class ProgressStats(
    val total: Int,
    val submitted: Int,
    val readyToDefend: Int,
    val notSubmitted: Int
) {
    val submittedFraction: Float
        get() = if (total == 0) 0f else (submitted.toFloat() / total.toFloat()).coerceIn(0f, 1f)

    val readyFraction: Float
        get() = if (total == 0) 0f else (readyToDefend.toFloat() / total.toFloat()).coerceIn(0f, 1f)

    val submittedPercent: Int
        get() = if (total == 0) 0 else (submittedFraction * 100f).roundToInt().coerceIn(0, 100)

    companion object {
        val EMPTY = ProgressStats(0, 0, 0, 0)

        fun fromWorks(works: List<WorkItem>): ProgressStats {
            if (works.isEmpty()) return EMPTY
            var submitted = 0
            var ready = 0
            var notSubmitted = 0
            works.forEach { work ->
                when (work.status) {
                    WorkStatus.SUBMITTED -> submitted++
                    WorkStatus.READY_TO_DEFEND -> ready++
                    WorkStatus.NOT_SUBMITTED -> notSubmitted++
                }
            }
            return ProgressStats(
                total = works.size,
                submitted = submitted,
                readyToDefend = ready,
                notSubmitted = notSubmitted
            )
        }

        fun fromDisciplines(items: List<DisciplineWithWorks>): ProgressStats =
            fromWorks(items.flatMap { it.works })
    }
}

object WeekParityCalculator {

    fun mondayOf(date: LocalDate): LocalDate =
        date.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

    fun parityForDate(
        date: LocalDate,
        anchorEpochDay: Long,
        anchorParity: WeekParity
    ): WeekParity {
        val normalizedAnchor = if (anchorParity == WeekParity.LOWER) WeekParity.LOWER else WeekParity.UPPER
        if (anchorEpochDay == 0L) {
            val isoWeek = date.get(WeekFields.ISO.weekOfWeekBasedYear())
            return if (isoWeek % 2 == 1) WeekParity.UPPER else WeekParity.LOWER
        }
        val anchorMonday = mondayOf(LocalDate.ofEpochDay(anchorEpochDay))
        val targetMonday = mondayOf(date)
        val weeksDiff = abs(ChronoUnit.WEEKS.between(anchorMonday, targetMonday))
        return if (weeksDiff % 2L == 0L) normalizedAnchor else normalizedAnchor.toggled()
    }

    fun matchingSlotsForDate(
        schedule: List<ScheduleSlot>,
        date: LocalDate,
        anchorEpochDay: Long,
        anchorParity: WeekParity
    ): List<ScheduleSlot> {
        if (schedule.isEmpty()) return emptyList()
        val targetDay = date.dayOfWeek.value
        val targetParity = parityForDate(date, anchorEpochDay, anchorParity)
        return schedule.filter { slot ->
            slot.dayOfWeek == targetDay &&
                (slot.weekParity == WeekParity.BOTH || slot.weekParity == targetParity)
        }
    }

    fun disciplinesOnDate(
        items: List<DisciplineWithWorks>,
        date: LocalDate,
        anchorEpochDay: Long,
        anchorParity: WeekParity
    ): List<DisciplineWithWorks> = items.filter { item ->
        matchingSlotsForDate(item.discipline.schedule, date, anchorEpochDay, anchorParity).isNotEmpty()
    }.sortedBy { it.discipline.name.lowercase(Locale.getDefault()) }

    fun hasClassOnDate(
        discipline: Discipline,
        date: LocalDate,
        anchorEpochDay: Long,
        anchorParity: WeekParity
    ): Boolean = matchingSlotsForDate(discipline.schedule, date, anchorEpochDay, anchorParity).isNotEmpty()
}

data class ScheduledClassNotification(
    val requestCode: Int,
    val disciplineId: Long,
    val disciplineName: String,
    val classDateEpochDay: Long,
    val daysBefore: Int,
    val pendingCount: Int,
    val readyCount: Int,
    val notSubmittedCount: Int,
    val triggerAtMillis: Long
)

object LabTrackReminderPlanner {

    fun planNotifications(
        items: List<DisciplineWithWorks>,
        nowMillis: Long,
        settings: AppSettings,
        zone: ZoneId = ZoneId.systemDefault(),
        horizonDays: Int = 14
    ): List<ScheduledClassNotification> {
        if (!settings.remindDayBeforeClass && !settings.remindDayOfClass) return emptyList()

        val nowDateTime = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(nowMillis), zone)
        val today = nowDateTime.toLocalDate()
        val baseTime = LocalTime.of(
            settings.defaultNotifyHour.coerceIn(0, 23),
            settings.defaultNotifyMinute.coerceIn(0, 59)
        )
        val result = mutableListOf<ScheduledClassNotification>()

        for (dayOffset in 0..horizonDays) {
            val classDate = today.plusDays(dayOffset.toLong())
            val matching = WeekParityCalculator.disciplinesOnDate(
                items = items,
                date = classDate,
                anchorEpochDay = settings.weekParityAnchorEpochDay,
                anchorParity = settings.weekParityAnchor
            )
            for (item in matching) {
                if (item.pendingCount <= 0) continue

                val offsets = buildList {
                    if (settings.remindDayOfClass) add(0)
                    if (settings.remindDayBeforeClass) add(1)
                }

                for (daysBefore in offsets) {
                    val notifyDate = classDate.minusDays(daysBefore.toLong())
                    val rawDateTime = LocalDateTime.of(notifyDate, baseTime)
                    val adjusted = NotificationScheduleCalculator.adjustForQuietHours(rawDateTime, settings)
                    val triggerMillis = adjusted.atZone(zone).toInstant().toEpochMilli()
                    if (triggerMillis <= nowMillis + 5_000L) continue

                    val requestCode = stableRequestCode(
                        disciplineId = item.discipline.id,
                        classEpochDay = classDate.toEpochDay(),
                        daysBefore = daysBefore
                    )
                    result += ScheduledClassNotification(
                        requestCode = requestCode,
                        disciplineId = item.discipline.id,
                        disciplineName = item.discipline.name,
                        classDateEpochDay = classDate.toEpochDay(),
                        daysBefore = daysBefore,
                        pendingCount = item.pendingCount,
                        readyCount = item.readyCount,
                        notSubmittedCount = item.notSubmittedCount,
                        triggerAtMillis = triggerMillis
                    )
                }
            }
        }

        return result.sortedBy { it.triggerAtMillis }
    }

    private fun stableRequestCode(disciplineId: Long, classEpochDay: Long, daysBefore: Int): Int {
        var h = 17
        h = 31 * h + disciplineId.hashCode()
        h = 31 * h + classEpochDay.hashCode()
        h = 31 * h + daysBefore
        return (h and 0x7FFFFFFF).coerceAtLeast(1)
    }
}

object TimeFormat {
    fun formatTime(hour: Int, minute: Int): String =
        "%02d:%02d".format(Locale.US, hour.coerceIn(0, 23), minute.coerceIn(0, 59))
}
