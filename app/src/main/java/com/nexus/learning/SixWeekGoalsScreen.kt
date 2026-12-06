package com.nexus.learning

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexus.learning.data.local.SixWeekGoalEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val GoalGoalSpace = Color(0xFF080F1D)
private val GoalGoalPanel = Color(0xFF111E30)
private val GoalGoalIce = Color(0xFF8CCFFF)
private val GoalGoalInk = Color(0xFFE1EDF9)
private val GoalGoalMuted = Color(0xFF91A7BE)

@Composable
internal fun SixWeekGoalsScreen(
    goals: List<SixWeekGoalEntity>,
    onAddGoal: (String, String, String, String, String, String) -> Unit,
    onUpdateGoal: (SixWeekGoalEntity) -> Unit
) {
    var showEditor by rememberSaveable { mutableStateOf(false) }
    var subject by rememberSaveable { mutableStateOf("数学") }
    var module by rememberSaveable { mutableStateOf("") }
    var target by rememberSaveable { mutableStateOf("") }
    var baseline by rememberSaveable { mutableStateOf("") }
    var weakPoints by rememberSaveable { mutableStateOf("") }
    var priority by rememberSaveable { mutableStateOf("HIGH") }
    val now = System.currentTimeMillis()
    val due = goals.count { it.nextReviewAtMillis <= now }
    val dateFormat = remember { SimpleDateFormat("M月d日", Locale.SIMPLIFIED_CHINESE) }

    Column(
        Modifier.fillMaxSize().background(GoalGoalSpace).padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.GoalSpaceBetween) {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("SIX-WEEK MISSION", color = GoalGoalMuted, fontSize = 9.sp, letterSpacing = 1.5.sp)
                Text("六周目标", color = GoalGoalInk, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
            }
            TextButton(onClick = { showEditor = true }) { Text("＋ 新目标", color = GoalGoalIce) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GoalMetric("目标板块", goals.size.toString())
            GoalMetric("待复测", due.toString(), if (due > 0) Color(0xFFFFC27A) else GoalMint)
            GoalMetric("高优先级", goals.count { it.priority == "HIGH" }.toString())
        }
        if (goals.isEmpty()) {
            Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("先把六周目标放进来", color = GoalGoalInk, fontSize = 17.sp, fontWeight = FontWeight.SemiBold)
                    Text("按科目拆成具体板块，记下当前水平和薄弱点。", color = GoalGoalMuted, fontSize = 11.sp)
                    Button(onClick = { showEditor = true }, colors = ButtonDefaults.buttonColors(containerColor = GoalIce, contentColor = GoalSpace)) {
                        Text("录入第一个板块")
                    }
                }
            }
        } else {
            LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                items(goals, key = { it.id }) { goal ->
                    val isDue = goal.nextReviewAtMillis <= now
                    Card(colors = CardDefaults.cardColors(containerColor = GoalGoalPanel),
                        shape = RoundedCornerShape(16.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.GoalSpaceBetween,
                                verticalAlignment = Alignment.CenterVertically) {
                                Text("${goal.subject}  /  ${goal.module}", color = GoalGoalInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                Text(if (goal.priority == "HIGH") "优先" else if (goal.priority == "MEDIUM") "常规" else "低优先",
                                    color = if (goal.priority == "HIGH") GoalIce else GoalMuted, fontSize = 10.sp)
                            }
                            Text("六周目标：${goal.target}", color = GoalGoalInk, fontSize = 12.sp)
                            if (goal.baseline.isNotBlank()) Text("当前水平：${goal.baseline}", color = GoalGoalMuted, fontSize = 11.sp)
                            if (goal.weakPoints.isNotBlank()) Text("薄弱点：${goal.weakPoints}", color = GoalGoalMuted, fontSize = 11.sp, lineHeight = 17.sp)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.GoalSpaceBetween,
                                verticalAlignment = Alignment.CenterVertically) {
                                Text(if (isDue) "需要复测" else "下次复测：${dateFormat.format(Date(goal.nextReviewAtMillis))}",
                                    color = if (isDue) Color(0xFFFFC27A) else GoalMuted, fontSize = 10.sp)
                                TextButton(onClick = {
                                    val reviewedAt = System.currentTimeMillis()
                                    onUpdateGoal(goal.copy(
                                        lastReviewedAtMillis = reviewedAt,
                                        nextReviewAtMillis = reviewedAt + 3L * 24L * 60L * 60L * 1000L,
                                        reviewNote = if (goal.reviewNote.isBlank()) "已完成一次复测" else goal.reviewNote + "；已完成一次复测",
                                        updatedAtMillis = reviewedAt
                                    ))
                                }) { Text("完成复测 · 3天后再查", color = GoalGoalIce, fontSize = 10.sp) }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditor) {
        AlertDialog(
            onDismissRequest = { showEditor = false },
            containerColor = GoalGoalPanel,
            title = { Text("新增六周目标板块", color = GoalGoalInk) },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 520.dp).padding(top = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(subject, { subject = it }, label = { Text("科目") }, singleLine = true)
                    OutlinedTextField(module, { module = it }, label = { Text("板块 / 题型") }, singleLine = true)
                    OutlinedTextField(target, { target = it }, label = { Text("六周目标") }, minLines = 2)
                    OutlinedTextField(baseline, { baseline = it }, label = { Text("当前水平 / 基线") }, minLines = 1)
                    OutlinedTextField(weakPoints, { weakPoints = it }, label = { Text("已知薄弱点") }, minLines = 2)
                    Text("优先级", color = GoalGoalMuted, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("HIGH" to "高", "MEDIUM" to "中", "LOW" to "低").forEach { (value, label) ->
                            FilterChip(selected = priority == value, onClick = { priority = value }, label = { Text(label) })
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = subject.isNotBlank() && module.isNotBlank() && target.isNotBlank(), onClick = {
                    onAddGoal(subject.trim(), module.trim(), target.trim(), baseline.trim(), weakPoints.trim(), priority)
                    showEditor = false
                    module = ""; target = ""; baseline = ""; weakPoints = ""; priority = "HIGH"
                }) { Text("保存目标", color = GoalGoalIce) }
            },
            dismissButton = { TextButton(onClick = { showEditor = false }) { Text("取消", color = GoalGoalMuted) } }
        )
    }
}

@Composable
private fun RowScope.GoalMetric(label: String, value: String, valueColor: Color = GoalInk) {
    Card(Modifier.weight(1f), colors = CardDefaults.cardColors(containerColor = GoalGoalPanel),
        shape = RoundedCornerShape(12.dp)) {
        Column(Modifier.fillMaxWidth().padding(11.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(label, color = GoalGoalMuted, fontSize = 9.sp)
            Text(value, color = valueColor, fontSize = 19.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
