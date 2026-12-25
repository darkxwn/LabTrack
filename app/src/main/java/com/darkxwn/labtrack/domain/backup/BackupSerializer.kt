package com.darkxwn.labtrack.domain.backup

import com.darkxwn.labtrack.domain.model.AnimationSpeedRange
import com.darkxwn.labtrack.domain.model.AppFont
import com.darkxwn.labtrack.domain.model.AppLanguage
import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.AppThemeMode
import com.darkxwn.labtrack.domain.model.BaseAccentColor
import com.darkxwn.labtrack.domain.model.BottomBarAnimationStyle
import com.darkxwn.labtrack.domain.model.BottomBarStyle
import com.darkxwn.labtrack.domain.model.CourseworkDisplayMode
import com.darkxwn.labtrack.domain.model.Discipline
import com.darkxwn.labtrack.domain.model.DisciplineProgressBarMode
import com.darkxwn.labtrack.domain.model.FontScaleRange
import com.darkxwn.labtrack.domain.model.LabTrackConstants
import com.darkxwn.labtrack.domain.model.LiquidGlassLevel
import com.darkxwn.labtrack.domain.model.NotificationTimeMode
import com.darkxwn.labtrack.domain.model.NotifyTime
import com.darkxwn.labtrack.domain.model.NotifyTimeDefaults
import com.darkxwn.labtrack.domain.model.PairTimeDefaults
import com.darkxwn.labtrack.domain.model.PairTimeSlot
import com.darkxwn.labtrack.domain.model.PaletteStyle
import com.darkxwn.labtrack.domain.model.ProgressDefenseDisplayMode
import com.darkxwn.labtrack.domain.model.QuietHoursBehavior
import com.darkxwn.labtrack.domain.model.ScheduleSlot
import com.darkxwn.labtrack.domain.model.ScreenAnimationStyle
import com.darkxwn.labtrack.domain.model.TeacherListCodec
import com.darkxwn.labtrack.domain.model.WeekParity
import com.darkxwn.labtrack.domain.model.WorkItem
import com.darkxwn.labtrack.domain.model.WorkStatus
import com.darkxwn.labtrack.domain.model.WorkType
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

enum class ImportMode {
    REPLACE,
    MERGE
}

data class ImportSummary(
    val importedDisciplinesCount: Int,
    val importedWorksCount: Int
)

@Serializable
data class BackupPayloadDto(
    val app: String = "LabTrack",
    val schemaVersion: Int = 1,
    val exportedAtEpochMillis: Long = 0L,
    val disciplines: List<DisciplineBackupDto> = emptyList(),
    val works: List<WorkItemBackupDto> = emptyList(),
    val settings: SettingsBackupDto? = null
)

@Serializable
data class DisciplineBackupDto(
    val uid: String = "",
    val name: String = "",
    val teacher: String = "",
    val colorArgb: Long = BaseAccentColor.DEFAULT_ARGB,
    val schedule: List<ScheduleSlot> = emptyList(),
    val note: String = "",
    val createdAtEpochMillis: Long = 0L,
    val updatedAtEpochMillis: Long = 0L
)

@Serializable
data class WorkItemBackupDto(
    val uid: String = "",
    val disciplineUid: String = "",
    val type: String = WorkType.LAB.name,
    val title: String = "",
    val orderIndex: Int = 0,
    val status: String = WorkStatus.NOT_SUBMITTED.name,
    val note: String = "",
    val updatedAtEpochMillis: Long = 0L
)

