package com.darkxwn.labtrack.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.darkxwn.labtrack.domain.model.AnimationSpeedRange
import com.darkxwn.labtrack.domain.model.AppFont
import com.darkxwn.labtrack.domain.model.AppLanguage
import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.AppThemeMode
import com.darkxwn.labtrack.domain.model.BaseAccentColor
import com.darkxwn.labtrack.domain.model.BottomBarAnimationStyle
import com.darkxwn.labtrack.domain.model.BottomBarStyle
import com.darkxwn.labtrack.domain.model.DisciplineProgressBarMode
import com.darkxwn.labtrack.domain.model.FontScaleRange
import com.darkxwn.labtrack.domain.model.LabTrackConstants
import com.darkxwn.labtrack.domain.model.LiquidGlassLevel
import com.darkxwn.labtrack.domain.model.PairTimeDefaults
import com.darkxwn.labtrack.domain.model.PairTimeSlot
import com.darkxwn.labtrack.domain.model.PaletteStyle
import com.darkxwn.labtrack.domain.model.ProgressDefenseDisplayMode
import com.darkxwn.labtrack.domain.model.QuietHoursBehavior
import com.darkxwn.labtrack.domain.model.ScreenAnimationStyle
import com.darkxwn.labtrack.domain.model.TeacherListCodec
import com.darkxwn.labtrack.domain.model.WeekParity
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "labtrack_settings")

