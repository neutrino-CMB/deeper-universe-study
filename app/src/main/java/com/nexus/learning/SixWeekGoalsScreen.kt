package com.nexus.learning

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexus.learning.data.local.GoalProgressLogEntity
import com.nexus.learning.data.local.SixWeekGoalEntity
import com.nexus.learning.data.local.GoalSubtopicEntity
import com.nexus.learning.data.local.SubtopicActivityEntity
import com.nexus.learning.data.local.GoalReviewLogEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val GoalSpace = Color(0xFF080F1D)
private val GoalPanel = Color(0xFF111E30)
private val GoalIce = Color(0xFF8CCFFF)
private val GoalInk = Color(0xFFE1EDF9)
private val GoalMuted = Color(0xFF91A7BE)
private val GoalMint = Color(0xFF7DDDB0)

@Composable
internal fun SixWeekGoalsScreen(
    goals: List<SixWeekGoalEntity>,
    progressLogs: List<GoalProgressLogEntity>,
    subtopics: List<GoalSubtopicEntity>,
    activities: List<SubtopicActivityEntity>,
    reviewLogs: List<GoalReviewLogEntity>,
    onRecordReview: (SixWeekGoalEntity, String, String) -> Unit,
    onAddSubtopic: (Long, String, String) -> Unit,
    onAddActivity: (Long, String, String) -> Unit,
    onToggleActivity: (SubtopicActivityEntity) -> Unit,
    onAddGoal: (String, String, String, String, String, String, String, Int, Int) -> Unit,
    onAddProgress: (Long, Int, String) -> Unit,
    onUpdateGoal: (SixWeekGoalEntity) -> Unit
) {
    var showEditor by rememberSaveable { mutableStateOf(false) }
    var showSubtopicEditor by rememberSaveable { mutableStateOf(false) }
    var showActivityEditor by rememberSaveable { mutableStateOf(false) }
    var showReviewEditor by rememberSaveable { mutableStateOf(false) }
    var showProgressEditor by rememberSaveable { mutableStateOf(false) }
    var progressAmountText by rememberSaveable { mutableStateOf("1") }
    var progressNote by rememberSaveable { mutableStateOf("") }
    var masteryLevel by rememberSaveable { mutableStateOf("模糊") }
    var reviewNote by rememberSaveable { mutableStateOf("") }
    var selectedGoalId by rememberSaveable { mutableLongStateOf(0L) }
    var editingGoalId by rememberSaveable { mutableLongStateOf(0L) }
    var selectedSubtopicId by rememberSaveable { mutableLongStateOf(0L) }
    var subtopicTitle by rememberSaveable { mutableStateOf("") }
    var subtopicDetail by rememberSaveable { mutableStateOf("") }
    var sourceType by rememberSaveable { mutableStateOf("教辅") }
    var sourceTitle by rememberSaveable { mutableStateOf("") }
    var subject by rememberSaveable { mutableStateOf("数学") }
    var module by rememberSaveable { mutableStateOf("") }
    var target by rememberSaveable { mutableStateOf("") }
    var baseline by rememberSaveable { mutableStateOf("") }
    var weakPoints by rememberSaveable { mutableStateOf("") }
    var priority by rememberSaveable { mutableStateOf("HIGH") }
    var progressUnit by rememberSaveable { mutableStateOf("个") }
    var totalTarget by rememberSaveable { mutableStateOf("") }
    var weeklyTarget by rememberSaveable { mutableStateOf("") }
    val now = System.currentTimeMillis()
    val weekStart = remember(now) {
        Calendar.getInstance().apply {
            timeInMillis = now
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
            val offset = (get(Calendar.DAY_OF_WEEK) + 5) % 7
            add(Calendar.DAY_OF_YEAR, -offset)
        }.timeInMillis
    }
    val due = goals.count { it.nextReviewAtMillis <= now }
    val dateFormat = remember { SimpleDateFormat("M月d日", Locale.SIMPLIFIED_CHINESE) }
    fun resetGoalEditor() {
        editingGoalId = 0L
        subject = "数学"; module = ""; target = ""; baseline = ""; weakPoints = ""
        priority = "HIGH"; progressUnit = "个"; totalTarget = ""; weeklyTarget = ""
        showEditor = true
    }
    fun editGoal(goal: SixWeekGoalEntity) {
        editingGoalId = goal.id
        subject = goal.subject; module = goal.module; target = goal.target
        baseline = goal.baseline; weakPoints = goal.weakPoints; priority = goal.priority
        progressUnit = goal.progressUnit
        totalTarget = goal.totalTargetCount.takeIf { it > 0 }?.toString().orEmpty()
        weeklyTarget = goal.weeklyTargetCount.takeIf { it > 0 }?.toString().orEmpty()
        showEditor = true
    }

    Column(
        Modifier.fillMaxSize().background(GoalSpace).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("MISSION / 42 DAYS", color = GoalMuted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                Text("六周目标", color = GoalInk, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = { resetGoalEditor() }) { Text("＋ 新目标", color = GoalIce) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GoalMetric("目标板块", goals.size.toString())
            GoalMetric("待复测", due.toString(), if (due > 0) Color(0xFFFFC27A) else GoalMint)
            GoalMetric("高优先级", goals.count { it.priority == "HIGH" }.toString())
        }
        if (goals.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("先把六周目标放进来", color = GoalInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text("按科目拆成具体板块，设置可量化的完成目标。", color = GoalMuted, fontSize = 11.sp)
                    Button(onClick = { resetGoalEditor() }, colors = ButtonDefaults.buttonColors(containerColor = GoalIce, contentColor = GoalSpace)) {
                        Text("录入第一个板块")
                    }
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(goals, key = { it.id }) { goal ->
                    val goalLogs = progressLogs.filter { it.goalId == goal.id }
                    val weekDone = goalLogs.filter { it.completedAtMillis >= weekStart }.sumOf { it.amount }
                    val totalDone = goalLogs.filter { it.completedAtMillis >= goal.startAtMillis && it.completedAtMillis <= goal.endAtMillis }.sumOf { it.amount }
                    val weeklyTargetValue = goal.weeklyTargetCount
                    val totalTargetValue = goal.totalTargetCount
                    val weeklyProgress = if (weeklyTargetValue > 0) (weekDone.toFloat() / weeklyTargetValue).coerceIn(0f, 1f) else 0f
                    val totalProgress = if (totalTargetValue > 0) (totalDone.toFloat() / totalTargetValue).coerceIn(0f, 1f) else 0f
                    val isDue = goal.nextReviewAtMillis <= now
                    Card(colors = CardDefaults.cardColors(containerColor = GoalPanel),
                        shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically) {
                                Text("${goal.subject}  /  ${goal.module}", color = GoalInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(if (goal.priority == "HIGH") "优先" else if (goal.priority == "MEDIUM") "常规" else "低优先",
                                        color = if (goal.priority == "HIGH") GoalIce else GoalMuted, fontSize = 10.sp)
                                    TextButton(onClick = { editGoal(goal) }, contentPadding = PaddingValues(horizontal = 5.dp, vertical = 0.dp)) {
                                        Text("编辑", color = GoalIce, fontSize = 10.sp)
                                    }
                                }
                            }
                            Text("六周目标：${goal.target}", color = GoalInk, fontSize = 12.sp)
                            if (totalTargetValue > 0) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("六周进度", color = GoalMuted, fontSize = 10.sp)
                                    Text("$totalDone / $totalTargetValue ${goal.progressUnit}", color = GoalInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                                LinearProgressIndicator(progress = { totalProgress }, modifier = Modifier.fillMaxWidth().height(5.dp), color = GoalIce, trackColor = Color(0xFF26394E))
                            }
                            if (weeklyTargetValue > 0) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("本周进度", color = GoalMuted, fontSize = 10.sp)
                                    Text("$weekDone / $weeklyTargetValue ${goal.progressUnit}", color = GoalInk, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                }
                                LinearProgressIndicator(progress = { weeklyProgress }, modifier = Modifier.fillMaxWidth().height(5.dp), color = GoalMint, trackColor = Color(0xFF26394E))
                            }
                            if (goal.baseline.isNotBlank()) Text("当前水平：${goal.baseline}", color = GoalMuted, fontSize = 11.sp)
                            if (goal.weakPoints.isNotBlank()) Text("薄弱点：${goal.weakPoints}", color = GoalMuted, fontSize = 11.sp, lineHeight = 17.sp)

                            val goalSubtopics = subtopics.filter { it.goalId == goal.id }
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically) {
                                    Text("学习拆解 · ${goalSubtopics.size} 个子板块", color = GoalMuted, fontSize = 10.sp)
                                    TextButton(onClick = {
                                        selectedGoalId = goal.id
                                        showSubtopicEditor = true
                                    }) { Text("＋ 子板块", color = GoalIce, fontSize = 10.sp) }
                                }
                                goalSubtopics.forEach { subtopic ->
                                    val sourceItems = activities.filter { it.subtopicId == subtopic.id }
                                    val completedSources = sourceItems.count { it.isCompleted }
                                    Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF0C1726)),
                                        shape = RoundedCornerShape(10.dp), modifier = Modifier.fillMaxWidth()) {
                                        Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically) {
                                                Column(Modifier.weight(1f)) {
                                                    Text(subtopic.title, color = GoalInk, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                                    if (subtopic.detail.isNotBlank()) Text(subtopic.detail, color = GoalMuted, fontSize = 10.sp)
                                                }
                                                Text("$completedSources/${sourceItems.size}", color = GoalIce, fontSize = 10.sp)
                                            }
                                            sourceItems.forEach { activity ->
                                                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                                    Checkbox(checked = activity.isCompleted, onCheckedChange = { onToggleActivity(activity) },
                                                        colors = CheckboxDefaults.colors(checkedColor = GoalMint, uncheckedColor = GoalMuted))
                                                    Column(Modifier.weight(1f)) {
                                                        Text(activity.sourceTitle, color = if (activity.isCompleted) GoalMuted else GoalInk, fontSize = 10.sp)
                                                        Text(activity.sourceType, color = GoalMuted, fontSize = 9.sp)
                                                    }
                                                }
                                            }
                                            TextButton(onClick = {
                                                selectedSubtopicId = subtopic.id
                                                showActivityEditor = true
                                            }) { Text("＋ 学习来源（教辅 / 加练 / 网课）", color = GoalIce, fontSize = 10.sp) }
                                        }
                                    }
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                    Text(if (isDue) "需要复测" else "下次复测：${dateFormat.format(Date(goal.nextReviewAtMillis))}",
                                        color = if (isDue) Color(0xFFFFC27A) else GoalMuted, fontSize = 10.sp)
                                    val latestReview = reviewLogs.filter { it.goalId == goal.id }.maxByOrNull { it.reviewedAtMillis }
                                    if (latestReview != null) Text("最近掌握度：${latestReview.masteryLevel}", color = GoalMuted, fontSize = 9.sp)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    TextButton(onClick = { onAddProgress(goal.id, 1, "完成一次目标打卡") }) {
                                        Text("+1 ${goal.progressUnit}", color = GoalIce, fontSize = 11.sp)
                                    }
                                    TextButton(onClick = {
                                        selectedGoalId = goal.id
                                        progressAmountText = "1"
                                        progressNote = ""
                                        showProgressEditor = true
                                    }) { Text("自定义", color = GoalIce, fontSize = 10.sp) }
                                    TextButton(onClick = {
                                        selectedGoalId = goal.id
                                        masteryLevel = "模糊"
                                        reviewNote = ""
                                        showReviewEditor = true
                                    }) { Text("记录复测", color = GoalMint, fontSize = 10.sp) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }


    if (showSubtopicEditor) {
        AlertDialog(
            onDismissRequest = { showSubtopicEditor = false },
            containerColor = GoalPanel,
            title = { Text("拆分学习板块", color = GoalInk) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(subtopicTitle, { subtopicTitle = it }, label = { Text("子板块名称，如：椭圆定义与性质") }, singleLine = true)
                    OutlinedTextField(subtopicDetail, { subtopicDetail = it }, label = { Text("学习要求 / 备注") }, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(enabled = subtopicTitle.isNotBlank(), onClick = {
                    onAddSubtopic(selectedGoalId, subtopicTitle.trim(), subtopicDetail.trim())
                    subtopicTitle = ""; subtopicDetail = ""; showSubtopicEditor = false
                }) { Text("添加", color = GoalIce) }
            },
            dismissButton = { TextButton(onClick = { showSubtopicEditor = false }) { Text("取消", color = GoalMuted) } }
        )
    }


    if (showProgressEditor) {
        val selectedGoal = goals.firstOrNull { it.id == selectedGoalId }
        AlertDialog(
            onDismissRequest = { showProgressEditor = false },
            containerColor = GoalPanel,
            title = { Text("记录学习进度", color = GoalInk) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    Text(selectedGoal?.let { "${it.subject} / ${it.module}" } ?: "学习目标", color = GoalMuted, fontSize = 11.sp)
                    OutlinedTextField(
                        value = progressAmountText,
                        onValueChange = { progressAmountText = it.filter(Char::isDigit).take(6) },
                        label = { Text("本次完成数量（${selectedGoal?.progressUnit ?: "个"}）") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    OutlinedTextField(progressNote, { progressNote = it }, label = { Text("备注（可选）") }, minLines = 2)
                }
            },
            confirmButton = {
                TextButton(enabled = (progressAmountText.toIntOrNull() ?: 0) > 0, onClick = {
                    onAddProgress(selectedGoalId, progressAmountText.toInt(), progressNote.ifBlank { "自定义进度打卡" })
                    showProgressEditor = false
                }) { Text("保存进度", color = GoalIce) }
            },
            dismissButton = { TextButton(onClick = { showProgressEditor = false }) { Text("取消", color = GoalMuted) } }
        )
    }

    if (showReviewEditor) {
        val selectedGoal = goals.firstOrNull { it.id == selectedGoalId }
        AlertDialog(
            onDismissRequest = { showReviewEditor = false },
            containerColor = GoalPanel,
            title = { Text("记录复测结果", color = GoalInk) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(selectedGoal?.let { "${it.subject} / ${it.module}" } ?: "学习板块", color = GoalMuted, fontSize = 11.sp)
                    Text("这次实际掌握到了什么程度？", color = GoalInk, fontSize = 13.sp)
                    listOf(
                        listOf("不熟", "模糊"),
                        listOf("掌握", "熟练")
                    ).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { level ->
                                FilterChip(
                                    selected = masteryLevel == level,
                                    onClick = { masteryLevel = level },
                                    label = { Text(level) }
                                )
                            }
                        }
                    }
                    val interval = when (masteryLevel) {
                        "熟练" -> 14
                        "掌握" -> 7
                        "模糊" -> 3
                        else -> 1
                    }
                    Text("系统将安排 $interval 天后复测", color = GoalIce, fontSize = 11.sp)
                    OutlinedTextField(
                        value = reviewNote,
                        onValueChange = { reviewNote = it },
                        label = { Text("错因 / 仍不稳的地方（可选）") },
                        minLines = 2
                    )
                }
            },
            confirmButton = {
                TextButton(enabled = selectedGoal != null, onClick = {
                    selectedGoal?.let { onRecordReview(it, masteryLevel, reviewNote.trim()) }
                    showReviewEditor = false
                }) { Text("保存复测", color = GoalIce) }
            },
            dismissButton = { TextButton(onClick = { showReviewEditor = false }) { Text("取消", color = GoalMuted) } }
        )
    }

    if (showActivityEditor) {
        AlertDialog(
            onDismissRequest = { showActivityEditor = false },
            containerColor = GoalPanel,
            title = { Text("添加学习来源", color = GoalInk) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        listOf("教辅", "打印加练", "网课", "自学", "其他").forEach { type ->
                            FilterChip(selected = sourceType == type, onClick = { sourceType = type }, label = { Text(type, fontSize = 10.sp) })
                        }
                    }
                    OutlinedTextField(sourceTitle, { sourceTitle = it }, label = { Text("具体材料 / 课程名称") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(enabled = sourceTitle.isNotBlank(), onClick = {
                    onAddActivity(selectedSubtopicId, sourceType, sourceTitle.trim())
                    sourceTitle = ""; showActivityEditor = false
                }) { Text("添加", color = GoalIce) }
            },
            dismissButton = { TextButton(onClick = { showActivityEditor = false }) { Text("取消", color = GoalMuted) } }
        )
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            containerColor = GoalPanel,
            title = { Text(if (editingGoalId > 0L) "编辑六周目标板块" else "新增六周目标板块", color = GoalInk) },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 560.dp).padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(subject, { subject = it }, label = { Text("科目") }, singleLine = true)
                    OutlinedTextField(module, { module = it }, label = { Text("板块 / 题型") }, singleLine = true)
                    OutlinedTextField(target, { target = it }, label = { Text("六周目标描述") }, minLines = 2)
                    OutlinedTextField(baseline, { baseline = it }, label = { Text("当前水平 / 基线") }, minLines = 1)
                    OutlinedTextField(weakPoints, { weakPoints = it }, label = { Text("已知薄弱点") }, minLines = 2)
                    OutlinedTextField(progressUnit, { progressUnit = it }, label = { Text("进度单位，如篇 / 个 / 套") }, singleLine = true)
                    OutlinedTextField(totalTarget, { totalTarget = it.filter(Char::isDigit) },
                        label = { Text("六周数量目标（可留空）") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    OutlinedTextField(weeklyTarget, { weeklyTarget = it.filter(Char::isDigit) },
                        label = { Text("每周数量目标（可留空）") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    Text("优先级", color = GoalMuted, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("HIGH" to "高", "MEDIUM" to "中", "LOW" to "低").forEach { (value, label) ->
                            FilterChip(selected = priority == value, onClick = { priority = value }, label = { Text(label) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = subject.isNotBlank() && module.isNotBlank() && target.isNotBlank(), onClick = {
                    val unit = progressUnit.trim().ifBlank { "次" }
                    val total = totalTarget.toIntOrNull() ?: 0
                    val weekly = weeklyTarget.toIntOrNull() ?: 0
                    val existing = goals.firstOrNull { it.id == editingGoalId }
                    if (existing != null) {
                        onUpdateGoal(existing.copy(
                            subject = subject.trim(), module = module.trim(), target = target.trim(),
                            baseline = baseline.trim(), weakPoints = weakPoints.trim(), priority = priority,
                            progressUnit = unit, totalTargetCount = total, weeklyTargetCount = weekly,
                            updatedAtMillis = System.currentTimeMillis()
                        ))
                    } else {
                        onAddGoal(subject.trim(), module.trim(), target.trim(), baseline.trim(), weakPoints.trim(), priority,
                            unit, total, weekly)
                    }
                    resetGoalEditor()
                    showEditor = false
                }) { Text(if (editingGoalId > 0L) "保存修改" else "保存目标", color = GoalIce) }
            },
            dismissButton = { TextButton(onClick = { showEditor = false; editingGoalId = 0L }) { Text("取消", color = GoalMuted) } }
        )
    }
}

@Composable
private fun RowScope.GoalMetric(label: String, value: String, valueColor: Color = GoalInk) {
    Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = GoalPanel),
        shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, color = GoalMuted, fontSize = 9.sp)
            Text(value, color = valueColor, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