@Serializable
data class SettingsBackupDto(
    val language: String? = null,
    val themeMode: String? = null,
    val pureBlack: Boolean? = null,
    val useDynamicColor: Boolean? = null,
    val useWallpaperSeedColor: Boolean? = null,
    val accentColorArgb: Long? = null,
    val customAccentColors: List<Long>? = null,
    val paletteStyle: String? = null,
    val appFont: String? = null,
    val useSystemFontScale: Boolean? = null,
    val fontScalePercent: Int? = null,
    val bottomBarStyle: String? = null,
    val liquidGlassLevel: String? = null,
    val screenAnimationStyle: String? = null,
    val bottomBarAnimationStyle: String? = null,
    val animationSpeedPercent: Int? = null,
    val includePreReleases: Boolean? = null,
    val progressDefenseDisplayMode: String? = null,
    val disciplineProgressBarMode: String? = null,
    val courseworkDisplayMode: String? = null,
    val showScheduleOnCard: Boolean? = null,
    val weekParityAnchor: String? = null,
    val weekParityAnchorEpochDay: Long? = null,
    val classScheduleEnabled: Boolean? = null,
    val classPairTimes: List<PairTimeSlot>? = null,
    val teachers: List<String>? = null,
    val defaultNotifyHour: Int? = null,
    val defaultNotifyMinute: Int? = null,
    val remindDayBeforeClass: Boolean? = null,
    val remindDayOfClass: Boolean? = null,
    val notifyDaysBefore: Int? = null,
    val beforeDayNotifyHour: Int? = null,
    val beforeDayNotifyMinute: Int? = null,
    val notificationTimeMode: String? = null,
    val manualNotifyCount: Int? = null,
    val manualNotifyTimes: List<NotifyTime>? = null,
    val ruleNotifyMorning: Boolean? = null,
    val ruleNotifyMorningHour: Int? = null,
    val ruleNotifyMorningMinute: Int? = null,
    val ruleNotifyEvening: Boolean? = null,
    val ruleNotifyEveningHour: Int? = null,
    val ruleNotifyEveningMinute: Int? = null,
    val ruleNotifyBeforeClass: Boolean? = null,
    val ruleBeforeClassOffsetMinutes: Int? = null,
    val ruleNotifyAfterClass: Boolean? = null,
    val ruleAfterClassOffsetMinutes: Int? = null,
    val quietHoursEnabled: Boolean? = null,
    val quietHoursStartHour: Int? = null,
    val quietHoursStartMinute: Int? = null,
    val quietHoursEndHour: Int? = null,
    val quietHoursEndMinute: Int? = null,
    val quietHoursBehavior: String? = null,
    val quietHoursOffsetMinutes: Int? = null
)

data class ParsedBackup(
    val disciplines: List<Discipline>,
    val works: List<WorkItem>,
    val settings: AppSettings?
)

