package com.darkxwn.labtrack.domain.model

import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.Locale
import java.util.UUID

enum class WorkStatus {
    NOT_SUBMITTED,
    READY_TO_DEFEND,
    SUBMITTED;

    fun next(type: WorkType): WorkStatus = when (type) {
        WorkType.COURSEWORK, WorkType.OTHER -> when (this) {
            SUBMITTED -> NOT_SUBMITTED
            NOT_SUBMITTED, READY_TO_DEFEND -> SUBMITTED
        }
        WorkType.LAB, WorkType.PRACTICE -> when (this) {
            NOT_SUBMITTED -> READY_TO_DEFEND
            READY_TO_DEFEND -> SUBMITTED
            SUBMITTED -> NOT_SUBMITTED
        }
    }

    fun normalizeFor(type: WorkType): WorkStatus =
        if (this == READY_TO_DEFEND && !type.supportsReadyToDefend) NOT_SUBMITTED else this

    companion object {
        fun allowedFor(type: WorkType): List<WorkStatus> =
            if (type.supportsReadyToDefend) {
                listOf(NOT_SUBMITTED, READY_TO_DEFEND, SUBMITTED)
            } else {
                listOf(NOT_SUBMITTED, SUBMITTED)
            }

        fun fromRaw(raw: String?): WorkStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: NOT_SUBMITTED
    }
}

enum class WorkType {
    LAB,
    COURSEWORK,
    PRACTICE,
    OTHER;

    val supportsReadyToDefend: Boolean
        get() = this == LAB || this == PRACTICE

    companion object {
        val PRIMARY_TYPES: List<WorkType> = listOf(LAB, PRACTICE, OTHER)

        fun fromRaw(raw: String?): WorkType =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: LAB
    }
}

enum class WeekParity {
    UPPER,
    LOWER,
    BOTH;

    fun toggled(): WeekParity = when (this) {
        UPPER -> LOWER
        LOWER -> UPPER
        BOTH -> BOTH
    }

    companion object {
        fun fromRaw(raw: String?): WeekParity =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: BOTH

        fun binaryFromRaw(raw: String?): WeekParity = when (raw?.trim()?.uppercase(Locale.US)) {
            "LOWER" -> LOWER
            else -> UPPER
        }
    }
}

enum class ProgressDefenseDisplayMode {
    RING_SEGMENT,
    BOTTOM_CHIP;

    companion object {
        fun fromRaw(raw: String?): ProgressDefenseDisplayMode =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: RING_SEGMENT
    }
}

enum class DisciplineProgressBarMode {
    STATUS_GROUPS,
    PER_WORK;

    companion object {
        fun fromRaw(raw: String?): DisciplineProgressBarMode =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: PER_WORK
    }
}

enum class CourseworkDisplayMode {
    NONE,
    CHIP,
    PROGRESS_BAR;

    companion object {
        fun fromRaw(raw: String?): CourseworkDisplayMode =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: CHIP
    }
}

@Serializable
data class ScheduleSlot(
    val id: String = UUID.randomUUID().toString(),
    val weekParity: WeekParity = WeekParity.BOTH,
    /** ISO day of week: 1 (Monday) .. 7 (Sunday). */
    val dayOfWeek: Int = 1,
    /** Optional pair/period number reserved for future timetable integration. */
    val pairNumber: Int? = null
)

object ScheduleCodec {
    private val json = Json { ignoreUnknownKeys = true }

    fun encode(slots: List<ScheduleSlot>): String =
        runCatching { json.encodeToString(slots) }.getOrDefault("[]")

    fun decode(raw: String?): List<ScheduleSlot> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { json.decodeFromString<List<ScheduleSlot>>(raw) }
            .getOrDefault(emptyList())
            .map { slot ->
                slot.copy(dayOfWeek = slot.dayOfWeek.coerceIn(1, 7))
            }
    }
}

data class WorkItem(
    val id: Long = 0L,
    val uid: String = UUID.randomUUID().toString(),
    val disciplineId: Long = 0L,
    val disciplineUid: String = "",
    val type: WorkType = WorkType.LAB,
    val title: String,
    val orderIndex: Int = 0,
    val status: WorkStatus = WorkStatus.NOT_SUBMITTED,
    val note: String = "",
    val updatedAtEpochMillis: Long = 0L
)

