package com.nexus.learning.reminders

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/**
 * Schedules a gentle reminder at the task's planned start time.
 * WorkManager is intentionally inexact: battery optimization and OEM policy may delay it.
 */
class TaskReminderScheduler(context: Context) {
    private val appContext = context.applicationContext
    private val workManager = WorkManager.getInstance(appContext)

    fun schedule(taskId: Long, title: String, subject: String, scheduledAtMillis: Long) {
        val delay = scheduledAtMillis - System.currentTimeMillis()
        if (delay <= 0L) {
            cancel(taskId)
            return
        }

        val input = Data.Builder()
            .putLong(TaskReminderWorker.KEY_TASK_ID, taskId)
            .putString(TaskReminderWorker.KEY_TITLE, title)
            .putString(TaskReminderWorker.KEY_SUBJECT, subject)
            .build()

        val request = OneTimeWorkRequestBuilder<TaskReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(input)
            .addTag(workName(taskId))
            .build()

        workManager.enqueueUniqueWork(
            workName(taskId),
            ExistingWorkPolicy.REPLACE,
            request
        )
    }

    fun cancel(taskId: Long) {
        workManager.cancelUniqueWork(workName(taskId))
    }

    private fun workName(taskId: Long) = "study-task-reminder-$taskId"
}