object BackupSerializer {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(
        disciplines: List<Discipline>,
        works: List<WorkItem>,
        settings: AppSettings,
        exportedAtEpochMillis: Long = System.currentTimeMillis()
    ): String {
        val dto = BackupPayloadDto(
            app = "LabTrack",
            schemaVersion = 1,
            exportedAtEpochMillis = exportedAtEpochMillis,
            disciplines = disciplines.map { d ->
                DisciplineBackupDto(
                    uid = d.uid,
                    name = d.name,
                    teacher = d.teacher,
                    colorArgb = d.colorArgb,
                    schedule = d.schedule,
                    note = d.note,
                    createdAtEpochMillis = d.createdAtEpochMillis,
                    updatedAtEpochMillis = d.updatedAtEpochMillis
                )
            },
            works = works.map { w ->
                WorkItemBackupDto(
                    uid = w.uid,
                    disciplineUid = w.disciplineUid,
                    type = w.type.name,
                    title = w.title,
                    orderIndex = w.orderIndex,
                    status = w.status.name,
                    note = w.note,
                    updatedAtEpochMillis = w.updatedAtEpochMillis
                )
            },
            settings = SettingsBackupDto(
                language = settings.language.tag ?: "system",
                themeMode = settings.themeMode.name,
                pureBlack = settings.pureBlack,
                useDynamicColor = settings.useDynamicColor,
                useWallpaperSeedColor = settings.useWallpaperSeedColor,
                accentColorArgb = settings.accentColorArgb,
                customAccentColors = settings.customAccentColors,
                paletteStyle = settings.paletteStyle.name,
                appFont = settings.appFont.name,
                useSystemFontScale = settings.useSystemFontScale,
                fontScalePercent = settings.fontScalePercent,
                bottomBarStyle = settings.bottomBarStyle.name,
                liquidGlassLevel = settings.liquidGlassLevel.name,
                screenAnimationStyle = settings.screenAnimationStyle.name,
                bottomBarAnimationStyle = settings.bottomBarAnimationStyle.name,
                animationSpeedPercent = settings.animationSpeedPercent,
                includePreReleases = settings.includePreReleases,
                progressDefenseDisplayMode = settings.progressDefenseDisplayMode.name,
                disciplineProgressBarMode = settings.disciplineProgressBarMode.name,
                courseworkDisplayMode = settings.courseworkDisplayMode.name,
                showScheduleOnCard = settings.showScheduleOnCard,
                weekParityAnchor = settings.weekParityAnchor.name,
                weekParityAnchorEpochDay = settings.weekParityAnchorEpochDay,
                classScheduleEnabled = settings.classScheduleEnabled,
                classPairTimes = settings.classPairTimes,
                teachers = settings.teachers,
                defaultNotifyHour = settings.defaultNotifyHour,
                defaultNotifyMinute = settings.defaultNotifyMinute,
                remindDayBeforeClass = settings.remindDayBeforeClass,
                remindDayOfClass = settings.remindDayOfClass,
                notifyDaysBefore = settings.notifyDaysBefore,
                beforeDayNotifyHour = settings.beforeDayNotifyHour,
                beforeDayNotifyMinute = settings.beforeDayNotifyMinute,
                notificationTimeMode = settings.notificationTimeMode.name,
                manualNotifyCount = settings.manualNotifyCount,
                manualNotifyTimes = settings.manualNotifyTimes,
                ruleNotifyMorning = settings.ruleNotifyMorning,
                ruleNotifyMorningHour = settings.ruleNotifyMorningHour,
                ruleNotifyMorningMinute = settings.ruleNotifyMorningMinute,
                ruleNotifyEvening = settings.ruleNotifyEvening,
                ruleNotifyEveningHour = settings.ruleNotifyEveningHour,
                ruleNotifyEveningMinute = settings.ruleNotifyEveningMinute,
                ruleNotifyBeforeClass = settings.ruleNotifyBeforeClass,
                ruleBeforeClassOffsetMinutes = settings.ruleBeforeClassOffsetMinutes,
                ruleNotifyAfterClass = settings.ruleNotifyAfterClass,
                ruleAfterClassOffsetMinutes = settings.ruleAfterClassOffsetMinutes,
                quietHoursEnabled = settings.quietHoursEnabled,
                quietHoursStartHour = settings.quietHoursStartHour,
                quietHoursStartMinute = settings.quietHoursStartMinute,
                quietHoursEndHour = settings.quietHoursEndHour,
                quietHoursEndMinute = settings.quietHoursEndMinute,
                quietHoursBehavior = settings.quietHoursBehavior.name,
                quietHoursOffsetMinutes = settings.quietHoursOffsetMinutes
            )
        )
        return json.encodeToString(dto)
    }

