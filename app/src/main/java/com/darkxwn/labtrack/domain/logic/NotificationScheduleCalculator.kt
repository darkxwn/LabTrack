package com.darkxwn.labtrack.domain.logic

import com.darkxwn.labtrack.domain.model.AppSettings
import com.darkxwn.labtrack.domain.model.QuietHoursBehavior
import java.time.LocalDateTime
import java.time.LocalTime

object NotificationScheduleCalculator {

    fun previewAdjustedTime(
        quietHoursStartHour: Int,
        quietHoursStartMinute: Int,
        quietHoursEndHour: Int,
        quietHoursEndMinute: Int,
        behavior: QuietHoursBehavior,
        offsetMinutes: Int
    ): LocalTime {
        val safeOffset = offsetMinutes.coerceIn(0, 360).toLong()
        return when (behavior) {
            QuietHoursBehavior.BEFORE -> {
                LocalTime.of(
                    quietHoursStartHour.coerceIn(0, 23),
                    quietHoursStartMinute.coerceIn(0, 59)
                ).minusMinutes(safeOffset)
            }
            QuietHoursBehavior.AFTER -> {
                LocalTime.of(
                    quietHoursEndHour.coerceIn(0, 23),
                    quietHoursEndMinute.coerceIn(0, 59)
                ).plusMinutes(safeOffset)
            }
        }
    }

    fun adjustForQuietHours(
        dateTime: LocalDateTime,
        settings: AppSettings
    ): LocalDateTime {
        if (!settings.quietHoursEnabled) return dateTime

        val start = LocalTime.of(
            settings.quietHoursStartHour.coerceIn(0, 23),
            settings.quietHoursStartMinute.coerceIn(0, 59)
        )
        val end = LocalTime.of(
            settings.quietHoursEndHour.coerceIn(0, 23),
            settings.quietHoursEndMinute.coerceIn(0, 59)
        )
        if (start == end) return dateTime

        val time = dateTime.toLocalTime()
        val crossesMidnight = start.isAfter(end)
        val inQuietHours = if (crossesMidnight) {
            !time.isBefore(start) || time.isBefore(end)
        } else {
            !time.isBefore(start) && time.isBefore(end)
        }
        if (!inQuietHours) return dateTime

        val safeOffset = settings.quietHoursOffsetMinutes.coerceIn(0, 360).toLong()
        return when (settings.quietHoursBehavior) {
            QuietHoursBehavior.BEFORE -> {
                val startDate = if (crossesMidnight && time.isBefore(end)) {
                    dateTime.toLocalDate().minusDays(1)
                } else {
                    dateTime.toLocalDate()
                }
                LocalDateTime.of(startDate, start).minusMinutes(safeOffset)
            }
            QuietHoursBehavior.AFTER -> {
                val endDate = if (crossesMidnight && !time.isBefore(start)) {
                    dateTime.toLocalDate().plusDays(1)
                } else {
                    dateTime.toLocalDate()
                }
                LocalDateTime.of(endDate, end).plusMinutes(safeOffset)
            }
        }
    }
}
