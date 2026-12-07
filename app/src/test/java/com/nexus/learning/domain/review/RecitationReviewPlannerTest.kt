package com.nexus.learning.domain.review

import org.junit.Assert.assertEquals
import org.junit.Test

class RecitationReviewPlannerTest {
    @Test
    fun forgottenOrFuzzySegmentsReturnTomorrow() {
        assertEquals(1, RecitationReviewPlanner.intervalDays("NEW", 1))
        assertEquals(1, RecitationReviewPlanner.intervalDays("FUZZY", 2))
    }

    @Test
    fun masteredSegmentsReturnOnIncreasingIntervals() {
        assertEquals(3, RecitationReviewPlanner.intervalDays("MASTERED", 1))
        assertEquals(7, RecitationReviewPlanner.intervalDays("MASTERED", 2))
        assertEquals(14, RecitationReviewPlanner.intervalDays("MASTERED", 3))
        assertEquals(14, RecitationReviewPlanner.intervalDays("MASTERED", 8))
    }
}
