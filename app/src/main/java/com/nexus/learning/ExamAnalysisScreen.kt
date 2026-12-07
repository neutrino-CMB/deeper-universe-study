package com.nexus.learning

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nexus.learning.data.local.ExamPaperEntity
import com.nexus.learning.data.local.ExamQuestionEntity
import com.nexus.learning.domain.exam.ExamAnalyzer
import com.nexus.learning.domain.exam.ExamQuestionResult

private val ExamPanel = Color(0xFF111E30)
private val ExamIce = Color(0xFF8CCFFF)
private val ExamInk = Color(0xFFE1EDF9)
private val ExamMuted = Color(0xFF91A7BE)

@Composable
fun ExamAnalysisScreen(
    papers: List<ExamPaperEntity>,
    questions: List<ExamQuestionEntity>,
    onAddPaper: (String, String) -> Unit,
    onDeletePaper: (ExamPaperEntity) -> Unit,
    onAddQuestion: (Long, String, String, Double, Double, String, String, String) -> Unit,
    onDeleteQuestion: (ExamQuestionEntity) -> Unit
) {
    var selectedId by rememberSaveable { mutableLongStateOf(0L) }
    var showPaperDialog by rememberSaveable { mutableStateOf(false) }
    var showQuestionDialog by rememberSaveable { mutableStateOf(false) }
    var deletePaper by remember { mutableStateOf<ExamPaperEntity?>(null) }
    LaunchedEffect(papers) {
        if (papers.none { it.id == selectedId }) selectedId = papers.firstOrNull()?.id ?: 0L
    }
    val selected = papers.firstOrNull { it.id == selectedId }
    val paperQuestions = questions.filter { it.paperId == selectedId }
    val report = remember(paperQuestions) {
        ExamAnalyzer.analyze(paperQuestions.map { item ->
            ExamQuestionResult(
                questionId = item.id.toString(),
                title = item.title,
                questionType = item.questionType,
                maxScore = item.maxScore,
                earnedScore = item.earnedScore,
                knowledgePoints = item.knowledgePointsText.split("、", "，", ",", ";", "；")
                    .map(String::trim).filter(String::isNotBlank),
                errorType = item.errorType,
                reflection = item.reflection
            )
        })
    }

    Column(
        Modifier.fillMaxSize()
            .background(Color(0xFF080F1D))
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("试卷分析", color = ExamInk, style = MaterialTheme.typography.headlineMedium)
        Text("记录每道题的得分、失分原因和知识点，让薄弱环节有迹可循。", color = ExamMuted, fontSize = 12.sp)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { showPaperDialog = true }) { Text("＋ 新建试卷") }
            if (selected != null) OutlinedButton(onClick = { showQuestionDialog = true }) { Text("＋ 录入题目") }
        }
        if (papers.isNotEmpty()) {
            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                papers.forEach { paper ->
                    FilterChip(
                        selected = paper.id == selectedId,
                        onClick = { selectedId = paper.id },
                        label = { Text(paper.title) }
                    )
                }
            }
        }
        if (selected == null) {
            Card(colors = CardDefaults.cardColors(containerColor = ExamPanel), shape = RoundedCornerShape(18.dp)) {
                Text("先新建一张试卷，再逐题录入满分、得分、知识点和失分原因。", Modifier.padding(18.dp), color = ExamMuted)
            }
        } else {
            Card(colors = CardDefaults.cardColors(containerColor = ExamPanel), shape = RoundedCornerShape(18.dp)) {
                Column(Modifier.fillMaxWidth().padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(selected.title, color = ExamInk, style = MaterialTheme.typography.titleLarge)
                    if (selected.note.isNotBlank()) Text(selected.note, color = ExamMuted, fontSize = 12.sp)
                    Text("录入 ${paperQuestions.size} 道题", color = ExamIce, fontSize = 11.sp)
                    TextButton(onClick = { deletePaper = selected }) { Text("删除整张试卷", color = Color(0xFFFF9A9A)) }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExamMetric("得分", "${formatExamScore(report.totalScore)} / ${formatExamScore(report.maxScore)}", Modifier.weight(1f))
                ExamMetric("得分率", "${"%.1f".format(report.percentage)}%", Modifier.weight(1f))
                ExamMetric("失分", formatExamScore(report.lostScore), Modifier.weight(1f))
            }
            Text("薄弱知识点", color = ExamIce, style = MaterialTheme.typography.titleMedium)
            if (report.dimensionsByKnowledgePoint.isEmpty()) Text("录入题目并标注知识点后，这里会汇总失分。", color = ExamMuted, fontSize = 12.sp)
            report.dimensionsByKnowledgePoint.take(6).forEach { item ->
                ExamLossRow(item.label, item.lostScore, item.questionCount)
            }
            Text("失分原因", color = ExamIce, style = MaterialTheme.typography.titleMedium)
            report.dimensionsByErrorType.forEach { item ->
                ExamLossRow(item.label, item.lostScore, item.questionCount)
            }
            Text("题目记录", color = ExamIce, style = MaterialTheme.typography.titleMedium)
            if (paperQuestions.isEmpty()) Text("还没有题目记录。", color = ExamMuted, fontSize = 12.sp)
            paperQuestions.forEach { item ->
                Card(colors = CardDefaults.cardColors(containerColor = ExamPanel), shape = RoundedCornerShape(14.dp)) {
                    Column(Modifier.fillMaxWidth().padding(13.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text(item.title, color = ExamInk)
                        Text("${item.questionType} · ${formatExamScore(item.earnedScore)} / ${formatExamScore(item.maxScore)} · ${item.errorType}", color = ExamMuted, fontSize = 11.sp)
                        if (item.knowledgePointsText.isNotBlank()) Text("知识点：${item.knowledgePointsText}", color = ExamMuted, fontSize = 11.sp)
                        if (item.reflection.isNotBlank()) Text("复盘：${item.reflection}", color = ExamMuted, fontSize = 11.sp)
                        TextButton(onClick = { onDeleteQuestion(item) }) { Text("删除题目", color = Color(0xFFFF9A9A)) }
                    }
                }
            }
        }
    }

    if (showPaperDialog) ExamPaperDialog(onDismiss = { showPaperDialog = false }) { title, note ->
        onAddPaper(title, note)
        showPaperDialog = false
    }
    if (showQuestionDialog && selected != null) ExamQuestionDialog(
        onDismiss = { showQuestionDialog = false },
        onSave = { title, type, maximum, earned, points, error, reflection ->
            onAddQuestion(selected.id, title, type, maximum, earned, points, error, reflection)
            showQuestionDialog = false
        }
    )
    deletePaper?.let { target ->
        AlertDialog(
            onDismissRequest = { deletePaper = null },
            title = { Text("删除整张试卷？") },
            text = { Text("删除后，这张试卷及其题目记录都会移除。") },
            confirmButton = {
                TextButton(onClick = { onDeletePaper(target); deletePaper = null }) { Text("确认删除", color = Color(0xFFFF9A9A)) }
            },
            dismissButton = { TextButton(onClick = { deletePaper = null }) { Text("保留") } }
        )
    }
}

