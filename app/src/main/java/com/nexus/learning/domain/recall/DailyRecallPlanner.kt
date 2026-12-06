package com.nexus.learning.domain.recall

/**
 * A daily retrieval target is a number of checks, not a quota of newly created content.
 */
enum class RecallKind {
    VOCABULARY,
    CHUNK,
    READING_SENTENCE,
    WRITING_SENTENCE
}

data class DailyRecallTargets(
    val vocabulary: Int = 30,
    val chunks: Int = 20,
    val readingSentences: Int = 5,
    val writingSentences: Int = 3
) {
    init {
        require(vocabulary >= 0)
        require(chunks >= 0)
        require(readingSentences >= 0)
        require(writingSentences >= 0)
    }

    fun total(): Int = vocabulary + chunks + readingSentences + writingSentences

    fun forKind(kind: RecallKind): Int = when (kind) {
        RecallKind.VOCABULARY -> vocabulary
        RecallKind.CHUNK -> chunks
        RecallKind.READING_SENTENCE -> readingSentences
        RecallKind.WRITING_SENTENCE -> writingSentences
    }
}

data class RecallCandidate(
    val id: Long,
    val kind: RecallKind,
    val dueAtMillis: Long,
    val createdAtMillis: Long,
    val lastReviewedAtMillis: Long? = null,
    val failureCount: Int = 0,
    val consecutiveCorrect: Int = 0
)

enum class RecallSelectionReason {
    DUE_REVIEW,
    WEAK_ITEM,
    NEW_ITEM,
    CUMULATIVE_CHECK
}

data class PlannedRecall(
    val candidate: RecallCandidate,
    val reason: RecallSelectionReason
)

/**
 * Builds a predictable, offline daily queue.
 *
 * Selection order within each content type:
 * 1. due reviews (most overdue first)
 * 2. weak items not yet due
 * 3. never-reviewed items
 * 4. older cumulative checks
 *
 * Each content type has its own quota, so a large vocabulary backlog cannot
 * consume the chunk or sentence checks.
 */
object DailyRecallPlanner {

    fun createPlan(
        candidates: List<RecallCandidate>,
        targets: DailyRecallTargets = DailyRecallTargets(),
        nowMillis: Long
    ): List<PlannedRecall> {
        return RecallKind.values().flatMap { kind ->
            selectForKind(
                candidates = candidates.filter { it.kind == kind }.distinctBy { it.id },
                quota = targets.forKind(kind),
                nowMillis = nowMillis
            )
        }
    }

    private fun selectForKind(
        candidates: List<RecallCandidate>,
        quota: Int,
        nowMillis: Long
    ): List<PlannedRecall> {
        if (quota == 0 || candidates.isEmpty()) return emptyList()

        val due = candidates
            .filter { it.dueAtMillis <= nowMillis }
            .sortedWith(
                compareBy<RecallCandidate> { it.dueAtMillis }
                    .thenByDescending { it.failureCount }
                    .thenBy { it.createdAtMillis }
            )

        val weak = candidates
            .filter { it.dueAtMillis > nowMillis && it.failureCount > 0 }
            .sortedWith(
                compareByDescending<RecallCandidate> { it.failureCount }
                    .thenBy { it.dueAtMillis }
                    .thenBy { it.createdAtMillis }
            )

        val fresh = candidates
            .filter { it.dueAtMillis > nowMillis && it.lastReviewedAtMillis == null && it.failureCount == 0 }
            .sortedBy { it.createdAtMillis }

        val cumulative = candidates
            .filter {
                it.dueAtMillis > nowMillis &&
                    it.lastReviewedAtMillis != null &&
                    it.failureCount == 0
            }
            .sortedWith(
                compareBy<RecallCandidate> { it.lastReviewedAtMillis ?: Long.MAX_VALUE }
                    .thenBy { it.dueAtMillis }
            )

        val ordered = buildList {
            due.forEach {
                add(PlannedRecall(
                    it,
                    if (it.lastReviewedAtMillis == null) RecallSelectionReason.NEW_ITEM
                    else RecallSelectionReason.DUE_REVIEW
                ))
            }
            weak.forEach { add(PlannedRecall(it, RecallSelectionReason.WEAK_ITEM)) }
            fresh.forEach { add(PlannedRecall(it, RecallSelectionReason.NEW_ITEM)) }
            cumulative.forEach { add(PlannedRecall(it, RecallSelectionReason.CUMULATIVE_CHECK)) }
        }

        return ordered.take(quota)
    }
}
