package com.nexus.learning

import android.os.Bundle
import android.app.TimePickerDialog
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import com.nexus.learning.data.local.NexusDatabase
import com.nexus.learning.data.local.StudyTaskEntity
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private val Space = Color(0xFF080F1D)
private val Panel = Color(0xFF111E30)
private val Panel2 = Color(0xFF172A40)
private val Ice = Color(0xFF8CCFFF)
private val Ink = Color(0xFFE1EDF9)
private val Muted = Color(0xFF91A7BE)
private val Mint = Color(0xFF7DDDB0)

private enum class Page(val label: String, val glyph: String) {
    HOME("Home", "⌂"), PLAN("Plan", "▦"), WORDS("Words", "文"),
    MISTAKES("Mistakes", "✎"), MEMORY("Memory", "◇")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val taskDao = NexusDatabase.getInstance(applicationContext).studyTaskDao()

        setContent {
            val tasks by taskDao.observeAll().collectAsState(initial = emptyList())
            MaterialTheme {
                NexusApp(
                    tasks = tasks,
                    onToggleTask = { task ->
                        val now = System.currentTimeMillis()
                        lifecycleScope.launch {
                            taskDao.update(
                                task.copy(
                                    isCompleted = !task.isCompleted,
                                    completedAtMillis = if (!task.isCompleted) now else null,
                                    updatedAtMillis = now
                                )
                            )
                        }
                    },
                    onAddTask = { title, subject, hour, minute ->
                        lifecycleScope.launch {
                            val scheduledAt = Calendar.getInstance().apply {
                                set(Calendar.HOUR_OF_DAY, hour)
                                set(Calendar.MINUTE, minute)
                                set(Calendar.SECOND, 0)
                                set(Calendar.MILLISECOND, 0)
                            }.timeInMillis
                            taskDao.insert(
                                StudyTaskEntity(
                                    title = title,
                                    subject = subject,
                                    scheduledAtMillis = scheduledAt
                                )
                            )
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
    onToggleTask: (StudyTaskEntity) -> Unit,
    onAddTask: (String, String, Int, Int) -> Unit
) {
    var page by rememberSaveable { mutableStateOf(Page.HOME) }
    Column(Modifier.fillMaxSize().background(Space)) {
        Box(Modifier.weight(1f)) {
            when (page) {
                Page.HOME -> HomeScreen(
                    tasks = tasks,
                    onToggle = onToggleTask,
                    onAddTask = onAddTask,
                    onNavigate = { page = it }
                )
                Page.PLAN -> SimplePage("WEEKLY PLAN", "把一周的目标，拆成今天可以完成的动作。", "任务已经开始保存在本地数据库。完整周计划编辑器正在开发。")
                Page.WORDS -> SimplePage("VOCABULARY", "记住的不只是词义，还有真正能调用的语言。", "单词、释义、复习日期和复习记录的数据表已经建立，卡片与练习界面接下来接入。")
                Page.MISTAKES -> SimplePage("MISTAKE LAB", "每一道错题，都应该留下下一次进步的线索。", "错题内容、答案、分析、知识点标签和图片引用的数据表已经建立。")
                Page.MEMORY -> SimplePage("LEARNING MEMORY", "让学习经历沉淀下来，而不是每次从零开始。", "个人学习记忆的数据表已经建立，后续会加入可检索与编辑界面。")
            }
        }
        NavigationBar(containerColor = Color(0xFF0D1929), contentColor = Muted) {
            Page.values().forEach { item ->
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
    onToggle: (StudyTaskEntity) -> Unit,
    onAddTask: (String, String, Int, Int) -> Unit,
    onNavigate: (Page) -> Unit
) {
    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var newTitle by rememberSaveable { mutableStateOf("") }
    var newSubject by rememberSaveable { mutableStateOf("") }
    val context = LocalContext.current
    val initialTime = remember { Calendar.getInstance() }
    var newHour by rememberSaveable { mutableStateOf(initialTime.get(Calendar.HOUR_OF_DAY)) }
    var newMinute by rememberSaveable { mutableStateOf(initialTime.get(Calendar.MINUTE)) }
    val completedCount = tasks.count { it.isCompleted }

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
                Text("YOUR PERSONAL LEARNING SYSTEM", color = Muted, fontSize = 9.sp)
            }
            Text("✦", color = Ice, fontSize = 25.sp)
        }
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("TODAY · STUDY OVERVIEW", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text("Make today count.", color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Text("A clear plan. One step at a time.", color = Muted, fontSize = 13.sp)
        }
        Card(colors = CardDefaults.cardColors(containerColor = Panel),
            shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(17.dp), verticalArrangement = Arrangement.spacedBy(11.dp)) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("DAILY PROGRESS", color = Muted, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    Text("$completedCount / ${tasks.size}", color = Ice, fontSize = 12.sp)
                }
                LinearProgressIndicator(
                    progress = { if (tasks.isEmpty()) 0f else completedCount.toFloat() / tasks.size },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = Ice, trackColor = Color(0xFF293B50)
                )
                Text(
                    if (tasks.isNotEmpty() && completedCount == tasks.size) "All tasks completed. Remember to take a break."
                    else "Keep your focus on the next small step.",
                    color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            MetricCard("WORDS DUE", "—", Modifier.weight(1f))
            MetricCard("MISTAKES", "—", Modifier.weight(1f))
            MetricCard("STREAK", "—", Modifier.weight(1f))
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically) {
            Text("TODAY'S TIMELINE", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Text("＋ Add task", color = Ice, fontSize = 11.sp,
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
                items(tasks, key = { it.id }) { task ->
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
                    Text("STUDY REMINDERS", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text("Notification scheduling is in the next implementation stage.", color = Muted, fontSize = 10.sp)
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
                }
            },
            confirmButton = {
                TextButton(
                    enabled = newTitle.isNotBlank(),
                    onClick = {
                        onAddTask(newTitle.trim(), newSubject.trim(), newHour, newMinute)
                        newTitle = ""
                        newSubject = ""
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
        Text("NEXUS · BUILDING YOUR LEARNING UNIVERSE", color = Muted, fontSize = 9.sp)
    }
}