@Composable
private fun ExamMetric(label: String, value: String, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = ExamPanel), shape = RoundedCornerShape(14.dp)) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(label, color = ExamMuted, fontSize = 10.sp)
            Text(value, color = ExamInk, fontSize = 13.sp)
        }
    }
}

@Composable
private fun ExamLossRow(label: String, lost: Double, count: Int) {
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label + " · " + count + "题", color = ExamInk, fontSize = 12.sp)
        Text("失分 " + formatExamScore(lost), color = ExamIce, fontSize = 12.sp)
    }
}

@Composable
private fun ExamPaperDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var title by rememberSaveable { mutableStateOf("") }
    var note by rememberSaveable { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("新建试卷") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("试卷名称") }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("备注（可选）") })
            }
        },
        confirmButton = { TextButton(onClick = { onSave(title.trim(), note.trim()) }, enabled = title.isNotBlank()) { Text("创建") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun ExamQuestionDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, Double, Double, String, String, String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var type by rememberSaveable { mutableStateOf("解答题") }
    var maximum by rememberSaveable { mutableStateOf("10") }
    var earned by rememberSaveable { mutableStateOf("0") }
    var points by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf("未归因") }
    var reflection by rememberSaveable { mutableStateOf("") }
    val maxValue = maximum.toDoubleOrNull()
    val earnedValue = earned.toDoubleOrNull()
    val valid = title.isNotBlank() && maxValue != null && earnedValue != null &&
        maxValue > 0.0 && earnedValue >= 0.0 && earnedValue <= maxValue
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("录入题目") },
        text = {
            Column(Modifier.heightIn(max = 480.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                OutlinedTextField(title, { title = it }, label = { Text("题号 / 题目名称") }, singleLine = true)
                OutlinedTextField(type, { type = it }, label = { Text("题型") }, singleLine = true)
                OutlinedTextField(maximum, { maximum = it }, label = { Text("满分") }, singleLine = true)
                OutlinedTextField(earned, { earned = it }, label = { Text("得分") }, singleLine = true)
                OutlinedTextField(points, { points = it }, label = { Text("知识点（用顿号分隔）") })
                OutlinedTextField(error, { error = it }, label = { Text("失分原因") }, singleLine = true)
                OutlinedTextField(reflection, { reflection = it }, label = { Text("复盘 / 正确思路") })
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(title.trim(), type.trim().ifBlank { "未分类" }, maxValue!!, earnedValue!!, points.trim(), error.trim().ifBlank { "未归因" }, reflection.trim()) }, enabled = valid) { Text("保存") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

private fun formatExamScore(value: Double): String =
    if (value % 1.0 == 0.0) value.toInt().toString() else "%.1f".format(value)
