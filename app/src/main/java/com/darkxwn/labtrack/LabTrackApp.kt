package com.darkxwn.labtrack

import android.app.Application
import android.content.Context
import com.darkxwn.labtrack.data.local.LabTrackDatabase
import com.darkxwn.labtrack.data.repository.LabTrackRepository
import com.darkxwn.labtrack.data.settings.SettingsRepository
import com.darkxwn.labtrack.notifications.AndroidAlarmScheduler
import com.darkxwn.labtrack.notifications.NotificationHelper

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: LabTrackDatabase by lazy {
        LabTrackDatabase.getInstance(appContext)
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(appContext)
    }

    val alarmScheduler: AndroidAlarmScheduler by lazy {
        AndroidAlarmScheduler(appContext, settingsRepository)
    }

    val repository: LabTrackRepository by lazy {
        LabTrackRepository(
            database = database,
            settingsRepository = settingsRepository,
            alarmScheduler = alarmScheduler
        )
    }
}

class LabTrackApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        NotificationHelper.ensureChannel(this)
    }
}
