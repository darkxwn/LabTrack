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

    fun next(): WorkStatus = when (this) {
        NOT_SUBMITTED -> READY_TO_DEFEND
        READY_TO_DEFEND -> SUBMITTED
        SUBMITTED -> NOT_SUBMITTED
    }

    companion object {
        fun fromRaw(raw: String?): WorkStatus =
            entries.firstOrNull { it.name.equals(raw?.trim(), ignoreCase = true) } ?: NOT_SUBMITTED
    }
}

enum class WorkType {
    LAB,
    COURSEWORK,
    PRACTICE,
    OTHER;

    companion object {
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
)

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

object LabTrackConstants {
    const val DEFAULT_NOTIFY_HOUR = 18
    const val DEFAULT_NOTIFY_MINUTE = 0
}

data class AppSettings(
    val language: AppLanguage = AppLanguage.SYSTEM,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val pureBlack: Boolean = false,
    val useDynamicColor: Boolean = true,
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
    /** Parity of the anchor Monday's week (UPPER or LOWER). */
    val weekParityAnchor: WeekParity = WeekParity.UPPER,
    /** Epoch day of a Monday used as the parity anchor. 0 means derive from ISO week parity. */
    val weekParityAnchorEpochDay: Long = 0L,
    val defaultNotifyHour: Int = LabTrackConstants.DEFAULT_NOTIFY_HOUR,
    val defaultNotifyMinute: Int = LabTrackConstants.DEFAULT_NOTIFY_MINUTE,
    val remindDayBeforeClass: Boolean = true,
    val remindDayOfClass: Boolean = false,
    val quietHoursEnabled: Boolean = false,
    val quietHoursStartHour: Int = 22,
    val quietHoursStartMinute: Int = 0,
    val quietHoursEndHour: Int = 8,
    val quietHoursEndMinute: Int = 0,
    val quietHoursBehavior: QuietHoursBehavior = QuietHoursBehavior.AFTER,
    val quietHoursOffsetMinutes: Int = 0
)