    fun decode(rawJson: String): Result<ParsedBackup> = runCatching {
        val dto = json.decodeFromString<BackupPayloadDto>(rawJson)
        if (!dto.app.equals("LabTrack", ignoreCase = true) && dto.disciplines.isEmpty() && dto.works.isEmpty()) {
            error("Not a LabTrack backup")
        }
        val disciplines = dto.disciplines.mapNotNull { d ->
            val name = d.name.trim()
            if (name.isEmpty()) return@mapNotNull null
            Discipline(
                uid = d.uid.ifBlank { UUID.randomUUID().toString() },
                name = name,
                teacher = d.teacher.trim(),
                colorArgb = BaseAccentColor.normalizeOpaqueArgb(d.colorArgb),
                schedule = d.schedule.map { it.copy(dayOfWeek = it.dayOfWeek.coerceIn(1, 7)) },
                note = d.note.trim(),
                createdAtEpochMillis = d.createdAtEpochMillis,
                updatedAtEpochMillis = d.updatedAtEpochMillis
            )
        }
        val validUids = disciplines.map { it.uid }.toSet()
        val works = dto.works.mapNotNull { w ->
            val title = w.title.trim()
            if (title.isEmpty() || w.disciplineUid.isBlank()) return@mapNotNull null
            if (w.disciplineUid !in validUids && disciplines.isNotEmpty()) {
                // Allow orphan works to be skipped safely
                return@mapNotNull null
            }
            WorkItem(
                uid = w.uid.ifBlank { UUID.randomUUID().toString() },
                disciplineUid = w.disciplineUid,
                type = WorkType.fromRaw(w.type),
                title = title,
                orderIndex = w.orderIndex,
                status = WorkStatus.fromRaw(w.status),
                note = w.note.trim(),
                updatedAtEpochMillis = w.updatedAtEpochMillis
            )
        }
        val settings = dto.settings?.let { s ->
            AppSettings(
                language = AppLanguage.fromTag(s.language),
                themeMode = enumOrDefault(s.themeMode, AppThemeMode.SYSTEM),
                pureBlack = s.pureBlack ?: false,
                useDynamicColor = s.useDynamicColor ?: true,
                useWallpaperSeedColor = s.useWallpaperSeedColor ?: false,
                accentColorArgb = s.accentColorArgb?.let(BaseAccentColor::normalizeOpaqueArgb)
                    ?: BaseAccentColor.DEFAULT_ARGB,
                customAccentColors = s.customAccentColors.orEmpty()
                    .map(BaseAccentColor::normalizeOpaqueArgb)
                    .distinct(),
                paletteStyle = enumOrDefault(s.paletteStyle, PaletteStyle.VIBRANT),
                appFont = enumOrDefault(s.appFont, AppFont.SYSTEM),
                useSystemFontScale = s.useSystemFontScale ?: true,
                fontScalePercent = FontScaleRange.clamp(s.fontScalePercent ?: 100),
                bottomBarStyle = enumOrDefault(s.bottomBarStyle, BottomBarStyle.FLOATING),
                liquidGlassLevel = enumOrDefault(s.liquidGlassLevel, LiquidGlassLevel.NONE),
                screenAnimationStyle = enumOrDefault(s.screenAnimationStyle, ScreenAnimationStyle.SLIDE),
                bottomBarAnimationStyle = enumOrDefault(s.bottomBarAnimationStyle, BottomBarAnimationStyle.SLIDE),
                animationSpeedPercent = AnimationSpeedRange.clamp(s.animationSpeedPercent ?: AnimationSpeedRange.DEFAULT_PERCENT),
                includePreReleases = s.includePreReleases ?: false,
                progressDefenseDisplayMode = ProgressDefenseDisplayMode.fromRaw(s.progressDefenseDisplayMode),
                disciplineProgressBarMode = DisciplineProgressBarMode.fromRaw(s.disciplineProgressBarMode),
                courseworkDisplayMode = CourseworkDisplayMode.fromRaw(s.courseworkDisplayMode),
                showScheduleOnCard = s.showScheduleOnCard ?: true,
                weekParityAnchor = WeekParity.binaryFromRaw(s.weekParityAnchor),
                weekParityAnchorEpochDay = s.weekParityAnchorEpochDay ?: 0L,
                classScheduleEnabled = s.classScheduleEnabled ?: false,
                classPairTimes = s.classPairTimes?.let(PairTimeDefaults::normalize) ?: PairTimeDefaults.DEFAULT_PAIRS,
                teachers = s.teachers?.let(TeacherListCodec::normalize) ?: emptyList(),
                defaultNotifyHour = (s.defaultNotifyHour ?: LabTrackConstants.DEFAULT_NOTIFY_HOUR).coerceIn(0, 23),
                defaultNotifyMinute = (s.defaultNotifyMinute ?: LabTrackConstants.DEFAULT_NOTIFY_MINUTE).coerceIn(0, 59),
                remindDayBeforeClass = s.remindDayBeforeClass ?: true,
                remindDayOfClass = s.remindDayOfClass ?: false,
                notifyDaysBefore = (s.notifyDaysBefore ?: if (s.remindDayBeforeClass == false) 0 else 1)
                    .coerceIn(NotifyTimeDefaults.MIN_DAYS_BEFORE, NotifyTimeDefaults.MAX_DAYS_BEFORE),
                beforeDayNotifyHour = (s.beforeDayNotifyHour ?: (s.defaultNotifyHour ?: LabTrackConstants.DEFAULT_NOTIFY_HOUR)).coerceIn(0, 23),
                beforeDayNotifyMinute = (s.beforeDayNotifyMinute ?: (s.defaultNotifyMinute ?: LabTrackConstants.DEFAULT_NOTIFY_MINUTE)).coerceIn(0, 59),
                notificationTimeMode = NotificationTimeMode.fromRaw(s.notificationTimeMode),
                manualNotifyCount = (s.manualNotifyCount ?: 1)
                    .coerceIn(NotifyTimeDefaults.MIN_MANUAL_COUNT, NotifyTimeDefaults.MAX_MANUAL_COUNT),
                manualNotifyTimes = s.manualNotifyTimes?.let(NotifyTimeDefaults::normalizeManualTimes)
                    ?: NotifyTimeDefaults.DEFAULT_MANUAL_TIMES,
                ruleNotifyMorning = s.ruleNotifyMorning ?: false,
                ruleNotifyMorningHour = (s.ruleNotifyMorningHour ?: 8).coerceIn(0, 23),
                ruleNotifyMorningMinute = (s.ruleNotifyMorningMinute ?: 0).coerceIn(0, 59),
                ruleNotifyEvening = s.ruleNotifyEvening ?: true,
                ruleNotifyEveningHour = (s.ruleNotifyEveningHour ?: (s.defaultNotifyHour ?: LabTrackConstants.DEFAULT_NOTIFY_HOUR)).coerceIn(0, 23),
                ruleNotifyEveningMinute = (s.ruleNotifyEveningMinute ?: (s.defaultNotifyMinute ?: LabTrackConstants.DEFAULT_NOTIFY_MINUTE)).coerceIn(0, 59),
                ruleNotifyBeforeClass = s.ruleNotifyBeforeClass ?: false,
                ruleBeforeClassOffsetMinutes = (s.ruleBeforeClassOffsetMinutes ?: 30).coerceIn(0, 180),
                ruleNotifyAfterClass = s.ruleNotifyAfterClass ?: false,
                ruleAfterClassOffsetMinutes = (s.ruleAfterClassOffsetMinutes ?: 15).coerceIn(0, 180),
                quietHoursEnabled = s.quietHoursEnabled ?: false,
                quietHoursStartHour = (s.quietHoursStartHour ?: 22).coerceIn(0, 23),
                quietHoursStartMinute = (s.quietHoursStartMinute ?: 0).coerceIn(0, 59),
                quietHoursEndHour = (s.quietHoursEndHour ?: 8).coerceIn(0, 23),
                quietHoursEndMinute = (s.quietHoursEndMinute ?: 0).coerceIn(0, 59),
                quietHoursBehavior = enumOrDefault(s.quietHoursBehavior, QuietHoursBehavior.AFTER),
                quietHoursOffsetMinutes = (s.quietHoursOffsetMinutes ?: 0).coerceIn(0, 360)
            )
        }
        ParsedBackup(disciplines = disciplines, works = works, settings = settings)
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return enumValues<T>().firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) } ?: default
    }
}
