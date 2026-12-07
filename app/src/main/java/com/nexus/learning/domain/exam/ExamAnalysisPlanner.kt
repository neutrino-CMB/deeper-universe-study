package com.nexus.learning.domain.exam

/** Deterministic analysis of manually reviewed paper results. */
data class ExamSubjectResult(val subject: String, val score: Double, val maximumScore: Double)
data class ExamQuestionReview(
    val subject: String,
    val lostPoints: Double,
    val errorCategory: String,
    val knowledgePoint: String = ""
)
data class WeakPointSummary(
    val subject: String,
    val knowledgePoint: String,
    val occurrences: Int,
    val lostPoints: Double
)
data class ExamAnalysis(
    val totalScore: Double,
    val totalMaximum: Double,
    val scoreRate: Double,
    val subjectRates: Map<String, Double>,
    val errorCategoryCounts: Map<String, Int>,
    val weakPoints: List<WeakPointSummary>
)

/**
 * Reports only evidence supplied by the student. A single paper is not treated
 * as a definitive mastery estimate, and invalid score rows are ignored.
 */
object ExamAnalysisPlanner {
    fun analyze(
        subjectResults: List<ExamSubjectResult>,
        questionReviews: List<ExamQuestionReview>
    ): ExamAnalysis {
        val validResults = subjectResults.filter {
            it.subject.isNotBlank() && it.maximumScore > 0.0 &&
                it.score >= 0.0 && it.score <= it.maximumScore
        }
        val totalScore = validResults.sumOf { it.score }
        val totalMaximum = validResults.sumOf { it.maximumScore }
        val subjectRates = validResults.groupBy { it.subject.trim() }.mapValues { (_, rows) ->
            val max = rows.sumOf { it.maximumScore }
            rows.sumOf { it.score } / max
        }
        val validReviews = questionReviews.filter {
            it.subject.isNotBlank() && it.lostPoints > 0.0 && it.errorCategory.isNotBlank()
        }
        val categoryCounts = validReviews.groupingBy { it.errorCategory.trim() }
            .eachCount().toSortedMap()
        val weakPoints = validReviews.filter { it.knowledgePoint.isNotBlank() }
            .groupBy { it.subject.trim() to it.knowledgePoint.trim() }
            .map { (key, rows) ->
                WeakPointSummary(key.first, key.second, rows.size, rows.sumOf { it.lostPoints })
            }
            .sortedWith(
                compareByDescending<WeakPointSummary> { it.lostPoints }
                    .thenByDescending { it.occurrences }
                    .thenBy { it.subject }
                    .thenBy { it.knowledgePoint }
            )
        return ExamAnalysis(
            totalScore = totalScore,
            totalMaximum = totalMaximum,
            scoreRate = if (totalMaximum > 0.0) totalScore / totalMaximum else 0.0,
            subjectRates = subjectRates,
            errorCategoryCounts = categoryCounts,
            weakPoints = weakPoints
        )
    }
}
