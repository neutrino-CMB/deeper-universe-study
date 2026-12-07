package com.nexus.learning.reminders

import android.content.Context
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

/** Schedules the next English or Chinese active-recall review for one persisted item. */
class LearningReviewReminderScheduler(context: Context) {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun schedule(kind: String, itemId: Long, dueAtMillis: Long) {
        require(kind in setOf(KIND_ENGLISH, KIND_RECITATION, KIND_VOCABULARY, KIND_MISTAKE, KIND_ROLLING_BLOCK))
        val name = workName(kind, itemId)
        if (itemId <= 0L) {
            workManager.cancelUniqueWork(name)
            return
        }
        // Already-due reviews should run immediately, not silently lose their reminder.
        val delay = (dueAtMillis - System.currentTimeMillis()).coerceAtLeast(0L)
        val request = OneTimeWorkRequestBuilder<LearningReviewReminderWorker>()
            .setInitialDelay(delay, TimeUnit.MILLISECONDS)
            .setInputData(
                Data.Builder()
                    .putString(LearningReviewReminderWorker.KEY_KIND, kind)
                    .putLong(LearningReviewReminderWorker.KEY_ITEM_ID, itemId)
                    .build()
            )
            .addTag(name)
            .build()
        workManager.enqueueUniqueWork(name, ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel(kind: String, itemId: Long) {
        workManager.cancelUniqueWork(workName(kind, itemId))
    }

    private fun workName(kind: String, itemId: Long) = "learning-review-$kind-$itemId"

    companion object {
        const val KIND_ENGLISH = "ENGLISH"
        const val KIND_RECITATION = "RECITATION"
        const val KIND_VOCABULARY = "VOCABULARY"
        const val KIND_MISTAKE = "MISTAKE"
        const val KIND_ROLLING_BLOCK = "ROLLING_BLOCK"
    }
}
