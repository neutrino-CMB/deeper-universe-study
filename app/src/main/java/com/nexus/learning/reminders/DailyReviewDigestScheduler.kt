package com.nexus.learning.reminders

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.Calendar
import java.util.concurrent.TimeUnit

/** Keeps one daily digest scheduled for 08:00 in the device's local time zone. */
class DailyReviewDigestScheduler(context: Context) {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun scheduleDaily() {
        val initialDelay = nextRunDelayMillis(System.currentTimeMillis(), DEFAULT_HOUR)
        val request = PeriodicWorkRequestBuilder<DailyReviewDigestWorker>(24, TimeUnit.HOURS)
            .setInitialDelay(initialDelay, TimeUnit.MILLISECONDS)
            .build()
        workManager.enqueueUniquePeriodicWork(
            UNIQUE_WORK_NAME,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    companion object {
        const val UNIQUE_WORK_NAME = "daily-review-digest"
        const val DEFAULT_HOUR = 8

        internal fun nextRunDelayMillis(nowMillis: Long, hourOfDay: Int): Long {
            require(hourOfDay in 0..23)
            val now = Calendar.getInstance().apply { timeInMillis = nowMillis }
            val nextRun = (now.clone() as Calendar).apply {
                set(Calendar.HOUR_OF_DAY, hourOfDay)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
                if (timeInMillis <= now.timeInMillis) add(Calendar.DAY_OF_YEAR, 1)
            }
            return (nextRun.timeInMillis - now.timeInMillis).coerceAtLeast(0L)
        }
    }
}
