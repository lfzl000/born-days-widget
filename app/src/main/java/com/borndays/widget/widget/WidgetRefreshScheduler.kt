package com.borndays.widget.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import com.borndays.widget.data.WidgetStorage
import java.time.LocalTime
import java.time.ZonedDateTime

/**
 * Multi-layer daily widget refresh scheduler designed to survive Android Doze mode
 * and aggressive OEM background freezing:
 * 1. Primary: AlarmManager RTC_WAKEUP exact (or AllowWhileIdle) alarm at user's chosen time (default 00:00:03)
 * 2. Safety-net: AlarmManager AllowWhileIdle backup alarm (07:05 for midnight schedules, or +30 min for daytime schedules)
 * 3. Backup: WorkManager one-time scheduled work + 2-hour periodic catch-up work
 */
object WidgetRefreshScheduler {

    private const val REQ_MIDNIGHT_ALARM = 7001
    private const val REQ_MORNING_BACKUP_ALARM = 7002

    fun scheduleAll(context: Context) {
        val appCtx = context.applicationContext
        schedulePrimaryDailyAlarm(appCtx)
        scheduleBackupAlarm(appCtx)
        MidnightUpdateWorker.scheduleNextDaily(appCtx)
        PeriodicCatchupWorker.ensureScheduled(appCtx)
    }

    fun cancelAll(context: Context) {
        val appCtx = context.applicationContext
        val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager
        alarmManager?.cancel(buildAlarmPendingIntent(appCtx, BornDaysWidgetProvider.ACTION_MIDNIGHT_ALARM, REQ_MIDNIGHT_ALARM))
        alarmManager?.cancel(buildAlarmPendingIntent(appCtx, BornDaysWidgetProvider.ACTION_MORNING_BACKUP_ALARM, REQ_MORNING_BACKUP_ALARM))
        MidnightUpdateWorker.cancel(appCtx)
        PeriodicCatchupWorker.cancel(appCtx)
    }

    fun canScheduleExactAlarms(context: Context): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return true
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return false
        return alarmManager.canScheduleExactAlarms()
    }

    fun isIgnoringBatteryOptimizations(context: Context): Boolean {
        val pm = context.getSystemService(Context.POWER_SERVICE) as? PowerManager ?: return false
        return pm.isIgnoringBatteryOptimizations(context.packageName)
    }

    /**
     * Pure time math (unit-testable): finds the next occurrence of (hour, minute, second)
     * strictly after `now + 5 seconds`.
     */
    fun computeNextTrigger(
        now: ZonedDateTime,
        hour: Int,
        minute: Int,
        second: Int = 3
    ): ZonedDateTime {
        val safeHour = hour.coerceIn(0, 23)
        val safeMinute = minute.coerceIn(0, 59)
        val todayTarget = now.toLocalDate()
            .atTime(LocalTime.of(safeHour, safeMinute, second.coerceIn(0, 59)))
            .atZone(now.zone)
        return if (todayTarget.isAfter(now.plusSeconds(5))) {
            todayTarget
        } else {
            todayTarget.plusDays(1)
        }
    }

    fun describeNextTrigger(context: Context, now: ZonedDateTime = ZonedDateTime.now()): String {
        val (hour, minute) = WidgetStorage.getRefreshTime(context)
        val next = computeNextTrigger(now, hour, minute, 3)
        val dayPrefix = if (next.toLocalDate() == now.toLocalDate()) "今天" else "明天"
        return "$dayPrefix ${WidgetStorage.formatRefreshTime(hour, minute)}"
    }

    private fun schedulePrimaryDailyAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val (hour, minute) = WidgetStorage.getRefreshTime(context)
        val target = computeNextTrigger(ZonedDateTime.now(), hour, minute, 3)

        val triggerAtMs = target.toInstant().toEpochMilli()
        val pi = buildAlarmPendingIntent(context, BornDaysWidgetProvider.ACTION_MIDNIGHT_ALARM, REQ_MIDNIGHT_ALARM)

        alarmManager.cancel(pi)
        setDozeSafeAlarm(alarmManager, context, triggerAtMs, pi)
    }

    private fun scheduleBackupAlarm(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        val now = ZonedDateTime.now()
        val (hour, minute) = WidgetStorage.getRefreshTime(context)

        val target = if (hour < 6 || (hour == 6 && minute <= 30)) {
            // Night/midnight schedules get a 07:05 morning catch-up alarm
            computeNextTrigger(now, 7, 5, 0)
        } else {
            // Daytime schedules get a +30 minute safety-net backup
            val primary = computeNextTrigger(now, hour, minute, 0)
            primary.plusMinutes(30)
        }

        val triggerAtMs = target.toInstant().toEpochMilli()
        val pi = buildAlarmPendingIntent(context, BornDaysWidgetProvider.ACTION_MORNING_BACKUP_ALARM, REQ_MORNING_BACKUP_ALARM)

        alarmManager.cancel(pi)
        setDozeSafeAlarm(alarmManager, context, triggerAtMs, pi)
    }

    private fun setDozeSafeAlarm(
        alarmManager: AlarmManager,
        context: Context,
        triggerAtMs: Long,
        pendingIntent: PendingIntent
    ) {
        runCatching {
            if (canScheduleExactAlarms(context)) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            } else {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            }
        }.onFailure {
            runCatching {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAtMs, pendingIntent)
            }
        }
    }

    private fun buildAlarmPendingIntent(
        context: Context,
        action: String,
        requestCode: Int
    ): PendingIntent {
        val intent = Intent(context, BornDaysWidgetProvider::class.java).apply {
            this.action = action
        }
        return PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }
}
