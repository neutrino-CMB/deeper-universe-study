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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexus.learning.data.local.RecitationPassageEntity
import com.nexus.learning.data.local.RecitationSegmentEntity

private val RecitePanel = Color(0xFF111E30)
private val ReciteIce = Color(0xFF8CCFFF)
private val ReciteInk = Color(0xFFE1EDF9)
private val ReciteMuted = Color(0xFF91A7BE)

private fun normalizeChineseRecall(value: String): String =
    value.filterNot { it.isWhitespace() || it in "，。！？；：、,.!?;:" }

@Composable
internal fun RecitationScreen(
    passages: List<RecitationPassageEntity>,
    segments: List<RecitationSegmentEntity>,
    onAdd: (String, String, String) -> Unit,
    onPractice: (RecitationSegmentEntity, String) -> Unit
) {
    var showAdd by rememberSaveable { mutableStateOf(false) }
    var title by rememberSaveable { mutableStateOf("") }
    var source by rememberSaveable { mutableStateOf("") }
    var text by rememberSaveable { mutableStateOf("") }
    var expanded by rememberSaveable { mutableStateOf<Long?>(null) }
    var revealed by remember { mutableStateOf(setOf<Long>()) }
    var drafts by remember { mutableStateOf(emptyMap<Long, String>()) }
    val segmentMap = segments.groupBy { it.passageId }
    val now = System.currentTimeMillis()
    val dueCount = segments.count { it.nextReviewAtMillis <= now }

    Column(Modifier.fillMaxSize().background(Color(0xFF080F1D)).padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("CHINESE / ACTIVE RECALL", color = ReciteMuted, fontSize = 9.sp, letterSpacing = 1.1.sp)
                Text("古诗文背诵", color = ReciteInk, fontSize = 23.sp, fontWeight = FontWeight.SemiBold)
                Text("按意群拆分，先回忆，再核对原文。", color = ReciteMuted, fontSize = 10.sp)
            }
            TextButton(onClick = { showAdd = true }) { Text("＋ 添加篇目", color = ReciteIce) }
        }
        Card(colors = CardDefaults.cardColors(containerColor = RecitePanel), shape = RoundedCornerShape(14.dp)) {
            Row(Modifier.fillMaxWidth().padding(13.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Column { Text("篇目", color = ReciteMuted, fontSize = 10.sp); Text(passages.size.toString(), color = ReciteInk, fontSize = 21.sp, fontWeight = FontWeight.Bold) }
                Column { Text("意群总数", color = ReciteMuted, fontSize = 10.sp); Text(segments.size.toString(), color = ReciteInk, fontSize = 21.sp, fontWeight = FontWeight.Bold) }
                Column { Text("待复习", color = ReciteMuted, fontSize = 10.sp); Text(dueCount.toString(), color = ReciteIce, fontSize = 21.sp, fontWeight = FontWeight.Bold) }
            }
        }
        LazyColumn(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (passages.isEmpty()) item {
                Card(colors = CardDefaults.cardColors(containerColor = RecitePanel), shape = RoundedCornerShape(14.dp)) {
                    Text("添加一篇古诗文。每行会作为一个意群，你也可以在录入时按自己的记忆节奏换行。", Modifier.padding(16.dp), color = ReciteMuted, fontSize = 11.sp, lineHeight = 18.sp)
                }
            }
            items(passages, key = { it.id }) { passage ->
                val rows = segmentMap[passage.id].orEmpty()
                val isExpanded = expanded == passage.id
                Card(colors = CardDefaults.cardColors(containerColor = RecitePanel), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(Modifier.fillMaxWidth().clickable { expanded = if (isExpanded) null else passage.id }, horizontalArrangement = Arrangement.SpaceBetween) {
                            Column(Modifier.weight(1f)) {
                                Text(passage.title, color = ReciteInk, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                                Text((passage.sourceLabel.ifBlank { "自定义篇目" }) + " · " + rows.count { it.state == "MASTERED" } + "/" + rows.size + " 意群已掌握", color = ReciteMuted, fontSize = 10.sp)
                            }
                            Text(if (isExpanded) "收起 ▴" else "展开 ▾", color = ReciteIce, fontSize = 10.sp)
                        }
                        if (isExpanded) rows.forEachIndexed { index, segment ->
                            val showAnswer = segment.id in revealed
                            Divider(color = Color(0xFF26394E))
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Text("意群 " + (index + 1) + " · " + when (segment.state) { "MASTERED" -> "已掌握"; "FUZZY" -> "仍模糊"; else -> "待练习" } + if (segment.nextReviewAtMillis <= now) " · 到期" else "", color = if (segment.nextReviewAtMillis <= now) ReciteIce else ReciteMuted, fontSize = 9.sp)
                                if (showAnswer) {
                                    Text(segment.content, color = ReciteInk, fontSize = 13.sp, lineHeight = 20.sp)
                                    val exact = normalizeChineseRecall(drafts[segment.id].orEmpty()) == normalizeChineseRecall(segment.content)
                                    Text(if (exact) "默写一致 ✓" else "请对照原文检查漏字与顺序", color = if (exact) Color(0xFF7DDDB0) else Color(0xFFFFC27A), fontSize = 10.sp)
                                } else {
                                    OutlinedTextField(
                                        value = drafts[segment.id] ?: "",
                                        onValueChange = { drafts = drafts + (segment.id to it) },
                                        modifier = Modifier.fillMaxWidth(),
                                        label = { Text("默写这一意群") },
                                        minLines = 2
                                    )
                                    TextButton(enabled = !drafts[segment.id].isNullOrBlank(), onClick = { revealed = revealed + segment.id }) {
                                        Text("核对原文", color = ReciteIce)
                                    }
                                }
                                if (showAnswer) Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    TextButton(onClick = { onPractice(segment, "NEW"); revealed = revealed - segment.id; drafts = drafts - segment.id }) { Text("没记住", color = ReciteMuted, fontSize = 10.sp) }
                                    TextButton(onClick = { onPractice(segment, "FUZZY"); revealed = revealed - segment.id; drafts = drafts - segment.id }) { Text("有些模糊", color = ReciteIce, fontSize = 10.sp) }
                                    TextButton(onClick = { onPractice(segment, "MASTERED"); revealed = revealed - segment.id; drafts = drafts - segment.id }) { Text("熟练", color = Color(0xFF7DDDB0), fontSize = 10.sp) }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAdd) AlertDialog(
        onDismissRequest = { showAdd = false }, containerColor = RecitePanel,
        title = { Text("添加古诗文", color = ReciteInk) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("篇目名称") }, singleLine = true)
                OutlinedTextField(source, { source = it }, label = { Text("出处 / 作者（可选）") }, singleLine = true)
                OutlinedTextField(text, { text = it }, label = { Text("原文，每行一个意群") }, minLines = 5)
                Text("建议按句意或停顿换行，之后逐段主动回忆。", color = ReciteMuted, fontSize = 10.sp)
            }
        },
        confirmButton = {
            TextButton(enabled = title.isNotBlank() && text.isNotBlank(), onClick = {
                onAdd(title.trim(), source.trim(), text.trim())
                title = ""; source = ""; text = ""; showAdd = false
            }) { Text("保存篇目", color = ReciteIce) }
        },
        dismissButton = { TextButton(onClick = { showAdd = false }) { Text("取消", color = ReciteMuted) } }
    )
}
