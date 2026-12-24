package com.darkxwn.labtrack.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.darkxwn.labtrack.data.settings.SettingsRepository
import com.darkxwn.labtrack.domain.logic.LabTrackReminderPlanner
import com.darkxwn.labtrack.domain.logic.ScheduledClassNotification
import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.DisciplineWithWorks

class AndroidAlarmScheduler(
    private val context: Context,
    private val settingsRepository: SettingsRepository
) {
    private val alarmManager: AlarmManager? =
        context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager

    fun canScheduleExactAlarms(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarmManager?.canScheduleExactAlarms() == true
        } else {
            true
        }

    suspend fun rescheduleAll(
        items: List<DisciplineWithWorks>,
        settings: AppSettings
    ) {
        val manager = alarmManager ?: return
        val previousCodes = settingsRepository.getScheduledAlarmCodes()
        previousCodes.forEach { code -> cancelByRequestCode(manager, code) }

        val planned = LabTrackReminderPlanner.planNotifications(
            items = items,
            nowMillis = System.currentTimeMillis(),
            settings = settings
        )
        val newCodes = mutableSetOf<Int>()
        val exactAllowed = canScheduleExactAlarms()

        planned.forEach { notification ->
            val pendingIntent = buildPendingIntent(notification)
            runCatching {
                if (exactAllowed) {
                    manager.setExactAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        notification.triggerAtMillis,
                        pendingIntent
                    )
                } else {
                    manager.setAndAllowWhileIdle(
                        AlarmManager.RTC_WAKEUP,
                        notification.triggerAtMillis,
                        pendingIntent
                    )
                }
                newCodes += notification.requestCode
            }
        }

        settingsRepository.setScheduledAlarmCodes(newCodes)
    }

    private fun cancelByRequestCode(manager: AlarmManager, requestCode: Int) {
        val intent = Intent(context, ReminderAlarmReceiver::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        if (pending != null) {
            manager.cancel(pending)
            pending.cancel()
        }
    }

    private fun buildPendingIntent(n: ScheduledClassNotification): PendingIntent {
        val intent = Intent(context, ReminderAlarmReceiver::class.java).apply {
            putExtra(EXTRA_REQUEST_CODE, n.requestCode)
            putExtra(EXTRA_DISCIPLINE_ID, n.disciplineId)
            putExtra(EXTRA_DISCIPLINE_NAME, n.disciplineName)
            putExtra(EXTRA_DAYS_BEFORE, n.daysBefore)
            putExtra(EXTRA_PENDING_COUNT, n.pendingCount)
            putExtra(EXTRA_READY_COUNT, n.readyCount)
            putExtra(EXTRA_NOT_SUBMITTED_COUNT, n.notSubmittedCount)
        }
        return PendingIntent.getBroadcast(
            context,
            n.requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val EXTRA_REQUEST_CODE = "extra_request_code"
        const val EXTRA_DISCIPLINE_ID = "extra_discipline_id"
        const val EXTRA_DISCIPLINE_NAME = "extra_discipline_name"
        const val EXTRA_DAYS_BEFORE = "extra_days_before"
        const val EXTRA_PENDING_COUNT = "extra_pending_count"
        const val EXTRA_READY_COUNT = "extra_ready_count"
        const val EXTRA_NOT_SUBMITTED_COUNT = "extra_not_submitted_count"
    }
}
