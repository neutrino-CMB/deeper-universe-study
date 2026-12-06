package com.nexus.learning.domain.recall

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyRecallPlannerTest {

    @Test
    fun defaultTargetsMatchStudentPlan() {
        val targets = DailyRecallTargets()
        assertEquals(30, targets.vocabulary)
        assertEquals(20, targets.chunks)
        assertEquals(5, targets.readingSentences)
        assertEquals(3, targets.writingSentences)
        assertEquals(58, targets.total())
    }

    @Test
    fun dueItemsAreSelectedBeforeWeakAndFreshItems() {
        val now = 1_000L
        val candidates = listOf(
            RecallCandidate(1, RecallKind.VOCABULARY, 900, 100, 950, 0, 2),
            RecallCandidate(2, RecallKind.VOCABULARY, 1_100, 200, 800, 2, 0),
            RecallCandidate(3, RecallKind.VOCABULARY, 1_200, 300, null, 0, 0)
        )

        val plan = DailyRecallPlanner.createPlan(
            candidates,
            DailyRecallTargets(vocabulary = 3, chunks = 0, readingSentences = 0, writingSentences = 0),
            now
        )

        assertEquals(listOf(1L, 2L, 3L), plan.map { it.candidate.id })
        assertEquals(RecallSelectionReason.DUE_REVIEW, plan[0].reason)
        assertEquals(RecallSelectionReason.WEAK_ITEM, plan[1].reason)
        assertEquals(RecallSelectionReason.NEW_ITEM, plan[2].reason)
    }

    @Test
    fun eachContentTypeKeepsItsOwnQuota() {
        val now = 10L
        val candidates = (1L..40L).map {
            RecallCandidate(it, RecallKind.VOCABULARY, 0, 0, 1)
        } + (41L..70L).map {
            RecallCandidate(it, RecallKind.CHUNK, 0, 0, 1)
        }

        val plan = DailyRecallPlanner.createPlan(
            candidates,
            DailyRecallTargets(vocabulary = 2, chunks = 3, readingSentences = 0, writingSentences = 0),
            now
        )

        assertEquals(5, plan.size)
        assertEquals(2, plan.count { it.candidate.kind == RecallKind.VOCABULARY })
        assertEquals(3, plan.count { it.candidate.kind == RecallKind.CHUNK })
    }

    @Test
    fun planNeverExceedsAvailableItemsOrConfiguredTargets() {
        val now = 100L
        val candidates = listOf(
            RecallCandidate(1, RecallKind.READING_SENTENCE, 0, 0, 50),
            RecallCandidate(2, RecallKind.WRITING_SENTENCE, 0, 0, 50)
        )

        val plan = DailyRecallPlanner.createPlan(candidates, nowMillis = now)

        assertEquals(2, plan.size)
        assertTrue(plan.all { it.candidate.id in setOf(1L, 2L) })
    }
}
