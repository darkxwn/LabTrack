package com.darkxwn.labtrack.domain.logic

import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.Discipline
import com.darkxwn.labtrack.domain.model.DisciplineWithWorks
import com.darkxwn.labtrack.domain.model.NotificationTimeMode
import com.darkxwn.labtrack.domain.model.NotifyTimeDefaults
import com.darkxwn.labtrack.domain.model.ScheduleSlot
import com.darkxwn.labtrack.domain.model.WeekParity
import com.darkxwn.labtrack.domain.model.WorkItem
import com.darkxwn.labtrack.domain.model.WorkStatus
import com.darkxwn.labtrack.domain.model.WorkType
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
    val notSubmitted: Int,
    val courseworkTotal: Int = 0,
    val courseworkSubmitted: Int = 0,
    val labTotal: Int = 0,
    val labSubmitted: Int = 0,
    val practiceTotal: Int = 0,
    val practiceSubmitted: Int = 0,
    val otherTotal: Int = 0,
    val otherSubmitted: Int = 0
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
            var coursework = 0
            var courseworkDone = 0
            var labs = 0
            var labsDone = 0
            var practice = 0
            var practiceDone = 0
            var other = 0
            var otherDone = 0
            works.forEach { work ->
                val isDone = work.status == WorkStatus.SUBMITTED
                when (work.status) {
                    WorkStatus.SUBMITTED -> submitted++
                    WorkStatus.READY_TO_DEFEND -> ready++
                    WorkStatus.NOT_SUBMITTED -> notSubmitted++
                }
                when (work.type) {
                    WorkType.COURSEWORK -> {
                        coursework++
                        if (isDone) courseworkDone++
                    }
                    WorkType.LAB -> {
                        labs++
                        if (isDone) labsDone++
                    }
                    WorkType.PRACTICE -> {
                        practice++
                        if (isDone) practiceDone++
                    }
                    WorkType.OTHER -> {
                        other++
                        if (isDone) otherDone++
                    }
                }
            }
            return ProgressStats(
                total = works.size,
                submitted = submitted,
                readyToDefend = ready,
                notSubmitted = notSubmitted,
                courseworkTotal = coursework,
                courseworkSubmitted = courseworkDone,
                labTotal = labs,
                labSubmitted = labsDone,
                practiceTotal = practice,
                practiceSubmitted = practiceDone,
                otherTotal = other,
                otherSubmitted = otherDone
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
        val nowDateTime = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(nowMillis), zone)
        val today = nowDateTime.toLocalDate()
        val daysBeforeMax = settings.notifyDaysBefore.coerceIn(
            NotifyTimeDefaults.MIN_DAYS_BEFORE,
            NotifyTimeDefaults.MAX_DAYS_BEFORE
        )
        val pairByNumber = settings.classPairTimes.associateBy { it.number }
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

                val matchingSlots = WeekParityCalculator.matchingSlotsForDate(
                    schedule = item.discipline.schedule,
                    date = classDate,
                    anchorEpochDay = settings.weekParityAnchorEpochDay,
                    anchorParity = settings.weekParityAnchor
                )

                for (daysBefore in 0..daysBeforeMax) {
                    val notifyDate = classDate.minusDays(daysBefore.toLong())
                    val times = resolveTimesForDay(
                        settings = settings,
                        daysBefore = daysBefore,
                        matchingSlots = matchingSlots,
                        pairByNumber = pairByNumber
                    )

                    times.forEachIndexed { timeIndex, localTime ->
                        val rawDateTime = LocalDateTime.of(notifyDate, localTime)
                        val adjusted = NotificationScheduleCalculator.adjustForQuietHours(rawDateTime, settings)
                        val triggerMillis = adjusted.atZone(zone).toInstant().toEpochMilli()
                        if (triggerMillis <= nowMillis + 5_000L) return@forEachIndexed

                        val requestCode = stableRequestCode(
                            disciplineId = item.discipline.id,
                            classEpochDay = classDate.toEpochDay(),
                            daysBefore = daysBefore,
                            timeIndex = timeIndex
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
        }

        return result.sortedBy { it.triggerAtMillis }
    }

    private fun resolveTimesForDay(
        settings: AppSettings,
        daysBefore: Int,
        matchingSlots: List<ScheduleSlot>,
        pairByNumber: Map<Int, com.darkxwn.labtrack.domain.model.PairTimeSlot>
    ): List<LocalTime> {
        if (daysBefore > 0) {
            return listOf(
                LocalTime.of(
                    settings.beforeDayNotifyHour.coerceIn(0, 23),
                    settings.beforeDayNotifyMinute.coerceIn(0, 59)
                )
            )
        }
        val raw = mutableListOf<LocalTime>()
        when (settings.notificationTimeMode) {
            NotificationTimeMode.MANUAL -> {
                val count = settings.manualNotifyCount.coerceIn(
                    NotifyTimeDefaults.MIN_MANUAL_COUNT,
                    NotifyTimeDefaults.MAX_MANUAL_COUNT
                )
                settings.manualNotifyTimes.take(count).forEach { nt ->
                    raw += LocalTime.of(nt.hour.coerceIn(0, 23), nt.minute.coerceIn(0, 59))
                }
            }
            NotificationTimeMode.RULES -> {
                if (settings.ruleNotifyMorning) {
                    raw += LocalTime.of(
                        settings.ruleNotifyMorningHour.coerceIn(0, 23),
                        settings.ruleNotifyMorningMinute.coerceIn(0, 59)
                    )
                }
                if (settings.ruleNotifyEvening) {
                    raw += LocalTime.of(
                        settings.ruleNotifyEveningHour.coerceIn(0, 23),
                        settings.ruleNotifyEveningMinute.coerceIn(0, 59)
                    )
                }
                if (settings.classScheduleEnabled) {
                    val firstPair = matchingSlots
                        .mapNotNull { it.pairNumber }
                        .mapNotNull { pairByNumber[it] }
                        .minByOrNull { it.startMinutes }
                    val lastPair = matchingSlots
                        .mapNotNull { it.pairNumber }
                        .mapNotNull { pairByNumber[it] }
                        .maxByOrNull { it.endMinutes }
                    if (settings.ruleNotifyBeforeClass && firstPair != null) {
                        val offset = settings.ruleBeforeClassOffsetMinutes.coerceIn(0, 180)
                        val minutes = (firstPair.startMinutes - offset).coerceIn(0, 1439)
                        raw += LocalTime.of(minutes / 60, minutes % 60)
                    }
                    if (settings.ruleNotifyAfterClass && lastPair != null) {
                        val offset = settings.ruleAfterClassOffsetMinutes.coerceIn(0, 180)
                        val minutes = (lastPair.endMinutes + offset).coerceIn(0, 1439)
                        raw += LocalTime.of(minutes / 60, minutes % 60)
                    }
                }
            }
        }
        return raw.distinct().sorted()
    }

    private fun stableRequestCode(
        disciplineId: Long,
        classEpochDay: Long,
        daysBefore: Int,
        timeIndex: Int
    ): Int {
        var h = 17
        h = 31 * h + disciplineId.hashCode()
        h = 31 * h + classEpochDay.hashCode()
        h = 31 * h + daysBefore
        h = 31 * h + timeIndex
        return (h and 0x7FFFFFFF).coerceAtLeast(1)
    }
}

object TimeFormat {
    fun formatTime(hour: Int, minute: Int): String =
        "%02d:%02d".format(Locale.US, hour.coerceIn(0, 23), minute.coerceIn(0, 59))
}
