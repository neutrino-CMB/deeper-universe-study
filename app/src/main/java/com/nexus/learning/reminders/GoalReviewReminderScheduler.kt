package com.nexus.learning.reminders

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/** Schedules a reminder for the next mastery review of a six-week goal. */
class GoalReviewReminderScheduler(context: Context) {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun schedule(goalId: Long, subject: String, module: String, dueAtMillis: Long) {
        val delay = dueAtMillis - System.currentTimeMillis()
        if (delay <= 0L) {
            cancel(goalId)
            return
        }
        val request = OneTimeWorkRequestBuilder<GoalReviewReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(
                Data.Builder()
                    .putLong(GoalReviewReminderWorker.KEY_GOAL_ID, goalId)
                    .putString("subject", subject)
                    .putString("module", module)
                    .build()
            )
            .addTag(workName(goalId))
            .build()
        workManager.enqueueUniqueWork(workName(goalId), ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(goalId: Long) {
        workManager.cancelUniqueWork(workName(goalId))
    }

    private fun workName(goalId: Long) = "goal-review-reminder-$goalId"
}
