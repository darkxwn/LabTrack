package com.darkxwn.labtrack

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.darkxwn.labtrack.notifications.NotificationHelper
import com.darkxwn.labtrack.ui.LabTrackAppScreen
import com.darkxwn.labtrack.ui.LabTrackViewModel
import com.darkxwn.labtrack.ui.theme.LabTrackTheme
import com.darkxwn.labtrack.ui.theme.isLabTrackDarkTheme

class MainActivity : AppCompatActivity() {

    private val viewModel: LabTrackViewModel by viewModels {
        LabTrackViewModel.Factory(application as LabTrackApp)
    }

    private var hasNotificationPermission by mutableStateOf(true)
    private var canScheduleExactAlarms by mutableStateOf(true)
    private var pendingOpenDisciplineId by mutableStateOf<Long?>(null)

    private val dateTimeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            viewModel.refreshToday()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        refreshSystemStates()
        extractDisciplineIntent(intent)

        setContent {
            val uiState by viewModel.uiState.collectAsStateWithLifecycle()
            val settings = uiState.settings
            val useDark = isLabTrackDarkTheme(settings.themeMode)

            DisposableEffect(useDark) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { useDark },
                    navigationBarStyle = SystemBarStyle.auto(
                        android.graphics.Color.TRANSPARENT,
                        android.graphics.Color.TRANSPARENT
                    ) { useDark }
                )
                onDispose {}
            }

            LabTrackTheme(
                themeMode = settings.themeMode,
                pureBlack = settings.pureBlack,
                useDynamicColor = settings.useDynamicColor,
                useWallpaperSeedColor = settings.useWallpaperSeedColor,
                accentColorArgb = settings.accentColorArgb,
                paletteStyle = settings.paletteStyle,
                appFont = settings.appFont,
                useSystemFontScale = settings.useSystemFontScale,
                fontScalePercent = settings.fontScalePercent
            ) {
                if (!uiState.isSettingsLoaded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    )
                } else {
                    LabTrackAppScreen(
                        viewModel = viewModel,
                        hasNotificationPermission = hasNotificationPermission,
                        canScheduleExactAlarms = canScheduleExactAlarms,
                        openDisciplineId = pendingOpenDisciplineId,
                        onOpenDisciplineConsumed = { pendingOpenDisciplineId = null },
                        onPermissionResult = { refreshSystemStates() }
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        extractDisciplineIntent(intent)
    }

    override fun onStart() {
        super.onStart()
        val filter = IntentFilter().apply {
            addAction(Intent.ACTION_DATE_CHANGED)
            addAction(Intent.ACTION_TIME_CHANGED)
            addAction(Intent.ACTION_TIMEZONE_CHANGED)
        }
        ContextCompat.registerReceiver(
            this,
            dateTimeReceiver,
            filter,
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        viewModel.refreshToday()
    }

    override fun onResume() {
        super.onResume()
        viewModel.refreshToday()
        refreshSystemStates()
    }

    override fun onStop() {
        runCatching { unregisterReceiver(dateTimeReceiver) }
        super.onStop()
    }

    private fun extractDisciplineIntent(intent: Intent?) {
        val id = intent?.getLongExtra(NotificationHelper.EXTRA_OPEN_DISCIPLINE_ID, -1L) ?: -1L
        if (id > 0L) {
            pendingOpenDisciplineId = id
            intent?.removeExtra(NotificationHelper.EXTRA_OPEN_DISCIPLINE_ID)
        }
    }

    private fun refreshSystemStates() {
        hasNotificationPermission = NotificationHelper.hasNotificationPermission(this)
        canScheduleExactAlarms = viewModel.canScheduleExactAlarms()
    }
}