data class Discipline(
    val id: Long = 0L,
    val uid: String = UUID.randomUUID().toString(),
    val name: String,
    val teacher: String = "",
    val colorArgb: Long = BaseAccentColor.INDIGO.argb,
    val schedule: List<ScheduleSlot> = emptyList(),
    val note: String = "",
    val createdAtEpochMillis: Long = 0L,
    val updatedAtEpochMillis: Long = 0L
) {
    val teachersList: List<String>
        get() = DisciplineTeachersCodec.decode(teacher)
}

data class DisciplineWithWorks(
    val discipline: Discipline,
    val works: List<WorkItem>
) {
    val totalCount: Int get() = works.size
    val submittedCount: Int get() = works.count { it.status == WorkStatus.SUBMITTED }
    val readyCount: Int get() = works.count { it.status == WorkStatus.READY_TO_DEFEND }
    val notSubmittedCount: Int get() = works.count { it.status == WorkStatus.NOT_SUBMITTED }
    val pendingCount: Int get() = readyCount + notSubmittedCount
    val isAllDone: Boolean get() = totalCount > 0 && pendingCount == 0
    val courseworkWorks: List<WorkItem> get() = works.filter { it.type == WorkType.COURSEWORK }
    val regularWorks: List<WorkItem> get() = works.filter { it.type != WorkType.COURSEWORK }
}

enum class AppThemeMode {
    SYSTEM,
    LIGHT,
    DARK
}

enum class BottomBarStyle {
    PINNED,
    FLOATING
}

enum class LiquidGlassLevel {
    NONE,
    STANDARD,
    MAXIMUM
}

enum class ScreenAnimationStyle {
    NONE,
    SLIDE,
    FADE,
    SPRING
}

enum class BottomBarAnimationStyle {
    NONE,
    SLIDE,
    FADE,
    SPRING
}

object AnimationSpeedRange {
    const val MIN_PERCENT = 50
    const val MAX_PERCENT = 200
    const val DEFAULT_PERCENT = 100
    const val STEP_PERCENT = 25

    fun clamp(percent: Int): Int = percent.coerceIn(MIN_PERCENT, MAX_PERCENT)

    fun factor(percent: Int): Float = clamp(percent) / 100f

    fun formatMultiplier(percent: Int): String {
        val clamped = clamp(percent)
        return when {
            clamped % 100 == 0 -> "${clamped / 100}.0×"
            clamped % 10 == 0 -> "${clamped / 100}.${(clamped % 100) / 10}×"
            else -> "${clamped / 100}.${(clamped % 100).toString().padStart(2, '0')}×"
        }
    }
}

enum class AppFont {
    SYSTEM,
    ROBOTO,
    INTER,
    NUNITO_SANS
}

enum class PaletteStyle {
    VIBRANT,
    TINTED,
    SOFT,
    MONOCHROME
}

enum class BaseAccentColor(val argb: Long) {
    MATERIAL(0xFF6750A4L),
    EMERALD(0xFF0E7C66L),
    OCEAN(0xFF1565C0L),
    INDIGO(0xFF4F46E5L),
    AMBER(0xFFB45309L),
    ROSE(0xFFBE185DL),
    GRAPHITE(0xFF455A64L);

    companion object {
        const val DEFAULT_ARGB = 0xFF4F46E5L

        fun normalizeOpaqueArgb(argb: Long): Long =
            0xFF000000L or (argb and 0x00FFFFFFL)

        fun formatHex(argb: Long): String =
            "#%06X".format(Locale.US, (argb and 0x00FFFFFFL))

        fun parseHex(raw: String): Long? {
            val clean = raw.trim().removePrefix("#")
            if (clean.length != 6) return null
            val rgb = clean.toLongOrNull(16) ?: return null
            return 0xFF000000L or rgb
        }
    }
}

enum class AppLanguage(val tag: String?) {
    SYSTEM(null),
    RU("ru"),
    EN("en");

    fun resolvedLocaleTag(systemLanguageTag: String = Locale.getDefault().language): String {
        if (tag != null) return tag
        return if (systemLanguageTag.equals("ru", ignoreCase = true)) "ru" else "en"
    }

