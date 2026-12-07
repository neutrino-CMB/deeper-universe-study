package com.nexus.learning.domain.exam

/** A scored question captured during a paper review. */
data class ExamQuestionResult(
    val questionId: String,
    val title: String,
    val questionType: String = "未分类",
    val maxScore: Double,
    val earnedScore: Double,
    val knowledgePoints: List<String> = emptyList(),
    val errorType: String = "未归因",
    val reflection: String = ""
) {
    init {
        require(questionId.isNotBlank()) { "questionId must not be blank" }
        require(maxScore > 0.0) { "maxScore must be positive" }
        require(earnedScore >= 0.0 && earnedScore <= maxScore) {
            "earnedScore must be between zero and maxScore"
        }
    }

    val lostScore: Double get() = maxScore - earnedScore
}

data class ExamDimensionLoss(
    val label: String,
    val lostScore: Double,
    val questionCount: Int
)

data class ExamAnalysisReport(
    val totalScore: Double,
    val maxScore: Double,
    val percentage: Double,
    val lostScore: Double,
    val questionCount: Int,
    val dimensionsByQuestionType: List<ExamDimensionLoss>,
    val dimensionsByKnowledgePoint: List<ExamDimensionLoss>,
    val dimensionsByErrorType: List<ExamDimensionLoss>,
    val questionsNeedingReview: List<ExamQuestionResult>
)

object ExamAnalyzer {
    fun analyze(questions: List<ExamQuestionResult>): ExamAnalysisReport {
        require(questions.map { it.questionId }.distinct().size == questions.size) {
            "questionId values must be unique within a paper"
        }
        val total = questions.sumOf { it.earnedScore }
        val maximum = questions.sumOf { it.maxScore }
        return ExamAnalysisReport(
            totalScore = total,
            maxScore = maximum,
            percentage = if (maximum == 0.0) 0.0 else total / maximum * 100.0,
            lostScore = maximum - total,
            questionCount = questions.size,
            dimensionsByQuestionType = aggregate(questions) {
                listOf(it.questionType.ifBlank { "未分类" })
            },
            dimensionsByKnowledgePoint = aggregate(questions) {
                it.knowledgePoints.map(String::trim).filter(String::isNotBlank).distinct()
                    .ifEmpty { listOf("未标记知识点") }
            },
            dimensionsByErrorType = aggregate(questions) {
                listOf(it.errorType.ifBlank { "未归因" })
            },
            questionsNeedingReview = questions.filter { it.lostScore > 0.0 }
                .sortedWith(compareByDescending<ExamQuestionResult> { it.lostScore }.thenBy { it.questionId })
        )
    }

    private fun aggregate(
        questions: List<ExamQuestionResult>,
        labels: (ExamQuestionResult) -> List<String>
    ): List<ExamDimensionLoss> {
        val buckets = linkedMapOf<String, Pair<Double, Int>>()
        questions.forEach { question ->
            labels(question).forEach { label ->
                val current = buckets[label] ?: (0.0 to 0)
                buckets[label] = (current.first + question.lostScore) to (current.second + 1)
            }
        }
        return buckets.map { (label, values) ->
            ExamDimensionLoss(label, values.first, values.second)
        }.sortedWith(compareByDescending<ExamDimensionLoss> { it.lostScore }.thenBy { it.label })
    }
}
