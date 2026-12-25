package com.darkxwn.labtrack.domain.logic

import com.darkxwn.labtrack.domain.backup.BackupSerializer
import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.CourseworkDisplayMode
import com.darkxwn.labtrack.domain.model.Discipline
import com.darkxwn.labtrack.domain.model.DisciplineProgressBarMode
import com.darkxwn.labtrack.domain.model.DisciplineTeachersCodec
import com.darkxwn.labtrack.domain.model.DisciplineWithWorks
import com.darkxwn.labtrack.domain.model.NotificationTimeMode
import com.darkxwn.labtrack.domain.model.NotifyTime
import com.darkxwn.labtrack.domain.model.PairTimeDefaults
import com.darkxwn.labtrack.domain.model.ProgressDefenseDisplayMode
import com.darkxwn.labtrack.domain.model.QuietHoursBehavior
import com.darkxwn.labtrack.domain.model.ScheduleSlot
import com.darkxwn.labtrack.domain.model.WeekParity
import com.darkxwn.labtrack.domain.model.WorkItem
import com.darkxwn.labtrack.domain.model.WorkOrdering
import com.darkxwn.labtrack.domain.model.WorkStatus
import com.darkxwn.labtrack.domain.model.WorkType
import com.darkxwn.labtrack.domain.model.TeacherListCodec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId

class LabTrackLogicAndBackupTest {

    @Test
    fun progressStatsCalculatesSubmittedAndReadyCorrectly() {
        val works = listOf(
            WorkItem(id = 1, title = "L1", status = WorkStatus.SUBMITTED),
            WorkItem(id = 2, title = "L2", status = WorkStatus.SUBMITTED),
            WorkItem(id = 3, title = "L3", status = WorkStatus.READY_TO_DEFEND),
            WorkItem(id = 4, title = "L4", status = WorkStatus.NOT_SUBMITTED)
        )
        val stats = ProgressStats.fromWorks(works)
        assertEquals(4, stats.total)
        assertEquals(2, stats.submitted)
        assertEquals(1, stats.readyToDefend)
        assertEquals(1, stats.notSubmitted)
        assertEquals(50, stats.submittedPercent)
        assertEquals(0.5f, stats.submittedFraction, 0.001f)
        assertEquals(0.25f, stats.readyFraction, 0.001f)
    }

    @Test
    fun weekParityAlternatesEveryMonday() {
        val anchorMonday = LocalDate.of(2026, 9, 7)
        assertEquals(
            WeekParity.UPPER,
            WeekParityCalculator.parityForDate(anchorMonday, anchorMonday.toEpochDay(), WeekParity.UPPER)
        )
        assertEquals(
            WeekParity.UPPER,
            WeekParityCalculator.parityForDate(anchorMonday.plusDays(6), anchorMonday.toEpochDay(), WeekParity.UPPER)
        )
        assertEquals(
            WeekParity.LOWER,
            WeekParityCalculator.parityForDate(anchorMonday.plusDays(7), anchorMonday.toEpochDay(), WeekParity.UPPER)
        )
        assertEquals(
            WeekParity.UPPER,
            WeekParityCalculator.parityForDate(anchorMonday.plusDays(14), anchorMonday.toEpochDay(), WeekParity.UPPER)
        )
    }

    @Test
    fun scheduleMatchesDayAndParity() {
        val anchorMonday = LocalDate.of(2026, 9, 7)
        val discipline = Discipline(
            id = 1,
            name = "Databases",
            schedule = listOf(
                ScheduleSlot(weekParity = WeekParity.UPPER, dayOfWeek = 1),
                ScheduleSlot(weekParity = WeekParity.BOTH, dayOfWeek = 3)
            )
        )
        assertTrue(WeekParityCalculator.hasClassOnDate(discipline, anchorMonday, anchorMonday.toEpochDay(), WeekParity.UPPER))
        assertFalse(WeekParityCalculator.hasClassOnDate(discipline, anchorMonday.plusDays(7), anchorMonday.toEpochDay(), WeekParity.UPPER))
        assertTrue(WeekParityCalculator.hasClassOnDate(discipline, anchorMonday.plusDays(2), anchorMonday.toEpochDay(), WeekParity.UPPER))
        assertTrue(WeekParityCalculator.hasClassOnDate(discipline, anchorMonday.plusDays(9), anchorMonday.toEpochDay(), WeekParity.UPPER))
    }

