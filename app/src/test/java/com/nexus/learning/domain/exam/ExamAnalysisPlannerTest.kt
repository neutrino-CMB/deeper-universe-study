package com.nexus.learning.domain.exam

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExamAnalysisPlannerTest {
    @Test fun aggregatesScoresAndSubjectRates() {
        val result = ExamAnalysisPlanner.analyze(
            listOf(ExamSubjectResult("数学", 108.0, 150.0), ExamSubjectResult("英语", 126.0, 150.0)),
            emptyList()
        )
        assertEquals(234.0, result.totalScore, 0.001)
        assertEquals(300.0, result.totalMaximum, 0.001)
        assertEquals(0.78, result.scoreRate, 0.001)
        assertEquals(0.72, result.subjectRates["数学"]!!, 0.001)
        assertEquals(0.84, result.subjectRates["英语"]!!, 0.001)
    }

    @Test fun ranksWeakPointsAndCountsErrorCategories() {
        val result = ExamAnalysisPlanner.analyze(
            emptyList(),
            listOf(
                ExamQuestionReview("数学", 6.0, "思路错误", "导数单调性"),
                ExamQuestionReview("数学", 4.0, "计算失误", "导数单调性"),
                ExamQuestionReview("物理", 8.0, "模型识别", "动量守恒")
            )
        )
        assertEquals("导数单调性", result.weakPoints.first().knowledgePoint)
        assertEquals(10.0, result.weakPoints.first().lostPoints, 0.001)
        assertEquals("动量守恒", result.weakPoints.last().knowledgePoint)
        assertEquals(8.0, result.weakPoints.last().lostPoints, 0.001)
        assertEquals(1, result.weakPoints.last().occurrences)
        assertEquals(3, result.errorCategoryCounts.values.sum())
    }

    @Test fun ignoresInvalidRowsAndHandlesEmptyPaper() {
        val result = ExamAnalysisPlanner.analyze(
            listOf(ExamSubjectResult("数学", 160.0, 150.0), ExamSubjectResult("", 10.0, 20.0)),
            listOf(ExamQuestionReview("数学", 0.0, "计算", "导数"))
        )
        assertEquals(0.0, result.totalScore, 0.001)
        assertEquals(0.0, result.scoreRate, 0.001)
        assertTrue(result.subjectRates.isEmpty())
        assertTrue(result.weakPoints.isEmpty())
    }
}
