package com.nexus.learning.domain.review

object RecitationReviewPlanner {
    fun intervalDays(state: String, attempts: Int): Int = when (state) {
        "MASTERED" -> when {
            attempts <= 1 -> 3
            attempts == 2 -> 7
            else -> 14
        }
        "FUZZY" -> 1
        else -> 1
    }
}
