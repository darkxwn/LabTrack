package com.darkxwn.labtrack.ui

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.darkxwn.labtrack.BuildConfig
import com.darkxwn.labtrack.LabTrackApp
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.data.repository.LabTrackRepository
import com.darkxwn.labtrack.data.settings.SettingsRepository
import com.darkxwn.labtrack.data.update.AppUpdateManager
import com.darkxwn.labtrack.domain.backup.ImportMode
import com.darkxwn.labtrack.domain.backup.ImportSummary
import com.darkxwn.labtrack.domain.logic.ProgressStats
import com.darkxwn.labtrack.domain.logic.WeekParityCalculator
import com.darkxwn.labtrack.domain.model.AppFont
import com.darkxwn.labtrack.domain.model.AppLanguage
import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.AppThemeMode
import com.darkxwn.labtrack.domain.model.BottomBarAnimationStyle
import com.darkxwn.labtrack.domain.model.BottomBarStyle
import com.darkxwn.labtrack.domain.model.CourseworkDisplayMode
import com.darkxwn.labtrack.domain.model.Discipline
import com.darkxwn.labtrack.domain.model.DisciplineProgressBarMode
import com.darkxwn.labtrack.domain.model.DisciplineWithWorks
import com.darkxwn.labtrack.domain.model.LiquidGlassLevel
import com.darkxwn.labtrack.domain.model.NewSemesterResetOptions
import com.darkxwn.labtrack.domain.model.NotificationTimeMode
import com.darkxwn.labtrack.domain.model.NotifyTime
import com.darkxwn.labtrack.domain.model.PairTimeSlot
import com.darkxwn.labtrack.domain.model.PaletteStyle
import com.darkxwn.labtrack.domain.model.ProgressDefenseDisplayMode
import com.darkxwn.labtrack.domain.model.QuietHoursBehavior
import com.darkxwn.labtrack.domain.model.ScreenAnimationStyle
import com.darkxwn.labtrack.domain.model.WeekParity
import com.darkxwn.labtrack.domain.model.WorkItem
import com.darkxwn.labtrack.domain.model.WorkStatus
import com.darkxwn.labtrack.domain.model.WorkType
import com.darkxwn.labtrack.domain.update.AppReleaseInfo
import com.darkxwn.labtrack.domain.update.AppVersion
import com.darkxwn.labtrack.domain.update.ReleaseSelector
import com.darkxwn.labtrack.notifications.AndroidAlarmScheduler
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.time.LocalDate

data class MainUiState(
    val isSettingsLoaded: Boolean = false,
    val settings: AppSettings = AppSettings(),
    val disciplines: List<DisciplineWithWorks> = emptyList(),
    val progressStats: ProgressStats = ProgressStats.EMPTY,
    val today: LocalDate = LocalDate.now()
)

data class UpdateUiState(
    val isChecking: Boolean = false,
    val hasCompletedCheck: Boolean = false,
    val availableReleases: List<AppReleaseInfo> = emptyList(),
    val selectedRelease: AppReleaseInfo? = null,
    val isBannerDismissed: Boolean = false,
    val checkError: String? = null,
    val isDownloading: Boolean = false,
    val bytesDownloaded: Long = 0L,
    val totalBytes: Long = 0L,
    val downloadError: String? = null,
    val downloadedTagName: String? = null,
    val downloadedApkPath: String? = null
)

sealed interface UiFeedbackEvent {
    data object ExportSuccess : UiFeedbackEvent
    data object ExportError : UiFeedbackEvent
    data class ImportSuccess(val summary: ImportSummary) : UiFeedbackEvent
    data object ImportError : UiFeedbackEvent
    data object NewSemesterResetSuccess : UiFeedbackEvent
}

