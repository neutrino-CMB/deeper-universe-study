package com.nexus.learning

import android.os.Bundle
import android.Manifest
import android.content.pm.PackageManager
import android.content.Intent
import android.widget.Toast
import androidx.core.content.FileProvider
import android.os.Build
import android.app.TimePickerDialog
import android.app.DatePickerDialog
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.nexus.learning.data.local.NexusDatabase
import com.nexus.learning.data.local.MistakeEntity
import com.nexus.learning.export.MistakePaperExporter
import com.nexus.learning.data.local.LearningMemoryEntity
import com.nexus.learning.data.local.StudyTaskEntity
import com.nexus.learning.data.local.StudySessionEntity
import com.nexus.learning.data.local.DailyReviewEntity
import com.nexus.learning.data.local.WeeklyReviewEntity
import com.nexus.learning.data.local.ChatMessageEntity
import com.nexus.learning.data.local.VocabularyEntity
import com.nexus.learning.data.local.VocabularyReviewLogEntity
import com.nexus.learning.data.local.LanguageItemEntity
import com.nexus.learning.data.local.RecitationPassageEntity
import com.nexus.learning.data.local.RecitationSegmentEntity
import com.nexus.learning.data.local.SixWeekGoalEntity
import com.nexus.learning.data.local.GoalProgressLogEntity
import com.nexus.learning.data.local.GoalSubtopicEntity
import com.nexus.learning.data.local.SubtopicActivityEntity
import com.nexus.learning.data.local.GoalReviewLogEntity
import com.nexus.learning.data.local.RollingStudyBlockEntity
import com.nexus.learning.data.local.RollingStudyReviewLogEntity
import com.nexus.learning.data.local.ExamPaperEntity
import com.nexus.learning.data.local.ExamQuestionEntity
import com.nexus.learning.ai.LocalCredentialVault
import com.nexus.learning.ai.AgentProfileStore
import com.nexus.learning.ai.AgentChatClient
import com.nexus.learning.ai.ProviderCatalog
import com.nexus.learning.ai.ProviderConnectionTester
import com.nexus.learning.ai.ProviderPreset
import com.nexus.learning.ai.ProviderSettingsStore
import com.nexus.learning.domain.review.GoalReviewPlanner
import com.nexus.learning.domain.review.GoalReviewCandidate
import com.nexus.learning.domain.review.RecitationReviewPlanner
import com.nexus.learning.domain.vocabulary.ReviewGrade
import com.nexus.learning.domain.vocabulary.ReviewSchedule
import com.nexus.learning.domain.vocabulary.SpacedRepetition
import com.nexus.learning.reminders.TaskReminderScheduler
import com.nexus.learning.reminders.TaskReminderWorker
import com.nexus.learning.reminders.GoalReviewReminderScheduler
import com.nexus.learning.reminders.GoalReviewReminderWorker
import com.nexus.learning.reminders.LearningReviewReminderScheduler
import com.nexus.learning.reminders.LearningReviewReminderWorker
import com.nexus.learning.reminders.DailyReviewDigestScheduler
import com.nexus.learning.reminders.DailyReviewDigestWorker
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.time.Instant

private val Space = Color(0xFF080F1D)
private val Panel = Color(0xFF111E30)
private val Panel2 = Color(0xFF172A40)
private val Ice = Color(0xFF8CCFFF)
private val Ink = Color(0xFFE1EDF9)
private val Muted = Color(0xFF91A7BE)
private val Mint = Color(0xFF7DDDB0)

