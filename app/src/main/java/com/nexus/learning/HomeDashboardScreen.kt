package com.nexus.learning

import android.app.DatePickerDialog
import android.app.TimePickerDialog

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexus.learning.ai.ProviderPreset
import com.nexus.learning.data.local.ChatMessageEntity
import com.nexus.learning.data.local.StudySessionEntity
import com.nexus.learning.data.local.StudyTaskEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val DashBg = Color(0xFF080F1D)
private val DashGlass = Color(0xB8172A40)
private val DashGlassSoft = Color(0x8C203B55)
private val DashLine = Color(0x448CCFFF)
private val DashIce = Color(0xFF8CCFFF)
private val DashInk = Color(0xFFE1EDF9)
private val DashMuted = Color(0xFF91A7BE)
private val DashMint = Color(0xFF7DDDB0)

@Composable
internal fun HomeDashboardScreen(
    tasks: List<StudyTaskEntity>,
    studySessions: List<StudySessionEntity>,
    chatMessages: List<ChatMessageEntity>,
    providers: List<ProviderPreset>,
    selectedProviderId: String,
    onSendMessage: suspend (String, String) -> Unit,
    onAddTask: (String, String, Long, Int) -> Unit,
    onOpenChat: () -> Unit,
    onOpenProviderSettings: () -> Unit,
    onOpenTimeline: () -> Unit,
    onOpenGoals: () -> Unit
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }
    var sending by remember { mutableStateOf(false) }
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var taskTitle by rememberSaveable { mutableStateOf("") }
    var taskSubject by rememberSaveable { mutableStateOf("") }
    var taskDuration by rememberSaveable { mutableStateOf("60") }
    val context = LocalContext.current
    val initialCalendar = remember { java.util.Calendar.getInstance() }
    var taskCalendar by remember { mutableStateOf(initialCalendar.clone() as java.util.Calendar) }
    val scope = rememberCoroutineScope()
    val now = System.currentTimeMillis()
    val dateKey = SimpleDateFormat("yyyyMMdd", Locale.CHINA)
    val today = dateKey.format(Date(now))
    val todayTasks = tasks.filter { dateKey.format(Date(it.scheduledAtMillis)) == today }
    val done = todayTasks.count { it.isCompleted || it.status == "COMPLETED" }
    val minutes = studySessions.filter { dateKey.format(Date(it.createdAtMillis)) == today }
        .sumOf { it.accumulatedMillis } / 60_000L
    val upcoming = tasks.filter {
        !it.isCompleted && it.status != "COMPLETED" &&
            it.scheduledAtMillis <= now + 3_600_000L &&
            it.scheduledAtMillis + it.durationMinutes.coerceAtLeast(1) * 60_000L > now
    }.sortedBy { it.scheduledAtMillis }
    val provider = providers.firstOrNull { it.id == selectedProviderId } ?: providers.firstOrNull()
    val lastReply = chatMessages.lastOrNull { it.role == "assistant" }
    val time = SimpleDateFormat("HH:mm", Locale.CHINA).format(Date(now))
    val date = SimpleDateFormat("M月d日  EEEE", Locale.CHINA).format(Date(now))

    Column(
        Modifier.fillMaxSize().background(Brush.verticalGradient(listOf(Color(0xFF142B43), DashBg, DashBg)))
            .padding(horizontal = 17.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("N E X U S", color = DashIce, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                Text(date, color = DashMuted, fontSize = 10.sp)
            }
            TextButton(onClick = { showAddDialog = true }) { Text("＋ 添加", color = DashIce, fontSize = 10.sp) }
            TextButton(onClick = onOpenProviderSettings) { Text("模型", color = DashMuted, fontSize = 10.sp) }
        }
        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text("现在是 $time", color = DashMuted, fontSize = 10.sp)
            Text("把注意力，放回眼前。", color = DashInk, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
            Text("今日完成 $done / ${todayTasks.size} 项  ·  实际学习 ${minutes} 分钟", color = DashMuted, fontSize = 11.sp)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DashMetric("今日任务", todayTasks.size.toString(), "项", Modifier.weight(1f))
            DashMetric("已完成", done.toString(), "项", Modifier.weight(1f))
            DashMetric("实际学习", minutes.toString(), "分钟", Modifier.weight(1f))
        }
        Surface(
            Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = DashGlass,
            border = BorderStroke(1.dp, DashLine),
            shadowElevation = 9.dp
        ) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(Modifier.fillMaxWidth().clickable { expanded = !expanded }, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("接下来一小时", color = DashInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (upcoming.isEmpty()) "暂无正在进行或即将开始的任务" else "${upcoming.size} 项 · 只显示当前这一小时",
                            color = DashMuted, fontSize = 10.sp)
                    }
                    Text(if (expanded) "收起 ⌃" else "展开 ⌄", color = DashIce, fontSize = 11.sp)
                }
                if (upcoming.isEmpty()) {
                    Text("留白也是计划的一部分。可以去完整时间轴安排下一段。",
                        color = DashMuted, fontSize = 11.sp)
                } else {
                    upcoming.take(if (expanded) 8 else 2).forEachIndexed { index, task ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(SimpleDateFormat("HH:mm", Locale.CHINA).format(Date(task.scheduledAtMillis)),
                                    color = DashIce, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Box(Modifier.padding(top = 4.dp).width(1.dp).height(20.dp).background(DashLine))
                            }
                            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(task.title, color = DashInk, fontSize = 12.sp, maxLines = 1)
                                Text("${task.subject.ifBlank { "自主学习" }} · ${task.durationMinutes} 分钟",
                                    color = DashMuted, fontSize = 10.sp)
                            }
                            Text(if (task.status == "IN_PROGRESS") "进行中" else "待开始",
                                color = if (task.status == "IN_PROGRESS") DashMint else DashMuted, fontSize = 9.sp)
                        }
                        if (index < upcoming.take(if (expanded) 8 else 2).lastIndex) HorizontalDivider(color = DashLine.copy(alpha = .5f))
                    }
                    if (!expanded && upcoming.size > 2) Text("还有 ${upcoming.size - 2} 项 · 展开查看", color = DashIce, fontSize = 10.sp)
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onOpenTimeline) { Text("完整时间轴 ›", color = DashIce) }
                    TextButton(onClick = onOpenGoals) { Text("六周目标 ›", color = DashIce) }
                }
            }
        }
        Surface(
            Modifier.fillMaxWidth().weight(1f),
            shape = RoundedCornerShape(22.dp),
            color = DashGlassSoft,
            border = BorderStroke(1.dp, DashLine),
            shadowElevation = 12.dp
        ) {
            Column(Modifier.fillMaxSize().padding(14.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("✦", color = DashIce, fontSize = 19.sp)
                    Spacer(Modifier.width(8.dp))
                    Column(Modifier.weight(1f)) {
                        Text("问问 NEXUS", color = DashInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                        Text(provider?.displayName ?: "连接模型后即可对话", color = DashMuted, fontSize = 10.sp)
                    }
                    TextButton(onClick = onOpenChat) { Text("全屏 ↗", color = DashIce, fontSize = 10.sp) }
                }
                if (chatMessages.isEmpty()) {
                    Text("可以问我今天怎么安排、一道错题怎么想，或把一段英语材料拆成可背诵的意群。",
                        color = DashMuted, fontSize = 11.sp, lineHeight = 16.sp)
                } else {
                    LazyColumn(
                        Modifier.fillMaxWidth().weight(1f).heightIn(min = 72.dp, max = 240.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        items(chatMessages.takeLast(8), key = { it.id }) { message ->
                            val userMessage = message.role == "user"
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = if (userMessage) Arrangement.End else Arrangement.Start) {
                                Surface(
                                    color = if (userMessage) Color(0x553B79A5) else Color(0x55304760),
                                    shape = RoundedCornerShape(13.dp),
                                    border = BorderStroke(1.dp, DashLine.copy(alpha = .55f))
                                ) {
                                    Text(message.content, Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        color = DashInk, fontSize = 11.sp, lineHeight = 16.sp)
                                }
                            }
                        }
                    }
                }
                Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(7.dp)) {
                    OutlinedTextField(
                        value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f),
                        placeholder = { Text("给 NEXUS 发消息…", fontSize = 12.sp) }, maxLines = 3,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                        keyboardActions = KeyboardActions(onSend = {
                            val id = provider?.id
                            val message = draft.trim()
                            if (id != null && message.isNotEmpty() && !sending) {
                                draft = ""
                                scope.launch { sending = true; try { onSendMessage(message, id) } finally { sending = false } }
                            }
                        }),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = DashIce, unfocusedBorderColor = DashLine,
                            focusedTextColor = DashInk, unfocusedTextColor = DashInk, cursorColor = DashIce
                        )
                    )
                    Button(
                        onClick = {
                            val id = provider?.id
                            val message = draft.trim()
                            if (id == null) onOpenProviderSettings()
                            else if (message.isNotEmpty() && !sending) {
                                draft = ""
                                scope.launch { sending = true; try { onSendMessage(message, id) } finally { sending = false } }
                            }
                        },
                        enabled = !sending && (draft.isNotBlank() || provider == null),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = DashIce, contentColor = DashBg),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 14.dp)
                    ) { Text(if (sending) "…" else if (provider == null) "连接" else "发送", fontSize = 11.sp) }
                }
                if (providers.size > 1) Text("可在全屏对话中切换模型", color = DashMuted, fontSize = 9.sp)
            }
        }
    }
    if (showAddDialog) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            containerColor = Color(0xFF13263B),
            title = { Text("添加学习任务", color = DashInk) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(9.dp)) {
                    OutlinedTextField(taskTitle, { taskTitle = it }, label = { Text("任务内容") }, singleLine = true)
                    OutlinedTextField(taskSubject, { taskSubject = it }, label = { Text("科目 / 分类") }, singleLine = true)
                    OutlinedTextField(
                        taskDuration, { taskDuration = it.filter(Char::isDigit).take(3) },
                        label = { Text("预计用时（分钟）") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(onClick = {
                            TimePickerDialog(context, { _, hour, minute ->
                                taskCalendar = (taskCalendar.clone() as java.util.Calendar).apply {
                                    set(java.util.Calendar.HOUR_OF_DAY, hour)
                                    set(java.util.Calendar.MINUTE, minute)
                                }
                            }, taskCalendar.get(java.util.Calendar.HOUR_OF_DAY),
                                taskCalendar.get(java.util.Calendar.MINUTE), true).show()
                        }) { Text("选择时间", color = DashIce) }
                        TextButton(onClick = {
                            DatePickerDialog(context, { _, year, month, day ->
                                taskCalendar = (taskCalendar.clone() as java.util.Calendar).apply {
                                    set(java.util.Calendar.YEAR, year)
                                    set(java.util.Calendar.MONTH, month)
                                    set(java.util.Calendar.DAY_OF_MONTH, day)
                                }
                            }, taskCalendar.get(java.util.Calendar.YEAR),
                                taskCalendar.get(java.util.Calendar.MONTH),
                                taskCalendar.get(java.util.Calendar.DAY_OF_MONTH)).show()
                        }) { Text("选择日期", color = DashIce) }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = taskTitle.isNotBlank(), onClick = {
                    onAddTask(taskTitle.trim(), taskSubject.trim(), taskCalendar.timeInMillis,
                        taskDuration.toIntOrNull()?.coerceAtLeast(5) ?: 60)
                    taskTitle = ""
                    taskSubject = ""
                    taskDuration = "60"
                    showAddDialog = false
                }) { Text("保存任务", color = DashIce) }
            },
            dismissButton = { TextButton(onClick = { showAddDialog = false }) { Text("取消", color = DashMuted) } }
        )
    }

}

@Composable
private fun DashMetric(label: String, value: String, unit: String, modifier: Modifier = Modifier) {
    Surface(modifier, shape = RoundedCornerShape(17.dp), color = DashGlass,
        border = BorderStroke(1.dp, DashLine.copy(alpha = .75f))) {
        Column(Modifier.padding(horizontal = 10.dp, vertical = 11.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label, color = DashMuted, fontSize = 9.sp)
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(value, color = DashInk, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                Text(unit, color = DashMuted, fontSize = 9.sp)
            }
        }
    }
}
