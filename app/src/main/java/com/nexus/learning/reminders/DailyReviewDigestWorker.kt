package com.nexus.learning.reminders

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
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.nexus.learning.MainActivity
import com.nexus.learning.data.local.NexusDatabase
import com.nexus.learning.domain.review.DailyReviewDigestPlanner
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Summarizes every due review queue and unfinished task backlog once per day. */
class DailyReviewDigestWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return@withContext Result.success()

        val database = NexusDatabase.getInstance(applicationContext)
        val now = System.currentTimeMillis()
        val digest = DailyReviewDigestPlanner.plan(
            nowMillis = now,
            goalDueAtMillis = database.sixWeekGoalDao().getAllOnce().map { it.nextReviewAtMillis },
            vocabularyDueAtMillis = database.vocabularyDao().getAllOnce().map { it.dueAtMillis },
            englishDueAtMillis = database.languageItemDao().getAllOnce().map { it.dueAtMillis },
            recitationDueAtMillis = database.recitationSegmentDao().getAllOnce().map { it.nextReviewAtMillis },
            mistakeDueAtMillis = database.mistakeDao().getAllOnce().map { it.nextReviewAtMillis },
            tasks = database.studyTaskDao().getAllOnce().map {
                DailyReviewDigestPlanner.TaskCandidate(
                    scheduledAtMillis = it.scheduledAtMillis,
                    durationMinutes = it.durationMinutes,
                    isCompleted = it.isCompleted,
                    status = it.status
                )
            }
        )
        if (digest.total == 0) return@withContext Result.success()

        createNotificationChannel(applicationContext)
        val parts = buildList {
            if (digest.goals > 0) add("六周目标 ${digest.goals}")
            if (digest.vocabulary > 0) add("单词 ${digest.vocabulary}")
            if (digest.english > 0) add("英语材料 ${digest.english}")
            if (digest.recitation > 0) add("古诗文 ${digest.recitation}")
            if (digest.mistakes > 0) add("错题 ${digest.mistakes}")
            if (digest.overdueTasks > 0) add("逾期日程 ${digest.overdueTasks}")
        }
        val body = parts.joinToString("  ·  ")
        return@withContext try {
            val intent = Intent(applicationContext, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pendingIntent = PendingIntent.getActivity(
                applicationContext,
                NOTIFICATION_ID,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentIntent(pendingIntent)
                .setContentTitle("NEXUS 今日复习清单")
                .setContentText("有 ${digest.total} 项学习内容需要处理")
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setOnlyAlertOnce(true)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(applicationContext).notify(NOTIFICATION_ID, notification)
            Result.success()
        } catch (_: SecurityException) {
            Result.success()
        }
    }

    companion object {
        const val CHANNEL_ID = "daily_review_digest"
        private const val NOTIFICATION_ID = 8042

        fun createNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java)
                manager.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID,
                        "每日复习摘要",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "汇总当天到期复习和逾期日程。"
                    }
                )
            }
        }
    }
}
