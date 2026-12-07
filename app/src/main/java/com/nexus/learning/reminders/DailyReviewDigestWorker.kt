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
        val goals = database.sixWeekGoalDao().getAllOnce().count { it.nextReviewAtMillis <= now }
        val words = database.vocabularyDao().getAllOnce().count { it.dueAtMillis <= now }
        val english = database.languageItemDao().getAllOnce().count { it.dueAtMillis <= now }
        val recitation = database.recitationSegmentDao().getAllOnce().count { it.nextReviewAtMillis <= now }
        val mistakes = database.mistakeDao().getAllOnce().count {
            it.nextReviewAtMillis == null || it.nextReviewAtMillis <= now
        }
        val overdueTasks = database.studyTaskDao().getAllOnce().count { task ->
            !task.isCompleted && task.status != "DEFERRED" &&
                task.scheduledAtMillis + task.durationMinutes.coerceAtLeast(0) * 60_000L <= now
        }
        val total = goals + words + english + recitation + mistakes + overdueTasks
        if (total == 0) return@withContext Result.success()

        createNotificationChannel(applicationContext)
        val parts = buildList {
            if (goals > 0) add("六周目标 $goals")
            if (words > 0) add("单词 $words")
            if (english > 0) add("英语材料 $english")
            if (recitation > 0) add("古诗文 $recitation")
            if (mistakes > 0) add("错题 $mistakes")
            if (overdueTasks > 0) add("逾期日程 $overdueTasks")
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
                .setContentText("有 $total 项学习内容需要处理")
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
