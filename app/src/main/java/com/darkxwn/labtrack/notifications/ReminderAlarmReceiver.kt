package com.darkxwn.labtrack.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.darkxwn.labtrack.LabTrackApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class ReminderAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val pendingResult = goAsync()
        val requestCode = intent.getIntExtra(AndroidAlarmScheduler.EXTRA_REQUEST_CODE, 1)
        val disciplineId = intent.getLongExtra(AndroidAlarmScheduler.EXTRA_DISCIPLINE_ID, -1L)
        val disciplineName = intent.getStringExtra(AndroidAlarmScheduler.EXTRA_DISCIPLINE_NAME).orEmpty()
        val daysBefore = intent.getIntExtra(AndroidAlarmScheduler.EXTRA_DAYS_BEFORE, 1)
        val readyCount = intent.getIntExtra(AndroidAlarmScheduler.EXTRA_READY_COUNT, 0)
        val notSubmittedCount = intent.getIntExtra(AndroidAlarmScheduler.EXTRA_NOT_SUBMITTED_COUNT, 0)

        CoroutineScope(Dispatchers.IO).launch {
            try {
                val app = context.applicationContext as LabTrackApp
                val live = app.container.repository.getAllDisciplinesWithWorks()
                    .firstOrNull { it.discipline.id == disciplineId }
                val actualReady = live?.readyCount ?: readyCount
                val actualNotSubmitted = live?.notSubmittedCount ?: notSubmittedCount
                val actualName = live?.discipline?.name ?: disciplineName
                if (actualName.isNotBlank() && (actualReady + actualNotSubmitted) > 0) {
                    NotificationHelper.showClassReminderNotification(
                        context = context,
                        notificationId = requestCode,
                        disciplineId = disciplineId,
                        disciplineName = actualName,
                        daysBefore = daysBefore,
                        readyCount = actualReady,
                        notSubmittedCount = actualNotSubmitted
                    )
                }
                app.container.repository.rescheduleAllAlarms()
            } finally {
                pendingResult.finish()
            }
        }
    }
}
