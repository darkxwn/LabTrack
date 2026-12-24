package com.darkxwn.labtrack.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.darkxwn.labtrack.MainActivity
import com.darkxwn.labtrack.R

object NotificationHelper {

    const val CHANNEL_ID = "labtrack_class_reminders"

    fun hasNotificationPermission(context: Context): Boolean {
        val managerEnabled = NotificationManagerCompat.from(context).areNotificationsEnabled()
        if (!managerEnabled) return false
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                context.getString(R.string.notification_channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = context.getString(R.string.notification_channel_desc)
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
            manager?.createNotificationChannel(channel)
        }
    }

    fun showClassReminderNotification(
        context: Context,
        notificationId: Int,
        disciplineId: Long,
        disciplineName: String,
        daysBefore: Int,
        readyCount: Int,
        notSubmittedCount: Int
    ) {
        if (!hasNotificationPermission(context)) return
        ensureChannel(context)

        val title = when {
            daysBefore <= 0 -> context.getString(R.string.notification_title_today, disciplineName)
            daysBefore == 1 -> context.getString(R.string.notification_title_tomorrow, disciplineName)
            else -> context.getString(R.string.notification_title_in_days, disciplineName, daysBefore)
        }

        val body = buildString {
            val parts = mutableListOf<String>()
            if (notSubmittedCount > 0) {
                parts += context.getString(R.string.notification_body_not_submitted, notSubmittedCount)
            }
            if (readyCount > 0) {
                parts += context.getString(R.string.notification_body_ready, readyCount)
            }
            append(parts.joinToString(" • "))
        }

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_OPEN_DISCIPLINE_ID, disciplineId)
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationId, notification)
        }
    }

    fun showSampleNotification(context: Context): Boolean {
        if (!hasNotificationPermission(context)) return false
        ensureChannel(context)

        val title = context.getString(
            R.string.notification_title_tomorrow,
            context.getString(R.string.interface_preview_sample_subject)
        )
        val body = listOf(
            context.getString(R.string.notification_body_not_submitted, 2),
            context.getString(R.string.notification_body_ready, 1)
        ).joinToString(" • ")

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val contentIntent = PendingIntent.getActivity(
            context,
            SAMPLE_NOTIFICATION_ID,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .setContentIntent(contentIntent)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(SAMPLE_NOTIFICATION_ID, notification)
        }
        return true
    }

    const val EXTRA_OPEN_DISCIPLINE_ID = "extra_open_discipline_id"
    private const val SAMPLE_NOTIFICATION_ID = 900_001
}