    @Test
    fun plannerSchedulesDayBeforeReminderOnlyWhenPendingWorksExist() {
        val anchorMonday = LocalDate.of(2026, 9, 7)
        val zone = ZoneId.of("UTC")
        val nowMillis = LocalDateTime.of(2026, 9, 6, 12, 0).atZone(zone).toInstant().toEpochMilli()

        val withPending = DisciplineWithWorks(
            discipline = Discipline(
                id = 10,
                name = "Algorithms",
                schedule = listOf(ScheduleSlot(weekParity = WeekParity.UPPER, dayOfWeek = 1))
            ),
            works = listOf(WorkItem(id = 1, disciplineId = 10, type = WorkType.LAB, title = "Lab 1", status = WorkStatus.READY_TO_DEFEND))
        )
        val allDone = DisciplineWithWorks(
            discipline = Discipline(
                id = 11,
                name = "History",
                schedule = listOf(ScheduleSlot(weekParity = WeekParity.UPPER, dayOfWeek = 1))
            ),
            works = listOf(WorkItem(id = 2, disciplineId = 11, type = WorkType.PRACTICE, title = "P1", status = WorkStatus.SUBMITTED))
        )
        val settings = AppSettings(
            weekParityAnchor = WeekParity.UPPER,
            weekParityAnchorEpochDay = anchorMonday.toEpochDay(),
            notifyDaysBefore = 1,
            beforeDayNotifyHour = 19,
            beforeDayNotifyMinute = 30,
            notificationTimeMode = NotificationTimeMode.RULES,
            ruleNotifyMorning = true,
            ruleNotifyMorningHour = 8,
            ruleNotifyMorningMinute = 0,
            ruleNotifyEvening = true,
            ruleNotifyEveningHour = 18,
            ruleNotifyEveningMinute = 0,
            defaultNotifyHour = 18,
            defaultNotifyMinute = 0,
            remindDayBeforeClass = true,
            remindDayOfClass = false
        )

        val planned = LabTrackReminderPlanner.planNotifications(
            items = listOf(withPending, allDone),
            nowMillis = nowMillis,
            settings = settings,
            zone = zone,
            horizonDays = 2
        )
        // 1 single reminder on day before (19:30) + 2 on class day (08:00, 18:00)
        assertEquals(3, planned.size)
        assertTrue(planned.all { it.disciplineId == 10L && it.readyCount == 1 })
        assertEquals(listOf(1, 0, 0), planned.map { it.daysBefore })
    }

    @Test
    fun quietHoursShiftsNightNotificationAfterEnd() {
        val settings = AppSettings(
            quietHoursEnabled = true,
            quietHoursStartHour = 22,
            quietHoursStartMinute = 0,
            quietHoursEndHour = 8,
            quietHoursEndMinute = 0,
            quietHoursBehavior = QuietHoursBehavior.AFTER,
            quietHoursOffsetMinutes = 30
        )
        val input = LocalDateTime.of(2026, 9, 7, 23, 15)
        val adjusted = NotificationScheduleCalculator.adjustForQuietHours(input, settings)
        assertEquals(LocalDateTime.of(2026, 9, 8, 8, 30), adjusted)
    }