class SettingsRepository(private val context: Context) {

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PURE_BLACK = booleanPreferencesKey("pure_black")
        val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
        val USE_WALLPAPER_SEED_COLOR = booleanPreferencesKey("use_wallpaper_seed_color")
        val ACCENT_COLOR_ARGB = longPreferencesKey("accent_color_argb")
        val CUSTOM_ACCENT_COLORS = stringPreferencesKey("custom_accent_colors")
        val PALETTE_STYLE = stringPreferencesKey("palette_style")
        val APP_FONT = stringPreferencesKey("app_font")
        val USE_SYSTEM_FONT_SCALE = booleanPreferencesKey("use_system_font_scale")
        val FONT_SCALE_PERCENT = intPreferencesKey("font_scale_percent")
        val BOTTOM_BAR_STYLE = stringPreferencesKey("bottom_bar_style")
        val LIQUID_GLASS_LEVEL = stringPreferencesKey("liquid_glass_level")
        val SCREEN_ANIMATION_STYLE = stringPreferencesKey("screen_animation_style")
        val BOTTOM_BAR_ANIMATION_STYLE = stringPreferencesKey("bottom_bar_animation_style")
        val ANIMATION_SPEED_PERCENT = intPreferencesKey("animation_speed_percent")
        val INCLUDE_PRE_RELEASES = booleanPreferencesKey("include_pre_releases")
        val PROGRESS_DEFENSE_DISPLAY_MODE = stringPreferencesKey("progress_defense_display_mode")
        val DISCIPLINE_PROGRESS_BAR_MODE = stringPreferencesKey("discipline_progress_bar_mode")
        val WEEK_PARITY_ANCHOR = stringPreferencesKey("week_parity_anchor")
        val WEEK_PARITY_ANCHOR_EPOCH_DAY = longPreferencesKey("week_parity_anchor_epoch_day")
        val CLASS_SCHEDULE_ENABLED = booleanPreferencesKey("class_schedule_enabled")
        val CLASS_PAIR_TIMES = stringPreferencesKey("class_pair_times")
        val TEACHERS = stringPreferencesKey("teachers")
        val DEFAULT_NOTIFY_HOUR = intPreferencesKey("default_notify_hour")
        val DEFAULT_NOTIFY_MINUTE = intPreferencesKey("default_notify_minute")
        val REMIND_DAY_BEFORE_CLASS = booleanPreferencesKey("remind_day_before_class")
        val REMIND_DAY_OF_CLASS = booleanPreferencesKey("remind_day_of_class")
        val QUIET_HOURS_ENABLED = booleanPreferencesKey("quiet_hours_enabled")
        val QUIET_HOURS_START_HOUR = intPreferencesKey("quiet_hours_start_hour")
        val QUIET_HOURS_START_MINUTE = intPreferencesKey("quiet_hours_start_minute")
        val QUIET_HOURS_END_HOUR = intPreferencesKey("quiet_hours_end_hour")
        val QUIET_HOURS_END_MINUTE = intPreferencesKey("quiet_hours_end_minute")
        val QUIET_HOURS_BEHAVIOR = stringPreferencesKey("quiet_hours_behavior")
        val QUIET_HOURS_OFFSET_MINUTES = intPreferencesKey("quiet_hours_offset_minutes")
        val SCHEDULED_ALARM_CODES = stringPreferencesKey("scheduled_alarm_codes")
    }

    val settings: Flow<AppSettings> = context.settingsDataStore.data.map { prefs ->
        AppSettings(
            language = AppLanguage.fromTag(prefs[Keys.LANGUAGE]),
            themeMode = enumOrDefault(prefs[Keys.THEME_MODE], AppThemeMode.SYSTEM),
            pureBlack = prefs[Keys.PURE_BLACK] ?: false,
            useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: true,
            useWallpaperSeedColor = prefs[Keys.USE_WALLPAPER_SEED_COLOR] ?: false,
            accentColorArgb = prefs[Keys.ACCENT_COLOR_ARGB]?.let(BaseAccentColor::normalizeOpaqueArgb)
                ?: BaseAccentColor.DEFAULT_ARGB,
            customAccentColors = decodeCustomColors(prefs[Keys.CUSTOM_ACCENT_COLORS]),
            paletteStyle = enumOrDefault(prefs[Keys.PALETTE_STYLE], PaletteStyle.VIBRANT),
            appFont = enumOrDefault(prefs[Keys.APP_FONT], AppFont.SYSTEM),
            useSystemFontScale = prefs[Keys.USE_SYSTEM_FONT_SCALE] ?: true,
            fontScalePercent = FontScaleRange.clamp(prefs[Keys.FONT_SCALE_PERCENT] ?: 100),
            bottomBarStyle = enumOrDefault(prefs[Keys.BOTTOM_BAR_STYLE], BottomBarStyle.FLOATING),
            liquidGlassLevel = enumOrDefault(prefs[Keys.LIQUID_GLASS_LEVEL], LiquidGlassLevel.NONE),
            screenAnimationStyle = enumOrDefault(prefs[Keys.SCREEN_ANIMATION_STYLE], ScreenAnimationStyle.SLIDE),
            bottomBarAnimationStyle = enumOrDefault(prefs[Keys.BOTTOM_BAR_ANIMATION_STYLE], BottomBarAnimationStyle.SLIDE),
            animationSpeedPercent = AnimationSpeedRange.clamp(
                prefs[Keys.ANIMATION_SPEED_PERCENT] ?: AnimationSpeedRange.DEFAULT_PERCENT
            ),
            includePreReleases = prefs[Keys.INCLUDE_PRE_RELEASES] ?: false,
            progressDefenseDisplayMode = ProgressDefenseDisplayMode.fromRaw(prefs[Keys.PROGRESS_DEFENSE_DISPLAY_MODE]),
            disciplineProgressBarMode = DisciplineProgressBarMode.fromRaw(prefs[Keys.DISCIPLINE_PROGRESS_BAR_MODE]),
            weekParityAnchor = WeekParity.binaryFromRaw(prefs[Keys.WEEK_PARITY_ANCHOR]),
            weekParityAnchorEpochDay = prefs[Keys.WEEK_PARITY_ANCHOR_EPOCH_DAY] ?: 0L,
            classScheduleEnabled = prefs[Keys.CLASS_SCHEDULE_ENABLED] ?: false,
            classPairTimes = PairTimeDefaults.decode(prefs[Keys.CLASS_PAIR_TIMES]),
            teachers = TeacherListCodec.decode(prefs[Keys.TEACHERS]),
            defaultNotifyHour = (prefs[Keys.DEFAULT_NOTIFY_HOUR] ?: LabTrackConstants.DEFAULT_NOTIFY_HOUR).coerceIn(0, 23),
            defaultNotifyMinute = (prefs[Keys.DEFAULT_NOTIFY_MINUTE] ?: LabTrackConstants.DEFAULT_NOTIFY_MINUTE).coerceIn(0, 59),
            remindDayBeforeClass = prefs[Keys.REMIND_DAY_BEFORE_CLASS] ?: true,
            remindDayOfClass = prefs[Keys.REMIND_DAY_OF_CLASS] ?: false,
            quietHoursEnabled = prefs[Keys.QUIET_HOURS_ENABLED] ?: false,
            quietHoursStartHour = (prefs[Keys.QUIET_HOURS_START_HOUR] ?: 22).coerceIn(0, 23),
            quietHoursStartMinute = (prefs[Keys.QUIET_HOURS_START_MINUTE] ?: 0).coerceIn(0, 59),
            quietHoursEndHour = (prefs[Keys.QUIET_HOURS_END_HOUR] ?: 8).coerceIn(0, 23),
            quietHoursEndMinute = (prefs[Keys.QUIET_HOURS_END_MINUTE] ?: 0).coerceIn(0, 59),
            quietHoursBehavior = enumOrDefault(prefs[Keys.QUIET_HOURS_BEHAVIOR], QuietHoursBehavior.AFTER),
            quietHoursOffsetMinutes = (prefs[Keys.QUIET_HOURS_OFFSET_MINUTES] ?: 0).coerceIn(0, 360)
        )
    }

    suspend fun getCurrentSettings(): AppSettings = settings.first()

    suspend fun getScheduledAlarmCodes(): Set<Int> {
        val raw = context.settingsDataStore.data.first()[Keys.SCHEDULED_ALARM_CODES].orEmpty()
        if (raw.isBlank()) return emptySet()
        return raw.split(',').mapNotNull { it.trim().toIntOrNull() }.toSet()
    }

    suspend fun setScheduledAlarmCodes(codes: Set<Int>) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.SCHEDULED_ALARM_CODES] = codes.joinToString(",")
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.tag ?: "system"
        }
    }

    suspend fun setThemeMode(themeMode: AppThemeMode) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.THEME_MODE] = themeMode.name }
    }

    suspend fun setPureBlack(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.PURE_BLACK] = enabled }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.USE_DYNAMIC_COLOR] = enabled }
    }

    suspend fun selectAccentColor(argb: Long) {
        val normalized = BaseAccentColor.normalizeOpaqueArgb(argb)
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.USE_DYNAMIC_COLOR] = false
            prefs[Keys.USE_WALLPAPER_SEED_COLOR] = false
            prefs[Keys.ACCENT_COLOR_ARGB] = normalized
        }
    }

    suspend fun selectWallpaperSeedColor() {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.USE_DYNAMIC_COLOR] = false
            prefs[Keys.USE_WALLPAPER_SEED_COLOR] = true
        }
    }

    suspend fun addCustomAccentColor(argb: Long) {
        val normalized = BaseAccentColor.normalizeOpaqueArgb(argb)
        context.settingsDataStore.edit { prefs ->
            val current = decodeCustomColors(prefs[Keys.CUSTOM_ACCENT_COLORS])
            val isBase = BaseAccentColor.entries.any { it.argb == normalized }
            val updated = if (isBase || normalized in current) current else current + normalized
            prefs[Keys.CUSTOM_ACCENT_COLORS] = encodeCustomColors(updated)
            prefs[Keys.USE_DYNAMIC_COLOR] = false
            prefs[Keys.USE_WALLPAPER_SEED_COLOR] = false
            prefs[Keys.ACCENT_COLOR_ARGB] = normalized
        }
    }

    suspend fun removeCustomAccentColor(argb: Long) {
        val normalized = BaseAccentColor.normalizeOpaqueArgb(argb)
        context.settingsDataStore.edit { prefs ->
            val current = decodeCustomColors(prefs[Keys.CUSTOM_ACCENT_COLORS])
            val updated = current.filterNot { it == normalized }
            prefs[Keys.CUSTOM_ACCENT_COLORS] = encodeCustomColors(updated)
            if (prefs[Keys.ACCENT_COLOR_ARGB] == normalized) {
                prefs[Keys.ACCENT_COLOR_ARGB] = BaseAccentColor.DEFAULT_ARGB
            }
        }
    }

    suspend fun setPaletteStyle(style: PaletteStyle) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.PALETTE_STYLE] = style.name }
    }

    suspend fun setAppFont(font: AppFont) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.APP_FONT] = font.name }
    }

    suspend fun setUseSystemFontScale(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.USE_SYSTEM_FONT_SCALE] = enabled }
    }

    suspend fun setFontScalePercent(percent: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.FONT_SCALE_PERCENT] = FontScaleRange.clamp(percent)
        }
    }

    suspend fun setBottomBarStyle(style: BottomBarStyle) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.BOTTOM_BAR_STYLE] = style.name }
    }

    suspend fun setLiquidGlassLevel(level: LiquidGlassLevel) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.LIQUID_GLASS_LEVEL] = level.name }
    }

    suspend fun setScreenAnimationStyle(style: ScreenAnimationStyle) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.SCREEN_ANIMATION_STYLE] = style.name }
    }

    suspend fun setBottomBarAnimationStyle(style: BottomBarAnimationStyle) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.BOTTOM_BAR_ANIMATION_STYLE] = style.name }
    }

    suspend fun setAnimationSpeedPercent(percent: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.ANIMATION_SPEED_PERCENT] = AnimationSpeedRange.clamp(percent)
        }
    }

    suspend fun setIncludePreReleases(include: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.INCLUDE_PRE_RELEASES] = include }
    }

    suspend fun setProgressDefenseDisplayMode(mode: ProgressDefenseDisplayMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.PROGRESS_DEFENSE_DISPLAY_MODE] = mode.name
        }
    }

    suspend fun setDisciplineProgressBarMode(mode: DisciplineProgressBarMode) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.DISCIPLINE_PROGRESS_BAR_MODE] = mode.name
        }
    }

    suspend fun setCurrentWeekParity(anchorMondayEpochDay: Long, parity: WeekParity) {
        val binary = if (parity == WeekParity.LOWER) WeekParity.LOWER else WeekParity.UPPER
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.WEEK_PARITY_ANCHOR_EPOCH_DAY] = anchorMondayEpochDay
            prefs[Keys.WEEK_PARITY_ANCHOR] = binary.name
        }
    }

    suspend fun setClassScheduleEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.CLASS_SCHEDULE_ENABLED] = enabled }
    }

    suspend fun setClassPairTimes(pairs: List<PairTimeSlot>) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.CLASS_PAIR_TIMES] = PairTimeDefaults.encode(pairs)
        }
    }

    suspend fun setTeachers(teachers: List<String>) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.TEACHERS] = TeacherListCodec.encode(teachers)
        }
    }

    suspend fun addTeacher(name: String) {
        val trimmed = name.trim()
        if (trimmed.isEmpty()) return
        context.settingsDataStore.edit { prefs ->
            val current = TeacherListCodec.decode(prefs[Keys.TEACHERS])
            prefs[Keys.TEACHERS] = TeacherListCodec.encode(current + trimmed)
        }
    }

    suspend fun removeTeacher(name: String) {
        context.settingsDataStore.edit { prefs ->
            val current = TeacherListCodec.decode(prefs[Keys.TEACHERS])
            val updated = current.filterNot { it.equals(name.trim(), ignoreCase = true) }
            prefs[Keys.TEACHERS] = TeacherListCodec.encode(updated)
        }
    }

    suspend fun renameTeacher(oldName: String, newName: String) {
        val trimmedNew = newName.trim()
        if (trimmedNew.isEmpty()) return
        context.settingsDataStore.edit { prefs ->
            val current = TeacherListCodec.decode(prefs[Keys.TEACHERS])
            val updated = current.map { if (it.equals(oldName.trim(), ignoreCase = true)) trimmedNew else it }
            prefs[Keys.TEACHERS] = TeacherListCodec.encode(updated)
        }
    }

    suspend fun setDefaultNotifyTime(hour: Int, minute: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.DEFAULT_NOTIFY_HOUR] = hour.coerceIn(0, 23)
            prefs[Keys.DEFAULT_NOTIFY_MINUTE] = minute.coerceIn(0, 59)
        }
    }

    suspend fun setRemindDayBeforeClass(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.REMIND_DAY_BEFORE_CLASS] = enabled }
    }

    suspend fun setRemindDayOfClass(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.REMIND_DAY_OF_CLASS] = enabled }
    }

    suspend fun setQuietHoursEnabled(enabled: Boolean) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.QUIET_HOURS_ENABLED] = enabled }
    }

    suspend fun setQuietHoursRange(startHour: Int, startMinute: Int, endHour: Int, endMinute: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.QUIET_HOURS_START_HOUR] = startHour.coerceIn(0, 23)
            prefs[Keys.QUIET_HOURS_START_MINUTE] = startMinute.coerceIn(0, 59)
            prefs[Keys.QUIET_HOURS_END_HOUR] = endHour.coerceIn(0, 23)
            prefs[Keys.QUIET_HOURS_END_MINUTE] = endMinute.coerceIn(0, 59)
        }
    }

    suspend fun setQuietHoursBehavior(behavior: QuietHoursBehavior) {
        context.settingsDataStore.edit { prefs -> prefs[Keys.QUIET_HOURS_BEHAVIOR] = behavior.name }
    }

    suspend fun setQuietHoursOffsetMinutes(minutes: Int) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.QUIET_HOURS_OFFSET_MINUTES] = minutes.coerceIn(0, 360)
        }
    }

    suspend fun applyBackupSettings(imported: AppSettings) {
        context.settingsDataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = imported.language.tag ?: "system"
            prefs[Keys.THEME_MODE] = imported.themeMode.name
            prefs[Keys.PURE_BLACK] = imported.pureBlack
            prefs[Keys.USE_DYNAMIC_COLOR] = imported.useDynamicColor
            prefs[Keys.USE_WALLPAPER_SEED_COLOR] = imported.useWallpaperSeedColor
            prefs[Keys.ACCENT_COLOR_ARGB] = BaseAccentColor.normalizeOpaqueArgb(imported.accentColorArgb)
            prefs[Keys.CUSTOM_ACCENT_COLORS] = encodeCustomColors(
                imported.customAccentColors.map(BaseAccentColor::normalizeOpaqueArgb).distinct()
            )
            prefs[Keys.PALETTE_STYLE] = imported.paletteStyle.name
            prefs[Keys.APP_FONT] = imported.appFont.name
            prefs[Keys.USE_SYSTEM_FONT_SCALE] = imported.useSystemFontScale
            prefs[Keys.FONT_SCALE_PERCENT] = FontScaleRange.clamp(imported.fontScalePercent)
            prefs[Keys.BOTTOM_BAR_STYLE] = imported.bottomBarStyle.name
            prefs[Keys.LIQUID_GLASS_LEVEL] = imported.liquidGlassLevel.name
            prefs[Keys.SCREEN_ANIMATION_STYLE] = imported.screenAnimationStyle.name
            prefs[Keys.BOTTOM_BAR_ANIMATION_STYLE] = imported.bottomBarAnimationStyle.name
            prefs[Keys.ANIMATION_SPEED_PERCENT] = AnimationSpeedRange.clamp(imported.animationSpeedPercent)
            prefs[Keys.INCLUDE_PRE_RELEASES] = imported.includePreReleases
            prefs[Keys.PROGRESS_DEFENSE_DISPLAY_MODE] = imported.progressDefenseDisplayMode.name
            prefs[Keys.DISCIPLINE_PROGRESS_BAR_MODE] = imported.disciplineProgressBarMode.name
            prefs[Keys.WEEK_PARITY_ANCHOR] = if (imported.weekParityAnchor == WeekParity.LOWER) {
                WeekParity.LOWER.name
            } else {
                WeekParity.UPPER.name
            }
            prefs[Keys.WEEK_PARITY_ANCHOR_EPOCH_DAY] = imported.weekParityAnchorEpochDay
            prefs[Keys.CLASS_SCHEDULE_ENABLED] = imported.classScheduleEnabled
            prefs[Keys.CLASS_PAIR_TIMES] = PairTimeDefaults.encode(imported.classPairTimes)
            prefs[Keys.TEACHERS] = TeacherListCodec.encode(imported.teachers)
            prefs[Keys.DEFAULT_NOTIFY_HOUR] = imported.defaultNotifyHour.coerceIn(0, 23)
            prefs[Keys.DEFAULT_NOTIFY_MINUTE] = imported.defaultNotifyMinute.coerceIn(0, 59)
            prefs[Keys.REMIND_DAY_BEFORE_CLASS] = imported.remindDayBeforeClass
            prefs[Keys.REMIND_DAY_OF_CLASS] = imported.remindDayOfClass
            prefs[Keys.QUIET_HOURS_ENABLED] = imported.quietHoursEnabled
            prefs[Keys.QUIET_HOURS_START_HOUR] = imported.quietHoursStartHour.coerceIn(0, 23)
            prefs[Keys.QUIET_HOURS_START_MINUTE] = imported.quietHoursStartMinute.coerceIn(0, 59)
            prefs[Keys.QUIET_HOURS_END_HOUR] = imported.quietHoursEndHour.coerceIn(0, 23)
            prefs[Keys.QUIET_HOURS_END_MINUTE] = imported.quietHoursEndMinute.coerceIn(0, 59)
            prefs[Keys.QUIET_HOURS_BEHAVIOR] = imported.quietHoursBehavior.name
            prefs[Keys.QUIET_HOURS_OFFSET_MINUTES] = imported.quietHoursOffsetMinutes.coerceIn(0, 360)
        }
    }

    private fun decodeCustomColors(raw: String?): List<Long> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split(',')
            .mapNotNull { token -> token.trim().toLongOrNull(16) }
            .map(BaseAccentColor::normalizeOpaqueArgb)
            .distinct()
    }

    private fun encodeCustomColors(colors: List<Long>): String =
        colors.joinToString(",") { (it and 0x00FFFFFFL).toString(16).padStart(6, '0') }

    private inline fun <reified T : Enum<T>> enumOrDefault(raw: String?, default: T): T {
        if (raw.isNullOrBlank()) return default
        return enumValues<T>().firstOrNull { it.name.equals(raw.trim(), ignoreCase = true) } ?: default
    }
}