class LabTrackViewModel(
    private val appContext: Context,
    private val repository: LabTrackRepository,
    private val settingsRepository: SettingsRepository,
    private val alarmScheduler: AndroidAlarmScheduler
) : ViewModel() {

    private val todayFlow = MutableStateFlow(LocalDate.now())
    private val isSettingsLoadedFlow = MutableStateFlow(false)

    private val _updateState = MutableStateFlow(UpdateUiState())
    val updateState: StateFlow<UpdateUiState> = _updateState.asStateFlow()

    private val _events = MutableSharedFlow<UiFeedbackEvent>(extraBufferCapacity = 8)
    val events = _events.asSharedFlow()

    private var hasAutoCheckedUpdates = false
    private var cachedReleases: List<AppReleaseInfo> = emptyList()

    val uiState: StateFlow<MainUiState> = combine(
        settingsRepository.settings,
        repository.disciplinesWithWorks,
        todayFlow
    ) { settings, disciplines, today ->
        isSettingsLoadedFlow.value = true
        MainUiState(
            isSettingsLoaded = true,
            settings = settings,
            disciplines = disciplines,
            progressStats = ProgressStats.fromDisciplines(disciplines),
            today = today
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = MainUiState()
    )

    fun refreshToday() {
        todayFlow.value = LocalDate.now()
    }

    fun canScheduleExactAlarms(): Boolean = alarmScheduler.canScheduleExactAlarms()

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            settingsRepository.setLanguage(language)
            val locales = if (language.tag == null) {
                LocaleListCompat.getEmptyLocaleList()
            } else {
                LocaleListCompat.forLanguageTags(language.tag)
            }
            AppCompatDelegate.setApplicationLocales(locales)
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { settingsRepository.setThemeMode(mode) }
    }

    fun setPureBlack(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setPureBlack(enabled) }
    }

    fun setUseDynamicColor(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setUseDynamicColor(enabled) }
    }

    fun selectAccentColor(argb: Long) {
        viewModelScope.launch { settingsRepository.selectAccentColor(argb) }
    }

    fun selectWallpaperSeedColor() {
        viewModelScope.launch { settingsRepository.selectWallpaperSeedColor() }
    }

    fun addCustomAccentColor(argb: Long) {
        viewModelScope.launch { settingsRepository.addCustomAccentColor(argb) }
    }

    fun removeCustomAccentColor(argb: Long) {
        viewModelScope.launch { settingsRepository.removeCustomAccentColor(argb) }
    }

    fun setPaletteStyle(style: PaletteStyle) {
        viewModelScope.launch { settingsRepository.setPaletteStyle(style) }
    }

    fun setAppFont(font: AppFont) {
        viewModelScope.launch { settingsRepository.setAppFont(font) }
    }

    fun setUseSystemFontScale(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setUseSystemFontScale(enabled) }
    }

    fun setFontScalePercent(percent: Int) {
        viewModelScope.launch { settingsRepository.setFontScalePercent(percent) }
    }

    fun setBottomBarStyle(style: BottomBarStyle) {
        viewModelScope.launch { settingsRepository.setBottomBarStyle(style) }
    }

    fun setLiquidGlassLevel(level: LiquidGlassLevel) {
        viewModelScope.launch { settingsRepository.setLiquidGlassLevel(level) }
    }

    fun setScreenAnimationStyle(style: ScreenAnimationStyle) {
        viewModelScope.launch { settingsRepository.setScreenAnimationStyle(style) }
    }

    fun setBottomBarAnimationStyle(style: BottomBarAnimationStyle) {
        viewModelScope.launch { settingsRepository.setBottomBarAnimationStyle(style) }
    }

    fun setAnimationSpeedPercent(percent: Int) {
        viewModelScope.launch { settingsRepository.setAnimationSpeedPercent(percent) }
    }

    fun setProgressDefenseDisplayMode(mode: ProgressDefenseDisplayMode) {
        viewModelScope.launch { settingsRepository.setProgressDefenseDisplayMode(mode) }
    }

    fun setDisciplineProgressBarMode(mode: DisciplineProgressBarMode) {
        viewModelScope.launch { settingsRepository.setDisciplineProgressBarMode(mode) }
    }

    fun setCourseworkDisplayMode(mode: CourseworkDisplayMode) {
        viewModelScope.launch { settingsRepository.setCourseworkDisplayMode(mode) }
    }

    fun setShowScheduleOnCard(show: Boolean) {
        viewModelScope.launch { settingsRepository.setShowScheduleOnCard(show) }
    }

    fun setCurrentWeekParity(parity: WeekParity) {
        viewModelScope.launch {
            val anchorMonday = WeekParityCalculator.mondayOf(LocalDate.now()).toEpochDay()
            settingsRepository.setCurrentWeekParity(anchorMonday, parity)
            repository.rescheduleAllAlarms()
        }
    }

    fun setClassScheduleEnabled(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setClassScheduleEnabled(enabled) }
    }

    fun updateClassPairTime(updatedSlot: PairTimeSlot) {
        viewModelScope.launch {
            val current = uiState.value.settings.classPairTimes
            val updated = current.map { slot ->
                if (slot.number == updatedSlot.number) updatedSlot else slot
            }
            settingsRepository.setClassPairTimes(updated)
        }
    }

    fun addTeacher(name: String) {
        viewModelScope.launch { settingsRepository.addTeacher(name) }
    }

    fun renameTeacher(oldName: String, newName: String) {
        viewModelScope.launch { repository.renameTeacherEverywhere(oldName, newName) }
    }

    fun removeTeacher(name: String) {
        viewModelScope.launch { settingsRepository.removeTeacher(name) }
    }

    fun performNewSemesterReset(options: NewSemesterResetOptions) {
        viewModelScope.launch {
            repository.performNewSemesterReset(options)
            _events.tryEmit(UiFeedbackEvent.NewSemesterResetSuccess)
        }
    }

    fun toggleCurrentWeekParity() {
        val s = uiState.value.settings
        val current = WeekParityCalculator.parityForDate(
            date = uiState.value.today,
            anchorEpochDay = s.weekParityAnchorEpochDay,
            anchorParity = s.weekParityAnchor
        )
        setCurrentWeekParity(current.toggled())
    }

    fun setDefaultNotifyTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setDefaultNotifyTime(hour, minute)
            repository.rescheduleAllAlarms()
        }
    }

    fun setRemindDayBeforeClass(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setRemindDayBeforeClass(enabled)
            repository.rescheduleAllAlarms()
        }
    }

    fun setRemindDayOfClass(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setRemindDayOfClass(enabled)
            repository.rescheduleAllAlarms()
        }
    }

    fun setNotifyDaysBefore(days: Int) {
        viewModelScope.launch {
            settingsRepository.setNotifyDaysBefore(days)
            repository.rescheduleAllAlarms()
        }
    }

    fun setBeforeDayNotifyTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setBeforeDayNotifyTime(hour, minute)
            repository.rescheduleAllAlarms()
        }
    }

    fun setRuleBeforeClassOffsetMinutes(minutes: Int) {
        viewModelScope.launch {
            settingsRepository.setRuleBeforeClassOffsetMinutes(minutes)
            repository.rescheduleAllAlarms()
        }
    }

    fun setRuleAfterClassOffsetMinutes(minutes: Int) {
        viewModelScope.launch {
            settingsRepository.setRuleAfterClassOffsetMinutes(minutes)
            repository.rescheduleAllAlarms()
        }
    }

    fun setNotificationTimeMode(mode: NotificationTimeMode) {
        viewModelScope.launch {
            settingsRepository.setNotificationTimeMode(mode)
            repository.rescheduleAllAlarms()
        }
    }

    fun setManualNotifyCount(count: Int) {
        viewModelScope.launch {
            settingsRepository.setManualNotifyCount(count)
            repository.rescheduleAllAlarms()
        }
    }

    fun setManualNotifyTime(index: Int, time: NotifyTime) {
        viewModelScope.launch {
            settingsRepository.setManualNotifyTime(index, time)
            repository.rescheduleAllAlarms()
        }
    }

    fun setRuleNotifyMorning(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setRuleNotifyMorning(enabled)
            repository.rescheduleAllAlarms()
        }
    }

    fun setRuleNotifyMorningTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setRuleNotifyMorningTime(hour, minute)
            repository.rescheduleAllAlarms()
        }
    }

    fun setRuleNotifyEvening(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setRuleNotifyEvening(enabled)
            repository.rescheduleAllAlarms()
        }
    }

    fun setRuleNotifyEveningTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            settingsRepository.setRuleNotifyEveningTime(hour, minute)
            repository.rescheduleAllAlarms()
        }
    }

    fun setRuleNotifyBeforeClass(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setRuleNotifyBeforeClass(enabled)
            repository.rescheduleAllAlarms()
        }
    }

    fun setRuleNotifyAfterClass(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setRuleNotifyAfterClass(enabled)
            repository.rescheduleAllAlarms()
        }
    }

    fun setQuietHoursEnabled(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setQuietHoursEnabled(enabled)
            repository.rescheduleAllAlarms()
        }
    }

    fun setQuietHoursRange(sh: Int, sm: Int, eh: Int, em: Int) {
        viewModelScope.launch {
            settingsRepository.setQuietHoursRange(sh, sm, eh, em)
            repository.rescheduleAllAlarms()
        }
    }

    fun setQuietHoursBehavior(behavior: QuietHoursBehavior) {
        viewModelScope.launch {
            settingsRepository.setQuietHoursBehavior(behavior)
            repository.rescheduleAllAlarms()
        }
    }

    fun setQuietHoursOffsetMinutes(minutes: Int) {
        viewModelScope.launch {
            settingsRepository.setQuietHoursOffsetMinutes(minutes)
            repository.rescheduleAllAlarms()
        }
    }

    fun rescheduleAlarms() {
        viewModelScope.launch { repository.rescheduleAllAlarms() }
    }

    suspend fun loadDiscipline(id: Long): Discipline? = repository.loadDiscipline(id)

    fun saveDiscipline(
        discipline: Discipline,
        initialWorks: List<WorkItem>? = null,
        onSaved: (Long) -> Unit = {}
    ) {
        viewModelScope.launch {
            val id = repository.saveDiscipline(discipline, initialWorks)
            onSaved(id)
        }
    }

    fun deleteDiscipline(disciplineId: Long, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteDiscipline(disciplineId)
            onDeleted()
        }
    }

    fun saveWorkItem(work: WorkItem) {
        viewModelScope.launch { repository.saveWorkItem(work) }
    }

    fun addWorkBatch(disciplineId: Long, type: WorkType, prefix: String, count: Int) {
        viewModelScope.launch { repository.addWorkBatch(disciplineId, type, prefix, count) }
    }

    fun setWorkStatus(workId: Long, status: WorkStatus) {
        viewModelScope.launch { repository.updateWorkStatus(workId, status) }
    }

    fun deleteWorkItem(workId: Long) {
        viewModelScope.launch { repository.deleteWorkItem(workId) }
    }

    suspend fun buildExportBackupJson(): String = repository.exportBackupJson()

    fun notifyExportSuccess() {
        _events.tryEmit(UiFeedbackEvent.ExportSuccess)
    }

    fun notifyExportError() {
        _events.tryEmit(UiFeedbackEvent.ExportError)
    }

    fun importBackupJson(rawJson: String, mode: ImportMode) {
        viewModelScope.launch {
            repository.importBackupJson(rawJson, mode)
                .onSuccess { summary -> _events.tryEmit(UiFeedbackEvent.ImportSuccess(summary)) }
                .onFailure { _events.tryEmit(UiFeedbackEvent.ImportError) }
        }
    }

    fun setIncludePreReleases(include: Boolean) {
        viewModelScope.launch {
            settingsRepository.setIncludePreReleases(include)
            applyReleaseFilter(include)
        }
    }

    fun checkForUpdatesIfNeeded() {
        if (hasAutoCheckedUpdates) return
        hasAutoCheckedUpdates = true
        checkForUpdates(manual = false)
    }

    fun checkForUpdates(manual: Boolean) {
        if (_updateState.value.isChecking || _updateState.value.isDownloading) return
        viewModelScope.launch {
            _updateState.update { it.copy(isChecking = true, checkError = null) }
            AppUpdateManager.fetchReleases()
                .onSuccess { releases ->
                    cachedReleases = releases
                    val includePre = settingsRepository.getCurrentSettings().includePreReleases
                    val currentVersion = AppVersion.parse(BuildConfig.VERSION_NAME)
                        ?: AppVersion(listOf(0, 1, 0), emptyList(), BuildConfig.VERSION_NAME)
                    val filtered = ReleaseSelector.filterNewerReleases(releases, currentVersion, includePre)
                    _updateState.update { state ->
                        val nextSelected = filtered.firstOrNull { it.tagName == state.selectedRelease?.tagName }
                            ?: filtered.firstOrNull()
                        state.copy(
                            isChecking = false,
                            hasCompletedCheck = true,
                            availableReleases = filtered,
                            selectedRelease = nextSelected,
                            isBannerDismissed = if (manual) false else state.isBannerDismissed,
                            checkError = null
                        )
                    }
                }
                .onFailure {
                    _updateState.update { state ->
                        state.copy(
                            isChecking = false,
                            hasCompletedCheck = true,
                            checkError = if (manual) appContext.getString(R.string.update_check_failed) else null
                        )
                    }
                }
        }
    }

    private fun applyReleaseFilter(includePre: Boolean) {
        val currentVersion = AppVersion.parse(BuildConfig.VERSION_NAME)
            ?: AppVersion(listOf(0, 1, 0), emptyList(), BuildConfig.VERSION_NAME)
        val filtered = ReleaseSelector.filterNewerReleases(cachedReleases, currentVersion, includePre)
        _updateState.update { state ->
            val nextSelected = filtered.firstOrNull { it.tagName == state.selectedRelease?.tagName }
                ?: filtered.firstOrNull()
            state.copy(
                availableReleases = filtered,
                selectedRelease = nextSelected,
                isBannerDismissed = false
            )
        }
    }

    fun selectUpdateRelease(tagName: String) {
        _updateState.update { state ->
            val found = state.availableReleases.firstOrNull { it.tagName == tagName }
                ?: return@update state
            state.copy(selectedRelease = found, downloadError = null)
        }
    }

    fun dismissUpdateBanner() {
        _updateState.update { it.copy(isBannerDismissed = true) }
    }

    fun downloadOrInstallUpdate(context: Context, onMessage: (String) -> Unit) {
        val state = _updateState.value
        val selected = state.selectedRelease ?: return
        if (state.isDownloading) return

        val existingPath = state.downloadedApkPath
        if (state.downloadedTagName == selected.tagName && !existingPath.isNullOrBlank()) {
            val file = File(existingPath)
            if (file.exists()) {
                if (!AppUpdateManager.canInstallPackages(context)) {
                    onMessage(context.getString(R.string.update_install_permission_hint))
                    AppUpdateManager.openInstallPermissionSettings(context)
                    return
                }
                AppUpdateManager.launchApkInstaller(context, file).onFailure {
                    onMessage(context.getString(R.string.update_install_open_error))
                }
                return
            }
        }

        viewModelScope.launch {
            _updateState.update {
                it.copy(isDownloading = true, bytesDownloaded = 0L, totalBytes = selected.apkAsset.sizeBytes, downloadError = null)
            }
            AppUpdateManager.downloadApk(
                context = context,
                release = selected,
                onProgress = { downloaded, total ->
                    _updateState.update { it.copy(bytesDownloaded = downloaded, totalBytes = total) }
                }
            ).onSuccess { file ->
                _updateState.update {
                    it.copy(
                        isDownloading = false,
                        downloadedTagName = selected.tagName,
                        downloadedApkPath = file.absolutePath,
                        downloadError = null
                    )
                }
                if (!AppUpdateManager.canInstallPackages(context)) {
                    onMessage(context.getString(R.string.update_install_permission_hint))
                    AppUpdateManager.openInstallPermissionSettings(context)
                } else {
                    AppUpdateManager.launchApkInstaller(context, file).onFailure {
                        onMessage(context.getString(R.string.update_install_open_error))
                    }
                }
            }.onFailure {
                _updateState.update {
                    it.copy(
                        isDownloading = false,
                        downloadError = context.getString(R.string.update_download_failed)
                    )
                }
            }
        }
    }

    class Factory(private val app: LabTrackApp) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            LabTrackViewModel(
                appContext = app.applicationContext,
                repository = app.container.repository,
                settingsRepository = app.container.settingsRepository,
                alarmScheduler = app.container.alarmScheduler
            ) as T
    }
}