    @Test
    fun backupRoundTripPreservesDisciplinesWorksAndSettings() {
        val disc = Discipline(
            uid = "d-1",
            name = "Physics",
            teacher = "Dr. Smith",
            colorArgb = 0xFF0E7C66L,
            schedule = listOf(ScheduleSlot(id = "s-1", weekParity = WeekParity.LOWER, dayOfWeek = 4))
        )
        val work = WorkItem(
            uid = "w-1",
            disciplineUid = "d-1",
            type = WorkType.COURSEWORK,
            title = "Coursework",
            status = WorkStatus.READY_TO_DEFEND
        )
        val settings = AppSettings(
            useWallpaperSeedColor = true,
            progressDefenseDisplayMode = ProgressDefenseDisplayMode.BOTTOM_CHIP,
            disciplineProgressBarMode = DisciplineProgressBarMode.STATUS_GROUPS,
            courseworkDisplayMode = CourseworkDisplayMode.PROGRESS_BAR,
            showScheduleOnCard = false,
            teachers = listOf("Dr. Smith", "Prof. Petrov"),
            notifyDaysBefore = 2,
            beforeDayNotifyHour = 19,
            beforeDayNotifyMinute = 15,
            notificationTimeMode = NotificationTimeMode.MANUAL,
            manualNotifyCount = 3,
            manualNotifyTimes = listOf(NotifyTime(9, 0), NotifyTime(13, 30), NotifyTime(19, 15), NotifyTime(21, 0)),
            ruleNotifyMorning = true,
            ruleNotifyEvening = true,
            ruleNotifyBeforeClass = true,
            ruleBeforeClassOffsetMinutes = 45,
            ruleNotifyAfterClass = false,
            ruleAfterClassOffsetMinutes = 20,
            remindDayBeforeClass = true,
            remindDayOfClass = true
        )

        val json = BackupSerializer.encode(listOf(disc), listOf(work), settings, exportedAtEpochMillis = 123L)
        val decoded = BackupSerializer.decode(json).getOrThrow()

        assertEquals(1, decoded.disciplines.size)
        assertEquals("Physics", decoded.disciplines.first().name)
        assertEquals(WeekParity.LOWER, decoded.disciplines.first().schedule.first().weekParity)
        assertEquals(1, decoded.works.size)
        assertEquals(WorkType.COURSEWORK, decoded.works.first().type)
        assertEquals(WorkStatus.READY_TO_DEFEND, decoded.works.first().status)
        assertEquals(true, decoded.settings?.useWallpaperSeedColor)
        assertEquals(ProgressDefenseDisplayMode.BOTTOM_CHIP, decoded.settings?.progressDefenseDisplayMode)
        assertEquals(DisciplineProgressBarMode.STATUS_GROUPS, decoded.settings?.disciplineProgressBarMode)
        assertEquals(CourseworkDisplayMode.PROGRESS_BAR, decoded.settings?.courseworkDisplayMode)
        assertEquals(false, decoded.settings?.showScheduleOnCard)
        assertEquals(listOf("Dr. Smith", "Prof. Petrov"), decoded.settings?.teachers)
        assertEquals(2, decoded.settings?.notifyDaysBefore)
        assertEquals(19, decoded.settings?.beforeDayNotifyHour)
        assertEquals(15, decoded.settings?.beforeDayNotifyMinute)
        assertEquals(NotificationTimeMode.MANUAL, decoded.settings?.notificationTimeMode)
        assertEquals(3, decoded.settings?.manualNotifyCount)
        assertEquals(NotifyTime(13, 30), decoded.settings?.manualNotifyTimes?.get(1))
        assertEquals(true, decoded.settings?.ruleNotifyBeforeClass)
        assertEquals(45, decoded.settings?.ruleBeforeClassOffsetMinutes)
        assertEquals(20, decoded.settings?.ruleAfterClassOffsetMinutes)
        assertEquals(true, decoded.settings?.remindDayOfClass)
    }

    @Test
    fun disciplineSplitsCourseworkAndTracksAllDone() {
        val disc = Discipline(id = 1, name = "OS")
        val partial = DisciplineWithWorks(
            discipline = disc,
            works = listOf(
                WorkItem(id = 1, type = WorkType.LAB, title = "L1", status = WorkStatus.SUBMITTED),
                WorkItem(id = 2, type = WorkType.COURSEWORK, title = "CW", status = WorkStatus.READY_TO_DEFEND)
            )
        )
        assertFalse(partial.isAllDone)
        assertEquals(1, partial.courseworkWorks.size)
        assertEquals(1, partial.regularWorks.size)

        val done = DisciplineWithWorks(
            discipline = disc,
            works = listOf(
                WorkItem(id = 1, type = WorkType.LAB, title = "L1", status = WorkStatus.SUBMITTED),
                WorkItem(id = 2, type = WorkType.COURSEWORK, title = "CW", status = WorkStatus.SUBMITTED)
            )
        )
        assertTrue(done.isAllDone)
    }

