package com.nexus.learning.domain.exam

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExamAnalyzerTest {
    @Test
    fun calculatesPaperScoreAndLossesByKnowledgePoint() {
        val report = ExamAnalyzer.analyze(
            listOf(
                ExamQuestionResult("1", "选择题", "选择", 5.0, 5.0, listOf("函数")),
                ExamQuestionResult("2", "导数大题", "解答", 12.0, 6.0, listOf("导数", "单调性"), "方法不熟"),
                ExamQuestionResult("3", "圆锥曲线", "解答", 15.0, 9.0, listOf("圆锥曲线", "计算"), "计算失误")
            )
        )
        assertEquals(20.0, report.totalScore, 0.0001)
        assertEquals(32.0, report.maxScore, 0.0001)
        assertEquals(62.5, report.percentage, 0.0001)
        assertEquals(12.0, report.lostScore, 0.0001)
        // Equal-loss dimensions use a stable alphabetical tie-break.
        assertEquals("单调性", report.dimensionsByKnowledgePoint.first().label)
        assertEquals(6.0, report.dimensionsByKnowledgePoint.first().lostScore, 0.0001)
        assertEquals(2, report.questionsNeedingReview.size)
    }

    @Test
    fun fullScorePaperHasNoReviewQuestionsAndZeroLoss() {
        val report = ExamAnalyzer.analyze(
            listOf(ExamQuestionResult("1", "基础题", "选择", 4.0, 4.0))
        )
        assertEquals(100.0, report.percentage, 0.0001)
        assertEquals(0.0, report.lostScore, 0.0001)
        assertTrue(report.questionsNeedingReview.isEmpty())
    }

    @Test
    fun emptyPaperReturnsSafeZeroSummary() {
        val report = ExamAnalyzer.analyze(emptyList())
        assertEquals(0.0, report.percentage, 0.0001)
        assertEquals(0.0, report.maxScore, 0.0001)
        assertTrue(report.dimensionsByErrorType.isEmpty())
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsEarnedScoreAboveMaximum() {
        ExamQuestionResult("1", "invalid", maxScore = 3.0, earnedScore = 4.0)
    }

    @Test(expected = IllegalArgumentException::class)
    fun rejectsDuplicateQuestionIdsInOnePaper() {
        ExamAnalyzer.analyze(
            listOf(
                ExamQuestionResult("same", "A", maxScore = 3.0, earnedScore = 1.0),
                ExamQuestionResult("same", "B", maxScore = 3.0, earnedScore = 2.0)
            )
        )
    }
}
