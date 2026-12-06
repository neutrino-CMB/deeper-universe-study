package com.nexus.learning.domain.review

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GoalReviewPlannerTest {
    @Test
    fun onlyDueGoalsAreReturned() {
        val items = listOf(
            GoalReviewCandidate(1, "物理", "运动学", 99),
            GoalReviewCandidate(2, "数学", "圆锥曲线", 101)
        )
        assertEquals(listOf(1L), GoalReviewPlanner.dueGoals(items, 100).map { it.goalId })
    }

    @Test
    fun mostOverdueGoalsComeFirstAndDuplicatesAreRemoved() {
        val items = listOf(
            GoalReviewCandidate(2, "数学", "圆锥曲线", 80),
            GoalReviewCandidate(1, "物理", "运动学", 60),
            GoalReviewCandidate(2, "数学", "重复项", 50)
        )
        val due = GoalReviewPlanner.dueGoals(items, 100)
        assertEquals(listOf(1L, 2L), due.map { it.goalId })
        assertEquals(60L, due.first().dueAtMillis)
    }

    @Test
    fun emptyAndFutureOnlyListsProduceNoDueReviews() {
        assertTrue(GoalReviewPlanner.dueGoals(emptyList(), 100).isEmpty())
        assertTrue(GoalReviewPlanner.dueGoals(
            listOf(GoalReviewCandidate(1, "语文", "古诗文", 101)), 100
        ).isEmpty())
    }
}
