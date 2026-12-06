package com.nexus.learning

import android.os.Bundle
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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

private data class StudyTask(val time: String, val title: String, val subject: String)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { MaterialTheme { NexusApp() } }
    }
}

@Composable
private fun NexusApp() {
    var page by rememberSaveable { mutableStateOf(Page.HOME) }
    var completed by rememberSaveable { mutableStateOf(setOf<Int>()) }
    val tasks = listOf(
        StudyTask("07:30", "英语单词复习", "英语 · 记忆"),
        StudyTask("09:00", "数学导数专题训练", "数学 · 强化"),
        StudyTask("14:00", "物理错题回顾", "物理 · 复盘")
    )
    Column(Modifier.fillMaxSize().background(Space)) {
        Box(Modifier.weight(1f)) {
            when (page) {
                Page.HOME -> HomeScreen(tasks, completed, onToggle = { i ->
                    completed = if (i in completed) completed - i else completed + i
                }, onNavigate = { page = it })
                Page.PLAN -> SimplePage("WEEKLY PLAN", "把一周的目标，拆成今天可以完成的动作。", "计划编辑器即将接入。")
                Page.WORDS -> SimplePage("VOCABULARY", "记住的不只是词义，还有真正能调用的语言。", "单词卡片、拼写默写与间隔重复队列正在开发。")
                Page.MISTAKES -> SimplePage("MISTAKE LAB", "每一道错题，都应该留下下一次进步的线索。", "拍照录入、错误归因与知识点关联即将接入。")
                Page.MEMORY -> SimplePage("LEARNING MEMORY", "让学习经历沉淀下来，而不是每次从零开始。", "可检索、可修改的个人学习档案即将接入。")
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
    tasks: List<StudyTask>,
    completed: Set<Int>,
    onToggle: (Int) -> Unit,
    onNavigate: (Page) -> Unit
) {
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
                    Text("${completed.size} / ${tasks.size}", color = Ice, fontSize = 12.sp)
                }
                LinearProgressIndicator(
                    progress = { completed.size.toFloat() / tasks.size.coerceAtLeast(1) },
                    modifier = Modifier.fillMaxWidth().height(6.dp),
                    color = Ice, trackColor = Color(0xFF293B50)
                )
                Text(if (completed.size == tasks.size) "All sample tasks completed." else "Keep your focus on the next small step.",
                    color = Ink, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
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
            Text("View plan  ›", color = Ice, fontSize = 11.sp,
                modifier = Modifier.clickable { onNavigate(Page.PLAN) })
        }
        LazyColumn(verticalArrangement = Arrangement.spacedBy(9.dp), modifier = Modifier.weight(1f)) {
            items(tasks.indices.toList()) { index ->
                val task = tasks[index]
                TaskRow(task, index in completed) { onToggle(index) }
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
}

@Composable
private fun TaskRow(task: StudyTask, done: Boolean, onToggle: () -> Unit) {
    Card(colors = CardDefaults.cardColors(containerColor = Panel),
        shape = RoundedCornerShape(15.dp), modifier = Modifier.fillMaxWidth().clickable { onToggle() }) {
        Row(Modifier.padding(horizontal = 13.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(11.dp)) {
            Text(task.time, color = Ice, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(task.title, color = if (done) Muted else Ink, fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold)
                Text(task.subject, color = Muted, fontSize = 10.sp)
            }
            Checkbox(checked = done, onCheckedChange = { onToggle() },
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
