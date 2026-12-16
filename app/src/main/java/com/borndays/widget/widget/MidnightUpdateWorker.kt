package com.borndays.widget.widget

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.borndays.widget.data.WidgetStorage
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

class MidnightUpdateWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        BornDaysWidgetProvider.refreshAllWidgets(applicationContext)
        WidgetRefreshScheduler.scheduleAll(applicationContext)
        return Result.success()
    }

    companion object {
        private const val UNIQUE_WORK_NAME = "born_days_midnight_refresh"

        fun scheduleNextDaily(context: Context) {
            val now = ZonedDateTime.now()
            val (hour, minute) = WidgetStorage.getRefreshTime(context)
            val nextTarget = WidgetRefreshScheduler.computeNextTrigger(now, hour, minute, 10)

            val delayMs = Duration.between(now, nextTarget)
                .toMillis()
                .coerceAtLeast(TimeUnit.SECONDS.toMillis(15))

            val request = OneTimeWorkRequestBuilder<MidnightUpdateWorker>()
                .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context.applicationContext)
                .enqueueUniqueWork(UNIQUE_WORK_NAME, ExistingWorkPolicy.REPLACE, request)
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context.applicationContext)
                .cancelUniqueWork(UNIQUE_WORK_NAME)
        }
    }
}

/**
 * Lightweight 2-hour periodic safety net: only redraws widgets if the date has rolled over
 * since the last refresh (zero bitmap cost when already up to date).
 */
class PeriodicCatchupWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val todayStr = LocalDate.now().toString()
        val lastDate = WidgetStorage.getLastRefreshedDate(applicationContext)
        if (lastDate != todayStr) {
            BornDaysWidgetProvider.refreshAllWidgets(applicationContext)
        }
        // Keep alarms armed in case the OS cleared them overnight
        WidgetRefreshScheduler.scheduleAll(applicationContext)
        return Result.success()
    }

    companion object {
        private const val UNIQUE_PERIODIC_NAME = "born_days_periodic_catchup"

        fun ensureScheduled(context: Context) {
            val request = PeriodicWorkRequestBuilder<PeriodicCatchupWorker>(2, TimeUnit.HOURS)
                .build()
            WorkManager.getInstance(context.applicationContext)
                .enqueueUniquePeriodicWork(
                    UNIQUE_PERIODIC_NAME,
                    ExistingPeriodicWorkPolicy.KEEP,
                    request
                )
        }

        fun cancel(context: Context) {
            WorkManager.getInstance(context.applicationContext)
                .cancelUniqueWork(UNIQUE_PERIODIC_NAME)
        }
    }
}
