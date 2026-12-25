package com.darkxwn.labtrack.ui

import android.Manifest
import android.content.Intent
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.changedToUpIgnoreConsumed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.darkxwn.labtrack.R
import com.darkxwn.labtrack.domain.model.AnimationSpeedRange
import com.darkxwn.labtrack.domain.model.BottomBarAnimationStyle
import com.darkxwn.labtrack.domain.model.BottomBarStyle
import com.darkxwn.labtrack.domain.model.LiquidGlassLevel
import com.darkxwn.labtrack.domain.model.ScreenAnimationStyle
import com.darkxwn.labtrack.notifications.NotificationHelper
import com.darkxwn.labtrack.ui.components.LiquidGlassContainer
import com.darkxwn.labtrack.ui.components.LocalHazeState
import com.darkxwn.labtrack.ui.screens.AboutScreen
import com.darkxwn.labtrack.ui.screens.DisciplineDetailScreen
import com.darkxwn.labtrack.ui.screens.DisciplineEditScreen
import com.darkxwn.labtrack.ui.screens.DisciplinesScreen
import com.darkxwn.labtrack.ui.screens.DisclaimerScreen
import com.darkxwn.labtrack.ui.screens.HomeScreen
import com.darkxwn.labtrack.ui.screens.InterfaceSettingsScreen
import com.darkxwn.labtrack.ui.screens.NotificationRulesScreen
import com.darkxwn.labtrack.ui.screens.ScheduleSettingsScreen
import com.darkxwn.labtrack.ui.screens.SettingsScreen
import com.darkxwn.labtrack.ui.screens.TeachersSettingsScreen
import com.darkxwn.labtrack.ui.screens.ThemeSettingsScreen
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import dev.chrisbanes.haze.rememberHazeState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.time.LocalDate
import kotlin.math.abs
import kotlin.math.roundToInt

private sealed class TopTab(
    val route: String,
    val labelRes: Int,
    val icon: ImageVector
) {
    data object Home : TopTab("home", R.string.nav_home, Icons.Rounded.Home)
    data object Disciplines : TopTab("disciplines", R.string.nav_disciplines, Icons.Rounded.MenuBook)
    data object Settings : TopTab("settings", R.string.nav_settings, Icons.Rounded.Settings)
}

private object DetailRoute {
    const val ARG_ID = "disciplineId"
    const val PATTERN = "discipline/{$ARG_ID}"
    fun create(disciplineId: Long): String = "discipline/$disciplineId"
}

private object EditorRoute {
    const val ARG_ID = "disciplineId"
    const val PATTERN = "editor/{$ARG_ID}"
    fun create(disciplineId: Long = -1L): String = "editor/$disciplineId"
}

private object SettingsRoutes {
    const val THEME = "settings/theme"
    const val INTERFACE = "settings/interface"
    const val SCHEDULE = "settings/schedule"
    const val TEACHERS = "settings/teachers"
    const val NOTIFICATION_RULES = "settings/notification_rules"
    const val DISCLAIMER = "settings/disclaimer"
    const val ABOUT = "settings/about"
}

