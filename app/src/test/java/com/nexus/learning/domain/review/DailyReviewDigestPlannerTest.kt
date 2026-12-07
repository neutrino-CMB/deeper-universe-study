package com.nexus.learning.domain.review

import org.junit.Assert.assertEquals
import org.junit.Test

class DailyReviewDigestPlannerTest {
    @Test
    fun countsEveryDueQueueAtTheBoundary() {
        val digest = DailyReviewDigestPlanner.plan(
            nowMillis = 100L,
            goalDueAtMillis = listOf(99L, 100L, 101L),
            vocabularyDueAtMillis = listOf(100L),
            englishDueAtMillis = listOf(101L),
            recitationDueAtMillis = listOf(0L, 100L),
            mistakeDueAtMillis = listOf(null, 100L, 101L),
            tasks = emptyList()
        )

        assertEquals(2, digest.goals)
        assertEquals(1, digest.vocabulary)
        assertEquals(0, digest.english)
        assertEquals(2, digest.recitation)
        assertEquals(2, digest.mistakes)
        assertEquals(0, digest.overdueTasks)
        assertEquals(7, digest.total)
    }

    @Test
    fun includesOnlyActuallyOverdueUnfinishedTasks() {
        val digest = DailyReviewDigestPlanner.plan(
            nowMillis = 10 * 60_000L,
            goalDueAtMillis = emptyList(),
            vocabularyDueAtMillis = emptyList(),
            englishDueAtMillis = emptyList(),
            recitationDueAtMillis = emptyList(),
            mistakeDueAtMillis = emptyList(),
            tasks = listOf(
                DailyReviewDigestPlanner.TaskCandidate(0L, 5, false, "PLANNED"),
                DailyReviewDigestPlanner.TaskCandidate(0L, 10, false, "PLANNED"),
                DailyReviewDigestPlanner.TaskCandidate(0L, 1, true, "COMPLETED"),
                DailyReviewDigestPlanner.TaskCandidate(0L, 1, false, "DEFERRED"),
                DailyReviewDigestPlanner.TaskCandidate(0L, -5, false, "PLANNED")
            )
        )

        assertEquals(2, digest.overdueTasks)
        assertEquals(2, digest.total)
    }

    @Test
    fun emptyQueuesProduceAnEmptyDigest() {
        val digest = DailyReviewDigestPlanner.plan(
            nowMillis = 1L,
            goalDueAtMillis = emptyList(),
            vocabularyDueAtMillis = emptyList(),
            englishDueAtMillis = emptyList(),
            recitationDueAtMillis = emptyList(),
            mistakeDueAtMillis = emptyList(),
            tasks = emptyList()
        )

        assertEquals(0, digest.total)
    }
}