private enum class Page(val label: String, val glyph: String) {
    HOME("今日", "⌂"), PLAN("时间轴", "◷"), WORDS("词汇", "文"), LANGUAGE("英语", "A"), RECITATION("语文", "诗"),
    AGENT("AI巩固", "✦"), MISTAKES("错题", "✎"), MEMORY("知识库", "◇"), GOALS("长期", "◎"), ROLLING("滚动", "↻"), EXAMS("试卷", "▤")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = NexusDatabase.getInstance(applicationContext)
        val taskDao = database.studyTaskDao()
        val sessionDao = database.studySessionDao()
        val dailyReviewDao = database.dailyReviewDao()
        val weeklyReviewDao = database.weeklyReviewDao()
        val vocabularyDao = database.vocabularyDao()
        val languageItemDao = database.languageItemDao()
        val recitationPassageDao = database.recitationPassageDao()
        val recitationSegmentDao = database.recitationSegmentDao()
        val reviewLogDao = database.vocabularyReviewLogDao()
        val mistakeDao = database.mistakeDao()
        val memoryDao = database.learningMemoryDao()
        val credentialVault = LocalCredentialVault(applicationContext)
        val providerSettingsStore = ProviderSettingsStore(applicationContext)
        val agentProfileStore = AgentProfileStore(applicationContext)
        val examProfileStore = ExamProfileStore(applicationContext)
        val chatDao = database.chatMessageDao()
        val sixWeekGoalDao = database.sixWeekGoalDao()
        val goalProgressLogDao = database.goalProgressLogDao()
        val goalSubtopicDao = database.goalSubtopicDao()
        val subtopicActivityDao = database.subtopicActivityDao()
        val goalReviewLogDao = database.goalReviewLogDao()
        val reminderScheduler = TaskReminderScheduler(applicationContext)
        val goalReviewReminderScheduler = GoalReviewReminderScheduler(applicationContext)
        val learningReviewReminderScheduler = LearningReviewReminderScheduler(applicationContext)
        TaskReminderWorker.createNotificationChannel(applicationContext)
        GoalReviewReminderWorker.createNotificationChannel(applicationContext)
        LearningReviewReminderWorker.createNotificationChannel(applicationContext)
        DailyReviewDigestWorker.createNotificationChannel(applicationContext)
        DailyReviewDigestScheduler(applicationContext).scheduleDaily()
        lifecycleScope.launch(Dispatchers.IO) {
            sixWeekGoalDao.getAllOnce().forEach { goal ->
                goalReviewReminderScheduler.schedule(goal.id, goal.subject, goal.module, goal.nextReviewAtMillis)
            }
            languageItemDao.getAllOnce().forEach { item ->
                learningReviewReminderScheduler.schedule("ENGLISH", item.id, item.dueAtMillis)
            }
            recitationSegmentDao.getAllOnce().forEach { segment ->
                learningReviewReminderScheduler.schedule("RECITATION", segment.id, segment.nextReviewAtMillis)
            }
            vocabularyDao.getAllOnce().forEach { word ->
                learningReviewReminderScheduler.schedule("VOCABULARY", word.id, word.dueAtMillis)
            }
            mistakeDao.getAllOnce().forEach { mistake ->
                learningReviewReminderScheduler.schedule("MISTAKE", mistake.id, mistake.nextReviewAtMillis ?: 0L)
            }
            database.rollingStudyBlockDao().getAllOnce().forEach { block ->
                if (!block.isPaused && block.mastery != "MASTERED") {
                    val dueAt = block.nextDueAtMillis
                        ?: (System.currentTimeMillis() + block.rotationIntervalDays * 86_400_000L)
                    if (block.nextDueAtMillis == null) {
                        database.rollingStudyBlockDao().update(
                            block.copy(nextDueAtMillis = dueAt, updatedAtMillis = System.currentTimeMillis())
                        )
                    }
                    learningReviewReminderScheduler.schedule(
                        LearningReviewReminderScheduler.KIND_ROLLING_BLOCK, block.id, dueAt
                    )
                }
            }
        }
        val notificationPermissionLauncher = registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { }
        fun requestNotificationPermissionIfNeeded() {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
            ) notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        setContent {
            val tasks by taskDao.observeAll().collectAsState(initial = emptyList())
            val activeSession by sessionDao.observeActive().collectAsState(initial = null)
            val studySessions by sessionDao.observeAll().collectAsState(initial = emptyList())
            val dailyReviews by dailyReviewDao.observeAll().collectAsState(initial = emptyList())
            val weeklyReviews by weeklyReviewDao.observeAll().collectAsState(initial = emptyList())
            val chatMessages by chatDao.observeAll().collectAsState(initial = emptyList())
            var userName by remember { mutableStateOf(agentProfileStore.userName) }
            var agentName by remember { mutableStateOf(agentProfileStore.agentName) }
            var userAvatarPath by remember { mutableStateOf(agentProfileStore.userAvatarPath) }
            var agentAvatarPath by remember { mutableStateOf(agentProfileStore.agentAvatarPath) }
            var userAvatarEmoji by remember { mutableStateOf(agentProfileStore.userAvatarEmoji) }
            var agentAvatarEmoji by remember { mutableStateOf(agentProfileStore.agentAvatarEmoji) }
            var selectedProviderId by remember { mutableStateOf(agentProfileStore.selectedProviderId) }
            var examDateMillis by remember { mutableLongStateOf(examProfileStore.examDateMillis) }
            var pendingAvatarTarget by remember { mutableStateOf("user") }
            val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
                if (uri != null) {
                    runCatching {
                        val target = pendingAvatarTarget
                        val avatarFile = java.io.File(filesDir, "nexus_${target}_avatar.img")
                        contentResolver.openInputStream(uri)?.use { input ->
                            avatarFile.outputStream().use { output -> input.copyTo(output) }
                        } ?: error("无法读取所选图片。")
                        if (android.graphics.BitmapFactory.decodeFile(avatarFile.absolutePath) == null) {
                            avatarFile.delete()
                            error("图片格式无法识别，请换一张图片。")
                        }
                        if (target == "user") {
                            agentProfileStore.userAvatarPath = avatarFile.absolutePath
                            userAvatarPath = avatarFile.absolutePath
                        } else {
                            agentProfileStore.agentAvatarPath = avatarFile.absolutePath
                            agentAvatarPath = avatarFile.absolutePath
                        }
                    }
                }
            }
            var savedProviderIds by remember {
                mutableStateOf(ProviderCatalog.presets.filter { credentialVault.hasCredential(it.id) }.map { it.id }.toSet())
            }
            var providerModelIds by remember {
                mutableStateOf(ProviderCatalog.presets.associate { preset ->
                    preset.id to providerSettingsStore.modelId(
                        preset.id,
                        preset.defaultModelId ?: preset.selectableModelIds.firstOrNull().orEmpty()
                    )
                })
            }
            var providerEndpoints by remember {
                mutableStateOf(ProviderCatalog.presets.associate { it.id to providerSettingsStore.baseUrlOverride(it.id) })
            }
            val words by vocabularyDao.observeAll().collectAsState(initial = emptyList())
            val languageItems by languageItemDao.observeAll().collectAsState(initial = emptyList())
            val recitationPassages by recitationPassageDao.observeAll().collectAsState(initial = emptyList())
            val recitationSegments by recitationSegmentDao.observeAll().collectAsState(initial = emptyList())
            val mistakes by mistakeDao.observeAll().collectAsState(initial = emptyList())
            val memoryEntries by memoryDao.observeAll().collectAsState(initial = emptyList())
            val sixWeekGoals by sixWeekGoalDao.observeAll().collectAsState(initial = emptyList())
            val goalProgressLogs by goalProgressLogDao.observeAll().collectAsState(initial = emptyList())
            val goalSubtopics by goalSubtopicDao.observeAll().collectAsState(initial = emptyList())
            val subtopicActivities by subtopicActivityDao.observeAll().collectAsState(initial = emptyList())
            val goalReviewLogs by goalReviewLogDao.observeAll().collectAsState(initial = emptyList())
            val rollingBlocks by database.rollingStudyBlockDao().observeAll().collectAsState(initial = emptyList())
            val rollingReviewLogs by database.rollingStudyReviewLogDao().observeAll().collectAsState(initial = emptyList())
            val examPapers by database.examPaperDao().observeAll().collectAsState(initial = emptyList())
            val examQuestions by database.examQuestionDao().observeAll().collectAsState(initial = emptyList())
            MaterialTheme {
                NexusApp(
                    tasks = tasks,
                    activeSession = activeSession,
                    studySessions = studySessions,
                    dailyReviews = dailyReviews,
                    weeklyReviews = weeklyReviews,
                    chatMessages = chatMessages,
                    userName = userName,
                    agentName = agentName,
                    userAvatarPath = userAvatarPath,
                    agentAvatarPath = agentAvatarPath,
                    userAvatarEmoji = userAvatarEmoji,
                    agentAvatarEmoji = agentAvatarEmoji,
                    selectedProviderId = selectedProviderId,
                    examDateMillis = examDateMillis,
                    onSaveExamDate = { dateMillis ->
                        examProfileStore.examDateMillis = dateMillis
                        examDateMillis = dateMillis
                    },
                    words = words,
                    languageItems = languageItems,
                    recitationPassages = recitationPassages,
                    recitationSegments = recitationSegments,
                    mistakes = mistakes,
                    memoryEntries = memoryEntries,
                    sixWeekGoals = sixWeekGoals,
                    goalProgressLogs = goalProgressLogs,
                    goalSubtopics = goalSubtopics,
                    subtopicActivities = subtopicActivities,
                    goalReviewLogs = goalReviewLogs,
                    rollingBlocks = rollingBlocks,
                    rollingReviewLogs = rollingReviewLogs,
                    examPapers = examPapers,
                    examQuestions = examQuestions,
                    onAddExamPaper = { subject, title, note -> lifecycleScope.launch {
                        database.examPaperDao().insert(ExamPaperEntity(subject = subject, title = title, note = note))
                    } },
                    onUpdateExamPaper = { paper -> lifecycleScope.launch {
                        database.examPaperDao().update(paper.copy(updatedAtMillis = System.currentTimeMillis()))
                    } },
                    onDeleteExamPaper = { paper -> lifecycleScope.launch { database.examPaperDao().delete(paper) } },
                    onAddExamQuestion = { paperId, title, type, maximum, earned, points, error, reflection ->
                        lifecycleScope.launch {
                            database.examQuestionDao().insert(ExamQuestionEntity(
                                paperId = paperId, title = title, questionType = type,
                                maxScore = maximum, earnedScore = earned,
                                knowledgePointsText = points, errorType = error, reflection = reflection
                            ))
                        }
                    },
                    onUpdateExamQuestion = { question -> lifecycleScope.launch { database.examQuestionDao().update(question) } },
                    onDeleteExamQuestion = { question -> lifecycleScope.launch { database.examQuestionDao().delete(question) } },
                    onCreateMistakeFromExam = { paper, question -> lifecycleScope.launch {
                        val title = paper.title + " · " + question.title
                        val existing = database.mistakeDao().getAllOnce().any {
                            it.subject == paper.subject && it.title == title
                        }
                        if (!existing) database.mistakeDao().insert(MistakeEntity(
                            subject = paper.subject,
                            title = title,
                            questionText = question.title + if (question.knowledgePointsText.isBlank()) "" else "\n知识点：" + question.knowledgePointsText,
                            correctAnswer = question.reflection,
                            analysis = "试卷失分原因：" + question.errorType,
                            errorCategory = question.errorType,
                            knowledgeTags = question.knowledgePointsText,
                            nextReviewAtMillis = System.currentTimeMillis()
                        ))
                    } },
                    onAddRollingBlock = { subject, title, detail, interval -> lifecycleScope.launch {
                        val dueAt = System.currentTimeMillis() + interval * 86_400_000L
                        val id = database.rollingStudyBlockDao().insert(RollingStudyBlockEntity(
                            subject = subject, title = title, detail = detail,
                            rotationIntervalDays = interval, nextDueAtMillis = dueAt
                        ))
                        learningReviewReminderScheduler.schedule(
                            LearningReviewReminderScheduler.KIND_ROLLING_BLOCK, id, dueAt
                        )
                    } },
                    onUpdateRollingBlock = { block -> lifecycleScope.launch {
                        val updated = block.copy(updatedAtMillis = System.currentTimeMillis())
                        database.rollingStudyBlockDao().update(updated)
                        if (updated.isPaused || updated.mastery == "MASTERED") {
                            learningReviewReminderScheduler.cancel(LearningReviewReminderScheduler.KIND_ROLLING_BLOCK, updated.id)
                        } else {
                            learningReviewReminderScheduler.schedule(
                                LearningReviewReminderScheduler.KIND_ROLLING_BLOCK,
                                updated.id,
                                updated.nextDueAtMillis ?: System.currentTimeMillis()
                            )
                        }
                    } },
                    onDeleteRollingBlock = { block -> lifecycleScope.launch {
                        learningReviewReminderScheduler.cancel(LearningReviewReminderScheduler.KIND_ROLLING_BLOCK, block.id)
                        database.rollingStudyBlockDao().delete(block)
                    } },
                    onRecordRollingCycle = { block, mastery -> lifecycleScope.launch {
                        val now = System.currentTimeMillis()
                        val interval = when (mastery) { "NEEDS_REVIEW" -> 1; "DEVELOPING" -> maxOf(1, block.rotationIntervalDays / 2); "SOLID" -> block.rotationIntervalDays; "MASTERED" -> minOf(30, block.rotationIntervalDays * 2); else -> 1 }
                        val nextDue = now + interval * 86_400_000L
                        database.rollingStudyReviewLogDao().insert(RollingStudyReviewLogEntity(
                            blockId = block.id, mastery = mastery, intervalDays = interval,
                            reviewedAtMillis = now, nextDueAtMillis = nextDue
                        ))
                        database.rollingStudyBlockDao().update(block.copy(lastStudiedAtMillis = now, nextDueAtMillis = nextDue, completedCycles = block.completedCycles + 1, mastery = mastery, updatedAtMillis = now))
                        if (mastery == "MASTERED") {
                            learningReviewReminderScheduler.cancel(LearningReviewReminderScheduler.KIND_ROLLING_BLOCK, block.id)
                        } else {
                            learningReviewReminderScheduler.schedule(
                                LearningReviewReminderScheduler.KIND_ROLLING_BLOCK, block.id, nextDue
                            )
                        }
                    } },
                    onAddGoalSubtopic = { goalId, title, detail -> lifecycleScope.launch { goalSubtopicDao.insert(GoalSubtopicEntity(goalId = goalId, title = title, detail = detail)) } },
                    onAddSubtopicActivity = { subtopicId, sourceType, sourceTitle -> lifecycleScope.launch { subtopicActivityDao.insert(SubtopicActivityEntity(subtopicId = subtopicId, sourceType = sourceType, sourceTitle = sourceTitle)) } },
                    onToggleSubtopicActivity = { activity -> lifecycleScope.launch { val done = !activity.isCompleted; subtopicActivityDao.update(activity.copy(isCompleted = done, completedAtMillis = if (done) System.currentTimeMillis() else null, updatedAtMillis = System.currentTimeMillis())) } },
                    onAddSixWeekGoal = { subject, module, target, baseline, weakPoints, priority, unit, totalTarget, weeklyTarget ->
                        lifecycleScope.launch {
                            val now = System.currentTimeMillis()
                            val goalId = sixWeekGoalDao.insert(SixWeekGoalEntity(
                                subject = subject, module = module, target = target,
                                baseline = baseline, weakPoints = weakPoints, priority = priority,
                                progressUnit = unit, totalTargetCount = totalTarget, weeklyTargetCount = weeklyTarget,
                                startAtMillis = now,
                                endAtMillis = now + 42L * 24L * 60L * 60L * 1000L,
                                nextReviewAtMillis = now + 24L * 60L * 60L * 1000L
                            ))
                            goalReviewReminderScheduler.schedule(
                                goalId, subject, module, now + 24L * 60L * 60L * 1000L
                            )
                        }
                    },
                    onRecordGoalReview = { goal, masteryLevel, note ->
                        lifecycleScope.launch {
                            val reviewedAt = System.currentTimeMillis()
                            val intervalDays = when (masteryLevel) {
                                "熟练" -> 14
                                "掌握" -> 7
                                "模糊" -> 3
                                else -> 1
                            }
                            val nextDue = reviewedAt + intervalDays * 24L * 60L * 60L * 1000L
                            goalReviewLogDao.insert(GoalReviewLogEntity(
                                goalId = goal.id, masteryLevel = masteryLevel, note = note,
                                reviewedAtMillis = reviewedAt, intervalDays = intervalDays,
                                nextDueAtMillis = nextDue
                            ))
                            sixWeekGoalDao.update(goal.copy(
                                lastReviewedAtMillis = reviewedAt,
                                nextReviewAtMillis = nextDue,
                                reviewNote = if (note.isBlank()) masteryLevel else "$masteryLevel：$note",
                                updatedAtMillis = reviewedAt
                            ))
                            goalReviewReminderScheduler.schedule(
                                goal.id, goal.subject, goal.module, nextDue
                            )
                        }
                    },
                    onUpdateSixWeekGoal = { goal ->
                        lifecycleScope.launch {
                            val updated = goal.copy(updatedAtMillis = System.currentTimeMillis())
                            sixWeekGoalDao.update(updated)
                            goalReviewReminderScheduler.schedule(
                                updated.id, updated.subject, updated.module, updated.nextReviewAtMillis
                            )
                        }
                    },
                    onAddGoalProgress = { goalId, amount, note ->
                        lifecycleScope.launch {
                            goalProgressLogDao.insert(GoalProgressLogEntity(goalId = goalId, amount = amount, note = note))
                        }
                    },
                    onToggleTask = { task ->
                        val now = System.currentTimeMillis()
                        lifecycleScope.launch {
                            val updatedTask = task.copy(
                                isCompleted = !task.isCompleted,
                                status = if (!task.isCompleted) "COMPLETED" else "PLANNED",
                                completedAtMillis = if (!task.isCompleted) now else null,
                                updatedAtMillis = now
                            )
                            taskDao.update(updatedTask)
                            if (updatedTask.isCompleted) {
                                reminderScheduler.cancel(updatedTask.id)
                            } else {
                                reminderScheduler.schedule(
                                    updatedTask.id,
                                    updatedTask.title,
                                    updatedTask.subject,
                                    updatedTask.scheduledAtMillis
                                )
                            }
                        }
                    },
                    onUpdateTask = { task ->
                        lifecycleScope.launch {
                            val updatedTask = task.copy(updatedAtMillis = System.currentTimeMillis())
                            taskDao.update(updatedTask)
                            if (updatedTask.isCompleted || updatedTask.status == "DEFERRED") reminderScheduler.cancel(updatedTask.id)
                            else reminderScheduler.schedule(updatedTask.id, updatedTask.title, updatedTask.subject, updatedTask.scheduledAtMillis)
                        }
                    },
                    onDeleteTask = { task ->
                        lifecycleScope.launch {
                            taskDao.delete(task)
                            reminderScheduler.cancel(task.id)
                        }
                    },
                    onDuplicateTask = { task ->
                        lifecycleScope.launch {
                            val now = System.currentTimeMillis()
                            val nextDay = task.scheduledAtMillis + 24L * 60L * 60L * 1000L
                            val duplicateId = taskDao.insert(task.copy(
                                id = 0,
                                scheduledAtMillis = nextDay,
                                isCompleted = false,
                                status = "PLANNED",
                                completedAtMillis = null,
                                createdAtMillis = now,
                                updatedAtMillis = now
                            ))
                            reminderScheduler.schedule(duplicateId, task.title, task.subject, nextDay)
                            requestNotificationPermissionIfNeeded()
                        }
                    },
                    onStartSession = { task ->
                        lifecycleScope.launch {
                            if (sessionDao.getActive() == null && !task.isCompleted) {
                                val now = System.currentTimeMillis()
                                sessionDao.insert(StudySessionEntity(taskId = task.id, startedAtMillis = now))
                                taskDao.update(task.copy(status = "IN_PROGRESS", updatedAtMillis = now))
                            }
                        }
                    },
                    onPauseSession = { session ->
                        lifecycleScope.launch {
                            val now = System.currentTimeMillis()
                            val elapsed = session.startedAtMillis?.let { (now - it).coerceAtLeast(0L) } ?: 0L
                            sessionDao.update(session.copy(startedAtMillis = null, accumulatedMillis = session.accumulatedMillis + elapsed, isPaused = true))
                        }
                    },
                    onResumeSession = { session ->
                        lifecycleScope.launch {
                            if (sessionDao.getActive()?.id == session.id) {
                                sessionDao.update(session.copy(startedAtMillis = System.currentTimeMillis(), isPaused = false))
                            }
                        }
                    },
                    onFinishSession = { session ->
                        lifecycleScope.launch {
                            val now = System.currentTimeMillis()
                            val elapsed = session.startedAtMillis?.let { (now - it).coerceAtLeast(0L) } ?: 0L
                            sessionDao.update(session.copy(startedAtMillis = null, accumulatedMillis = session.accumulatedMillis + elapsed, isPaused = false, endedAtMillis = now))
                        }
                    },
                    onSaveDailyReview = { dateKey, wins, blockers, nextStep ->
                        lifecycleScope.launch {
                            dailyReviewDao.upsert(DailyReviewEntity(
                                dateKey = dateKey,
                                wins = wins,
                                blockers = blockers,
                                nextStep = nextStep,
                                updatedAtMillis = System.currentTimeMillis()
                            ))
                        }
                    },
                    onSendAgentMessage = { prompt, providerId ->
                        val preset = ProviderCatalog.find(providerId)
                        val apiKey = runCatching { credentialVault.read(providerId) }.getOrNull()
                        if (preset == null || apiKey.isNullOrBlank()) {
                            chatDao.insert(ChatMessageEntity(role = "assistant", content = "请先在 AI 设置中检查该服务商的 Key。", providerId = providerId))
                        } else {
                            val userMessage = ChatMessageEntity(role = "user", content = prompt, providerId = providerId)
                            chatDao.insert(userMessage)
                            val history = chatMessages + userMessage
                            val response = runCatching {
                                withContext(Dispatchers.IO) {
                                    AgentChatClient.reply(
                                        preset = preset,
                                        modelId = providerModelIds[providerId] ?: preset.defaultModelId.orEmpty(),
                                        endpointOverride = providerEndpoints[providerId].orEmpty(),
                                        apiKey = apiKey,
                                        history = history
                                    )
                                }
                            }
                            chatDao.insert(ChatMessageEntity(
                                role = "assistant",
                                content = response.getOrElse { "这次没有发送成功：${it.message ?: "未知网络错误"}" },
                                providerId = providerId
                            ))
                        }
                    },
                    onClearAgentChat = { lifecycleScope.launch { chatDao.clear() } },
                    onSaveAgentProfile = { newUserName, newAgentName, newUserEmoji, newAgentEmoji ->
                        agentProfileStore.userName = newUserName
                        agentProfileStore.agentName = newAgentName
                        if (newUserEmoji != userAvatarEmoji) {
                            agentProfileStore.userAvatarPath = ""
                            userAvatarPath = ""
                        }
                        if (newAgentEmoji != agentAvatarEmoji) {
                            agentProfileStore.agentAvatarPath = ""
                            agentAvatarPath = ""
                        }
                        agentProfileStore.userAvatarEmoji = newUserEmoji
                        agentProfileStore.agentAvatarEmoji = newAgentEmoji
                        userName = agentProfileStore.userName
                        agentName = agentProfileStore.agentName
                        userAvatarEmoji = newUserEmoji
                        agentAvatarEmoji = newAgentEmoji
                    },
                    onSelectChatProvider = { providerId ->
                        agentProfileStore.selectedProviderId = providerId
                        selectedProviderId = providerId
                    },
                    onPickUserAvatar = { pendingAvatarTarget = "user"; avatarPicker.launch("image/*") },
                    onPickAgentAvatar = { pendingAvatarTarget = "agent"; avatarPicker.launch("image/*") },
                    onSaveWeeklyReview = { weekStartKey, wins, blockers, nextWeekFocus ->
                        lifecycleScope.launch {
                            weeklyReviewDao.upsert(WeeklyReviewEntity(
                                weekStartKey = weekStartKey,
                                wins = wins,
                                blockers = blockers,
                                nextWeekFocus = nextWeekFocus,
                                updatedAtMillis = System.currentTimeMillis()
                            ))
                        }
                    },
                    onAddTask = { title, subject, scheduledAtMillis, durationMinutes ->
                        lifecycleScope.launch {
                            val taskId = taskDao.insert(
                                StudyTaskEntity(
                                    title = title,
                                    subject = subject,
                                    scheduledAtMillis = scheduledAtMillis,
                                    durationMinutes = durationMinutes
                                )
                            )
                            reminderScheduler.schedule(taskId, title, subject, scheduledAtMillis)
                            requestNotificationPermissionIfNeeded()
                        }
                    },
                    onAddRecitation = { title, source, original ->
                        lifecycleScope.launch {
                            val passageId = recitationPassageDao.insert(RecitationPassageEntity(title = title, sourceLabel = source, originalText = original))
                            val rows = original.lines().map { it.trim() }.filter { it.isNotBlank() }
                            recitationSegmentDao.insertAll(rows.mapIndexed { index, line -> RecitationSegmentEntity(passageId = passageId, position = index, content = line) })
                            requestNotificationPermissionIfNeeded()
                        }
                    },
                    onPracticeRecitation = { segment, state ->
                        lifecycleScope.launch {
                            val reviewedAt = System.currentTimeMillis()
                            val attempts = segment.attempts + 1
                            val intervalDays = RecitationReviewPlanner.intervalDays(state, attempts)
                            val nextDueAtMillis = reviewedAt + intervalDays * 86_400_000L
                            recitationSegmentDao.update(segment.copy(
                                state = state,
                                attempts = attempts,
                                lastPracticedAtMillis = reviewedAt,
                                nextReviewAtMillis = nextDueAtMillis
                            ))
                            learningReviewReminderScheduler.schedule("RECITATION", segment.id, nextDueAtMillis)
                        }
                    },
                    onAddLanguageItem = { kind, expression, meaning, context ->
                        lifecycleScope.launch {
                            languageItemDao.insert(LanguageItemEntity(kind = kind, expression = expression, meaning = meaning, context = context, dueAtMillis = System.currentTimeMillis()))
                            requestNotificationPermissionIfNeeded()
                        }
                    },
                    onReviewLanguageItem = { item, quality ->
                        lifecycleScope.launch {
                            val now = System.currentTimeMillis()
                            val interval = when (quality) { 1 -> 1; 3 -> if (item.intervalDays <= 1) 2 else (item.intervalDays * 1.5).toInt().coerceAtMost(7); else -> when (item.intervalDays) { 0 -> 3; 1 -> 3; 2, 3 -> 7; else -> (item.intervalDays * 2).coerceAtMost(30) } }
                            val ease = (item.easeFactor + when (quality) { 1 -> -0.2; 3 -> -0.05; else -> 0.1 }).coerceIn(1.3, 3.0)
                            val nextDueAtMillis = now + interval * 86_400_000L
                            languageItemDao.update(item.copy(repetitions = if (quality == 1) 0 else item.repetitions + 1, easeFactor = ease, intervalDays = interval, dueAtMillis = nextDueAtMillis, lastReviewedAtMillis = now, updatedAtMillis = now))
                            learningReviewReminderScheduler.schedule("ENGLISH", item.id, nextDueAtMillis)
                        }
                    },
                    onUpdateLanguageItem = { item ->
                        lifecycleScope.launch {
                            val updated = item.copy(updatedAtMillis = System.currentTimeMillis())
                            languageItemDao.update(updated)
                            learningReviewReminderScheduler.schedule("ENGLISH", updated.id, updated.dueAtMillis)
                        }
                    },
                    onDeleteLanguageItem = { item ->
                        lifecycleScope.launch {
                            languageItemDao.delete(item)
                            learningReviewReminderScheduler.cancel("ENGLISH", item.id)
                        }
                    },
                    onAddWord = { term, meaning ->
                        lifecycleScope.launch {
                            vocabularyDao.insert(
                                VocabularyEntity(
                                    term = term,
                                    meaning = meaning,
                                    dueAtMillis = System.currentTimeMillis()
                                )
                            )
                            requestNotificationPermissionIfNeeded()
                        }
                    },
                    onAdvanceWordRound = { word ->
                        lifecycleScope.launch {
                            val now = System.currentTimeMillis()
                            vocabularyDao.update(word.copy(
                                bookRound = word.bookRound + 1,
                                lastRoundSeenAtMillis = now,
                                updatedAtMillis = now
                            ))
                        }
                    },
                    onReviewWord = { word, quality ->
                        lifecycleScope.launch {
                            val reviewedAt = Instant.now()
                            val previousInterval = word.intervalDays
                            val next = SpacedRepetition.next(
                                current = ReviewSchedule(
                                    repetitions = word.repetitions,
                                    easeFactor = word.easeFactor,
                                    intervalDays = word.intervalDays,
                                    dueAt = Instant.ofEpochMilli(word.dueAtMillis)
                                ),
                                grade = ReviewGrade(quality),
                                reviewedAt = reviewedAt
                            )
                            val reviewedAtMillis = reviewedAt.toEpochMilli()
                            vocabularyDao.update(
                                word.copy(
                                    repetitions = next.repetitions,
                                    easeFactor = next.easeFactor,
                                    intervalDays = next.intervalDays,
                                    dueAtMillis = next.dueAt.toEpochMilli(),
                                    lastReviewedAtMillis = reviewedAtMillis,
                                    updatedAtMillis = reviewedAtMillis
                                )
                            )
                            learningReviewReminderScheduler.schedule("VOCABULARY", word.id, next.dueAt.toEpochMilli())
                            reviewLogDao.insert(
                                VocabularyReviewLogEntity(
                                    vocabularyId = word.id,
                                    reviewedAtMillis = reviewedAtMillis,
                                    grade = quality,
                                    previousIntervalDays = previousInterval,
                                    nextIntervalDays = next.intervalDays,
                                    nextDueAtMillis = next.dueAt.toEpochMilli()
                                )
                            )
                        }
                    },
                    onAddMistake = { subject, title, question, myAnswer, correctAnswer, analysis, errorCategory, tags ->
                        lifecycleScope.launch {
                            mistakeDao.insert(
                                MistakeEntity(
                                    subject = subject,
                                    title = title,
                                    questionText = question,
                                    myAnswer = myAnswer,
                                    correctAnswer = correctAnswer,
                                    analysis = analysis,
                                    errorCategory = errorCategory,
                                    knowledgeTags = tags,
                                    nextReviewAtMillis = System.currentTimeMillis()
                                )
                            )
                            requestNotificationPermissionIfNeeded()
                        }
                    },
                    onUpdateMistake = { mistake ->
                        lifecycleScope.launch {
                            val updated = mistake.copy(updatedAtMillis = System.currentTimeMillis())
                            mistakeDao.update(updated)
                            learningReviewReminderScheduler.schedule("MISTAKE", updated.id, updated.nextReviewAtMillis ?: 0L)
                        }
                    },
                    onDeleteMistake = { mistake -> lifecycleScope.launch { mistakeDao.delete(mistake) } },
                    onExportMistakes = {
                        val snapshot = mistakes.toList()
                        lifecycleScope.launch {
                            runCatching {
                                withContext(Dispatchers.IO) {
                                    MistakePaperExporter(applicationContext).export(snapshot)
                                }
                            }.onSuccess { file ->
                                val uri = FileProvider.getUriForFile(
                                    applicationContext,
                                    "${packageName}.fileprovider",
                                    file
                                )
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "application/pdf"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                startActivity(Intent.createChooser(shareIntent, "分享或打印错题练习卷"))
                            }.onFailure { error ->
                                Toast.makeText(applicationContext, "生成 PDF 失败：${error.message ?: "未知错误"}", Toast.LENGTH_LONG).show()
                            }
                        }
                    },
                    onAddMemory = { category, title, content ->
                        lifecycleScope.launch {
                            memoryDao.insert(LearningMemoryEntity(category = category, title = title, content = content))
                        }
                    },
                    onUpdateMemory = { entry ->
                        lifecycleScope.launch { memoryDao.update(entry.copy(updatedAtMillis = System.currentTimeMillis())) }
                    },
                    onDeleteMemory = { entry ->
                        lifecycleScope.launch { memoryDao.delete(entry) }
                    },
                    savedProviderIds = savedProviderIds,
                    providerModelIds = providerModelIds,
                    providerEndpoints = providerEndpoints,
                    onSaveProviderConfig = { providerId, modelId, endpoint ->
                        providerSettingsStore.setModelId(providerId, modelId)
                        providerSettingsStore.setBaseUrlOverride(providerId, endpoint)
                        providerModelIds = providerModelIds + (providerId to modelId)
                        providerEndpoints = providerEndpoints + (providerId to endpoint.trim().trimEnd('/'))
                    },
                    onSaveProviderKey = { providerId, apiKey ->
                        credentialVault.save(providerId, apiKey)
                        savedProviderIds = savedProviderIds + providerId
                    },
                    onDeleteProviderKey = { providerId ->
                        credentialVault.delete(providerId)
                        savedProviderIds = savedProviderIds - providerId
                    },
                    onTestProvider = { providerId, modelId, endpoint ->
                        val preset = ProviderCatalog.find(providerId)
                        val apiKey = runCatching { credentialVault.read(providerId) }.getOrNull()
                        when {
                            preset == null -> "未知的模型服务商。"
                            apiKey.isNullOrBlank() -> "请先保存该服务商的 API Key。"
                            else -> withContext(Dispatchers.IO) {
                                ProviderConnectionTester.test(preset, modelId, endpoint, apiKey)
                            }
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun NexusApp(
    tasks: List<StudyTaskEntity>,
    activeSession: StudySessionEntity?,
    studySessions: List<StudySessionEntity>,
    dailyReviews: List<DailyReviewEntity>,
    weeklyReviews: List<WeeklyReviewEntity>,
    chatMessages: List<ChatMessageEntity>,
    userName: String,
    agentName: String,
    userAvatarPath: String,
    agentAvatarPath: String,
    userAvatarEmoji: String,
    agentAvatarEmoji: String,
    selectedProviderId: String,
    examDateMillis: Long,
    onSaveExamDate: (Long) -> Unit,
    words: List<VocabularyEntity>,
    languageItems: List<LanguageItemEntity>,
    recitationPassages: List<RecitationPassageEntity>,
    recitationSegments: List<RecitationSegmentEntity>,
    mistakes: List<MistakeEntity>,
    memoryEntries: List<LearningMemoryEntity>,
    onToggleTask: (StudyTaskEntity) -> Unit,
    onUpdateTask: (StudyTaskEntity) -> Unit,
    onDeleteTask: (StudyTaskEntity) -> Unit,
    onDuplicateTask: (StudyTaskEntity) -> Unit,
    onStartSession: (StudyTaskEntity) -> Unit,
    onPauseSession: (StudySessionEntity) -> Unit,
    onResumeSession: (StudySessionEntity) -> Unit,
    onFinishSession: (StudySessionEntity) -> Unit,
    onSaveDailyReview: (String, String, String, String) -> Unit,
    onSaveWeeklyReview: (String, String, String, String) -> Unit,
    onSendAgentMessage: suspend (String, String) -> Unit,
    onClearAgentChat: () -> Unit,
    onSaveAgentProfile: (String, String, String, String) -> Unit,
    onSelectChatProvider: (String) -> Unit,
    onPickUserAvatar: () -> Unit,
    onPickAgentAvatar: () -> Unit,
    onAddTask: (String, String, Long, Int) -> Unit,
    onAddWord: (String, String) -> Unit,
    onAddLanguageItem: (String, String, String, String) -> Unit,
    onReviewLanguageItem: (LanguageItemEntity, Int) -> Unit,
    onUpdateLanguageItem: (LanguageItemEntity) -> Unit,
    onDeleteLanguageItem: (LanguageItemEntity) -> Unit,
    onAddRecitation: (String, String, String) -> Unit,
    onPracticeRecitation: (RecitationSegmentEntity, String) -> Unit,
    onReviewWord: (VocabularyEntity, Int) -> Unit,
    onAdvanceWordRound: (VocabularyEntity) -> Unit,
    onAddMistake: (String, String, String, String, String, String, String, String) -> Unit,
    onUpdateMistake: (MistakeEntity) -> Unit,
    onDeleteMistake: (MistakeEntity) -> Unit,
    onExportMistakes: () -> Unit,
    onAddMemory: (String, String, String) -> Unit,
    onUpdateMemory: (LearningMemoryEntity) -> Unit,
    onDeleteMemory: (LearningMemoryEntity) -> Unit,
    sixWeekGoals: List<SixWeekGoalEntity>,
    goalProgressLogs: List<GoalProgressLogEntity>,
    goalSubtopics: List<GoalSubtopicEntity>,
    subtopicActivities: List<SubtopicActivityEntity>,
    goalReviewLogs: List<GoalReviewLogEntity>,
    rollingBlocks: List<RollingStudyBlockEntity>,
    rollingReviewLogs: List<RollingStudyReviewLogEntity>,
    examPapers: List<ExamPaperEntity>,
    examQuestions: List<ExamQuestionEntity>,
    onAddExamPaper: (String, String, String) -> Unit,
    onUpdateExamPaper: (ExamPaperEntity) -> Unit,
    onDeleteExamPaper: (ExamPaperEntity) -> Unit,
    onAddExamQuestion: (Long, String, String, Double, Double, String, String, String) -> Unit,
    onUpdateExamQuestion: (ExamQuestionEntity) -> Unit,
    onDeleteExamQuestion: (ExamQuestionEntity) -> Unit,
    onCreateMistakeFromExam: (ExamPaperEntity, ExamQuestionEntity) -> Unit,
    onAddRollingBlock: (String, String, String, Int) -> Unit,
    onUpdateRollingBlock: (RollingStudyBlockEntity) -> Unit,
    onDeleteRollingBlock: (RollingStudyBlockEntity) -> Unit,
    onRecordRollingCycle: (RollingStudyBlockEntity, String) -> Unit,
    onAddGoalSubtopic: (Long, String, String) -> Unit,
    onAddSubtopicActivity: (Long, String, String) -> Unit,
    onToggleSubtopicActivity: (SubtopicActivityEntity) -> Unit,
    onAddSixWeekGoal: (String, String, String, String, String, String, String, Int, Int) -> Unit,
    onAddGoalProgress: (Long, Int, String) -> Unit,
    onUpdateSixWeekGoal: (SixWeekGoalEntity) -> Unit,
    onRecordGoalReview: (SixWeekGoalEntity, String, String) -> Unit,
    savedProviderIds: Set<String>,
    providerModelIds: Map<String, String>,
    providerEndpoints: Map<String, String>,
    onSaveProviderConfig: (String, String, String) -> Unit,
    onSaveProviderKey: (String, String) -> Unit,
    onDeleteProviderKey: (String) -> Unit,
    onTestProvider: suspend (String, String, String) -> String
) {
    var page by remember { mutableStateOf(Page.HOME) }
    var showProviderSettings by rememberSaveable { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Space)) {
        Box(Modifier.weight(1f)) {
            if (showProviderSettings) {
                ProviderSettingsScreen(
                    savedProviderIds = savedProviderIds,
                    modelIds = providerModelIds,
                    endpoints = providerEndpoints,
                    onBack = { showProviderSettings = false },
                    onSaveConfig = onSaveProviderConfig,
                    onSaveKey = onSaveProviderKey,
                    onDeleteKey = onDeleteProviderKey,
                    onTestConnection = onTestProvider
                )
            } else when (page) {
                Page.HOME -> HomeDashboardScreen(
                    tasks = tasks,
                    studySessions = studySessions,
                    chatMessages = chatMessages,
                    providers = ProviderCatalog.presets.filter { it.id in savedProviderIds },
                    selectedProviderId = selectedProviderId,
                    onSendMessage = onSendAgentMessage,
                    onAddTask = onAddTask,
                    onOpenChat = { page = Page.AGENT },
                    onOpenProviderSettings = { showProviderSettings = true },
                    onOpenTimeline = { page = Page.PLAN },
                    onOpenGoals = { page = Page.GOALS }
                )
                Page.PLAN -> PlanScreen(
                    tasks = tasks,
                    activeSession = activeSession,
                    studySessions = studySessions,
                    dailyReviews = dailyReviews,
                    weeklyReviews = weeklyReviews,
                    sixWeekGoals = sixWeekGoals,
                    rollingBlocks = rollingBlocks,
                    words = words,
                    languageItems = languageItems,
                    recitationSegments = recitationSegments,
                    mistakes = mistakes,
                    onOpenGoals = { page = Page.GOALS },
                    onOpenWords = { page = Page.WORDS },
                    onOpenLanguage = { page = Page.LANGUAGE },
                    onOpenRecitation = { page = Page.RECITATION },
                    onOpenMistakes = { page = Page.MISTAKES },
                    onOpenMemory = { page = Page.MEMORY },
                    onOpenRolling = { page = Page.ROLLING },
                    onOpenExams = { page = Page.EXAMS },
                    onToggle = onToggleTask,
                    onUpdate = onUpdateTask,
                    onDelete = onDeleteTask,
                    onDuplicate = onDuplicateTask,
                    onStartSession = onStartSession,
                    onPauseSession = onPauseSession,
                    onResumeSession = onResumeSession,
                    onFinishSession = onFinishSession,
                    onSaveDailyReview = onSaveDailyReview,
                    onSaveWeeklyReview = onSaveWeeklyReview,
                    onGoHome = { page = Page.HOME },
                    onOpenAgent = { page = Page.AGENT }
                )
                Page.AGENT -> AgentChatScreen(
                    messages = chatMessages,
                    userName = userName,
                    agentName = agentName,
                    userAvatarPath = userAvatarPath,
                    agentAvatarPath = agentAvatarPath,
                    userAvatarEmoji = userAvatarEmoji,
                    agentAvatarEmoji = agentAvatarEmoji,
                    providers = ProviderCatalog.presets.filter { it.id in savedProviderIds },
                    selectedProviderId = selectedProviderId,
                    onSelectProvider = onSelectChatProvider,
                    onSend = onSendAgentMessage,
                    onOpenProviderSettings = { showProviderSettings = true },
                    onSaveProfile = onSaveAgentProfile,
                    onPickUserAvatar = onPickUserAvatar,
                    onPickAgentAvatar = onPickAgentAvatar,
                    onClearChat = onClearAgentChat
                )
                Page.RECITATION -> RecitationScreen(
                    passages = recitationPassages,
                    segments = recitationSegments,
                    onAdd = onAddRecitation,
                    onPractice = onPracticeRecitation
                )
                Page.LANGUAGE -> EnglishPracticeScreen(
                    items = languageItems,
                    onAdd = onAddLanguageItem,
                    onReview = onReviewLanguageItem,
                    onUpdate = onUpdateLanguageItem,
                    onDelete = onDeleteLanguageItem
                )
                Page.WORDS -> VocabularyScreen(
                    words = words,
                    onAddWord = onAddWord,
                    onReviewWord = onReviewWord,
                    onAdvanceWordRound = onAdvanceWordRound
                )
                Page.MISTAKES -> MistakeScreen(
                    mistakes = mistakes,
                    onAddMistake = onAddMistake,
                    onUpdateMistake = onUpdateMistake,
                    onDeleteMistake = onDeleteMistake,
                    onExportPaper = onExportMistakes
                )
                Page.MEMORY -> MemoryScreen(
                    entries = memoryEntries,
                    onAddMemory = onAddMemory,
                    onUpdateMemory = onUpdateMemory,
                    onDeleteMemory = onDeleteMemory
                )
                Page.EXAMS -> ExamAnalysisScreen(
                    papers = examPapers, questions = examQuestions,
                    onAddPaper = onAddExamPaper, onDeletePaper = onDeleteExamPaper,
                    onAddQuestion = onAddExamQuestion, onUpdateQuestion = onUpdateExamQuestion,
                    onDeleteQuestion = onDeleteExamQuestion, onCreateMistake = onCreateMistakeFromExam,
                    onUpdatePaper = onUpdateExamPaper
                )
                Page.ROLLING -> RollingStudyScreen(blocks = rollingBlocks, reviewLogs = rollingReviewLogs, onAdd = onAddRollingBlock, onUpdate = onUpdateRollingBlock, onDelete = onDeleteRollingBlock, onRecordCycle = onRecordRollingCycle)
                Page.GOALS -> SixWeekGoalsScreen(
                    goals = sixWeekGoals,
                    progressLogs = goalProgressLogs,
                    subtopics = goalSubtopics,
                    activities = subtopicActivities,
                    reviewLogs = goalReviewLogs,
                    onRecordReview = onRecordGoalReview,
                    onAddSubtopic = onAddGoalSubtopic,
                    onAddActivity = onAddSubtopicActivity,
                    onToggleActivity = onToggleSubtopicActivity,
                    onAddGoal = onAddSixWeekGoal,
                    onAddProgress = onAddGoalProgress,
                    onUpdateGoal = onUpdateSixWeekGoal
                )
            }
        }
        if (!showProviderSettings) NavigationBar(containerColor = Color(0xFF0D1929), contentColor = Muted) {
            listOf(Page.HOME, Page.PLAN, Page.GOALS, Page.ROLLING, Page.EXAMS, Page.LANGUAGE, Page.RECITATION).forEach { item ->
                NavigationBarItem(
                    selected = page == item,
                    onClick = { page = item },
                    icon = { Text(item.glyph, fontSize = 19.sp) },
                    label = { Text(item.label, fontSize = 10.sp) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Ice, selectedTextColor = Ice,
                        indicatorColor = Color(0xFF1B3852), unselectedTextColor = Muted
                    )
                )
            }
        }
    }
}

@Composable
private fun HomeScreen(
    tasks: List<StudyTaskEntity>,
    studySessions: List<StudySessionEntity>,
    words: List<VocabularyEntity>,
    mistakes: List<MistakeEntity>,
    examDateMillis: Long,
    onSaveExamDate: (Long) -> Unit,
    onToggle: (StudyTaskEntity) -> Unit,
    onAddTask: (String, String, Long, Int) -> Unit,
    onNavigate: (Page) -> Unit,
    onOpenProviders: () -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var newTitle by rememberSaveable { mutableStateOf("") }
    var newSubject by rememberSaveable { mutableStateOf("") }
    var newDuration by rememberSaveable { mutableStateOf("60") }
    val context = LocalContext.current
    val initialTime = remember { Calendar.getInstance() }
    var newHour by rememberSaveable { mutableStateOf(initialTime.get(Calendar.HOUR_OF_DAY)) }
    var newMinute by rememberSaveable { mutableStateOf(initialTime.get(Calendar.MINUTE)) }
    var newYear by rememberSaveable { mutableStateOf(initialTime.get(Calendar.YEAR)) }
    var newMonth by rememberSaveable { mutableStateOf(initialTime.get(Calendar.MONTH)) }
    var newDay by rememberSaveable { mutableStateOf(initialTime.get(Calendar.DAY_OF_MONTH)) }
    val nowMillis = System.currentTimeMillis()
    val todayKey = dayKey(nowMillis)
    val todaysTasks = tasks.filter { dayKey(it.scheduledAtMillis) == todayKey }
    val completedCount = todaysTasks.count { it.isCompleted || it.status == "COMPLETED" }
    val dueWords = words.count { it.dueAtMillis <= nowMillis }
    val dueMistakes = mistakes.count { it.nextReviewAtMillis == null || it.nextReviewAtMillis <= nowMillis }
    val todayStudyMinutes = studySessions.filter { dayKey(it.createdAtMillis) == todayKey }
        .sumOf { it.accumulatedMillis } / 60_000L
    val studyDays = studySessions.map { dayKey(it.createdAtMillis) }.toSet()
    val streak = run {
        val calendar = Calendar.getInstance()
        if (todayKey !in studyDays) calendar.add(Calendar.DAY_OF_YEAR, -1)
        var count = 0
        while (dayKey(calendar.timeInMillis) in studyDays) {
            count++
            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }
        count
    }

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF10233B), Space, Space)))
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(17.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("N E X U S", color = Ice, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                Text("个人学习与备考系统", color = Muted, fontSize = 9.sp)
            }
            Text("AI 设置 ⚙", color = Ice, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.clickable(onClick = onOpenProviders))
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("今日学习总览", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("把今天安排好。", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("目标清晰，一步一步完成。", color = Muted, fontSize = 13.sp)
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = Panel2),
            shape = RoundedCornerShape(17.dp),
            modifier = Modifier.fillMaxWidth().clickable {
                val initial = if (examDateMillis > 0L) Calendar.getInstance().apply { timeInMillis = examDateMillis }
                    else Calendar.getInstance()
                DatePickerDialog(
                    context,
                    { _, year, month, day ->
                        val selected = Calendar.getInstance().apply {
                            set(Calendar.YEAR, year)
                            set(Calendar.MONTH, month)
                            set(Calendar.DAY_OF_MONTH, day)
                            set(Calendar.HOUR_OF_DAY, 0)
                            set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }.timeInMillis
                        onSaveExamDate(selected)
                    },
                    initial.get(Calendar.YEAR),
                    initial.get(Calendar.MONTH),
                    initial.get(Calendar.DAY_OF_MONTH)
                ).show()
            }
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 15.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("高考 / 目标考试倒计时", color = Muted, fontSize = 9.sp)
                    if (examDateMillis > 0L) {
                        val todayStart = Calendar.getInstance().apply {
                            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
                            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
                        }.timeInMillis
                        val daysLeft = ((examDateMillis - todayStart) / 86_400_000L).toInt()
                        Text(
                            if (daysLeft >= 0) "还有 $daysLeft 天" else "考试日期已过，请更新",
                            color = Ice, fontSize = 19.sp, fontWeight = FontWeight.Bold
                        )
                        Text(SimpleDateFormat("yyyy年M月d日", Locale.CHINA).format(Date(examDateMillis)), color = Muted, fontSize = 9.sp)
                    } else {
                        Text("设置你的考试日期", color = Ice, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                        Text("不预设地区日期，由你自己确定", color = Muted, fontSize = 9.sp)
                    }
                }
                Text("设置 ›", color = Ice, fontSize = 11.sp)
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("今日完成进度", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("$completedCount / ${todaysTasks.size}", color = Ice, fontSize = 12.sp)
                }
                LinearProgressIndicator(
                    progress = { if (todaysTasks.isEmpty()) 0f else completedCount.toFloat() / todaysTasks.size },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = Ice, trackColor = Color(0xFF293B50)
                )
                Text(
                    if (todaysTasks.isNotEmpty() && completedCount == todaysTasks.size) "今日任务已全部完成，记得休息。"
                    else "先专注完成眼前的一小步。",
                    color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MetricCard("到期复习", (dueWords + dueMistakes).toString(), Modifier.weight(1f))
            MetricCard("错题总数", mistakes.size.toString(), Modifier.weight(1f))
            MetricCard("学习连续", "${streak}天", Modifier.weight(1f))
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = Panel2),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("今日实际学习", color = Muted, fontSize = 9.sp)
                    Text("${todayStudyMinutes} 分钟", color = Ice, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("今日待处理", color = Muted, fontSize = 9.sp)
                    Text("${dueWords} 词 · ${dueMistakes} 道错题", color = Ink, fontSize = 11.sp)
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("今日时间安排", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("＋ 添加任务", color = Ice, fontSize = 11.sp,
                modifier = Modifier.clickable { showAddDialog = true })
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.weight(1f)) {
            if (tasks.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "今天还没有任务。点右上角的 +，把第一件要做的事放进来。",
                            Modifier.padding(16.dp), color = Muted, fontSize = 12.sp, lineHeight = 19.sp
                        )
                    }
                }
            } else {
                items(todaysTasks, key = { it.id }) { task ->
                    TaskRow(task, onToggle = { onToggle(task) })
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel2),
            shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.padding(13.dp), verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("◷", color = Ice, fontSize = 22.sp)
                Column(Modifier.weight(1f)) {
                    Text("学习提醒", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("任务提醒已接入系统通知。", color = Muted, fontSize = 10.sp)
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = Panel,
            title = { Text("新建学习任务", color = Ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTitle,
                        onValueChange = { newTitle = it },
                        label = { Text("任务内容") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newSubject,
                        onValueChange = { newSubject = it },
                        label = { Text("科目 / 分类（可选）") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newDuration,
                        onValueChange = { newDuration = it.filter(Char::isDigit).take(3) },
                        label = { Text("预计用时（分钟）") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    TextButton(
                        onClick = {
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    newHour = hour
                                    newMinute = minute
                                },
                                newHour,
                                newMinute,
                                true
                            ).show()
                        }
                    ) {
                        Text(
                            "计划时间  " + String.format(Locale.getDefault(), "%02d:%02d", newHour, newMinute),
                            color = Ice
                        )
                    }
                    TextButton(
                        onClick = {
                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    newYear = year
                                    newMonth = month
                                    newDay = day
                                },
                                newYear,
                                newMonth,
                                newDay
                            ).show()
                        }
                    ) {
                        val selectedDate = Calendar.getInstance().apply {
                            set(newYear, newMonth, newDay)
                        }.time
                        Text(
                            "计划日期  " + SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(selectedDate),
                            color = Ice
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    enabled = newTitle.isNotBlank(),
                    onClick = {
                        val scheduledAtMillis = Calendar.getInstance().apply {
                            set(Calendar.YEAR, newYear)
                            set(Calendar.MONTH, newMonth)
                            set(Calendar.DAY_OF_MONTH, newDay)
                            set(Calendar.HOUR_OF_DAY, newHour)
                            set(Calendar.MINUTE, newMinute)
                            set(Calendar.SECOND, 0)
                            set(Calendar.MILLISECOND, 0)
                        }.timeInMillis
                        onAddTask(newTitle.trim(), newSubject.trim(), scheduledAtMillis, newDuration.toIntOrNull()?.coerceAtLeast(5) ?: 60)
                        newTitle = ""
                        newSubject = ""
                        newDuration = "60"
                        showAddDialog = false
                    }
                ) { Text("保存", color = Ice) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("取消", color = Muted) }
            }
        )
    }
}

@Composable
private fun TaskRow(task: StudyTaskEntity, onToggle: () -> Unit) {
    val timeLabel = remember(task.scheduledAtMillis) {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(task.scheduledAtMillis))
    }
    Card(colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(timeLabel, color = Ice, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(task.title, color = if (task.isCompleted) Muted else Ink, fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold)
                Text(task.subject.ifBlank { "学习任务" }, color = Muted, fontSize = 10.sp)
            }
            Checkbox(checked = task.isCompleted, onCheckedChange = { onToggle() },
                colors = CheckboxDefaults.colors(checkedColor = Mint, uncheckedColor = Muted))
        }
    }
}


@Composable
private fun VocabularyScreen(
    words: List<VocabularyEntity>,
    onAddWord: (String, String) -> Unit,
    onReviewWord: (VocabularyEntity, Int) -> Unit,
    onAdvanceWordRound: (VocabularyEntity) -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var newTerm by rememberSaveable { mutableStateOf("") }
    var newMeaning by rememberSaveable { mutableStateOf("") }
    var selectedRound by rememberSaveable { mutableIntStateOf(1) }
    val now = System.currentTimeMillis()
    val dueCount = words.count { it.dueAtMillis <= now }
    val maxRound = (words.maxOfOrNull { it.bookRound } ?: 1).coerceAtLeast(1)
    val roundWords = words.filter { it.bookRound == selectedRound }
    val orderedWords = roundWords.sortedBy { it.dueAtMillis }

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF10233B), Space, Space)))
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("N E X U S", color = Ice, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("单词与记忆系统", color = Muted, fontSize = 9.sp)
            }
            Text("＋ 添加单词", color = Ice, fontSize = 11.sp,
                modifier = Modifier.clickable { showAddDialog = true })
        }
        Text("让记忆真正留下来。", color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Text("整本词库轮次与间隔复习分开计算，不会因为见过一次就自动判定掌握。", color = Muted, fontSize = 10.sp, lineHeight = 15.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            (1..maxRound).forEach { round ->
                TextButton(onClick = { selectedRound = round },
                    colors = ButtonDefaults.textButtonColors(contentColor = if (selectedRound == round) Ice else Muted),
                    contentPadding = PaddingValues(horizontal = 9.dp, vertical = 2.dp)) {
                    Text("第 ${round} 轮", fontSize = 10.sp)
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth().padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text("今日待复习", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                    Text("$dueCount", color = Ice, fontSize = 25.sp, fontWeight = FontWeight.Bold)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("词库总量 ${words.size}", color = Muted, fontSize = 11.sp)
                    Text("第 ${selectedRound} 轮待过关 ${roundWords.size} 个", color = Ice, fontSize = 10.sp)
                }
            }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            if (orderedWords.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            if (words.isEmpty()) "这里还没有单词。把今天遇到的第一个生词收进来，NEXUS 会为它安排复习间隔。" else "第 ${selectedRound} 轮暂时没有待过关的词。可以切换轮次，或继续收录新词。",
                            Modifier.padding(17.dp), color = Muted, fontSize = 12.sp, lineHeight = 20.sp
                        )
                    }
                }
            } else {
                items(orderedWords, key = { it.id }) { word ->
                    val isDue = word.dueAtMillis <= now
                    Card(colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth().padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(word.term, color = Ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                            Text(word.meaning, color = Muted, fontSize = 13.sp)
                            Text(
                                if (isDue) "到期复习 · 第 ${word.repetitions + 1} 次"
                                else "下次复习 · " + SimpleDateFormat("MM-dd HH:mm", Locale.getDefault())
                                    .format(Date(word.dueAtMillis)),
                                color = if (isDue) Ice else Muted, fontSize = 10.sp
                            )
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically) {
                                Text("整本词库：第 ${word.bookRound} 轮", color = Muted, fontSize = 9.sp)
                                TextButton(onClick = { onAdvanceWordRound(word) },
                                    contentPadding = PaddingValues(horizontal = 2.dp, vertical = 0.dp)) {
                                    Text("本轮已过 → 第 ${word.bookRound + 1} 轮", color = Ice, fontSize = 9.sp)
                                }
                            }
                            if (isDue) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    TextButton(onClick = { onReviewWord(word, 1) }) {
                                        Text("忘记了", color = Muted, fontSize = 11.sp)
                                    }
                                    TextButton(onClick = { onReviewWord(word, 3) }) {
                                        Text("有点印象", color = Ice, fontSize = 11.sp)
                                    }
                                    TextButton(onClick = { onReviewWord(word, 5) }) {
                                        Text("很熟", color = Mint, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = Panel,
            title = { Text("添加单词", color = Ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newTerm,
                        onValueChange = { newTerm = it },
                        label = { Text("英文单词") },
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = newMeaning,
                        onValueChange = { newMeaning = it },
                        label = { Text("中文释义") },
                        singleLine = true
                    )
                }
            },
            confirmButton = {
                TextButton(
                    enabled = newTerm.isNotBlank() && newMeaning.isNotBlank(),
                    onClick = {
                        onAddWord(newTerm.trim(), newMeaning.trim())
                        newTerm = ""
                        newMeaning = ""
                        showAddDialog = false
                    }
                ) { Text("保存", color = Ice) }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) { Text("取消", color = Muted) }
            }
        )
    }
}