    companion object {
        fun fromTag(tag: String?): AppLanguage = when {
            tag.isNullOrBlank() || tag.equals("system", ignoreCase = true) -> SYSTEM
            tag.equals("ru", ignoreCase = true) -> RU
            tag.equals("en", ignoreCase = true) -> EN
            else -> SYSTEM
        }
    }
}

object FontScaleRange {
    const val MIN_PERCENT = 80
    const val MAX_PERCENT = 120
    const val STEP_PERCENT = 5

    fun clamp(percent: Int): Int = percent.coerceIn(MIN_PERCENT, MAX_PERCENT)
}

enum class QuietHoursBehavior {
    AFTER,
    BEFORE
}

enum class NotificationTimeMode {
    MANUAL,
    RULES;

    companion object {
        fun fromRaw(raw: String?): NotificationTimeMode =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: RULES
    }
}

@Serializable
data class NotifyTime(
    val hour: Int = 18,
    val minute: Int = 0
) {
    fun normalized(): NotifyTime = NotifyTime(
        hour = hour.coerceIn(0, 23),
        minute = minute.coerceIn(0, 59)
    )
}

object NotifyTimeDefaults {
    const val MIN_MANUAL_COUNT = 1
    const val MAX_MANUAL_COUNT = 4
    const val MIN_DAYS_BEFORE = 0
    const val MAX_DAYS_BEFORE = 7

    val DEFAULT_MANUAL_TIMES: List<NotifyTime> = listOf(
        NotifyTime(9, 0),
        NotifyTime(12, 0),
        NotifyTime(15, 0),
        NotifyTime(18, 0)
    )

    private val json = Json { ignoreUnknownKeys = true }

    fun normalizeManualTimes(list: List<NotifyTime>): List<NotifyTime> {
        val cleaned = list.map { it.normalized() }.take(MAX_MANUAL_COUNT)
        if (cleaned.size >= MAX_MANUAL_COUNT) return cleaned
        return cleaned + DEFAULT_MANUAL_TIMES.drop(cleaned.size)
    }

    fun encode(list: List<NotifyTime>): String =
        runCatching { json.encodeToString(normalizeManualTimes(list)) }.getOrDefault("[]")

    fun decode(raw: String?): List<NotifyTime> {
        if (raw.isNullOrBlank()) return DEFAULT_MANUAL_TIMES
        return runCatching { normalizeManualTimes(json.decodeFromString<List<NotifyTime>>(raw)) }
            .getOrDefault(DEFAULT_MANUAL_TIMES)
    }
}

data class NewSemesterResetOptions(
    val resetDisciplinesAndWorks: Boolean = true,
    val resetSchedule: Boolean = true,
    val resetTeachers: Boolean = true
) {
    val hasAnySelected: Boolean
        get() = resetDisciplinesAndWorks || resetSchedule || resetTeachers
}

object DisciplineTeachersCodec {
    private const val SEPARATOR = "\n"

    fun decode(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        val seen = mutableSetOf<String>()
        val result = mutableListOf<String>()
        raw.split(SEPARATOR).forEach { part ->
            val trimmed = part.trim()
            if (trimmed.isNotEmpty()) {
                val key = trimmed.lowercase(Locale.getDefault())
                if (seen.add(key)) result.add(trimmed)
            }
        }
        return result
    }

    fun encode(list: List<String>): String {
        val seen = mutableSetOf<String>()
        val result = mutableListOf<String>()
        list.forEach { part ->
            val trimmed = part.trim()
            if (trimmed.isNotEmpty()) {
                val key = trimmed.lowercase(Locale.getDefault())
                if (seen.add(key)) result.add(trimmed)
            }
        }
        return result.joinToString(SEPARATOR)
    }

    /** Formats "Фамилия Имя Отчество" -> "Фамилия И.О." */
    fun formatShortName(fullName: String): String {
        val tokens = fullName.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (tokens.isEmpty()) return ""
        if (tokens.size == 1) return tokens[0]
        val surname = tokens[0]
        // Keep already-abbreviated trailing token like "И.О." intact
        if (tokens.size == 2 && tokens[1].contains('.')) {
            return "$surname ${tokens[1]}"
        }
        val initials = tokens.drop(1).take(2).joinToString("") { token ->
            val clean = token.trimEnd('.')
            if (clean.isEmpty()) "" else "${clean.first().uppercaseChar()}."
        }
        return if (initials.isEmpty()) surname else "$surname $initials"
    }

