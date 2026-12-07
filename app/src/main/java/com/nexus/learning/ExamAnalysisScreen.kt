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
    onAddPaper: (String, String, String) -> Unit,
    onUpdatePaper: (ExamPaperEntity) -> Unit,
    onDeletePaper: (ExamPaperEntity) -> Unit,
    onAddQuestion: (Long, String, String, Double, Double, String, String, String) -> Unit,
    onUpdateQuestion: (ExamQuestionEntity) -> Unit,
    onDeleteQuestion: (ExamQuestionEntity) -> Unit,
    onCreateMistake: (ExamPaperEntity, ExamQuestionEntity) -> Unit
) {
    var selectedId by rememberSaveable { mutableLongStateOf(0L) }
    var showPaperDialog by rememberSaveable { mutableStateOf(false) }
    var showQuestionDialog by rememberSaveable { mutableStateOf(false) }
    var editingPaper by remember { mutableStateOf<ExamPaperEntity?>(null) }
    var editingQuestion by remember { mutableStateOf<ExamQuestionEntity?>(null) }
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
            .padding(horizontal = 20.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("NEXUS / PERFORMANCE", color = ExamIce, style = MaterialTheme.typography.labelSmall, letterSpacing = 1.5.sp)
        Text("试卷分析", color = ExamInk, style = MaterialTheme.typography.headlineMedium)
        Text("${papers.size} 张试卷  ·  ${questions.size} 道题目", color = ExamMuted, fontSize = 11.sp)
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
        if (papers.isNotEmpty()) {
            Text("各科累计", color = ExamIce, style = MaterialTheme.typography.titleMedium)
            papers.groupBy { it.subject }.toSortedMap().forEach { (subject, subjectPapers) ->
                val subjectIds = subjectPapers.map { it.id }.toSet()
                val subjectResults = questions.filter { it.paperId in subjectIds }.map { item ->
                    ExamQuestionResult(
                        questionId = item.id.toString(), title = item.title, questionType = item.questionType,
                        maxScore = item.maxScore, earnedScore = item.earnedScore,
                        knowledgePoints = emptyList(), errorType = item.errorType, reflection = item.reflection
                    )
                }
                val subjectReport = ExamAnalyzer.analyze(subjectResults)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("$subject · ${subjectPapers.size} 张", color = ExamInk, fontSize = 12.sp)
                    Text("${formatExamScore(subjectReport.totalScore)}/${formatExamScore(subjectReport.maxScore)} · ${"%.1f".format(subjectReport.percentage)}%", color = ExamIce, fontSize = 12.sp)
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
                    Text(selected.subject, color = ExamIce, fontSize = 11.sp)
                    if (selected.note.isNotBlank()) Text(selected.note, color = ExamMuted, fontSize = 12.sp)
                    Text("录入 ${paperQuestions.size} 道题", color = ExamIce, fontSize = 11.sp)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { editingPaper = selected }) { Text("编辑试卷") }
                        TextButton(onClick = { deletePaper = selected }) { Text("删除整张试卷", color = Color(0xFFFF9A9A)) }
                    }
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
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            TextButton(onClick = { editingQuestion = item }) { Text("编辑") }
                            TextButton(onClick = { onCreateMistake(selected, item) }) { Text("加入错题本") }
                            TextButton(onClick = { onDeleteQuestion(item) }) { Text("删除", color = Color(0xFFFF9A9A)) }
                        }
                    }
                }
            }
        }
    }

    if (showPaperDialog) ExamPaperDialog(onDismiss = { showPaperDialog = false }) { subject, title, note ->
        onAddPaper(subject, title, note)
        showPaperDialog = false
    }
    editingPaper?.let { paper ->
        ExamPaperDialog(
            initialSubject = paper.subject, initialTitle = paper.title, initialNote = paper.note,
            editMode = true, onDismiss = { editingPaper = null }
        ) { subject, title, note ->
            onUpdatePaper(paper.copy(subject = subject, title = title, note = note))
            editingPaper = null
        }
    }
    if (showQuestionDialog && selected != null) ExamQuestionDialog(
        onDismiss = { showQuestionDialog = false },
        onSave = { title, type, maximum, earned, points, error, reflection ->
            onAddQuestion(selected.id, title, type, maximum, earned, points, error, reflection)
            showQuestionDialog = false
        }
    )
    editingQuestion?.let { item ->
        ExamQuestionDialog(
            initial = item, editMode = true, onDismiss = { editingQuestion = null },
            onSave = { title, type, maximum, earned, points, error, reflection ->
                onUpdateQuestion(item.copy(
                    title = title, questionType = type, maxScore = maximum, earnedScore = earned,
                    knowledgePointsText = points, errorType = error, reflection = reflection
                ))
                editingQuestion = null
            }
        )
    }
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
private fun ExamPaperDialog(
    initialSubject: String = "其他",
    initialTitle: String = "",
    initialNote: String = "",
    editMode: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var subject by rememberSaveable { mutableStateOf(initialSubject) }
    var title by rememberSaveable { mutableStateOf(initialTitle) }
    var note by rememberSaveable { mutableStateOf(initialNote) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editMode) "编辑试卷" else "新建试卷") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(subject, { subject = it }, label = { Text("科目") }, singleLine = true)
                OutlinedTextField(title, { title = it }, label = { Text("试卷名称") }, singleLine = true)
                OutlinedTextField(note, { note = it }, label = { Text("备注（可选）") })
            }
        },
        confirmButton = { TextButton(onClick = { onSave(subject.trim().ifBlank { "其他" }, title.trim(), note.trim()) }, enabled = title.isNotBlank() && subject.isNotBlank()) { Text(if (editMode) "保存" else "创建") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("取消") } }
    )
}

@Composable
private fun ExamQuestionDialog(
    initial: ExamQuestionEntity? = null,
    editMode: Boolean = false,
    onDismiss: () -> Unit,
    onSave: (String, String, Double, Double, String, String, String) -> Unit
) {
    var title by rememberSaveable(initial?.id) { mutableStateOf(initial?.title.orEmpty()) }
    var type by rememberSaveable(initial?.id) { mutableStateOf(initial?.questionType ?: "解答题") }
    var maximum by rememberSaveable(initial?.id) { mutableStateOf(initial?.maxScore?.toString() ?: "10") }
    var earned by rememberSaveable(initial?.id) { mutableStateOf(initial?.earnedScore?.toString() ?: "0") }
    var points by rememberSaveable(initial?.id) { mutableStateOf(initial?.knowledgePointsText.orEmpty()) }
    var error by rememberSaveable(initial?.id) { mutableStateOf(initial?.errorType ?: "未归因") }
    var reflection by rememberSaveable(initial?.id) { mutableStateOf(initial?.reflection.orEmpty()) }
    val maxValue = maximum.toDoubleOrNull()
    val earnedValue = earned.toDoubleOrNull()
    val valid = title.isNotBlank() && maxValue != null && earnedValue != null &&
        maxValue > 0.0 && earnedValue >= 0.0 && earnedValue <= maxValue
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (editMode) "编辑题目" else "录入题目") },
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