@Composable
fun LabTrackAppScreen(
    viewModel: LabTrackViewModel,
    hasNotificationPermission: Boolean,
    canScheduleExactAlarms: Boolean,
    openDisciplineId: Long?,
    onOpenDisciplineConsumed: () -> Unit,
    onPermissionResult: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val updateState by viewModel.updateState.collectAsStateWithLifecycle()
    val settings = uiState.settings

    LaunchedEffect(uiState.isSettingsLoaded) {
        if (uiState.isSettingsLoaded) {
            viewModel.checkForUpdatesIfNeeded()
        }
    }

    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val hazeState = rememberHazeState()

    LaunchedEffect(openDisciplineId, uiState.isSettingsLoaded) {
        if (uiState.isSettingsLoaded && openDisciplineId != null && openDisciplineId > 0L) {
            navController.navigate(DetailRoute.create(openDisciplineId)) {
                launchSingleTop = true
            }
            onOpenDisciplineConsumed()
        }
    }

    var pendingImportJson by remember { mutableStateOf<String?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) {
        onPermissionResult()
        viewModel.rescheduleAlarms()
    }

    val exportBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                val json = viewModel.buildExportBackupJson()
                withContext(Dispatchers.IO) {
                    context.contentResolver.openOutputStream(uri)?.use { stream ->
                        stream.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open output stream")
                }
            }.onSuccess {
                viewModel.notifyExportSuccess()
            }.onFailure {
                viewModel.notifyExportError()
            }
        }
    }

    val importBackupLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            runCatching {
                withContext(Dispatchers.IO) {
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        stream.readBytes().toString(Charsets.UTF_8)
                    } ?: error("Cannot open input stream")
                }
            }.onSuccess { rawJson ->
                pendingImportJson = rawJson
            }.onFailure {
                snackbarHostState.showSnackbar(context.getString(R.string.snackbar_import_error))
            }
        }
    }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            val message = when (event) {
                UiFeedbackEvent.ExportSuccess -> context.getString(R.string.snackbar_export_success)
                UiFeedbackEvent.ExportError -> context.getString(R.string.snackbar_export_error)
                is UiFeedbackEvent.ImportSuccess -> context.getString(
                    R.string.snackbar_import_success,
                    event.summary.importedDisciplinesCount,
                    event.summary.importedWorksCount
                )
                UiFeedbackEvent.ImportError -> context.getString(R.string.snackbar_import_error)
                UiFeedbackEvent.NewSemesterResetSuccess -> context.getString(R.string.snackbar_new_semester_reset_success)
            }
            snackbarHostState.showSnackbar(message)
        }
    }

    val requestNotifications: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            val intent = Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
            }
            context.startActivity(intent)
        }
    }

    val openExactAlarmSettings: () -> Unit = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM).apply {
                data = Uri.parse("package:${context.packageName}")
            }
            context.startActivity(intent)
        }
    }

    val tabs = remember { listOf(TopTab.Home, TopTab.Disciplines, TopTab.Settings) }
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val showBottomBar = tabs.any { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }

    val isFloatingBottomBar = settings.bottomBarStyle == BottomBarStyle.FLOATING
    val bottomBarGlassLevel = if (isFloatingBottomBar) settings.liquidGlassLevel else LiquidGlassLevel.NONE
    val systemAnimationsDisabled = rememberSystemAnimationsDisabled()
    val effectiveScreenAnimStyle = if (systemAnimationsDisabled) ScreenAnimationStyle.NONE else settings.screenAnimationStyle
    val effectiveBottomBarAnimStyle = if (systemAnimationsDisabled) BottomBarAnimationStyle.NONE else settings.bottomBarAnimationStyle
    val navBottomInset = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    val floatingClearance = if (isFloatingBottomBar) 84.dp + navBottomInset else 0.dp

    val navigateToTab: (TopTab) -> Unit = { tab ->
        navController.navigate(tab.route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    CompositionLocalProvider(LocalHazeState provides hazeState) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .hazeSource(state = hazeState)
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        val animSpeed = AnimationSpeedRange.factor(settings.animationSpeedPercent)
                        NavHost(
                            navController = navController,
                            startDestination = TopTab.Home.route,
                            modifier = Modifier.fillMaxSize(),
                            enterTransition = { buildEnterTransition(effectiveScreenAnimStyle, animSpeed) },
                            exitTransition = { buildExitTransition(effectiveScreenAnimStyle, animSpeed) },
                            popEnterTransition = { buildPopEnterTransition(effectiveScreenAnimStyle, animSpeed) },
                            popExitTransition = { buildPopExitTransition(effectiveScreenAnimStyle, animSpeed) }
                        ) {
                            composable(TopTab.Home.route) {
                                HomeScreen(
                                    uiState = uiState,
                                    hasNotificationPermission = hasNotificationPermission,
                                    availableUpdate = updateState.selectedRelease?.takeIf { !updateState.isBannerDismissed },
                                    onRequestNotificationPermission = requestNotifications,
                                    onOpenUpdateClick = { navController.navigate(SettingsRoutes.ABOUT) },
                                    onDismissUpdateBanner = { viewModel.dismissUpdateBanner() },
                                    onToggleWeekParity = { viewModel.toggleCurrentWeekParity() },
                                    onDisciplineClick = { id -> navController.navigate(DetailRoute.create(id)) },
                                    bottomBarClearance = floatingClearance
                                )
                            }

                            composable(TopTab.Disciplines.route) {
                                DisciplinesScreen(
                                    uiState = uiState,
                                    onAddClick = { navController.navigate(EditorRoute.create(-1L)) },
                                    onDisciplineClick = { id -> navController.navigate(DetailRoute.create(id)) },
                                    bottomBarClearance = floatingClearance
                                )
                            }

                            composable(TopTab.Settings.route) {
                                SettingsScreen(
                                    settings = settings,
                                    hasNotificationPermission = hasNotificationPermission,
                                    canScheduleExactAlarms = canScheduleExactAlarms,
                                    pendingImportJson = pendingImportJson,
                                    onLanguageChange = { viewModel.setLanguage(it) },
                                    onOpenThemeSettings = { navController.navigate(SettingsRoutes.THEME) },
                                    onOpenInterfaceSettings = { navController.navigate(SettingsRoutes.INTERFACE) },
                                    onOpenScheduleSettings = { navController.navigate(SettingsRoutes.SCHEDULE) },
                                    onOpenTeachersSettings = { navController.navigate(SettingsRoutes.TEACHERS) },
                                    onRequestNotificationPermission = requestNotifications,
                                    onOpenExactAlarmSettings = openExactAlarmSettings,
                                    onOpenNotificationRules = { navController.navigate(SettingsRoutes.NOTIFICATION_RULES) },
                                    onExportClick = {
                                        val fileName = "labtrack-backup-${LocalDate.now()}.json"
                                        exportBackupLauncher.launch(fileName)
                                    },
                                    onImportClick = {
                                        importBackupLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                                    },
                                    onConfirmImport = { mode ->
                                        val json = pendingImportJson
                                        pendingImportJson = null
                                        if (json != null) {
                                            viewModel.importBackupJson(json, mode)
                                        }
                                    },
                                    onDismissImportDialog = { pendingImportJson = null },
                                    onNewSemesterReset = { options -> viewModel.performNewSemesterReset(options) },
                                    onOpenDisclaimer = { navController.navigate(SettingsRoutes.DISCLAIMER) },
                                    onOpenAbout = { navController.navigate(SettingsRoutes.ABOUT) },
                                    bottomBarClearance = floatingClearance
                                )
                            }

                            composable(SettingsRoutes.THEME) {
                                ThemeSettingsScreen(
                                    settings = settings,
                                    onThemeModeChange = { viewModel.setThemeMode(it) },
                                    onPureBlackChange = { viewModel.setPureBlack(it) },
                                    onUseDynamicColorChange = { viewModel.setUseDynamicColor(it) },
                                    onSelectWallpaperSeedColor = { viewModel.selectWallpaperSeedColor() },
                                    onSelectAccentColor = { viewModel.selectAccentColor(it) },
                                    onAddCustomAccentColor = { viewModel.addCustomAccentColor(it) },
                                    onRemoveCustomAccentColor = { viewModel.removeCustomAccentColor(it) },
                                    onPaletteStyleChange = { viewModel.setPaletteStyle(it) },
                                    onAppFontChange = { viewModel.setAppFont(it) },
                                    onUseSystemFontScaleChange = { viewModel.setUseSystemFontScale(it) },
                                    onFontScalePercentChange = { viewModel.setFontScalePercent(it) },
                                    onBottomBarStyleChange = { viewModel.setBottomBarStyle(it) },
                                    onLiquidGlassLevelChange = { viewModel.setLiquidGlassLevel(it) },
                                    onScreenAnimationStyleChange = { viewModel.setScreenAnimationStyle(it) },
                                    onBottomBarAnimationStyleChange = { viewModel.setBottomBarAnimationStyle(it) },
                                    onAnimationSpeedPercentChange = { viewModel.setAnimationSpeedPercent(it) },
                                    systemAnimationsDisabled = systemAnimationsDisabled,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }

                            composable(SettingsRoutes.INTERFACE) {
                                val sampleDiscipline = uiState.disciplines.firstOrNull { !it.isAllDone }
                                    ?: uiState.disciplines.firstOrNull()
                                InterfaceSettingsScreen(
                                    settings = settings,
                                    stats = uiState.progressStats,
                                    disciplineCount = uiState.disciplines.size,
                                    sampleDiscipline = sampleDiscipline,
                                    onProgressDefenseModeChange = { viewModel.setProgressDefenseDisplayMode(it) },
                                    onDisciplineProgressBarModeChange = { viewModel.setDisciplineProgressBarMode(it) },
                                    onCourseworkDisplayModeChange = { viewModel.setCourseworkDisplayMode(it) },
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }

                            composable(SettingsRoutes.SCHEDULE) {
                                ScheduleSettingsScreen(
                                    settings = settings,
                                    today = uiState.today,
                                    onCurrentWeekParityChange = { viewModel.setCurrentWeekParity(it) },
                                    onClassScheduleEnabledChange = { viewModel.setClassScheduleEnabled(it) },
                                    onUpdateClassPairTime = { viewModel.updateClassPairTime(it) },
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }

                            composable(SettingsRoutes.TEACHERS) {
                                TeachersSettingsScreen(
                                    teachers = settings.teachers,
                                    disciplines = uiState.disciplines,
                                    liquidGlassLevel = settings.liquidGlassLevel,
                                    onAddTeacher = { viewModel.addTeacher(it) },
                                    onRenameTeacher = { oldName, newName -> viewModel.renameTeacher(oldName, newName) },
                                    onRemoveTeacher = { viewModel.removeTeacher(it) },
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }

                            composable(SettingsRoutes.NOTIFICATION_RULES) {
                                NotificationRulesScreen(
                                    settings = settings,
                                    onNotifyDaysBeforeChange = { viewModel.setNotifyDaysBefore(it) },
                                    onBeforeDayNotifyTimeChange = { h, m -> viewModel.setBeforeDayNotifyTime(h, m) },
                                    onNotificationTimeModeChange = { viewModel.setNotificationTimeMode(it) },
                                    onManualNotifyCountChange = { viewModel.setManualNotifyCount(it) },
                                    onManualNotifyTimeChange = { idx, time -> viewModel.setManualNotifyTime(idx, time) },
                                    onRuleNotifyMorningChange = { viewModel.setRuleNotifyMorning(it) },
                                    onRuleNotifyMorningTimeChange = { h, m -> viewModel.setRuleNotifyMorningTime(h, m) },
                                    onRuleNotifyEveningChange = { viewModel.setRuleNotifyEvening(it) },
                                    onRuleNotifyEveningTimeChange = { h, m -> viewModel.setRuleNotifyEveningTime(h, m) },
                                    onRuleNotifyBeforeClassChange = { viewModel.setRuleNotifyBeforeClass(it) },
                                    onRuleBeforeClassOffsetMinutesChange = { viewModel.setRuleBeforeClassOffsetMinutes(it) },
                                    onRuleNotifyAfterClassChange = { viewModel.setRuleNotifyAfterClass(it) },
                                    onRuleAfterClassOffsetMinutesChange = { viewModel.setRuleAfterClassOffsetMinutes(it) },
                                    onQuietHoursEnabledChange = { viewModel.setQuietHoursEnabled(it) },
                                    onQuietHoursRangeChange = { sh, sm, eh, em -> viewModel.setQuietHoursRange(sh, sm, eh, em) },
                                    onQuietHoursBehaviorChange = { viewModel.setQuietHoursBehavior(it) },
                                    onQuietHoursOffsetMinutesChange = { viewModel.setQuietHoursOffsetMinutes(it) },
                                    onTestNotificationClick = {
                                        val sent = NotificationHelper.showSampleNotification(context)
                                        if (!sent) {
                                            requestNotifications()
                                            scope.launch {
                                                snackbarHostState.showSnackbar(
                                                    context.getString(R.string.notification_test_permission_hint)
                                                )
                                            }
                                        }
                                    },
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }

                            composable(SettingsRoutes.DISCLAIMER) {
                                DisclaimerScreen(
                                    liquidGlassLevel = settings.liquidGlassLevel,
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }

                            composable(SettingsRoutes.ABOUT) {
                                AboutScreen(
                                    liquidGlassLevel = settings.liquidGlassLevel,
                                    updateState = updateState,
                                    includePreReleases = settings.includePreReleases,
                                    onIncludePreReleasesChange = { viewModel.setIncludePreReleases(it) },
                                    onCheckUpdates = { viewModel.checkForUpdates(manual = true) },
                                    onSelectUpdateRelease = { viewModel.selectUpdateRelease(it) },
                                    onDownloadOrInstallUpdate = {
                                        viewModel.downloadOrInstallUpdate(context) { message ->
                                            scope.launch { snackbarHostState.showSnackbar(message) }
                                        }
                                    },
                                    onNavigateBack = { navController.popBackStack() },
                                    onShowMessage = { message ->
                                        scope.launch { snackbarHostState.showSnackbar(message) }
                                    }
                                )
                            }

                            composable(
                                route = DetailRoute.PATTERN,
                                arguments = listOf(navArgument(DetailRoute.ARG_ID) { type = NavType.LongType })
                            ) { entry ->
                                val disciplineId = entry.arguments?.getLong(DetailRoute.ARG_ID) ?: -1L
                                val liveItem = uiState.disciplines.firstOrNull { it.discipline.id == disciplineId }
                                DisciplineDetailScreen(
                                    item = liveItem,
                                    language = settings.language,
                                    liquidGlassLevel = settings.liquidGlassLevel,
                                    progressBarMode = settings.disciplineProgressBarMode,
                                    classScheduleEnabled = settings.classScheduleEnabled,
                                    classPairTimes = settings.classPairTimes,
                                    savedTeachers = settings.teachers,
                                    onEditClick = { navController.navigate(EditorRoute.create(disciplineId)) },
                                    onUpdateDisciplineMeta = { updated -> viewModel.saveDiscipline(updated, null) },
                                    onWorkStatusChange = { workId, status -> viewModel.setWorkStatus(workId, status) },
                                    onSaveWork = { work -> viewModel.saveWorkItem(work) },
                                    onAddWorkBatch = { type, prefix, count ->
                                        viewModel.addWorkBatch(disciplineId, type, prefix, count)
                                    },
                                    onDeleteWork = { workId -> viewModel.deleteWorkItem(workId) },
                                    onDeleteDiscipline = {
                                        viewModel.deleteDiscipline(disciplineId) {
                                            navController.popBackStack()
                                        }
                                    },
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }

                            composable(
                                route = EditorRoute.PATTERN,
                                arguments = listOf(navArgument(EditorRoute.ARG_ID) { type = NavType.LongType })
                            ) { entry ->
                                val disciplineId = entry.arguments?.getLong(EditorRoute.ARG_ID) ?: -1L
                                val liveItem = uiState.disciplines.firstOrNull { it.discipline.id == disciplineId }
                                DisciplineEditScreen(
                                    disciplineId = disciplineId,
                                    liveItem = liveItem,
                                    language = settings.language,
                                    liquidGlassLevel = settings.liquidGlassLevel,
                                    classScheduleEnabled = settings.classScheduleEnabled,
                                    classPairTimes = settings.classPairTimes,
                                    savedTeachers = settings.teachers,
                                    loadDiscipline = { id -> viewModel.loadDiscipline(id) },
                                    onSave = { discipline, initialWorks ->
                                        viewModel.saveDiscipline(discipline, initialWorks) {
                                            navController.popBackStack()
                                        }
                                    },
                                    onAddWorkBatch = { type, prefix, count ->
                                        viewModel.addWorkBatch(disciplineId, type, prefix, count)
                                    },
                                    onSaveWork = { work -> viewModel.saveWorkItem(work) },
                                    onDeleteWork = { workId -> viewModel.deleteWorkItem(workId) },
                                    onDelete = { id ->
                                        viewModel.deleteDiscipline(id) {
                                            val popped = navController.popBackStack(DetailRoute.PATTERN, inclusive = true)
                                            if (!popped) navController.popBackStack()
                                        }
                                    },
                                    onNavigateBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .let { mod ->
                                if (showBottomBar && isFloatingBottomBar) {
                                    mod.padding(bottom = floatingClearance)
                                } else if (!showBottomBar) {
                                    mod.navigationBarsPadding().padding(bottom = 8.dp)
                                } else {
                                    mod.padding(bottom = 8.dp)
                                }
                            }
                    )
                }

                val animSpeed = AnimationSpeedRange.factor(settings.animationSpeedPercent)
                AnimatedVisibility(
                    visible = showBottomBar && !isFloatingBottomBar,
                    enter = bottomBarEnterTransition(effectiveBottomBarAnimStyle, animSpeed),
                    exit = bottomBarExitTransition(effectiveBottomBarAnimStyle, animSpeed)
                ) {
                    PinnedNavigationBar(
                        tabs = tabs,
                        currentDestination = currentDestination,
                        animationStyle = effectiveBottomBarAnimStyle,
                        speedFactor = animSpeed,
                        onSelectTab = navigateToTab
                    )
                }
            }

            val floatingAnimSpeed = AnimationSpeedRange.factor(settings.animationSpeedPercent)
            AnimatedVisibility(
                visible = showBottomBar && isFloatingBottomBar,
                enter = bottomBarEnterTransition(effectiveBottomBarAnimStyle, floatingAnimSpeed),
                exit = bottomBarExitTransition(effectiveBottomBarAnimStyle, floatingAnimSpeed),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp)
            ) {
                FloatingLiquidBottomBar(
                    tabs = tabs,
                    currentDestination = currentDestination,
                    liquidGlassLevel = bottomBarGlassLevel,
                    animationStyle = effectiveBottomBarAnimStyle,
                    speedFactor = floatingAnimSpeed,
                    hazeState = hazeState,
                    onSelectTab = navigateToTab
                )
            }
        }
    }
}

@Composable
private fun rememberSystemAnimationsDisabled(): Boolean {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    fun readDisabled(): Boolean = runCatching {
        Settings.Global.getFloat(
            context.contentResolver,
            Settings.Global.ANIMATOR_DURATION_SCALE,
            1f
        ) <= 0f
    }.getOrDefault(false)

    var disabled by remember(context) { mutableStateOf(readDisabled()) }

    DisposableEffect(context, lifecycleOwner) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                disabled = readDisabled()
            }
        }
        val uri = Settings.Global.getUriFor(Settings.Global.ANIMATOR_DURATION_SCALE)
        if (uri != null) {
            runCatching { context.contentResolver.registerContentObserver(uri, false, observer) }
        }
        val lifecycleObserver = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                disabled = readDisabled()
            }
        }
        lifecycleOwner.lifecycle.addObserver(lifecycleObserver)
        onDispose {
            runCatching { context.contentResolver.unregisterContentObserver(observer) }
            lifecycleOwner.lifecycle.removeObserver(lifecycleObserver)
        }
    }

    return disabled
}