    /** Formats up to [maxCount] teachers as "Фамилия И.О." separated by [separator]. */
    fun formatCardSummary(
        raw: String?,
        maxCount: Int = 2,
        separator: String = " · "
    ): String = decode(raw)
        .take(maxCount)
        .map(::formatShortName)
        .filter { it.isNotEmpty() }
        .joinToString(separator)
}

@Serializable
data class PairTimeSlot(
    val number: Int,
    val startMinutes: Int,
    val endMinutes: Int
) {
    val startHour: Int get() = (startMinutes.coerceIn(0, 1439)) / 60
    val startMinute: Int get() = (startMinutes.coerceIn(0, 1439)) % 60
    val endHour: Int get() = (endMinutes.coerceIn(0, 1439)) / 60
    val endMinute: Int get() = (endMinutes.coerceIn(0, 1439)) % 60

    fun formatted(): String =
        "%02d:%02d–%02d:%02d".format(Locale.US, startHour, startMinute, endHour, endMinute)
}

object PairTimeDefaults {
    const val PAIR_COUNT = 7

    val DEFAULT_PAIRS: List<PairTimeSlot> = listOf(
        PairTimeSlot(1, 8 * 60 + 0, 9 * 60 + 35),    // 08:00–09:35
        PairTimeSlot(2, 9 * 60 + 55, 11 * 60 + 30),  // 09:55–11:30
        PairTimeSlot(3, 11 * 60 + 50, 13 * 60 + 25), // 11:50–13:25
        PairTimeSlot(4, 13 * 60 + 45, 15 * 60 + 20), // 13:45–15:20
        PairTimeSlot(5, 15 * 60 + 30, 17 * 60 + 5),  // 15:30–17:05
        PairTimeSlot(6, 17 * 60 + 15, 19 * 60 + 0),  // 17:15–19:00
        PairTimeSlot(7, 19 * 60 + 10, 20 * 60 + 45)  // 19:10–20:45
    )

    private val json = Json { ignoreUnknownKeys = true }

    fun normalize(slots: List<PairTimeSlot>): List<PairTimeSlot> {
        val byNum = slots.associateBy { it.number }
        return DEFAULT_PAIRS.map { def ->
            val found = byNum[def.number]
            if (found != null) {
                found.copy(
                    startMinutes = found.startMinutes.coerceIn(0, 1439),
                    endMinutes = found.endMinutes.coerceIn(0, 1439)
                )
            } else {
                def
            }
        }
    }

    fun encode(slots: List<PairTimeSlot>): String =
        runCatching { json.encodeToString(normalize(slots)) }.getOrDefault("[]")

    fun decode(raw: String?): List<PairTimeSlot> {
        if (raw.isNullOrBlank()) return DEFAULT_PAIRS
        return runCatching { normalize(json.decodeFromString<List<PairTimeSlot>>(raw)) }
            .getOrDefault(DEFAULT_PAIRS)
    }
}

object TeacherListCodec {
    private val json = Json { ignoreUnknownKeys = true }

    fun normalize(list: List<String>): List<String> {
        val seen = mutableSetOf<String>()
        val result = mutableListOf<String>()
        list.forEach { raw ->
            val trimmed = raw.trim()
            if (trimmed.isNotEmpty()) {
                val key = trimmed.lowercase(Locale.getDefault())
                if (seen.add(key)) {
                    result.add(trimmed)
                }
            }
        }
        return result.sortedWith(String.CASE_INSENSITIVE_ORDER)
    }

    fun encode(list: List<String>): String =
        runCatching { json.encodeToString(normalize(list)) }.getOrDefault("[]")

    fun decode(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching { normalize(json.decodeFromString<List<String>>(raw)) }
            .getOrDefault(emptyList())
    }
}

