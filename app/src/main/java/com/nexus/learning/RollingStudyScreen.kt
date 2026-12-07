package com.nexus.learning

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexus.learning.data.local.RollingStudyBlockEntity
import com.nexus.learning.data.local.RollingStudyReviewLogEntity

private val RollingPanel = Color(0xFF111E30)
private val RollingIce = Color(0xFF8CCFFF)
private val RollingMuted = Color(0xFF91A7BE)

@Composable
fun RollingStudyScreen(
    blocks: List<RollingStudyBlockEntity>,
    reviewLogs: List<RollingStudyReviewLogEntity>,
    onAdd: (String, String, String, Int) -> Unit,
    onUpdate: (RollingStudyBlockEntity) -> Unit,
    onDelete: (RollingStudyBlockEntity) -> Unit,
    onRecordCycle: (RollingStudyBlockEntity, String) -> Unit
) {
    var editing by remember { mutableStateOf<RollingStudyBlockEntity?>(null) }
    var showEditor by rememberSaveable { mutableStateOf(false) }
    var deleting by remember { mutableStateOf<RollingStudyBlockEntity?>(null) }
    val now = System.currentTimeMillis()
    val active = blocks.filterNot { it.isPaused || it.mastery == "MASTERED" }
    val due = active.count { it.nextDueAtMillis == null || it.nextDueAtMillis <= now }
    LazyColumn(Modifier.fillMaxSize().background(Color(0xFF080F1D)).padding(horizontal = 20.dp, vertical = 14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("NEXUS / MEMORY LOOP", color = RollingIce, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
                Text("滚动复习", style = MaterialTheme.typography.headlineMedium, color = Color(0xFFE1EDF9))
                Text("${active.size} 个进行中  ·  ${due} 个待复测  ·  ${blocks.size} 个总板块", color = RollingMuted, fontSize = 11.sp)
                Button(onClick = { editing = null; showEditor = true }) { Text("＋ 添加学习板块") }
            }
        }
        if (blocks.isEmpty()) item {
            Text("例如：数学 · 圆锥曲线、物理 · 力学旧专题、化学 · 有机推断。添加后，它们会一直保留在这里。", color = RollingMuted)
        }
        items(blocks, key = { it.id }) { block ->
            val isDue = !block.isPaused && block.mastery != "MASTERED" && (block.nextDueAtMillis == null || block.nextDueAtMillis <= now)
            Card(colors = CardDefaults.cardColors(containerColor = RollingPanel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(block.subject + " · " + if (block.isPaused) "已暂停" else if (block.mastery == "MASTERED") "已掌握" else if (isDue) "需要学习" else "滚动中", color = RollingIce)
                    Text(block.title, color = Color(0xFFE1EDF9), style = MaterialTheme.typography.titleLarge)
                    if (block.detail.isNotBlank()) Text(block.detail, color = RollingMuted)
                    Text("循环间隔 " + block.rotationIntervalDays + " 天 · 已完成 " + block.completedCycles + " 轮 · " + masteryLabel(block.mastery), color = RollingMuted)
                    Text("上次学习：" + (block.lastStudiedAtMillis?.let { formatRollingDate(it) } ?: "尚未学习"), color = RollingMuted)
                    Text("下次复习：" + (block.nextDueAtMillis?.let { formatRollingDate(it) } ?: "尚未安排"), color = RollingMuted)
                    reviewLogs.asSequence().filter { it.blockId == block.id }.take(2).forEach { log ->
                        Text("复测记录 · ${masteryLabel(log.mastery)} · ${formatRollingDate(log.reviewedAtMillis)} · 间隔 ${log.intervalDays} 天", color = RollingMuted, style = MaterialTheme.typography.bodySmall)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = { editing = block; showEditor = true }) { Text("编辑") }
                        OutlinedButton(onClick = { onUpdate(block.copy(isPaused = !block.isPaused)) }) { Text(if (block.isPaused) "恢复" else "暂停") }
                        OutlinedButton(onClick = { deleting = block }) { Text("删除") }
                    }
                    if (!block.isPaused && block.mastery != "MASTERED") {
                        Text("本轮完成后记录掌握程度：", color = RollingMuted)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { onRecordCycle(block, "NEEDS_REVIEW") }) { Text("需复习") }
                                OutlinedButton(onClick = { onRecordCycle(block, "DEVELOPING") }) { Text("不稳定") }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(onClick = { onRecordCycle(block, "SOLID") }) { Text("掌握") }
                                OutlinedButton(onClick = { onRecordCycle(block, "MASTERED") }) { Text("熟练") }
                            }
                        }
                    } else if (!block.isPaused && block.mastery == "MASTERED") {
                        OutlinedButton(onClick = {
                            onUpdate(block.copy(mastery = "SOLID", nextDueAtMillis = System.currentTimeMillis()))
                        }) { Text("重新加入滚动循环") }
                    }
                }
            }
        }
    }
    if (showEditor) RollingBlockEditor(editing, { showEditor = false }) { subject, title, detail, interval ->
        val old = editing
        if (old == null) onAdd(subject, title, detail, interval)
        else onUpdate(old.copy(subject = subject, title = title, detail = detail, rotationIntervalDays = interval))
        showEditor = false
    }
    deleting?.let { target ->
        AlertDialog(
            onDismissRequest = { deleting = null },
            title = { Text("删除这个学习板块？") },
            text = { Text("“${target.subject} · ${target.title}”及其循环安排将从列表中移除。") },
            confirmButton = {
                TextButton(onClick = { onDelete(target); deleting = null }) {
                    Text("确认删除", color = Color(0xFFFF9A9A))
                }
            },
            dismissButton = { TextButton(onClick = { deleting = null }) { Text("保留") } }
        )
    }
}

@Composable
private fun RollingBlockEditor(
    initial: RollingStudyBlockEntity?,
    onDismiss: () -> Unit,
    onSave: (String, String, String, Int) -> Unit
) {
    var subject by remember(initial) { mutableStateOf(initial?.subject ?: "") }
    var title by remember(initial) { mutableStateOf(initial?.title ?: "") }
    var detail by remember(initial) { mutableStateOf(initial?.detail ?: "") }
    var interval by remember(initial) { mutableStateOf((initial?.rotationIntervalDays ?: 3).toString()) }
    val days = interval.toIntOrNull()?.coerceIn(1, 30) ?: 3
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "添加滚动板块" else "编辑滚动板块") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(subject, { subject = it }, label = { Text("科目，例如数学") }, singleLine = true)
                OutlinedTextField(title, { title = it }, label = { Text("学习板块，例如圆锥曲线") }, singleLine = true)
                OutlinedTextField(detail, { detail = it }, label = { Text("备注（可选）") })
                OutlinedTextField(interval, { interval = it.filter(Char::isDigit).take(2) }, label = { Text("循环间隔（1～30 天）") }, singleLine = true)
            }
        },
        confirmButton = { TextButton(onClick = { onSave(subject.trim(), title.trim(), detail.trim(), days) }, enabled = subject.isNotBlank() && title.isNotBlank()) { Text("保存") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

private fun masteryLabel(value: String) = when (value) {
    "NEEDS_REVIEW" -> "需复习"
    "DEVELOPING" -> "不稳定"
    "SOLID" -> "基本掌握"
    "MASTERED" -> "熟练"
    else -> "未开始"
}

private fun formatRollingDate(millis: Long): String =
    java.text.SimpleDateFormat("M月d日 HH:mm", java.util.Locale.getDefault()).format(java.util.Date(millis))