@Composable
private fun MistakeScreen(
    mistakes: List<MistakeEntity>,
    onAddMistake: (String, String, String, String, String, String, String) -> Unit,
    onUpdateMistake: (MistakeEntity) -> Unit,
    onDeleteMistake: (MistakeEntity) -> Unit,
    onExportPaper: () -> Unit
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var editingMistake by remember { mutableStateOf<MistakeEntity?>(null) }
    var deletingMistake by remember { mutableStateOf<MistakeEntity?>(null) }
    var selectedSubject by rememberSaveable { mutableStateOf("全部") }
    var subject by rememberSaveable { mutableStateOf("") }
    var title by rememberSaveable { mutableStateOf("") }
    var question by rememberSaveable { mutableStateOf("") }
    var myAnswer by rememberSaveable { mutableStateOf("") }
    var correctAnswer by rememberSaveable { mutableStateOf("") }
    var analysis by rememberSaveable { mutableStateOf("") }
    var errorCategory by rememberSaveable { mutableStateOf("") }
    var tags by rememberSaveable { mutableStateOf("") }
    val now = System.currentTimeMillis()
    val dueCount = mistakes.count { it.nextReviewAtMillis == null || it.nextReviewAtMillis <= now }
    val subjects = listOf("全部") + mistakes.map { it.subject.ifBlank { "未分类" } }.distinct().sorted()
    val visibleMistakes = if (selectedSubject == "全部") mistakes else mistakes.filter { (it.subject.ifBlank { "未分类" }) == selectedSubject }

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF10233B), Space, Space)))
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("N E X U S", color = Ice, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("错题本", color = Muted, fontSize = 9.sp)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                TextButton(onClick = onExportPaper, enabled = mistakes.isNotEmpty()) {
                    Text("生成 PDF", color = if (mistakes.isNotEmpty()) Ice else Muted, fontSize = 10.sp)
                }
                Text("＋ 添加错题", color = Ice, fontSize = 11.sp,
                    modifier = Modifier.clickable { showDialog = true })
            }
        }
        Text("把错误变成进步线索。", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("已保存 ${mistakes.size} 条 · 今日待重做 ${dueCount} 条", color = Muted, fontSize = 11.sp)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            subjects.take(5).forEach { subject -> FilterChip(selected = selectedSubject == subject, onClick = { selectedSubject = subject }, label = { Text(subject, fontSize = 10.sp) }) }
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            if (mistakes.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "还没有错题记录。把题目和当时的思路记下来，下一次复习就有了抓手。",
                            Modifier.padding(17.dp), color = Muted, fontSize = 12.sp, lineHeight = 20.sp
                        )
                    }
                }
            } else if (visibleMistakes.isEmpty()) {
                item { Text("这个科目暂时没有错题。", color = Muted, modifier = Modifier.padding(16.dp)) }
            } else {
                items(visibleMistakes, key = { it.id }) { mistake ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth().padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(mistake.title, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                            Text(mistake.subject, color = Ice, fontSize = 10.sp)
                            if (mistake.questionText.isNotBlank()) {
                                Text(mistake.questionText, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                            }
                            if (mistake.myAnswer.isNotBlank()) {
                                Text("当时的答案：${mistake.myAnswer}", color = Muted, fontSize = 11.sp, lineHeight = 17.sp)
                            }
                            if (mistake.correctAnswer.isNotBlank()) {
                                Text("参考答案：${mistake.correctAnswer}", color = Mint, fontSize = 11.sp, lineHeight = 17.sp)
                            }
                            if (mistake.errorCategory.isNotBlank()) Text("错因分类：${mistake.errorCategory}", color = Color(0xFFFFC27A), fontSize = 10.sp)
                            if (mistake.knowledgeTags.isNotBlank()) {
                                Text("知识点 / 题型：${mistake.knowledgeTags}", color = Ice, fontSize = 10.sp)
                            }
                            if (mistake.analysis.isNotBlank()) {
                                Divider(color = Color(0xFF2A3B50))
                                Text("错因与正确思路", color = Mint, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                Text(mistake.analysis, color = Ink, fontSize = 12.sp, lineHeight = 18.sp)
                            }
                            val dueAt = mistake.nextReviewAtMillis
                            Text(
                                if (dueAt == null || dueAt <= now) "待重新做题" else "下次回炉 · ${SimpleDateFormat("M月d日", Locale.CHINA).format(Date(dueAt))}",
                                color = if (dueAt == null || dueAt <= now) Ice else Muted,
                                fontSize = 9.sp
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                TextButton(onClick = {
                                    editingMistake = mistake
                                    subject = mistake.subject; title = mistake.title; question = mistake.questionText
                                    myAnswer = mistake.myAnswer; correctAnswer = mistake.correctAnswer
                                    analysis = mistake.analysis; errorCategory = mistake.errorCategory; tags = mistake.knowledgeTags
                                    showDialog = true
                                }) { Text("编辑", color = Ice, fontSize = 9.sp) }
                                TextButton(onClick = { deletingMistake = mistake }) { Text("删除", color = Color(0xFFFF9BA8), fontSize = 9.sp) }
                                TextButton(onClick = {
                                    onUpdateMistake(mistake.copy(nextReviewAtMillis = System.currentTimeMillis() + 86_400_000L))
                                }) { Text("仍不熟 · 明天再做", color = Muted, fontSize = 9.sp) }
                                TextButton(onClick = {
                                    val intervals = listOf(3, 7, 14, 30)
                                    val interval = intervals[mistake.reviewCount.coerceIn(0, intervals.lastIndex)]
                                    onUpdateMistake(mistake.copy(
                                        reviewCount = mistake.reviewCount + 1,
                                        nextReviewAtMillis = System.currentTimeMillis() + interval * 86_400_000L
                                    ))
                                }) { Text("已掌握 · 延后复习", color = Mint, fontSize = 9.sp) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            containerColor = Panel,
            title = { Text(if (editingMistake == null) "记录一道错题" else "编辑错题", color = Ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    Modifier.heightIn(max = 360.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    OutlinedTextField(subject, { subject = it }, label = { Text("科目") }, singleLine = true)
                    val subjectErrorCategories = when {
                        subject.contains("数学") -> listOf("概念不清", "公式定理误用", "建模设参", "分类讨论遗漏", "运算失误", "条件遗漏", "图像转化", "策略选择", "审题偏差")
                        subject.contains("物理") -> listOf("研究对象选择", "受力分析", "过程划分", "物理模型选择", "方程建立", "方向正负", "边界条件", "单位量纲", "图像分析")
                        subject.contains("化学") -> listOf("反应原理", "反应条件遗漏", "方程式书写", "氧化还原", "平衡判断", "实验操作", "守恒关系", "离子反应")
                        subject.contains("生物") -> listOf("概念混淆", "过程顺序", "结构与功能", "实验变量", "遗传推理", "图表读取", "因果关系", "术语表达")
                        subject.contains("语文") -> listOf("审题偏差", "文本依据不足", "结构组织", "术语使用", "要点遗漏", "表达不完整")
                        subject.contains("英语") -> listOf("词义辨析", "语法结构", "句法分析", "上下文衔接", "定位偏差", "推断过度", "搭配错误")
                        else -> emptyList()
                    }
                    if (subjectErrorCategories.isNotEmpty()) {
                        Text("学科错因分类", color = Ice, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                            subjectErrorCategories.forEach { category ->
                                FilterChip(selected = errorCategory == category, onClick = { errorCategory = category }, label = { Text(category, fontSize = 9.sp) })
                            }
                        }
                    }
                    OutlinedTextField(errorCategory, { errorCategory = it }, label = { Text("错因分类（可自行填写）") }, singleLine = true)
                    OutlinedTextField(title, { title = it }, label = { Text("简短标题") }, singleLine = true)
                    OutlinedTextField(
                        question, { question = it }, label = { Text("题目 / 错误过程") },
                        minLines = 2, maxLines = 4
                    )
                    OutlinedTextField(myAnswer, { myAnswer = it }, label = { Text("当时的答案 / 错误过程") }, minLines = 2, maxLines = 3)
                    OutlinedTextField(correctAnswer, { correctAnswer = it }, label = { Text("参考答案") }, minLines = 2, maxLines = 3)
                    OutlinedTextField(
                        analysis, { analysis = it }, label = { Text("错因与正确思路") },
                        minLines = 2, maxLines = 4
                    )
                    OutlinedTextField(tags, { tags = it }, label = { Text("知识点 / 题型标签") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(
                    enabled = title.isNotBlank(),
                    onClick = {
                        val existing = editingMistake
                        if (existing == null) onAddMistake(subject.trim(), title.trim(), question.trim(), myAnswer.trim(), correctAnswer.trim(), analysis.trim(), errorCategory.trim(), tags.trim())
                        else onUpdateMistake(existing.copy(subject = subject.trim(), title = title.trim(), questionText = question.trim(), myAnswer = myAnswer.trim(), correctAnswer = correctAnswer.trim(), analysis = analysis.trim(), errorCategory = errorCategory.trim(), knowledgeTags = tags.trim(), updatedAtMillis = System.currentTimeMillis()))
                        editingMistake = null
                        subject = ""
                        title = ""
                        question = ""
                        myAnswer = ""
                        correctAnswer = ""
                        analysis = ""
                        errorCategory = ""
                        tags = ""
                        showDialog = false
                    }
                ) { Text("保存", color = Ice) }
            },
            dismissButton = {
                TextButton(onClick = { showDialog = false; editingMistake = null; subject = ""; title = ""; question = ""; myAnswer = ""; correctAnswer = ""; analysis = ""; errorCategory = ""; tags = "" }) { Text("取消", color = Muted) }
            }
        )
    }
    if (deletingMistake != null) {
        AlertDialog(onDismissRequest = { deletingMistake = null }, containerColor = Panel,
            title = { Text("删除这道错题？", color = Ink) },
            text = { Text("删除后，这条错题及其复习安排将从错题本移除。", color = Muted) },
            confirmButton = { TextButton(onClick = { deletingMistake?.let(onDeleteMistake); deletingMistake = null }) { Text("确认删除", color = Color(0xFFFF9BA8)) } },
            dismissButton = { TextButton(onClick = { deletingMistake = null }) { Text("保留", color = Ice) } }
        )
    }

}

@Composable
private fun MemoryScreen(
    entries: List<LearningMemoryEntity>,
    onAddMemory: (String, String, String) -> Unit,
    onUpdateMemory: (LearningMemoryEntity) -> Unit,
    onDeleteMemory: (LearningMemoryEntity) -> Unit
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }
    var editingEntry by remember { mutableStateOf<LearningMemoryEntity?>(null) }
    var deletingEntry by remember { mutableStateOf<LearningMemoryEntity?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var category by rememberSaveable { mutableStateOf("学习策略") }
    var title by rememberSaveable { mutableStateOf("") }
    var content by rememberSaveable { mutableStateOf("") }
    val visibleEntries = entries.filter {
        val query = searchQuery.trim()
        query.isBlank() || it.title.contains(query, true) ||
            it.content.contains(query, true) || it.category.contains(query, true) ||
            it.tags.contains(query, true)
    }
    fun beginEdit(entry: LearningMemoryEntity) {
        editingEntry = entry
        category = entry.category
        title = entry.title
        content = entry.content
        showDialog = true
    }
    fun closeEditor() {
        showDialog = false
        editingEntry = null
        category = "学习策略"
        title = ""
        content = ""
    }

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF10233B), Space, Space)))
            .padding(horizontal = 20.dp, vertical = 22.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("N E X U S", color = Ice, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("学习知识库", color = Muted, fontSize = 9.sp)
            }
            Text("＋ 添加记录", color = Ice, fontSize = 11.sp,
                modifier = Modifier.clickable { closeEditor(); showDialog = true })
        }
        Text("保存真正重要的知识。", color = Ink, fontSize = 25.sp, fontWeight = FontWeight.Bold)
        Text("已保存 ${entries.size} 条学习记录", color = Muted, fontSize = 11.sp)
        OutlinedTextField(
            value = searchQuery, onValueChange = { searchQuery = it },
            modifier = Modifier.fillMaxWidth(), singleLine = true,
            placeholder = { Text("搜索标题、内容或分类…", color = Muted) },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Ice, unfocusedBorderColor = Color(0xFF31465E),
                focusedTextColor = Ink, unfocusedTextColor = Ink, cursorColor = Ice
            )
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
            if (visibleEntries.isEmpty()) {
                item {
                    Card(colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            if (entries.isEmpty()) "这里可以保存学习策略、阶段目标、薄弱点和你希望 NEXUS 记住的学习偏好。"
                            else "没有找到匹配的学习记录。",
                            Modifier.padding(17.dp), color = Muted, fontSize = 12.sp, lineHeight = 20.sp
                        )
                    }
                }
            } else {
                items(visibleEntries, key = { it.id }) { entry ->
                    Card(colors = CardDefaults.cardColors(containerColor = Panel),
                        shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth().padding(15.dp),
                            verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text(entry.category, color = Ice, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            Text(entry.title, color = Ink, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                            Text(entry.content, color = Muted, fontSize = 12.sp, lineHeight = 18.sp)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                                TextButton(onClick = { beginEdit(entry) }) { Text("编辑", color = Ice, fontSize = 10.sp) }
                                TextButton(onClick = { deletingEntry = entry }) { Text("删除", color = Color(0xFFFF9BA8), fontSize = 10.sp) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        AlertDialog(
            onDismissRequest = { closeEditor() },
            containerColor = Panel,
            title = { Text(if (editingEntry == null) "保存一条学习记忆" else "编辑学习记忆", color = Ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(
                    Modifier.heightIn(max = 340.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    OutlinedTextField(category, { category = it }, label = { Text("分类") }, singleLine = true)
                    OutlinedTextField(title, { title = it }, label = { Text("标题") }, singleLine = true)
                    OutlinedTextField(content, { content = it }, label = { Text("内容") }, minLines = 3, maxLines = 5)
                }
            },
            confirmButton = {
                TextButton(enabled = title.isNotBlank() && content.isNotBlank(), onClick = {
                    val existing = editingEntry
                    if (existing == null) onAddMemory(category.trim(), title.trim(), content.trim())
                    else onUpdateMemory(existing.copy(category = category.trim(), title = title.trim(), content = content.trim()))
                    closeEditor()
                }) { Text("保存", color = Ice) }
            },
            dismissButton = { TextButton(onClick = { closeEditor() }) { Text("取消", color = Muted) } }
        )
    }
    if (deletingEntry != null) {
        AlertDialog(
            onDismissRequest = { deletingEntry = null },
            containerColor = Panel,
            title = { Text("删除这条学习记忆？", color = Ink) },
            text = { Text("删除后无法从知识库恢复。", color = Muted) },
            confirmButton = {
                TextButton(onClick = { deletingEntry?.let(onDeleteMemory); deletingEntry = null }) {
                    Text("确认删除", color = Color(0xFFFF9BA8))
                }
            },
            dismissButton = { TextButton(onClick = { deletingEntry = null }) { Text("保留", color = Ice) } }
        )
    }
}


private fun dayKey(timestampMillis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(timestampMillis))

@Composable
private fun PlanScreen(
    tasks: List<StudyTaskEntity>,
    activeSession: StudySessionEntity?,
    studySessions: List<StudySessionEntity>,
    dailyReviews: List<DailyReviewEntity>,
    weeklyReviews: List<WeeklyReviewEntity>,
    sixWeekGoals: List<SixWeekGoalEntity>,
    rollingBlocks: List<RollingStudyBlockEntity>,
    words: List<VocabularyEntity>,
    languageItems: List<LanguageItemEntity>,
    recitationSegments: List<RecitationSegmentEntity>,
    mistakes: List<MistakeEntity>,
    onOpenGoals: () -> Unit,
    onOpenWords: () -> Unit,
    onOpenLanguage: () -> Unit,
    onOpenRecitation: () -> Unit,
    onOpenMistakes: () -> Unit,
    onOpenMemory: () -> Unit,
    onOpenRolling: () -> Unit,
    onOpenExams: () -> Unit,
    onToggle: (StudyTaskEntity) -> Unit,
    onUpdate: (StudyTaskEntity) -> Unit,
    onDelete: (StudyTaskEntity) -> Unit,
    onDuplicate: (StudyTaskEntity) -> Unit,
    onStartSession: (StudyTaskEntity) -> Unit,
    onPauseSession: (StudySessionEntity) -> Unit,
    onResumeSession: (StudySessionEntity) -> Unit,
    onFinishSession: (StudySessionEntity) -> Unit,
    onSaveDailyReview: (String, String, String, String) -> Unit,
    onSaveWeeklyReview: (String, String, String, String) -> Unit,
    onGoHome: () -> Unit,
    onOpenAgent: () -> Unit
) {
    var timelineExpanded by rememberSaveable { mutableStateOf(true) }
    var weekOffset by rememberSaveable { mutableIntStateOf(0) }
    var dailyCapacityHours by rememberSaveable { mutableIntStateOf(8) }
    var editingTask by remember { mutableStateOf<StudyTaskEntity?>(null) }
    var showDeleteConfirm by remember { mutableStateOf<StudyTaskEntity?>(null) }
    var statusTask by remember { mutableStateOf<StudyTaskEntity?>(null) }
    var reviewDateKey by rememberSaveable { mutableStateOf<String?>(null) }
    var weeklyReviewOpen by rememberSaveable { mutableStateOf(false) }
    val context = LocalContext.current
    var clockNow by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(activeSession?.id, activeSession?.isPaused) {
        while (activeSession != null && !activeSession.isPaused) {
            clockNow = System.currentTimeMillis()
            delay(1_000)
        }
    }
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000)
            clockNow = System.currentTimeMillis()
        }
    }
    fun sessionElapsed(session: StudySessionEntity): Long =
        session.accumulatedMillis + if (session.isPaused) 0L else
            (clockNow - (session.startedAtMillis ?: clockNow)).coerceAtLeast(0L)
    fun formatElapsed(millis: Long): String {
        val totalSeconds = millis / 1_000L
        return "%02d:%02d:%02d".format(totalSeconds / 3600, (totalSeconds % 3600) / 60, totalSeconds % 60)
    }
    val weekStart = remember(weekOffset) {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            val daysSinceMonday = (get(Calendar.DAY_OF_WEEK) + 5) % 7
            add(Calendar.DAY_OF_YEAR, -daysSinceMonday)
            add(Calendar.WEEK_OF_YEAR, weekOffset)
        }
    }
    val weekEnd = (weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 7) }
    val startMillis = weekStart.timeInMillis
    val endMillis = weekEnd.timeInMillis
    val weekTasks = tasks.filter { it.scheduledAtMillis >= startMillis && it.scheduledAtMillis < endMillis }
        .sortedBy { it.scheduledAtMillis }
    val completed = weekTasks.count { it.isCompleted || it.status == "COMPLETED" }
    val inProgressCount = weekTasks.count { it.status == "IN_PROGRESS" }
    val partialCount = weekTasks.count { it.status == "PARTIAL" }
    val deferredCount = weekTasks.count { it.status == "DEFERRED" }
    val overdueCount = weekTasks.count { task ->
        !task.isCompleted && task.status !in listOf("COMPLETED", "DEFERRED") &&
            task.scheduledAtMillis + task.durationMinutes.coerceAtLeast(1) * 60_000L < System.currentTimeMillis()
    }
    val totalMinutes = weekTasks.sumOf { it.durationMinutes }
    val subjectMinutes = weekTasks.groupBy { it.subject.ifBlank { "未分类" } }
        .mapValues { (_, subjectTasks) -> subjectTasks.sumOf { it.durationMinutes } }
        .entries.sortedByDescending { it.value }
    val maxSubjectMinutes = subjectMinutes.maxOfOrNull { it.value }?.coerceAtLeast(1) ?: 1
    val actualMillis = studySessions.filter { session -> session.createdAtMillis >= startMillis && session.createdAtMillis < endMillis }.sumOf { it.accumulatedMillis }
    val actualMinutes = actualMillis / 60_000L
    val conflictingTaskIds = remember(weekTasks) {
        weekTasks.filter { task ->
            val duration = task.durationMinutes.coerceAtLeast(1) * 60_000L
            weekTasks.any { other ->
                other.id != task.id &&
                    other.scheduledAtMillis < task.scheduledAtMillis + duration &&
                    other.scheduledAtMillis + other.durationMinutes.coerceAtLeast(1) * 60_000L > task.scheduledAtMillis
            }
        }.map { it.id }.toSet()
    }
    val dateFormat = remember { SimpleDateFormat("M月d日", Locale.CHINA) }
    val weekLabel = "${dateFormat.format(Date(startMillis))} - ${dateFormat.format(Date(endMillis - 1))}"
    val dueReviewGoals = remember(sixWeekGoals, clockNow) {
        GoalReviewPlanner.dueGoals(
            sixWeekGoals.map { goal ->
                GoalReviewCandidate(
                    goalId = goal.id,
                    subject = goal.subject,
                    module = goal.module,
                    dueAtMillis = goal.nextReviewAtMillis
                )
            },
            clockNow
        )
    }
    val dueWords = remember(words, clockNow) { words.count { it.dueAtMillis <= clockNow } }
    val dueLanguageItems = remember(languageItems, clockNow) { languageItems.count { it.dueAtMillis <= clockNow } }
    val dueRecitationSegments = remember(recitationSegments, clockNow) {
        // Mastery changes the review interval, not whether a segment is reviewed again.
        // Always trust the persisted schedule so mastered segments return after 3/7/14 days.
        recitationSegments.count { it.nextReviewAtMillis <= clockNow }
    }
    val dueMistakes = remember(mistakes, clockNow) {
        mistakes.count { it.nextReviewAtMillis == null || it.nextReviewAtMillis <= clockNow }
    }
    val dueRollingBlocks = remember(rollingBlocks, clockNow) {
        rollingBlocks.filterNot { it.isPaused || it.mastery == "MASTERED" }
            .filter { it.nextDueAtMillis == null || it.nextDueAtMillis <= clockNow }
    }

    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF10233B), Space, Space)))
            .padding(horizontal = 18.dp, vertical = 18.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("N E X U S", color = Ice, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("STUDY TIMELINE", color = Muted, fontSize = 9.sp, letterSpacing = 1.2.sp)
            }
            Text("＋ 添加任务", color = Ice, fontSize = 11.sp, modifier = Modifier.clickable(onClick = onGoHome))
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("学习工具", color = Muted, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onOpenWords, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("词库", color = Ice, fontSize = 10.sp) }
                    TextButton(onClick = onOpenMistakes, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("错题本", color = Ice, fontSize = 10.sp) }
                    TextButton(onClick = onOpenMemory, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("知识库", color = Ice, fontSize = 10.sp) }
                    TextButton(onClick = onOpenAgent, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("AI 对话", color = Ice, fontSize = 10.sp) }
                    TextButton(onClick = onOpenExams, contentPadding = PaddingValues(horizontal = 4.dp)) { Text("试卷分析", color = Ice, fontSize = 10.sp) }
                }
            }
        }
        if (dueReviewGoals.isNotEmpty() || dueRollingBlocks.isNotEmpty() || dueWords > 0 || dueLanguageItems > 0 || dueRecitationSegments > 0 || dueMistakes > 0) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF30283A)),
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("今日复习队列", color = Color(0xFFFFD49A), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    if (dueReviewGoals.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("旧专题复测 · ${dueReviewGoals.size} 个", color = Ink, fontSize = 11.sp)
                                dueReviewGoals.take(3).forEach { item ->
                                    Text("• ${item.subject} / ${item.module}", color = Muted, fontSize = 10.sp, maxLines = 1)
                                }
                                if (dueReviewGoals.size > 3) Text("另有 ${dueReviewGoals.size - 3} 个板块", color = Muted, fontSize = 9.sp)
                            }
                            TextButton(onClick = onOpenGoals) { Text("去复测 ›", color = Ice, fontSize = 10.sp) }
                        }
                    }
                    if (dueRollingBlocks.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("滚动专题 · ${dueRollingBlocks.size} 个", color = Ink, fontSize = 11.sp)
                                dueRollingBlocks.take(3).forEach { item ->
                                    Text("• ${item.subject} / ${item.title}", color = Muted, fontSize = 10.sp, maxLines = 1)
                                }
                                if (dueRollingBlocks.size > 3) Text("另有 ${dueRollingBlocks.size - 3} 个板块", color = Muted, fontSize = 9.sp)
                            }
                            TextButton(onClick = onOpenRolling) { Text("去学习 ›", color = Ice, fontSize = 10.sp) }
                        }
                    }
                    if (dueWords > 0) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("单词到期 · $dueWords 个", color = Ink, fontSize = 11.sp)
                            TextButton(onClick = onOpenWords) { Text("去抽查 ›", color = Ice, fontSize = 10.sp) }
                        }
                    }

                    if (dueLanguageItems > 0) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("英语抽查 · $dueLanguageItems 条", color = Ink, fontSize = 11.sp)
                            TextButton(onClick = onOpenLanguage) { Text("去抽查 ›", color = Ice, fontSize = 10.sp) }
                        }
                    }
                    if (dueRecitationSegments > 0) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("古诗文背诵 · $dueRecitationSegments 个意群", color = Ink, fontSize = 11.sp)
                            TextButton(onClick = onOpenRecitation) { Text("去抽查 ›", color = Ice, fontSize = 10.sp) }
                        }
                    }
                    if (dueMistakes > 0) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text("错题回炉 · $dueMistakes 道", color = Ink, fontSize = 11.sp)
                            TextButton(onClick = onOpenMistakes) { Text("去重做 ›", color = Ice, fontSize = 10.sp) }
                        }
                    }
                }
            }
        }
        Text("你的时间线", color = Ink, fontSize = 21.sp, fontWeight = FontWeight.SemiBold)
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = { weekOffset-- }) { Text("‹ 上一周", color = Ice) }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(if (weekOffset == 0) "本周" else if (weekOffset < 0) "过去" else "未来",
                    color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(weekLabel, color = Muted, fontSize = 10.sp)
            }
            TextButton(onClick = { weekOffset++ }) { Text("下一周 ›", color = Ice) }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(17.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("本周执行情况", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("$completed / ${weekTasks.size} 项完成", color = Ice, fontSize = 11.sp)
                        TextButton(onClick = { weeklyReviewOpen = true }, contentPadding = PaddingValues(start = 6.dp, end = 0.dp)) {
                            Text(if (weeklyReviews.any { it.weekStartKey == dayKey(startMillis) }) "查看周复盘" else "周复盘", color = Ice, fontSize = 10.sp)
                        }
                    }
                }
                LinearProgressIndicator(
                    progress = { if (weekTasks.isEmpty()) 0f else completed.toFloat() / weekTasks.size },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = Mint, trackColor = Color(0xFF293B50)
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("计划任务：${weekTasks.size} 项", color = Muted, fontSize = 10.sp)
                    Text("预计：${totalMinutes / 60}小时${totalMinutes % 60}分", color = Muted, fontSize = 10.sp)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("实际学习：${actualMinutes / 60}小时${actualMinutes % 60}分钟", color = Mint, fontSize = 10.sp)
                    Text("已记录 ${studySessions.count { it.endedAtMillis != null && it.endedAtMillis >= startMillis && it.endedAtMillis < endMillis }} 段", color = Muted, fontSize = 10.sp)
                }
                Text(
                    "进行中 $inProgressCount · 部分完成 $partialCount · 已延期 $deferredCount · 逾期未处理 $overdueCount",
                    color = if (overdueCount > 0) Color(0xFFFFB0B8) else Muted,
                    fontSize = 9.sp
                )
                Divider(color = Color(0xFF263A50))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("每日计划负荷上限", color = Muted, fontSize = 10.sp)
                    Text("$dailyCapacityHours 小时", color = Ice, fontSize = 10.sp)
                }
                Slider(
                    value = dailyCapacityHours.toFloat(),
                    onValueChange = { dailyCapacityHours = it.toInt().coerceIn(1, 14) },
                    valueRange = 1f..14f,
                    steps = 12
                )
                val overloadedDays = (0..6).map { offset ->
                    val start = (weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset) }.timeInMillis
                    val end = (weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, offset + 1) }.timeInMillis
                    weekTasks.filter { it.scheduledAtMillis >= start && it.scheduledAtMillis < end }.sumOf { it.durationMinutes }
                }.count { it > dailyCapacityHours * 60 }
                Text(
                    if (overloadedDays == 0) "本周没有超过每日负荷上限的日期。" else "有 $overloadedDays 天超过设定上限，可考虑调整任务时段或顺延。",
                    color = if (overloadedDays == 0) Mint else Color(0xFFFFB0B8),
                    fontSize = 9.sp
                )
            }
        }
        Card(
            colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(17.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("本周各科投入", color = Ink, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                if (subjectMinutes.isEmpty()) {
                    Text("安排任务并标注科目后，这里会显示各科计划用时。", color = Muted, fontSize = 10.sp)
                } else {
                    subjectMinutes.take(6).forEach { (subject, minutes) ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text(subject, color = Muted, fontSize = 10.sp, modifier = Modifier.width(52.dp), maxLines = 1)
                            LinearProgressIndicator(
                                progress = { minutes.toFloat() / maxSubjectMinutes },
                                modifier = Modifier.weight(1f).height(5.dp),
                                color = Ice,
                                trackColor = Color(0xFF293B50)
                            )
                            Text("${minutes / 60}h${minutes % 60}m", color = Ink, fontSize = 9.sp)
                        }
                    }
                }
                Text("这是计划时长分布，不代表掌握程度。", color = Muted, fontSize = 9.sp)
            }
        }
        if (conflictingTaskIds.isNotEmpty()) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF382637)),
                shape = RoundedCornerShape(13.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text("发现时间安排冲突", color = Color(0xFFFFB0B8), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text("${conflictingTaskIds.size} 项任务与其他任务的预计用时重叠。请编辑时间或顺延任务，避免计划排得过满。",
                        color = Ink, fontSize = 10.sp, lineHeight = 15.sp)
                }
            }
        }
        activeSession?.let { session ->
            val sessionTask = tasks.firstOrNull { it.id == session.taskId }
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF16334A)),
                shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text(if (session.isPaused) "学习已暂停" else "正在学习", color = Ice, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    Text(sessionTask?.title ?: "学习任务", color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text(formatElapsed(sessionElapsed(session)), color = Mint, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (session.isPaused) TextButton(onClick = { onResumeSession(session) }) { Text("继续", color = Ice) }
                        else TextButton(onClick = { onPauseSession(session) }) { Text("暂停", color = Ice) }
                        TextButton(onClick = { onFinishSession(session) }) { Text("结束并记录", color = Mint) }
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth().clickable { timelineExpanded = !timelineExpanded },
            horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("时间线", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
            Text(if (timelineExpanded) "收起  ⌃" else "展开  ⌄", color = Ice, fontSize = 10.sp)
        }
        if (timelineExpanded) {
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.weight(1f)) {
            items((0..6).toList(), key = { it }) { dayOffset ->
                val day = (weekStart.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, dayOffset) }
                val dayStart = day.timeInMillis
                val nextDay = (day.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
                val dayTasks = weekTasks.filter { it.scheduledAtMillis >= dayStart && it.scheduledAtMillis < nextDay }
                val daySessions = studySessions.filter { session ->
                    session.createdAtMillis >= dayStart && session.createdAtMillis < nextDay
                }
                val activeForDay = activeSession?.takeIf { session -> session.createdAtMillis >= dayStart && session.createdAtMillis < nextDay }
                val dayActualMinutes = (daySessions.sumOf { it.accumulatedMillis } +
                    (activeForDay?.let { sessionElapsed(it) } ?: 0L)) / 60_000L
                val dayPlannedMinutes = dayTasks.sumOf { it.durationMinutes }
                val isOverloaded = dayPlannedMinutes > dailyCapacityHours * 60
                val dayLabel = SimpleDateFormat("M月d日  EEEE", Locale.CHINA).format(day.time)
                Card(colors = CardDefaults.cardColors(containerColor = Panel),
                    shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically) {
                            Text(dayLabel, color = Ice, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            if (isOverloaded) {
                                Text("超出上限", color = Color(0xFFFFB0B8), fontSize = 9.sp)
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("${dayTasks.count { it.isCompleted || it.status == "COMPLETED" }}/${dayTasks.size} 完成", color = Muted, fontSize = 10.sp)
                                TextButton(onClick = { reviewDateKey = dayKey(dayStart) },
                                    contentPadding = PaddingValues(horizontal = 3.dp, vertical = 0.dp)) {
                                    Text(if (dailyReviews.any { it.dateKey == dayKey(dayStart) }) "查看复盘" else "复盘", color = Ice, fontSize = 9.sp)
                                }
                            }
                        }
                        Text(
                            "计划 ${dayPlannedMinutes} 分钟  ·  实际 ${dayActualMinutes} 分钟",
                            color = if (dayActualMinutes > 0) Mint else Muted,
                            fontSize = 9.sp
                        )
                        if (dayTasks.isEmpty()) {
                            Text("暂无安排", color = Muted, fontSize = 10.sp, modifier = Modifier.padding(vertical = 5.dp))
                        } else {
                            dayTasks.forEach { task ->
                                Row(verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Text(SimpleDateFormat("HH:mm", Locale.CHINA).format(Date(task.scheduledAtMillis)),
                                        color = if (task.id in conflictingTaskIds) Color(0xFFFFA1AA) else Ice,
                                        fontSize = 10.sp, modifier = Modifier.width(42.dp))
                                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(task.title, color = if (task.isCompleted || task.status == "COMPLETED") Muted else Ink,
                                            fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                        val isOverdue = !task.isCompleted && task.status !in listOf("COMPLETED", "DEFERRED") &&
                                            task.scheduledAtMillis + task.durationMinutes.coerceAtLeast(1) * 60_000L < System.currentTimeMillis()
                                        val statusLabel = when {
                                            task.isCompleted || task.status == "COMPLETED" -> "已完成"
                                            task.status == "IN_PROGRESS" -> "进行中"
                                            task.status == "PARTIAL" -> "部分完成"
                                            task.status == "DEFERRED" -> "已延期"
                                            isOverdue -> "逾期未处理"
                                            else -> "待开始"
                                        }
                                        Text(statusLabel, color = when (statusLabel) {
                                            "已完成" -> Mint
                                            "逾期未处理" -> Color(0xFFFFA1AA)
                                            "进行中" -> Ice
                                            else -> Muted
                                        }, fontSize = 9.sp)
                                        if (task.id in conflictingTaskIds) {
                                            Text("时间冲突", color = Color(0xFFFFA1AA), fontSize = 9.sp)
                                        }
                                        Text(listOf(task.subject.ifBlank { "自主学习" },
                                            if (task.durationMinutes > 0) "${task.durationMinutes} 分钟" else "").filter { it.isNotBlank() }.joinToString(" · "),
                                            color = Muted, fontSize = 9.sp)
                                    }
                                    TextButton(onClick = { statusTask = task }, contentPadding = PaddingValues(horizontal = 3.dp, vertical = 0.dp)) {
                                        Text("状态", color = Muted, fontSize = 9.sp)
                                    }
                                    TextButton(onClick = { editingTask = task }, contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp)) {
                                        Text("编辑", color = Ice, fontSize = 10.sp)
                                    }
                                    TextButton(
                                        onClick = { onDuplicate(task) },
                                        contentPadding = PaddingValues(horizontal = 3.dp, vertical = 0.dp)
                                    ) { Text("复制", color = Ice, fontSize = 9.sp) }
                                    TextButton(
                                        onClick = {
                                            onUpdate(task.copy(
                                                scheduledAtMillis = task.scheduledAtMillis + 24L * 60L * 60L * 1000L,
                                                updatedAtMillis = System.currentTimeMillis()
                                            ))
                                        },
                                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)
                                    ) { Text("顺延一天", color = Muted, fontSize = 9.sp) }
                                    if (!task.isCompleted && activeSession == null) {
                                        TextButton(onClick = { onStartSession(task) },
                                            contentPadding = PaddingValues(horizontal = 4.dp, vertical = 0.dp)) {
                                            Text("开始", color = Mint, fontSize = 9.sp)
                                        }
                                    }
                                    Checkbox(checked = task.isCompleted, onCheckedChange = { onToggle(task) },
                                        colors = CheckboxDefaults.colors(checkedColor = Mint, uncheckedColor = Muted))
                                }
                            }
                        }
                    }
                }
            }
        }
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = Panel),
                shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth().weight(1f)
                    .clickable { timelineExpanded = true }) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("时间线已收起 · 点击展开", color = Muted, fontSize = 11.sp)
                }
            }
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel2),
            shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenAgent)) {
            Row(Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("✦", color = Ice, fontSize = 18.sp)
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text("问 NEXUS", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("调整日程 · 拆解任务 · 复习答疑", color = Muted, fontSize = 9.sp)
                }
                Text("进入  ›", color = Ice, fontSize = 10.sp)
            }
        }
    }

    editingTask?.let { task ->
        var title by remember(task.id) { mutableStateOf(task.title) }
        var subject by remember(task.id) { mutableStateOf(task.subject) }
        var duration by remember(task.id) { mutableStateOf(task.durationMinutes.toString()) }
        var scheduledAt by remember(task.id) { mutableLongStateOf(task.scheduledAtMillis) }
        AlertDialog(
            onDismissRequest = { editingTask = null },
            containerColor = Panel,
            title = { Text("编辑学习任务", color = Ink, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    OutlinedTextField(title, { title = it }, label = { Text("任务内容") }, singleLine = true)
                    OutlinedTextField(subject, { subject = it }, label = { Text("科目 / 分类") }, singleLine = true)
                    OutlinedTextField(
                        duration, { duration = it.filter(Char::isDigit).take(3) },
                        label = { Text("预计用时（分钟）") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = {
                            val calendar = Calendar.getInstance().apply { timeInMillis = scheduledAt }
                            DatePickerDialog(
                                context,
                                { _, year, month, day ->
                                    calendar.set(Calendar.YEAR, year)
                                    calendar.set(Calendar.MONTH, month)
                                    calendar.set(Calendar.DAY_OF_MONTH, day)
                                    scheduledAt = calendar.timeInMillis
                                },
                                calendar.get(Calendar.YEAR),
                                calendar.get(Calendar.MONTH),
                                calendar.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }) { Text("修改日期", color = Ice, fontSize = 10.sp) }
                        TextButton(onClick = {
                            val calendar = Calendar.getInstance().apply { timeInMillis = scheduledAt }
                            TimePickerDialog(
                                context,
                                { _, hour, minute ->
                                    calendar.set(Calendar.HOUR_OF_DAY, hour)
                                    calendar.set(Calendar.MINUTE, minute)
                                    scheduledAt = calendar.timeInMillis
                                },
                                calendar.get(Calendar.HOUR_OF_DAY),
                                calendar.get(Calendar.MINUTE),
                                true
                            ).show()
                        }) { Text("修改时间", color = Ice, fontSize = 10.sp) }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = title.isNotBlank(), onClick = {
                    onUpdate(task.copy(
                        title = title.trim(),
                        subject = subject.trim(),
                        durationMinutes = duration.toIntOrNull()?.coerceAtLeast(5) ?: task.durationMinutes,
                        scheduledAtMillis = scheduledAt
                    ))
                    editingTask = null
                }) { Text("保存修改", color = Ice) }
            },
            dismissButton = {
                Row {
                    TextButton(onClick = { showDeleteConfirm = task; editingTask = null }) {
                        Text("删除任务", color = Color(0xFFFF8295))
                    }
                    TextButton(onClick = { editingTask = null }) { Text("取消", color = Muted) }
                }
            }
        )
    }
    reviewDateKey?.let { key ->
        val review = dailyReviews.firstOrNull { it.dateKey == key }
        val reviewDayTasks = tasks.filter { dayKey(it.scheduledAtMillis) == key }
        val reviewDaySessions = studySessions.filter { dayKey(it.createdAtMillis) == key }
        val reviewActualMinutes = reviewDaySessions.sumOf { it.accumulatedMillis } / 60_000L
        val reviewCompleted = reviewDayTasks.count { it.isCompleted || it.status == "COMPLETED" }
        val reviewPartial = reviewDayTasks.count { it.status == "PARTIAL" }
        val reviewDeferred = reviewDayTasks.count { it.status == "DEFERRED" }
        var wins by rememberSaveable(key) { mutableStateOf(review?.wins.orEmpty()) }
        var blockers by rememberSaveable(key) { mutableStateOf(review?.blockers.orEmpty()) }
        var nextStep by rememberSaveable(key) { mutableStateOf(review?.nextStep.orEmpty()) }
        AlertDialog(
            onDismissRequest = { reviewDateKey = null },
            containerColor = Panel,
            title = { Text("${key} · 每日复盘", color = Ink) },
            text = {
                Column(
                    Modifier.heightIn(max = 430.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp)
                ) {
                    Text(
                        "任务 ${reviewCompleted}/${reviewDayTasks.size} 完成 · 部分完成 ${reviewPartial} · 已延期 ${reviewDeferred}",
                        color = Ice, fontSize = 11.sp
                    )
                    Text("实际学习 ${reviewActualMinutes} 分钟 · 预计 ${reviewDayTasks.sumOf { it.durationMinutes }} 分钟",
                        color = Mint, fontSize = 11.sp)
                    val unfinished = reviewDayTasks.filter { !it.isCompleted && it.status != "COMPLETED" }
                    if (unfinished.isNotEmpty()) {
                        Text("尚未完成", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        unfinished.forEach { Text("• ${it.title}", color = Muted, fontSize = 10.sp) }
                    }
                    Divider(color = Color(0xFF293B50))
                    Text("今天哪些安排有效？", color = Ice, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = wins, onValueChange = { wins = it },
                        modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 3,
                        placeholder = { Text("例如：先做阅读再整理词块，效率更好") }
                    )
                    Text("卡在哪里？", color = Ice, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = blockers, onValueChange = { blockers = it },
                        modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 3,
                        placeholder = { Text("记录具体阻碍，不必给自己打分") }
                    )
                    Text("明天准备怎样调整？", color = Ice, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(
                        value = nextStep, onValueChange = { nextStep = it },
                        modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 3,
                        placeholder = { Text("把未完成任务拆小、调整时间或减少冲突") }
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    onSaveDailyReview(key, wins.trim(), blockers.trim(), nextStep.trim())
                    reviewDateKey = null
                }) { Text("保存复盘", color = Ice) }
            },
            dismissButton = {
                TextButton(onClick = { reviewDateKey = null }) { Text("关闭", color = Muted) }
            }
        )
    }

    if (weeklyReviewOpen) {
        val weekKey = dayKey(startMillis)
        val saved = weeklyReviews.firstOrNull { it.weekStartKey == weekKey }
        val weekSessionMillis = studySessions
            .filter {
                it.id != activeSession?.id &&
                    it.createdAtMillis >= startMillis && it.createdAtMillis < endMillis
            }
            .sumOf { it.accumulatedMillis } +
            (activeSession?.takeIf { it.createdAtMillis >= startMillis && it.createdAtMillis < endMillis }
                ?.let { sessionElapsed(it) } ?: 0L)
        val weekDone = weekTasks.count { it.isCompleted || it.status == "COMPLETED" }
        val weekUnfinished = weekTasks.filter { !it.isCompleted && it.status != "COMPLETED" }
        var wins by rememberSaveable(weekKey) { mutableStateOf(saved?.wins.orEmpty()) }
        var blockers by rememberSaveable(weekKey) { mutableStateOf(saved?.blockers.orEmpty()) }
        var nextFocus by rememberSaveable(weekKey) { mutableStateOf(saved?.nextWeekFocus.orEmpty()) }
        AlertDialog(
            onDismissRequest = { weeklyReviewOpen = false },
            containerColor = Panel,
            title = { Text("$weekLabel · 每周复盘", color = Ink) },
            text = {
                Column(Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text("计划任务 ${weekTasks.size} 项 · 完成 $weekDone 项 · 完成率 ${if (weekTasks.isEmpty()) 0 else weekDone * 100 / weekTasks.size}%", color = Ice, fontSize = 11.sp)
                    Text("预计学习 ${totalMinutes} 分钟 · 实际学习 ${weekSessionMillis / 60_000L} 分钟 · 学习时段 ${studySessions.count { it.createdAtMillis >= startMillis && it.createdAtMillis < endMillis }} 段", color = Mint, fontSize = 10.sp)
                    if (weekUnfinished.isNotEmpty()) {
                        Text("尚未完成的任务", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        weekUnfinished.forEach { Text("• ${it.title}（${when(it.status) { "DEFERRED" -> "已延期"; "PARTIAL" -> "部分完成"; "IN_PROGRESS" -> "进行中"; else -> "待处理" }}）", color = Muted, fontSize = 10.sp) }
                    }
                    Divider(color = Color(0xFF293B50))
                    Text("这周哪些安排有效？", color = Ice, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(wins, { wins = it }, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 3, placeholder = { Text("记录有效的节奏、学习方法或时间安排") })
                    Text("主要卡点是什么？", color = Ice, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(blockers, { blockers = it }, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 3, placeholder = { Text("哪些任务经常被挤压？原因是什么？") })
                    Text("下周最重要的调整", color = Ice, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    OutlinedTextField(nextFocus, { nextFocus = it }, modifier = Modifier.fillMaxWidth(), minLines = 2, maxLines = 3, placeholder = { Text("写下下周优先级或需要改变的一件事") })
                }
            },
            confirmButton = {
                TextButton(onClick = { onSaveWeeklyReview(weekKey, wins.trim(), blockers.trim(), nextFocus.trim()); weeklyReviewOpen = false }) { Text("保存周复盘", color = Ice) }
            },
            dismissButton = { TextButton(onClick = { weeklyReviewOpen = false }) { Text("关闭", color = Muted) } }
        )
    }
    statusTask?.let { task ->
        val choices = listOf(
            "PLANNED" to "待开始",
            "IN_PROGRESS" to "进行中",
            "PARTIAL" to "部分完成",
            "DEFERRED" to "已延期",
            "COMPLETED" to "已完成"
        )
        AlertDialog(
            onDismissRequest = { statusTask = null },
            containerColor = Panel,
            title = { Text("更新任务状态", color = Ink) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(task.title, color = Muted, fontSize = 11.sp)
                    choices.forEach { (value, label) ->
                        TextButton(
                            onClick = {
                                val done = value == "COMPLETED"
                                onUpdate(task.copy(
                                    status = value,
                                    isCompleted = done,
                                    completedAtMillis = if (done) System.currentTimeMillis() else null,
                                    updatedAtMillis = System.currentTimeMillis()
                                ))
                                statusTask = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(label, color = if (task.status == value) Ice else Ink)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { statusTask = null }) { Text("关闭", color = Muted) }
            }
        )
    }

    showDeleteConfirm?.let { task ->
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            containerColor = Panel,
            title = { Text("删除这项任务？", color = Ink) },
            text = { Text("“${task.title}”及其关联的学习时段记录将从本机删除，此操作无法撤销。", color = Muted) },
            confirmButton = {
                TextButton(onClick = { onDelete(task); showDeleteConfirm = null }) {
                    Text("确认删除", color = Color(0xFFFF8295))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) { Text("保留", color = Muted) }
            }
        )
    }
}


@Composable
private fun ProviderSettingsScreen(
    savedProviderIds: Set<String>,
    modelIds: Map<String, String>,
    endpoints: Map<String, String>,
    onBack: () -> Unit,
    onSaveConfig: (String, String, String) -> Unit,
    onSaveKey: (String, String) -> Unit,
    onDeleteKey: (String) -> Unit,
    onTestConnection: suspend (String, String, String) -> String
) {
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF10233B), Space, Space)))
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            TextButton(onClick = onBack) { Text("‹ 返回", color = Ice) }
            Spacer(Modifier.width(8.dp))
            Column {
                Text("AI 模型配置", color = Ice, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text("管理模型、密钥与接口地址", color = Muted, fontSize = 9.sp)
            }
        }
        Text("模型连接设置", color = Ink, fontSize = 23.sp, fontWeight = FontWeight.Bold)
        Text(
            "这里只保存本机配置，不会自动发送请求。连接测试和聊天请求会在后续步骤加入。",
            color = Muted, fontSize = 11.sp, lineHeight = 17.sp
        )
        LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.weight(1f)) {
            items(ProviderCatalog.presets, key = { it.id }) { preset ->
                ProviderConfigCard(
                    preset = preset,
                    keySaved = preset.id in savedProviderIds,
                    initialModelId = modelIds[preset.id].orEmpty(),
                    initialEndpoint = endpoints[preset.id].orEmpty(),
                    onSaveConfig = onSaveConfig,
                    onSaveKey = onSaveKey,
                    onDeleteKey = onDeleteKey,
                    onTestConnection = onTestConnection
                )
            }
        }
    }
}

@Composable
private fun ProviderConfigCard(
    preset: ProviderPreset,
    keySaved: Boolean,
    initialModelId: String,
    initialEndpoint: String,
    onSaveConfig: (String, String, String) -> Unit,
    onSaveKey: (String, String) -> Unit,
    onDeleteKey: (String) -> Unit,
    onTestConnection: suspend (String, String, String) -> String
) {
    var modelId by rememberSaveable(preset.id) { mutableStateOf(initialModelId) }
    var endpoint by rememberSaveable(preset.id) { mutableStateOf(initialEndpoint) }
    var apiKey by remember { mutableStateOf("") }
    var isTesting by remember { mutableStateOf(false) }
    var testResult by rememberSaveable(preset.id) { mutableStateOf("") }
    var showTestConfirm by rememberSaveable(preset.id) { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    var showError by rememberSaveable(preset.id) { mutableStateOf("") }
    var savedMessage by rememberSaveable(preset.id) { mutableStateOf("") }
    var showDeleteConfirm by rememberSaveable(preset.id) { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            Modifier.fillMaxWidth().padding(15.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically) {
                Text(preset.displayName, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (keySaved) "密钥已保存" else "未配置",
                    color = if (keySaved) Mint else Muted,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(preset.note, color = Muted, fontSize = 10.sp, lineHeight = 16.sp)
            Text("模型 ID", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = modelId,
                onValueChange = { modelId = it; savedMessage = ""; showError = "" },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("输入模型 ID") }
            )
            Text("自定义 HTTPS 接口地址（可选）", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = endpoint,
                onValueChange = { endpoint = it; savedMessage = ""; showError = "" },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text(preset.baseUrl) }
            )
            Text(
                "留空使用官方地址。代理地址必须是你信任并控制的 HTTPS 服务。",
                color = Muted, fontSize = 9.sp, lineHeight = 14.sp
            )
            Button(
                onClick = {
                    try {
                        onSaveConfig(preset.id, modelId.trim(), endpoint.trim())
                        savedMessage = "配置已保存到本机"
                        showError = ""
                    } catch (error: IllegalArgumentException) {
                        showError = error.message ?: "配置无效"
                    }
                },
                enabled = modelId.isNotBlank() && !modelId.any(Char::isWhitespace),
                colors = ButtonDefaults.buttonColors(containerColor = Panel2, contentColor = Ice)
            ) {
                Text("保存模型设置")
            }
            Divider(color = Color(0xFF293B50))
            Text("个人 API Key", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            OutlinedTextField(
                value = apiKey,
                onValueChange = { apiKey = it; savedMessage = ""; showError = "" },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                placeholder = { Text(if (keySaved) "本机已安全保存密钥" else "粘贴个人 API Key") }
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = {
                        try {
                            onSaveKey(preset.id, apiKey.trim())
                            apiKey = ""
                            savedMessage = "密钥已加密保存在本机"
                            showError = ""
                        } catch (error: IllegalArgumentException) {
                            showError = error.message ?: "保存失败"
                        } catch (error: Exception) {
                            showError = "无法安全保存密钥，请稍后重试"
                        }
                    },
                    enabled = apiKey.isNotBlank(),
                    colors = ButtonDefaults.buttonColors(containerColor = Ice, contentColor = Space)
                ) { Text("保存密钥") }
                if (keySaved) {
                    TextButton(onClick = { showDeleteConfirm = true }) {
                        Text("删除密钥", color = Muted)
                    }
                }
            }
            if (savedMessage.isNotBlank()) {
                Text(savedMessage, color = Mint, fontSize = 10.sp)
            }
            Button(
                onClick = { showTestConfirm = true },
                enabled = keySaved && modelId.isNotBlank() && !isTesting,
                colors = ButtonDefaults.buttonColors(containerColor = Panel2, contentColor = Ice)
            ) {
                Text(if (isTesting) "正在测试…" else "测试连接")
            }
            if (testResult.isNotBlank()) {
                Text(
                    testResult,
                    color = if (testResult.contains("成功")) Mint else Color(0xFFFFC27A),
                    fontSize = 10.sp,
                    lineHeight = 15.sp
                )
            }
            if (showError.isNotBlank()) {
                Text(showError, color = Color(0xFFFF9A9A), fontSize = 10.sp)
            }
        }
    }

    if (showTestConfirm) {
        AlertDialog(
            onDismissRequest = { showTestConfirm = false },
            containerColor = Panel,
            title = { Text("确认测试 ${preset.displayName} 连接？", color = Ink) },
            text = {
                Text(
                    "NEXUS 会向配置的接口发送一条固定短测试消息，不会发送你的学习计划、单词或错题。若使用自定义代理，请求和 API Key 会经过该代理。测试可能消耗少量 API 额度。继续吗？",
                    color = Muted
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    showTestConfirm = false
                    scope.launch {
                        isTesting = true
                        testResult = onTestConnection(preset.id, modelId.trim(), endpoint.trim())
                        isTesting = false
                    }
                }) { Text("开始测试", color = Ice) }
            },
            dismissButton = {
                TextButton(onClick = { showTestConfirm = false }) { Text("取消", color = Muted) }
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = Panel,
            title = { Text("确认删除已保存的密钥？", color = Ink) },
            text = { Text("这只会删除 NEXUS 本机保存的这条密钥，不会撤销服务商后台的 API Key。", color = Muted) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteKey(preset.id)
                    showDeleteConfirm = false
                    savedMessage = "本机密钥已删除"
                }) { Text("删除", color = Color(0xFFFF9A9A)) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("取消", color = Muted) }
            }
        )
    }
}

@Composable
private fun MetricCard(title: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(15.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(title, color = Muted, fontSize = 8.sp, fontWeight = FontWeight.Bold)
            Text(value, color = Ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun SimplePage(eyebrow: String, title: String, detail: String) {
    Column(
        Modifier.fillMaxSize()
            .background(Brush.verticalGradient(listOf(Color(0xFF10233B), Space)))
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        Text("N E X U S", color = Ice, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        Text(eyebrow, color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
        Text(title, color = Ink, fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Card(colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(20.dp)) {
            Text(detail, Modifier.padding(18.dp), color = Muted, fontSize = 13.sp, lineHeight = 21.sp)
        }
        Text("NEXUS · 构建你的学习宇宙", color = Muted, fontSize = 9.sp)
    }
}