object WorkOrdering {
    fun sort(works: List<WorkItem>): List<WorkItem> =
        works.sortedWith(
            compareBy<WorkItem>(
                { if (it.type == WorkType.COURSEWORK) 1 else 0 },
                { it.orderIndex },
                { it.id }
            )
        )
}

object LabTrackConstants {
    const val DEFAULT_NOTIFY_HOUR = 18
    const val DEFAULT_NOTIFY_MINUTE = 0
}

data class AppSettings(
    val language: AppLanguage = AppLanguage.SYSTEM,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val pureBlack: Boolean = false,
    val useDynamicColor: Boolean = true,
    val useWallpaperSeedColor: Boolean = false,
    val accentColorArgb: Long = BaseAccentColor.DEFAULT_ARGB,
    val customAccentColors: List<Long> = emptyList(),
    val paletteStyle: PaletteStyle = PaletteStyle.VIBRANT,
    val appFont: AppFont = AppFont.SYSTEM,
    val useSystemFontScale: Boolean = true,
    val fontScalePercent: Int = 100,
    val bottomBarStyle: BottomBarStyle = BottomBarStyle.FLOATING,
    val liquidGlassLevel: LiquidGlassLevel = LiquidGlassLevel.NONE,
    val screenAnimationStyle: ScreenAnimationStyle = ScreenAnimationStyle.SLIDE,
    val bottomBarAnimationStyle: BottomBarAnimationStyle = BottomBarAnimationStyle.SLIDE,
    val animationSpeedPercent: Int = AnimationSpeedRange.DEFAULT_PERCENT,
    val includePreReleases: Boolean = false,
    val progressDefenseDisplayMode: ProgressDefenseDisplayMode = ProgressDefenseDisplayMode.RING_SEGMENT,
    val disciplineProgressBarMode: DisciplineProgressBarMode = DisciplineProgressBarMode.PER_WORK,
    val courseworkDisplayMode: CourseworkDisplayMode = CourseworkDisplayMode.CHIP,
    val showScheduleOnCard: Boolean = true,
    /** Parity of the anchor Monday's week (UPPER or LOWER). */
    val weekParityAnchor: WeekParity = WeekParity.UPPER,
    /** Epoch day of a Monday used as the parity anchor. 0 means derive from ISO week parity. */
    val weekParityAnchorEpochDay: Long = 0L,
    val classScheduleEnabled: Boolean = false,
    val classPairTimes: List<PairTimeSlot> = PairTimeDefaults.DEFAULT_PAIRS,
    val teachers: List<String> = emptyList(),
    val defaultNotifyHour: Int = LabTrackConstants.DEFAULT_NOTIFY_HOUR,
    val defaultNotifyMinute: Int = LabTrackConstants.DEFAULT_NOTIFY_MINUTE,
    val remindDayBeforeClass: Boolean = true,
    val remindDayOfClass: Boolean = false,
    val notifyDaysBefore: Int = 1,
    val beforeDayNotifyHour: Int = 18,
    val beforeDayNotifyMinute: Int = 0,
    val notificationTimeMode: NotificationTimeMode = NotificationTimeMode.RULES,
    val manualNotifyCount: Int = 1,
    val manualNotifyTimes: List<NotifyTime> = NotifyTimeDefaults.DEFAULT_MANUAL_TIMES,
    val ruleNotifyMorning: Boolean = false,
    val ruleNotifyMorningHour: Int = 8,
    val ruleNotifyMorningMinute: Int = 0,
    val ruleNotifyEvening: Boolean = true,
    val ruleNotifyEveningHour: Int = 18,
    val ruleNotifyEveningMinute: Int = 0,
    val ruleNotifyBeforeClass: Boolean = false,
    val ruleBeforeClassOffsetMinutes: Int = 30,
    val ruleNotifyAfterClass: Boolean = false,
    val ruleAfterClassOffsetMinutes: Int = 15,
    val quietHoursEnabled: Boolean = false,
    val quietHoursStartHour: Int = 22,
    val quietHoursStartMinute: Int = 0,
    val quietHoursEndHour: Int = 8,
    val quietHoursEndMinute: Int = 0,
    val quietHoursBehavior: QuietHoursBehavior = QuietHoursBehavior.AFTER,
    val quietHoursOffsetMinutes: Int = 0
)
