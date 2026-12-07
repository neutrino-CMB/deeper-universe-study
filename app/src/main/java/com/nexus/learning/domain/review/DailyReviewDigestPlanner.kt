package com.nexus.learning.domain.review

data class DailyReviewDigest(
    val goals: Int,
    val vocabulary: Int,
    val english: Int,
    val recitation: Int,
    val mistakes: Int,
    val overdueTasks: Int
) {
    val total: Int
        get() = goals + vocabulary + english + recitation + mistakes + overdueTasks
}

/** Pure due-queue aggregation so digest behavior can be tested without Android APIs. */
object DailyReviewDigestPlanner {
    data class TaskCandidate(
        val scheduledAtMillis: Long,
        val durationMinutes: Int,
        val isCompleted: Boolean,
        val status: String
    )

    fun plan(
        nowMillis: Long,
        goalDueAtMillis: Iterable<Long>,
        vocabularyDueAtMillis: Iterable<Long>,
        englishDueAtMillis: Iterable<Long>,
        recitationDueAtMillis: Iterable<Long>,
        mistakeDueAtMillis: Iterable<Long?>,
        tasks: Iterable<TaskCandidate>
    ): DailyReviewDigest = DailyReviewDigest(
        goals = goalDueAtMillis.count { it <= nowMillis },
        vocabulary = vocabularyDueAtMillis.count { it <= nowMillis },
        english = englishDueAtMillis.count { it <= nowMillis },
        recitation = recitationDueAtMillis.count { it <= nowMillis },
        mistakes = mistakeDueAtMillis.count { it == null || it <= nowMillis },
        overdueTasks = tasks.count { task ->
            !task.isCompleted &&
                task.status != "COMPLETED" &&
                task.status != "DEFERRED" &&
                task.scheduledAtMillis + task.durationMinutes.coerceAtLeast(0).toLong() * MILLIS_PER_MINUTE <= nowMillis
        }
    )

    private const val MILLIS_PER_MINUTE = 60_000L
}
