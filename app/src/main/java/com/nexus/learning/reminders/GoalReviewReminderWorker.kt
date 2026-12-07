package com.nexus.learning.reminders

import android.Manifest
import android.app.NotificationChannel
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

class GoalReviewReminderWorker(
    context: Context,
    parameters: WorkerParameters
) : CoroutineWorker(context, parameters) {
    override suspend fun doWork(): Result = withContext(Dispatchers.IO) {
        val goalId = inputData.getLong(KEY_GOAL_ID, -1L)
        if (goalId <= 0L) return@withContext Result.failure()

        val goal = NexusDatabase.getInstance(applicationContext)
            .sixWeekGoalDao()
            .getById(goalId) ?: return@withContext Result.success()

        val now = System.currentTimeMillis()
        if (goal.nextReviewAtMillis > now) {
            GoalReviewReminderScheduler(applicationContext).schedule(
                goal.id, goal.subject, goal.module, goal.nextReviewAtMillis
            )
            return@withContext Result.success()
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext, Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) return@withContext Result.success()

        createNotificationChannel(applicationContext)
        val title = "${goal.subject} · ${goal.module}"
        val body = if (goal.weakPoints.isBlank()) {
            "这个专题到了复测时间，去 NEXUS 记录一下掌握情况。"
        } else {
            "复测时间到了。重点检查：${goal.weakPoints.take(90)}"
        }
        return@withContext try {
            val notification = NotificationCompat.Builder(applicationContext, CHANNEL_ID)
                .setSmallIcon(android.R.drawable.ic_popup_reminder)
                .setContentTitle("专题复测到期 · $title")
                .setContentText(body)
                .setStyle(NotificationCompat.BigTextStyle().bigText(body))
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setAutoCancel(true)
                .build()
            NotificationManagerCompat.from(applicationContext)
                .notify(notificationId(goal.id), notification)
            Result.success()
        } catch (_: SecurityException) {
            Result.success()
        }
    }

    private fun notificationId(goalId: Long): Int =
        (goalId xor (goalId ushr 32) xor 0x4E455855L).toInt()

    companion object {
        const val KEY_GOAL_ID = "goal_id"
        const val CHANNEL_ID = "goal_review_reminders"

        fun createNotificationChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val manager = context.getSystemService(NotificationManager::class.java)
                manager.createNotificationChannel(
                    NotificationChannel(
                        CHANNEL_ID,
                        "专题复测提醒",
                        NotificationManager.IMPORTANCE_DEFAULT
                    ).apply {
                        description = "提醒你复测六周目标中的旧专题。"
                    }
                )
            }
        }
    }
}
