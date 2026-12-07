package com.nexus.learning.reminders

import android.Manifest
import android.app.NotificationChannel
import android.app.PendingIntent
import android.content.Intent
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nexus.learning.data.local.NexusDatabase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Re-reads the persisted item before notifying. If its due date changed while
 * WorkManager was waiting, the stale request is replaced with the latest date.
 */
class LearningReviewReminderWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val kind = inputData.getString(KEY_KIND) ?: return@withContext Result.failure()
        val itemId = inputData.getLong(KEY_ITEM_ID, -1L)
        if (itemId <= 0L) return@withContext Result.failure()

        val database = NexusDatabase.getInstance(applicationContext)
        val dueAtMillis: Long
        val title: String
        val body: String
        when (kind) {
            LearningReviewReminderScheduler.KIND_ENGLISH -> {
                val item = database.languageItemDao().getById(itemId)
                    ?: return@withContext Result.success()
                dueAtMillis = item.dueAtMillis
                title = "英语主动回忆到期"
                body = item.meaning.ifBlank { "有一条英语材料到了复习时间。" }.take(120)
            }
            LearningReviewReminderScheduler.KIND_RECITATION -> {
                val segment = database.recitationSegmentDao().getById(itemId)
                    ?: return@withContext Result.success()
                dueAtMillis = segment.nextReviewAtMillis
                title = "古诗文意群复测到期"
                body = "有一个意群到了复测时间。先尝试默写，再打开 NEXUS 核对原文。"
            }
            LearningReviewReminderScheduler.KIND_VOCABULARY -> {
                val word = database.vocabularyDao().getById(itemId)
                    ?: return@withContext Result.success()
                dueAtMillis = word.dueAtMillis
                title = "英语单词复习到期"
                body = "${word.term} · ${word.meaning}".take(120)
            }
            LearningReviewReminderScheduler.KIND_MISTAKE -> {
                val mistake = database.mistakeDao().getById(itemId)
                    ?: return@withContext Result.success()
                dueAtMillis = mistake.nextReviewAtMillis ?: 0L
                title = "错题回炉到期 · ${mistake.subject}"
                body = mistake.title
            }
            LearningReviewReminderScheduler.KIND_ROLLING_BLOCK -> {
                val block = database.rollingStudyBlockDao().getById(itemId)
                    ?: return@withContext Result.success()
                if (block.isPaused || block.mastery == "MASTERED") return@withContext Result.success()
                dueAtMillis = block.nextDueAtMillis ?: 0L
                title = "滚动学习到期 · ${block.subject}"
                body = block.title + if (block.detail.isBlank()) "" else " · ${block.detail}"
            }
            else -> return@withContext Result.failure()
        }

        if (dueAtMillis > System.currentTimeMillis()) {
            LearningReviewReminderScheduler(applicationContext).schedule(kind, itemId, dueAtMillis)
            return@withContext Result.success()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return@withContext Result.success()

        createNotificationChannel(applicationContext)
        return@withContext try {
            val notificationId = notificationId(kind, itemId)
            val openAppIntent = Intent(applicationContext, com.nexus.learning.MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val contentIntent = PendingIntent.getActivity(
                applicationContext,
                notificationId,
                openAppIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentIntent(contentIntent)
                .setContentTitle(title)
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(applicationContext)
                .notify(notificationId(kind, itemId), notification)
            Result.success()
        } catch (_: SecurityException) {
            Result.success()
        }
    }

    companion object {
        const val KEY_KIND = "kind"
        const val KEY_ITEM_ID = "item_id"
        const val CHANNEL_ID = "learning_review_reminders"

        fun createNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java)
                manager.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID,
                        "学习复习提醒",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "提醒你进行英语、语文、错题和长期专题复测。"
                    }
                )
            }
        }

        private fun notificationId(kind: String, itemId: Long): Int =
            (itemId xor (itemId ushr 32) xor kind.hashCode().toLong()).toInt()
    }
}
