package com.nexus.learning

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexus.learning.data.local.LanguageItemEntity
import java.util.Calendar

private val EnglishPanel = Color(0xFF111E30)
private val EnglishIce = Color(0xFF8CCFFF)
private val EnglishInk = Color(0xFFE1EDF9)
private val EnglishMuted = Color(0xFF91A7BE)
private val EnglishKinds = listOf("WORD" to "单词", "CHUNK" to "词块", "SENTENCE" to "句子", "ESSAY" to "作文句")

private fun normalizeEnglishRecall(value: String): String =
    value.lowercase().filter { it.isLetterOrDigit() }

@Composable
internal fun EnglishPracticeScreen(items: List<LanguageItemEntity>, onAdd: (String, String, String, String) -> Unit, onReview: (LanguageItemEntity, Int) -> Unit, onUpdate: (LanguageItemEntity) -> Unit, onDelete: (LanguageItemEntity) -> Unit) {
    val context = LocalContext.current
    val prefs = remember { context.getSharedPreferences("nexus_english_targets", 0) }
    var targets by remember { mutableStateOf(EnglishKinds.associate { (kind, _) -> kind to prefs.getInt(kind, when (kind) { "WORD" -> 30; "CHUNK" -> 20; "SENTENCE" -> 5; else -> 3 }) }) }
    var targetDrafts by remember { mutableStateOf(targets.mapValues { it.value.toString() }) }
    var showTargets by rememberSaveable { mutableStateOf(false) }
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var showAllItems by rememberSaveable { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<LanguageItemEntity?>(null) }
    var deletingItem by remember { mutableStateOf<LanguageItemEntity?>(null) }
    var kind by rememberSaveable { mutableStateOf("WORD") }
    var expression by rememberSaveable { mutableStateOf("") }
    var meaning by rememberSaveable { mutableStateOf("") }
    var contextNote by rememberSaveable { mutableStateOf("") }
    var revealed by remember { mutableStateOf(setOf<Long>()) }
    var mode by rememberSaveable { mutableStateOf("RECALL") }
    var drafts by remember { mutableStateOf(emptyMap<Long, String>()) }
    val now = System.currentTimeMillis()
    val dayStart = Calendar.getInstance().apply { set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0) }.timeInMillis
    val due = items.filter { it.dueAtMillis <= now }.sortedBy { it.dueAtMillis }
    val displayedItems = if (showAllItems) items.sortedBy { it.dueAtMillis } else due
    val reviewedToday = items.filter { (it.lastReviewedAtMillis ?: 0L) >= dayStart }

    Column(Modifier.fillMaxSize().background(Color(0xFF080F1D)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Column { Text("ENGLISH / ACTIVE RECALL", color = EnglishMuted, fontSize = 9.sp); Text("英语练习", color = EnglishInk, fontSize = 23.sp, fontWeight = FontWeight.SemiBold) }
            TextButton(onClick = { showTargets = true }) { Text("调整目标", color = EnglishIce) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = mode == "RECALL", onClick = { mode = "RECALL" }, label = { Text("主动回忆", fontSize = 10.sp) })
            FilterChip(selected = mode == "DICTATION", onClick = { mode = "DICTATION" }, label = { Text("默写抽查", fontSize = 10.sp) })
        }
        Card(colors = CardDefaults.cardColors(containerColor = EnglishPanel), shape = RoundedCornerShape(15.dp)) {
            Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("今日目标", color = EnglishInk, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                EnglishKinds.forEach { (type, label) ->
                    val count = reviewedToday.count { it.kind == type }
                    val target = targets[type] ?: 0
                    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) { Text(label, color = EnglishMuted, fontSize = 10.sp); Text(count.toString() + " / " + target, color = EnglishIce, fontSize = 10.sp) }
                        LinearProgressIndicator(progress = { if (target > 0) (count.toFloat() / target).coerceIn(0f, 1f) else 0f }, modifier = Modifier.fillMaxWidth().height(4.dp), color = EnglishIce, trackColor = Color(0xFF26394E))
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            Column { Text(if (showAllItems) "全部材料 · ${items.size}" else "到期抽查 · ${due.size}", color = EnglishInk, fontSize = 15.sp, fontWeight = FontWeight.SemiBold); Text("先看中文提示，主动回忆或默写，再揭晓核对。", color = EnglishMuted, fontSize = 10.sp) }
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                TextButton(onClick = { showAllItems = !showAllItems }) { Text(if (showAllItems) "只看待抽查" else "全部材料", color = EnglishIce, fontSize = 10.sp) }
                TextButton(onClick = { showAdd = true }) { Text("＋ 收录", color = EnglishIce, fontSize = 10.sp) }
            }
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (displayedItems.isEmpty()) item { Card(colors = CardDefaults.cardColors(containerColor = EnglishPanel), shape = RoundedCornerShape(14.dp)) { Text(if (showAllItems) "还没有英语材料，先收录阅读中遇到的词块、句子和作文表达。" else "当前没有到期内容。收录材料后，到期时会出现在这里主动回忆或默写。", Modifier.padding(16.dp), color = EnglishMuted, fontSize = 11.sp, lineHeight = 18.sp) } }
            else items(displayedItems, key = { it.id }) { entry ->
                val isRevealed = entry.id in revealed
                Card(colors = CardDefaults.cardColors(containerColor = EnglishPanel), shape = RoundedCornerShape(14.dp)) {
                    val cardModifier = if (mode == "RECALL") {
                        Modifier.fillMaxWidth().clickable {
                            revealed = if (isRevealed) revealed - entry.id else revealed + entry.id
                        }
                    } else Modifier.fillMaxWidth()
                    Column(cardModifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(EnglishKinds.firstOrNull { it.first == entry.kind }?.second ?: entry.kind, color = EnglishIce, fontSize = 9.sp)
                            Text(if (entry.dueAtMillis <= now) "已到期" else "尚未到期", color = if (entry.dueAtMillis <= now) EnglishIce else EnglishMuted, fontSize = 9.sp)
                        }
                        Text(entry.meaning.ifBlank { "回忆这条表达" }, color = EnglishInk, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                        if (mode == "DICTATION" && !isRevealed) {
                            OutlinedTextField(
                                value = drafts[entry.id] ?: "",
                                onValueChange = { drafts = drafts + (entry.id to it) },
                                modifier = Modifier.fillMaxWidth(),
                                label = { Text("写出对应英文") },
                                minLines = if (entry.kind == "WORD") 1 else 2
                            )
                            TextButton(enabled = !drafts[entry.id].isNullOrBlank(), onClick = { revealed = revealed + entry.id }) {
                                Text("核对答案", color = EnglishIce)
                            }
                        } else {
                            Text(if (isRevealed) entry.expression else "轻触卡片，揭晓英文", color = if (isRevealed) Color(0xFF7DDDB0) else EnglishIce, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        if (isRevealed && mode == "DICTATION") {
                            val exact = normalizeEnglishRecall(drafts[entry.id].orEmpty()) == normalizeEnglishRecall(entry.expression)
                            Text(if (exact) "默写一致 ✓" else "与原文有差异，请核对漏词与拼写", color = if (exact) Color(0xFF7DDDB0) else Color(0xFFFFC27A), fontSize = 10.sp)
                        }
                        if (isRevealed && entry.context.isNotBlank()) Text(entry.context, color = EnglishMuted, fontSize = 10.sp, lineHeight = 16.sp)
                        if (isRevealed && entry.dueAtMillis <= now) {
                            Divider(color = Color(0xFF26394E))
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                TextButton(onClick = { onReview(entry, 1); revealed = revealed - entry.id; drafts = drafts - entry.id }) { Text("没想起", color = EnglishMuted, fontSize = 10.sp) }
                                TextButton(onClick = { onReview(entry, 3); revealed = revealed - entry.id; drafts = drafts - entry.id }) { Text("模糊", color = EnglishIce, fontSize = 10.sp) }
                                TextButton(onClick = { onReview(entry, 5); revealed = revealed - entry.id; drafts = drafts - entry.id }) { Text("熟练", color = Color(0xFF7DDDB0), fontSize = 10.sp) }
                            }
                        } else if (isRevealed) {
                            Text("尚未到复习时间，可以先预览材料。", color = EnglishMuted, fontSize = 9.sp)
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            TextButton(onClick = {
                                kind = entry.kind; expression = entry.expression; meaning = entry.meaning
                                contextNote = entry.context; editingItem = entry
                            }, contentPadding = PaddingValues(horizontal = 5.dp)) { Text("编辑", color = EnglishIce, fontSize = 10.sp) }
                            TextButton(onClick = { deletingItem = entry }, contentPadding = PaddingValues(horizontal = 5.dp)) { Text("删除", color = Color(0xFFFF9A9A), fontSize = 10.sp) }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) AlertDialog(onDismissRequest = { showAdd = false }, containerColor = EnglishPanel, title = { Text("收录英语材料", color = EnglishInk) }, text = {
        Column(Modifier.heightIn(max = 430.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) { EnglishKinds.forEach { (type, label) -> FilterChip(selected = kind == type, onClick = { kind = type }, label = { Text(label, fontSize = 9.sp) }) } }
            OutlinedTextField(expression, { expression = it }, label = { Text("英文表达") }, minLines = if (kind == "WORD") 1 else 2)
            OutlinedTextField(meaning, { meaning = it }, label = { Text("中文释义 / 回忆提示") })
            OutlinedTextField(contextNote, { contextNote = it }, label = { Text("例句 / 意群上下文（可选）") }, minLines = 2)
        }
    }, confirmButton = { TextButton(enabled = expression.isNotBlank() && meaning.isNotBlank(), onClick = { onAdd(kind, expression.trim(), meaning.trim(), contextNote.trim()); expression = ""; meaning = ""; contextNote = ""; showAdd = false }) { Text("保存", color = EnglishIce) } }, dismissButton = { TextButton(onClick = { showAdd = false }) { Text("取消", color = EnglishMuted) } })

    if (editingItem != null) AlertDialog(
        onDismissRequest = { editingItem = null }, containerColor = EnglishPanel,
        title = { Text("编辑英语材料", color = EnglishInk) },
        text = {
            Column(Modifier.heightIn(max = 430.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) { EnglishKinds.forEach { (type, label) -> FilterChip(selected = kind == type, onClick = { kind = type }, label = { Text(label, fontSize = 9.sp) }) } }
                OutlinedTextField(expression, { expression = it }, label = { Text("英文表达") }, minLines = if (kind == "WORD") 1 else 2)
                OutlinedTextField(meaning, { meaning = it }, label = { Text("中文释义 / 回忆提示") })
                OutlinedTextField(contextNote, { contextNote = it }, label = { Text("例句 / 意群上下文（可选）") }, minLines = 2)
            }
        },
        confirmButton = { TextButton(enabled = expression.isNotBlank() && meaning.isNotBlank(), onClick = {
            editingItem?.let { onUpdate(it.copy(kind = kind, expression = expression.trim(), meaning = meaning.trim(), context = contextNote.trim(), updatedAtMillis = System.currentTimeMillis())) }
            editingItem = null
        }) { Text("保存修改", color = EnglishIce) } },
        dismissButton = { TextButton(onClick = { editingItem = null }) { Text("取消", color = EnglishMuted) } }
    )

    if (deletingItem != null) AlertDialog(
        onDismissRequest = { deletingItem = null }, containerColor = EnglishPanel,
        title = { Text("删除这条英语材料？", color = EnglishInk) },
        text = { Text("删除后不会再进入复习队列。", color = EnglishMuted) },
        confirmButton = { TextButton(onClick = {
            deletingItem?.let { onDelete(it); revealed = revealed - it.id; drafts = drafts - it.id }
            deletingItem = null
        }) { Text("删除", color = Color(0xFFFF9A9A)) } },
        dismissButton = { TextButton(onClick = { deletingItem = null }) { Text("取消", color = EnglishMuted) } }
    )

    if (showTargets) AlertDialog(onDismissRequest = { showTargets = false }, containerColor = EnglishPanel, title = { Text("每日英语目标", color = EnglishInk) }, text = {
        Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
            EnglishKinds.forEach { (type, label) -> OutlinedTextField(value = targetDrafts[type] ?: "0", onValueChange = { targetDrafts = targetDrafts + (type to it.filter(Char::isDigit)) }, label = { Text(label + " / 天") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)) }
        }
    }, confirmButton = { TextButton(onClick = { targets = EnglishKinds.associate { (type, _) -> val value = (targetDrafts[type] ?: "0").toIntOrNull() ?: 0; prefs.edit().putInt(type, value).apply(); type to value }; showTargets = false }) { Text("保存目标", color = EnglishIce) } }, dismissButton = { TextButton(onClick = { showTargets = false }) { Text("取消", color = EnglishMuted) } })
}