private fun scaledDuration(baseMs: Int, speedFactor: Float): Int =
    (baseMs / speedFactor.coerceAtLeast(0.5f)).roundToInt().coerceAtLeast(1)

private fun scaledStiffness(baseStiffness: Float, speedFactor: Float): Float {
    val safe = speedFactor.coerceAtLeast(0.5f)
    return baseStiffness * safe * safe
}

private fun topTabIndexFor(route: String?): Int? = when (route) {
    TopTab.Home.route -> 0
    TopTab.Disciplines.route -> 1
    TopTab.Settings.route -> 2
    else -> null
}

private fun isEditorRoute(route: String?): Boolean = route?.startsWith("editor/") == true

private fun AnimatedContentTransitionScope<NavBackStackEntry>.buildEnterTransition(
    style: ScreenAnimationStyle,
    speedFactor: Float
): EnterTransition {
    val fromIdx = topTabIndexFor(initialState.destination.route)
    val toIdx = topTabIndexFor(targetState.destination.route)
    val isTabSwitch = fromIdx != null && toIdx != null
    val isEditor = isEditorRoute(targetState.destination.route)

    return when (style) {
        ScreenAnimationStyle.NONE -> EnterTransition.None
        ScreenAnimationStyle.FADE -> fadeIn(
            animationSpec = tween(scaledDuration(220, speedFactor), easing = FastOutSlowInEasing)
        ) + scaleIn(
            initialScale = 0.965f,
            animationSpec = tween(scaledDuration(220, speedFactor), easing = FastOutSlowInEasing)
        )
        ScreenAnimationStyle.SLIDE -> when {
            isTabSwitch -> {
                val dir = if (toIdx!! >= fromIdx!!) 1 else -1
                slideInHorizontally(
                    animationSpec = tween(scaledDuration(250, speedFactor), easing = FastOutSlowInEasing),
                    initialOffsetX = { dir * (it / 7) }
                ) + fadeIn(tween(scaledDuration(210, speedFactor), easing = FastOutSlowInEasing))
            }
            isEditor -> slideInVertically(
                animationSpec = tween(scaledDuration(290, speedFactor), easing = FastOutSlowInEasing),
                initialOffsetY = { it / 2 }
            ) + fadeIn(tween(scaledDuration(210, speedFactor)))
            else -> slideInHorizontally(
                animationSpec = tween(scaledDuration(280, speedFactor), easing = FastOutSlowInEasing),
                initialOffsetX = { it }
            ) + fadeIn(tween(scaledDuration(160, speedFactor)))
        }
        ScreenAnimationStyle.SPRING -> when {
            isTabSwitch -> {
                val dir = if (toIdx!! >= fromIdx!!) 1 else -1
                slideInHorizontally(
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = scaledStiffness(360f, speedFactor)),
                    initialOffsetX = { dir * (it / 4) }
                ) + scaleIn(
                    initialScale = 0.94f,
                    animationSpec = spring(dampingRatio = 0.72f, stiffness = scaledStiffness(360f, speedFactor))
                ) + fadeIn(tween(scaledDuration(180, speedFactor)))
            }
            isEditor -> slideInVertically(
                animationSpec = spring(dampingRatio = 0.72f, stiffness = scaledStiffness(340f, speedFactor)),
                initialOffsetY = { (it * 0.65f).roundToInt() }
            ) + scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(dampingRatio = 0.74f, stiffness = scaledStiffness(340f, speedFactor))
            ) + fadeIn(tween(scaledDuration(180, speedFactor)))
            else -> slideInHorizontally(
                animationSpec = spring(dampingRatio = 0.74f, stiffness = scaledStiffness(360f, speedFactor)),
                initialOffsetX = { it }
            ) + scaleIn(
                initialScale = 0.97f,
                animationSpec = spring(dampingRatio = 0.74f, stiffness = scaledStiffness(360f, speedFactor))
            ) + fadeIn(tween(scaledDuration(150, speedFactor)))
        }
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.buildExitTransition(
    style: ScreenAnimationStyle,
    speedFactor: Float
): ExitTransition {
    val fromIdx = topTabIndexFor(initialState.destination.route)
    val toIdx = topTabIndexFor(targetState.destination.route)
    val isTabSwitch = fromIdx != null && toIdx != null
    val isToEditor = isEditorRoute(targetState.destination.route)

    return when (style) {
        ScreenAnimationStyle.NONE -> ExitTransition.None
        ScreenAnimationStyle.FADE -> fadeOut(
            animationSpec = tween(scaledDuration(130, speedFactor), easing = FastOutLinearInEasing)
        ) + scaleOut(
            targetScale = 0.985f,
            animationSpec = tween(scaledDuration(130, speedFactor), easing = FastOutLinearInEasing)
        )
        ScreenAnimationStyle.SLIDE -> when {
            isTabSwitch -> {
                val dir = if (toIdx!! >= fromIdx!!) 1 else -1
                slideOutHorizontally(
                    animationSpec = tween(scaledDuration(220, speedFactor), easing = FastOutSlowInEasing),
                    targetOffsetX = { -dir * (it / 10) }
                ) + fadeOut(tween(scaledDuration(170, speedFactor), easing = FastOutLinearInEasing))
            }
            isToEditor -> scaleOut(
                targetScale = 0.96f,
                animationSpec = tween(scaledDuration(260, speedFactor), easing = FastOutSlowInEasing)
            ) + fadeOut(targetAlpha = 0.84f, animationSpec = tween(scaledDuration(220, speedFactor)))
            else -> slideOutHorizontally(
                animationSpec = tween(scaledDuration(280, speedFactor), easing = FastOutSlowInEasing),
                targetOffsetX = { -(it / 4) }
            ) + fadeOut(targetAlpha = 0.78f, animationSpec = tween(scaledDuration(240, speedFactor)))
        }
        ScreenAnimationStyle.SPRING -> when {
            isTabSwitch -> {
                val dir = if (toIdx!! >= fromIdx!!) 1 else -1
                slideOutHorizontally(
                    animationSpec = spring(dampingRatio = 0.85f, stiffness = scaledStiffness(420f, speedFactor)),
                    targetOffsetX = { -dir * (it / 6) }
                ) + scaleOut(targetScale = 0.95f, animationSpec = tween(scaledDuration(180, speedFactor))) +
                    fadeOut(tween(scaledDuration(150, speedFactor)))
            }
            isToEditor -> scaleOut(
                targetScale = 0.93f,
                animationSpec = spring(dampingRatio = 0.82f, stiffness = scaledStiffness(360f, speedFactor))
            ) + fadeOut(targetAlpha = 0.75f, animationSpec = tween(scaledDuration(200, speedFactor)))
            else -> slideOutHorizontally(
                animationSpec = spring(dampingRatio = 0.85f, stiffness = scaledStiffness(380f, speedFactor)),
                targetOffsetX = { -(it / 3) }
            ) + scaleOut(targetScale = 0.94f, animationSpec = tween(scaledDuration(220, speedFactor))) +
                fadeOut(targetAlpha = 0.72f, animationSpec = tween(scaledDuration(220, speedFactor)))
        }
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.buildPopEnterTransition(
    style: ScreenAnimationStyle,
    speedFactor: Float
): EnterTransition {
    val fromIdx = topTabIndexFor(initialState.destination.route)
    val toIdx = topTabIndexFor(targetState.destination.route)
    val isTabSwitch = fromIdx != null && toIdx != null
    val isFromEditor = isEditorRoute(initialState.destination.route)

    return when (style) {
        ScreenAnimationStyle.NONE -> EnterTransition.None
        ScreenAnimationStyle.FADE -> fadeIn(
            tween(scaledDuration(220, speedFactor), easing = FastOutSlowInEasing)
        ) + scaleIn(
            initialScale = 0.965f,
            animationSpec = tween(scaledDuration(220, speedFactor), easing = FastOutSlowInEasing)
        )
        ScreenAnimationStyle.SLIDE -> when {
            isTabSwitch -> buildEnterTransition(style, speedFactor)
            isFromEditor -> scaleIn(
                initialScale = 0.96f,
                animationSpec = tween(scaledDuration(260, speedFactor), easing = FastOutSlowInEasing)
            ) +
                fadeIn(initialAlpha = 0.84f, animationSpec = tween(scaledDuration(200, speedFactor)))
            else -> slideInHorizontally(
                tween(scaledDuration(260, speedFactor), easing = FastOutSlowInEasing),
                initialOffsetX = { -(it / 4) }
            ) + fadeIn(initialAlpha = 0.78f, animationSpec = tween(scaledDuration(220, speedFactor)))
        }
        ScreenAnimationStyle.SPRING -> when {
            isTabSwitch -> buildEnterTransition(style, speedFactor)
            isFromEditor -> scaleIn(
                initialScale = 0.93f,
                animationSpec = spring(0.78f, scaledStiffness(360f, speedFactor))
            ) +
                fadeIn(initialAlpha = 0.75f, animationSpec = tween(scaledDuration(200, speedFactor)))
            else -> slideInHorizontally(
                spring(0.78f, scaledStiffness(360f, speedFactor)),
                initialOffsetX = { -(it / 3) }
            ) + scaleIn(
                initialScale = 0.94f,
                animationSpec = spring(0.78f, scaledStiffness(360f, speedFactor))
            ) +
                fadeIn(initialAlpha = 0.72f, animationSpec = tween(scaledDuration(200, speedFactor)))
        }
    }
}

private fun AnimatedContentTransitionScope<NavBackStackEntry>.buildPopExitTransition(
    style: ScreenAnimationStyle,
    speedFactor: Float
): ExitTransition {
    val fromIdx = topTabIndexFor(initialState.destination.route)
    val toIdx = topTabIndexFor(targetState.destination.route)
    val isTabSwitch = fromIdx != null && toIdx != null
    val isFromEditor = isEditorRoute(initialState.destination.route)

    return when (style) {
        ScreenAnimationStyle.NONE -> ExitTransition.None
        ScreenAnimationStyle.FADE -> fadeOut(tween(scaledDuration(130, speedFactor), easing = FastOutLinearInEasing)) +
            scaleOut(
                targetScale = 0.985f,
                animationSpec = tween(scaledDuration(130, speedFactor), easing = FastOutLinearInEasing)
            )
        ScreenAnimationStyle.SLIDE -> when {
            isTabSwitch -> buildExitTransition(style, speedFactor)
            isFromEditor -> slideOutVertically(
                tween(scaledDuration(240, speedFactor), easing = FastOutLinearInEasing),
                targetOffsetY = { it / 2 }
            ) + fadeOut(tween(scaledDuration(180, speedFactor)))
            else -> slideOutHorizontally(
                tween(scaledDuration(260, speedFactor), easing = FastOutSlowInEasing),
                targetOffsetX = { it }
            ) + fadeOut(tween(scaledDuration(160, speedFactor)))
        }
        ScreenAnimationStyle.SPRING -> when {
            isTabSwitch -> buildExitTransition(style, speedFactor)
            isFromEditor -> slideOutVertically(
                tween(scaledDuration(240, speedFactor), easing = FastOutLinearInEasing),
                targetOffsetY = { (it * 0.65f).roundToInt() }
            ) + fadeOut(tween(scaledDuration(180, speedFactor)))
            else -> slideOutHorizontally(
                spring(0.86f, scaledStiffness(420f, speedFactor)),
                targetOffsetX = { it }
            ) + fadeOut(tween(scaledDuration(160, speedFactor)))
        }
    }
}

private fun bottomBarEnterTransition(style: BottomBarAnimationStyle, speedFactor: Float): EnterTransition =
    when (style) {
        BottomBarAnimationStyle.NONE -> EnterTransition.None
        BottomBarAnimationStyle.FADE -> fadeIn(tween(scaledDuration(200, speedFactor)))
        BottomBarAnimationStyle.SLIDE -> slideInVertically(
            tween(scaledDuration(220, speedFactor), easing = FastOutSlowInEasing),
            initialOffsetY = { it }
        ) + fadeIn(tween(scaledDuration(180, speedFactor)))
        BottomBarAnimationStyle.SPRING -> slideInVertically(
            spring(0.70f, scaledStiffness(360f, speedFactor)),
            initialOffsetY = { it }
        ) + scaleIn(
            initialScale = 0.92f,
            animationSpec = spring(0.70f, scaledStiffness(360f, speedFactor))
        ) +
            fadeIn(tween(scaledDuration(180, speedFactor)))
    }

private fun bottomBarExitTransition(style: BottomBarAnimationStyle, speedFactor: Float): ExitTransition =
    when (style) {
        BottomBarAnimationStyle.NONE -> ExitTransition.None
        BottomBarAnimationStyle.FADE -> fadeOut(tween(scaledDuration(160, speedFactor)))
        BottomBarAnimationStyle.SLIDE -> slideOutVertically(
            tween(scaledDuration(180, speedFactor), easing = FastOutLinearInEasing),
            targetOffsetY = { it }
        ) + fadeOut(tween(scaledDuration(140, speedFactor)))
        BottomBarAnimationStyle.SPRING -> slideOutVertically(
            tween(scaledDuration(180, speedFactor), easing = FastOutLinearInEasing),
            targetOffsetY = { it }
        ) + scaleOut(
            targetScale = 0.92f,
            animationSpec = tween(scaledDuration(160, speedFactor))
        ) +
            fadeOut(tween(scaledDuration(140, speedFactor)))
    }

@Composable
private fun PinnedNavigationBar(
    tabs: List<TopTab>,
    currentDestination: NavDestination?,
    animationStyle: BottomBarAnimationStyle,
    speedFactor: Float,
    onSelectTab: (TopTab) -> Unit
) {
    Surface(color = MaterialTheme.colorScheme.surfaceContainer, tonalElevation = 0.dp) {
        InteractiveBottomBarContent(
            tabs = tabs,
            currentDestination = currentDestination,
            animationStyle = animationStyle,
            speedFactor = speedFactor,
            activeIndicatorAlpha = 1f,
            isLiquidGlass = false,
            indicatorShape = RoundedCornerShape(18.dp),
            horizontalPadding = 12.dp,
            verticalPadding = 8.dp,
            itemGap = 6.dp,
            onSelectTab = onSelectTab,
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        )
    }
}

@Composable
private fun FloatingLiquidBottomBar(
    tabs: List<TopTab>,
    currentDestination: NavDestination?,
    liquidGlassLevel: LiquidGlassLevel,
    animationStyle: BottomBarAnimationStyle,
    speedFactor: Float,
    hazeState: HazeState,
    onSelectTab: (TopTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val pillShape = RoundedCornerShape(28.dp)
    val activeIndicatorAlpha = when (liquidGlassLevel) {
        LiquidGlassLevel.NONE -> 1f
        LiquidGlassLevel.STANDARD -> 0.50f
        LiquidGlassLevel.MAXIMUM -> 0.20f
    }

    LiquidGlassContainer(
        liquidGlassLevel = liquidGlassLevel,
        shape = pillShape,
        cornerRadiusDp = 28.dp,
        hazeState = hazeState,
        solidColor = MaterialTheme.colorScheme.surfaceContainer,
        refractionDp = 12.dp,
        dispersionDp = 2.2.dp,
        modifier = modifier
            .widthIn(max = 420.dp)
            .fillMaxWidth()
    ) {
        InteractiveBottomBarContent(
            tabs = tabs,
            currentDestination = currentDestination,
            animationStyle = animationStyle,
            speedFactor = speedFactor,
            activeIndicatorAlpha = activeIndicatorAlpha,
            isLiquidGlass = liquidGlassLevel != LiquidGlassLevel.NONE,
            indicatorShape = RoundedCornerShape(22.dp),
            horizontalPadding = 8.dp,
            verticalPadding = 6.dp,
            itemGap = 4.dp,
            onSelectTab = onSelectTab,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun InteractiveBottomBarContent(
    tabs: List<TopTab>,
    currentDestination: NavDestination?,
    animationStyle: BottomBarAnimationStyle,
    speedFactor: Float,
    activeIndicatorAlpha: Float,
    isLiquidGlass: Boolean,
    indicatorShape: RoundedCornerShape,
    horizontalPadding: Dp,
    verticalPadding: Dp,
    itemGap: Dp,
    onSelectTab: (TopTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedIndex = tabs.indexOfFirst { tab ->
        currentDestination?.hierarchy?.any { it.route == tab.route } == true
    }.coerceAtLeast(0)

    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current

    var isScrubbing by remember { mutableStateOf(false) }
    var scrubHoveredIndex by remember { mutableStateOf<Int?>(null) }
    var scrubOffsetPx by remember { mutableFloatStateOf(0f) }

    val visualSelectedIndex = if (isScrubbing && scrubHoveredIndex != null) scrubHoveredIndex!! else selectedIndex
    val currentTabs by rememberUpdatedState(tabs)
    val currentOnSelectTab by rememberUpdatedState(onSelectTab)
    val currentHaptic by rememberUpdatedState(haptic)

    val effectiveIndicatorAlpha by animateFloatAsState(
        targetValue = if (isScrubbing && isLiquidGlass) {
            (activeIndicatorAlpha + 0.14f).coerceAtMost(0.95f)
        } else {
            activeIndicatorAlpha
        },
        animationSpec = if (animationStyle == BottomBarAnimationStyle.NONE) tween(0) else tween(scaledDuration(160, speedFactor)),
        label = "bottomBarIndicatorAlpha"
    )
    val indicatorColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = effectiveIndicatorAlpha)
    val targetPillScale = when {
        animationStyle == BottomBarAnimationStyle.NONE -> 1f
        !isScrubbing -> 1f
        animationStyle == BottomBarAnimationStyle.SPRING -> 1.09f
        animationStyle == BottomBarAnimationStyle.SLIDE -> 1.06f
        else -> 1.03f
    }
    val pillScale by animateFloatAsState(
        targetValue = targetPillScale,
        animationSpec = when (animationStyle) {
            BottomBarAnimationStyle.NONE -> tween(0)
            BottomBarAnimationStyle.SPRING -> spring(0.56f, scaledStiffness(380f, speedFactor))
            else -> spring(0.78f, scaledStiffness(460f, speedFactor))
        },
        label = "bottomBarPillScale"
    )

    BoxWithConstraints(
        modifier = modifier.padding(horizontal = horizontalPadding, vertical = verticalPadding)
    ) {
        val gapPx = with(density) { itemGap.toPx() }
        val widthPx = constraints.maxWidth.toFloat()
        val count = tabs.size.coerceAtLeast(1)
        val slotWidthPx = ((widthPx - gapPx * (count - 1)) / count).coerceAtLeast(1f)
        val stepPx = slotWidthPx + gapPx
        val maxOffsetPx = ((count - 1) * stepPx).coerceAtLeast(0f)
        val slotWidthDp = with(density) { slotWidthPx.toDp() }

        val currentStepPx by rememberUpdatedState(stepPx)
        val currentSlotWidthPx by rememberUpdatedState(slotWidthPx)
        val currentMaxOffsetPx by rememberUpdatedState(maxOffsetPx)

        val rawTargetOffsetPx = if (isScrubbing) scrubOffsetPx.coerceIn(0f, maxOffsetPx) else (selectedIndex * stepPx).coerceIn(0f, maxOffsetPx)
        val animatedOffsetPx by animateFloatAsState(
            targetValue = rawTargetOffsetPx,
            animationSpec = when {
                isScrubbing -> spring(1f, 2400f)
                animationStyle == BottomBarAnimationStyle.NONE -> tween(0)
                animationStyle == BottomBarAnimationStyle.SPRING -> spring(0.58f, scaledStiffness(360f, speedFactor))
                else -> spring(0.85f, scaledStiffness(420f, speedFactor))
            },
            label = "bottomBarPillOffset"
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(Unit) {
                    val touchSlop = viewConfiguration.touchSlop
                    val longPressTimeout = viewConfiguration.longPressTimeoutMillis

                    fun indexForX(x: Float): Int =
                        (x / currentStepPx.coerceAtLeast(1f)).toInt().coerceIn(0, currentTabs.lastIndex)

                    fun offsetForFingerX(x: Float): Float =
                        (x - currentSlotWidthPx / 2f).coerceIn(0f, currentMaxOffsetPx)

                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val startX = down.position.x
                        var currentX = startX
                        var hovered = indexForX(startX)
                        var scrubbing = false
                        var completed = false

                        try {
                            val preScrubResult = withTimeoutOrNull(longPressTimeout) {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    val change = event.changes.firstOrNull { it.id == down.id }
                                        ?: return@withTimeoutOrNull "cancelled"
                                    if (!change.pressed) {
                                        if (change.changedToUpIgnoreConsumed()) {
                                            change.consume()
                                            return@withTimeoutOrNull "tap"
                                        }
                                        return@withTimeoutOrNull "cancelled"
                                    }
                                    currentX = change.position.x
                                    if (abs(currentX - startX) > touchSlop) {
                                        change.consume()
                                        return@withTimeoutOrNull "drag"
                                    }
                                }
                            }

                            when (preScrubResult) {
                                "tap" -> {
                                    currentOnSelectTab(currentTabs[hovered])
                                    completed = true
                                }
                                "cancelled" -> completed = true
                                "drag", null -> {
                                    scrubbing = true
                                    hovered = indexForX(currentX)
                                    isScrubbing = true
                                    scrubHoveredIndex = hovered
                                    scrubOffsetPx = offsetForFingerX(currentX)
                                    currentHaptic.performHapticFeedback(
                                        if (preScrubResult == null) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove
                                    )
                                }
                            }

                            if (!completed && scrubbing) {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Main)
                                    val change = event.changes.firstOrNull { it.id == down.id } ?: break
                                    if (!change.pressed) {
                                        if (change.changedToUpIgnoreConsumed()) {
                                            change.consume()
                                            currentOnSelectTab(currentTabs[hovered])
                                        }
                                        break
                                    }
                                    change.consume()
                                    currentX = change.position.x
                                    scrubOffsetPx = offsetForFingerX(currentX)
                                    val nextIdx = indexForX(currentX)
                                    if (nextIdx != hovered) {
                                        hovered = nextIdx
                                        scrubHoveredIndex = nextIdx
                                        currentHaptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                    }
                                }
                            }
                        } finally {
                            isScrubbing = false
                            scrubHoveredIndex = null
                        }
                    }
                }
        ) {
            if (animationStyle != BottomBarAnimationStyle.FADE) {
                Box(modifier = Modifier.matchParentSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(slotWidthDp)
                            .offset { IntOffset(animatedOffsetPx.roundToInt(), 0) }
                            .graphicsLayer {
                                scaleX = pillScale
                                scaleY = pillScale
                            }
                            .clip(indicatorShape)
                            .background(indicatorColor)
                            .then(
                                if (isScrubbing && isLiquidGlass) {
                                    Modifier.border(
                                        width = 1.dp,
                                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.28f),
                                        shape = indicatorShape
                                    )
                                } else {
                                    Modifier
                                }
                            )
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(itemGap),
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEachIndexed { index, tab ->
                    val isSelected = index == visualSelectedIndex
                    val isCommittedSelected = index == selectedIndex
                    val tabLabel = stringResource(tab.labelRes)

                    val fadeBgAlpha by animateFloatAsState(
                        targetValue = if (animationStyle == BottomBarAnimationStyle.FADE && isSelected) effectiveIndicatorAlpha else 0f,
                        animationSpec = tween(scaledDuration(200, speedFactor)),
                        label = "bottomBarTabFade_$index"
                    )
                    val targetTint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                    val contentTint by animateColorAsState(
                        targetValue = targetTint,
                        animationSpec = if (animationStyle == BottomBarAnimationStyle.NONE) tween(0) else tween(scaledDuration(200, speedFactor)),
                        label = "bottomBarTabTint_$index"
                    )
                    val targetIconScale = when {
                        !isSelected -> 1f
                        animationStyle == BottomBarAnimationStyle.NONE || animationStyle == BottomBarAnimationStyle.FADE -> 1f
                        animationStyle == BottomBarAnimationStyle.SPRING -> if (isScrubbing) 1.22f else 1.14f
                        else -> if (isScrubbing) 1.12f else 1.07f
                    }
                    val iconScale by animateFloatAsState(
                        targetValue = targetIconScale,
                        animationSpec = when (animationStyle) {
                            BottomBarAnimationStyle.SPRING -> spring(0.50f, scaledStiffness(340f, speedFactor))
                            BottomBarAnimationStyle.SLIDE -> spring(0.78f, scaledStiffness(440f, speedFactor))
                            else -> tween(0)
                        },
                        label = "bottomBarIconScale_$index"
                    )

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(indicatorShape)
                            .background(
                                if (animationStyle == BottomBarAnimationStyle.FADE) {
                                    MaterialTheme.colorScheme.primaryContainer.copy(alpha = fadeBgAlpha)
                                } else {
                                    Color.Transparent
                                }
                            )
                            .semantics {
                                role = Role.Tab
                                selected = isCommittedSelected
                                onClick {
                                    onSelectTab(tab)
                                    true
                                }
                            }
                            .padding(horizontal = 4.dp, vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = tab.icon,
                                contentDescription = tabLabel,
                                tint = contentTint,
                                modifier = Modifier
                                    .size(22.dp)
                                    .graphicsLayer {
                                        scaleX = iconScale
                                        scaleY = iconScale
                                    }
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = tabLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = contentTint,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}
