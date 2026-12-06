package com.nexus.learning.domain.review

data class GoalReviewCandidate(
    val goalId: Long,
    val subject: String,
    val module: String,
    val dueAtMillis: Long
)

object GoalReviewPlanner {
    /** Returns only due goals, oldest deadline first, with a stable subject/module tie-break. */
    fun dueGoals(candidates: List<GoalReviewCandidate>, nowMillis: Long): List<GoalReviewCandidate> =
        candidates
            .distinctBy { it.goalId }
            .filter { it.dueAtMillis <= nowMillis }
            .sortedWith(
                compareBy<GoalReviewCandidate> { it.dueAtMillis }
                    .thenBy { it.subject.lowercase() }
                    .thenBy { it.module.lowercase() }
            )
}