    @Test
    fun courseworkAndOtherOnlyAllowSubmittedOrNotSubmitted() {
        assertEquals(listOf(WorkStatus.NOT_SUBMITTED, WorkStatus.SUBMITTED), WorkStatus.allowedFor(WorkType.COURSEWORK))
        assertEquals(listOf(WorkStatus.NOT_SUBMITTED, WorkStatus.SUBMITTED), WorkStatus.allowedFor(WorkType.OTHER))
        assertEquals(WorkStatus.SUBMITTED, WorkStatus.NOT_SUBMITTED.next(WorkType.COURSEWORK))
        assertEquals(WorkStatus.NOT_SUBMITTED, WorkStatus.SUBMITTED.next(WorkType.OTHER))
        assertEquals(WorkStatus.READY_TO_DEFEND, WorkStatus.NOT_SUBMITTED.next(WorkType.LAB))
        assertEquals(WorkStatus.NOT_SUBMITTED, WorkStatus.READY_TO_DEFEND.normalizeFor(WorkType.COURSEWORK))
    }

    @Test
    fun defaultPairTimesContainSevenSlotsWithExpectedTimes() {
        assertEquals(7, PairTimeDefaults.DEFAULT_PAIRS.size)
        assertEquals("08:00–09:35", PairTimeDefaults.DEFAULT_PAIRS[0].formatted())
        assertEquals("09:55–11:30", PairTimeDefaults.DEFAULT_PAIRS[1].formatted())
        assertEquals("17:15–19:00", PairTimeDefaults.DEFAULT_PAIRS[5].formatted())
    }

    @Test
    fun workOrderingPlacesRegularWorksBeforeCoursework() {
        val works = listOf(
            WorkItem(id = 1, type = WorkType.LAB, title = "L1", orderIndex = 0),
            WorkItem(id = 2, type = WorkType.COURSEWORK, title = "CW", orderIndex = 1),
            WorkItem(id = 3, type = WorkType.LAB, title = "L2", orderIndex = 2)
        )
        val sorted = WorkOrdering.sort(works)
        assertEquals(listOf("L1", "L2", "CW"), sorted.map { it.title })
    }

    @Test
    fun teacherListCodecDeduplicatesAndTrims() {
        val encoded = TeacherListCodec.encode(listOf("  Ivanov ", "ivanov", "Petrov", "", "   "))
        val decoded = TeacherListCodec.decode(encoded)
        assertEquals(listOf("Ivanov", "Petrov"), decoded)
    }

    @Test
    fun disciplineTeachersCodecFormatsShortNamesAndLimitsToTwo() {
        val raw = DisciplineTeachersCodec.encode(
            listOf("Ivanov Ivan Ivanovich", "Petrov Petr", "Sidorov Sergey")
        )
        assertEquals(
            "Ivanov I.I. · Petrov P.",
            DisciplineTeachersCodec.formatCardSummary(raw, maxCount = 2, separator = " · ")
        )
        assertEquals("Smith J.A.", DisciplineTeachersCodec.formatShortName("Smith John Adam"))
        assertEquals("Smith J.A.", DisciplineTeachersCodec.formatShortName("Smith J.A."))
    }

    @Test
    fun plannerSupportsManualMultipleTimesPerDay() {
        val anchorMonday = LocalDate.of(2026, 9, 7)
        val zone = ZoneId.of("UTC")
        val nowMillis = LocalDateTime.of(2026, 9, 6, 7, 0).atZone(zone).toInstant().toEpochMilli()

        val disc = DisciplineWithWorks(
            discipline = Discipline(
                id = 1,
                name = "Math",
                schedule = listOf(ScheduleSlot(weekParity = WeekParity.UPPER, dayOfWeek = 1))
            ),
            works = listOf(WorkItem(id = 1, disciplineId = 1, title = "L1", status = WorkStatus.NOT_SUBMITTED))
        )
        val settings = AppSettings(
            weekParityAnchor = WeekParity.UPPER,
            weekParityAnchorEpochDay = anchorMonday.toEpochDay(),
            notifyDaysBefore = 0,
            notificationTimeMode = NotificationTimeMode.MANUAL,
            manualNotifyCount = 3,
            manualNotifyTimes = listOf(NotifyTime(9, 0), NotifyTime(13, 0), NotifyTime(18, 0), NotifyTime(21, 0))
        )

        val planned = LabTrackReminderPlanner.planNotifications(
            items = listOf(disc),
            nowMillis = nowMillis,
            settings = settings,
            zone = zone,
            horizonDays = 2
        )
        assertEquals(3, planned.size)
        assertTrue(planned.all { it.daysBefore == 0 })
    }

    @Test
    fun beforeAndAfterClassRulesOnlyFireWhenScheduleEnabled() {
        val anchorMonday = LocalDate.of(2026, 9, 7)
        val zone = ZoneId.of("UTC")
        val nowMillis = LocalDateTime.of(2026, 9, 7, 6, 0).atZone(zone).toInstant().toEpochMilli()
        val disc = DisciplineWithWorks(
            discipline = Discipline(
                id = 1,
                name = "Algorithms",
                schedule = listOf(ScheduleSlot(weekParity = WeekParity.UPPER, dayOfWeek = 1, pairNumber = 2))
            ),
            works = listOf(WorkItem(id = 1, disciplineId = 1, title = "L1", status = WorkStatus.NOT_SUBMITTED))
        )
        val disabled = AppSettings(
            weekParityAnchor = WeekParity.UPPER,
            weekParityAnchorEpochDay = anchorMonday.toEpochDay(),
            classScheduleEnabled = false,
            notifyDaysBefore = 0,
            notificationTimeMode = NotificationTimeMode.RULES,
            ruleNotifyMorning = false,
            ruleNotifyEvening = false,
            ruleNotifyBeforeClass = true,
            ruleNotifyAfterClass = true
        )
        assertEquals(
            0,
            LabTrackReminderPlanner.planNotifications(listOf(disc), nowMillis, disabled, zone, horizonDays = 0).size
        )

        val enabled = disabled.copy(
            classScheduleEnabled = true,
            ruleBeforeClassOffsetMinutes = 25,
            ruleAfterClassOffsetMinutes = 10
        )
        val planned = LabTrackReminderPlanner.planNotifications(listOf(disc), nowMillis, enabled, zone, horizonDays = 0)
        assertEquals(2, planned.size)
    }

    @Test
    fun defaultManualTimesAreChronological() {
        assertEquals(
            listOf(NotifyTime(9, 0), NotifyTime(12, 0), NotifyTime(15, 0), NotifyTime(18, 0)),
            com.darkxwn.labtrack.domain.model.NotifyTimeDefaults.DEFAULT_MANUAL_TIMES
        )
    }

    @Test
    fun progressStatsCountsCategoriesCorrectly() {
        val works = listOf(
            WorkItem(id = 1, type = WorkType.LAB, title = "L1", status = WorkStatus.SUBMITTED),
            WorkItem(id = 2, type = WorkType.LAB, title = "L2", status = WorkStatus.NOT_SUBMITTED),
            WorkItem(id = 3, type = WorkType.COURSEWORK, title = "CW", status = WorkStatus.NOT_SUBMITTED),
            WorkItem(id = 4, type = WorkType.PRACTICE, title = "P1", status = WorkStatus.READY_TO_DEFEND),
            WorkItem(id = 5, type = WorkType.OTHER, title = "O1", status = WorkStatus.SUBMITTED)
        )
        val stats = ProgressStats.fromWorks(works)
        assertEquals(2, stats.labTotal)
        assertEquals(1, stats.labSubmitted)
        assertEquals(1, stats.courseworkTotal)
        assertEquals(0, stats.courseworkSubmitted)
        assertEquals(1, stats.practiceTotal)
        assertEquals(0, stats.practiceSubmitted)
        assertEquals(1, stats.otherTotal)
        assertEquals(1, stats.otherSubmitted)
    }
}
