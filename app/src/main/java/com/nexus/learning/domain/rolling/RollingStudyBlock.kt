package com.nexus.learning.domain.rolling

/**
 * A long-running syllabus unit that must remain visible across weekly plans.
 * It is intentionally separate from a one-off calendar task.
 */
data class RollingStudyBlock(
    val id: String,
    val subject: String,
    val title: String,
    val rotationIntervalDays: Int = 3,
    val lastStudiedAtMillis: Long? = null,
    val nextDueAtMillis: Long? = null,
    val completedCycles: Int = 0,
    val mastery: RollingMastery = RollingMastery.NOT_STARTED,
    val isPaused: Boolean = false
) {
    init {
        require(id.isNotBlank()) { "id must not be blank" }
        require(subject.isNotBlank()) { "subject must not be blank" }
        require(title.isNotBlank()) { "title must not be blank" }
        require(rotationIntervalDays in 1..30) { "rotation interval must be between 1 and 30 days" }
        require(completedCycles >= 0) { "completed cycles cannot be negative" }
    }
}

enum class RollingMastery {
    NOT_STARTED, NEEDS_REVIEW, DEVELOPING, SOLID, MASTERED
}

data class RollingBlockStatus(
    val block: RollingStudyBlock,
    val isDue: Boolean,
    val daysUntilDue: Int?,
    val daysSinceLastStudy: Int?
)

object RollingStudyPlanner {
    private const val DAY_MILLIS = 24L * 60L * 60L * 1000L

    /** Due blocks appear first; paused and completed blocks never enter the active queue. */
    fun status(block: RollingStudyBlock, nowMillis: Long): RollingBlockStatus {
        val dueAt = block.nextDueAtMillis
        val isDue = !block.isPaused && (dueAt == null || dueAt <= nowMillis)
        val daysUntil = dueAt?.let { millis ->
            if (millis <= nowMillis) 0 else ((millis - nowMillis + DAY_MILLIS - 1) / DAY_MILLIS).toInt()
        }
        val daysSince = block.lastStudiedAtMillis?.let { last ->
            if (last > nowMillis) 0 else ((nowMillis - last) / DAY_MILLIS).toInt()
        }
        return RollingBlockStatus(block, isDue, daysUntil, daysSince)
    }

    fun activeQueue(blocks: List<RollingStudyBlock>, nowMillis: Long): List<RollingBlockStatus> =
        blocks.asSequence()
            .filterNot { it.isPaused || it.mastery == RollingMastery.MASTERED }
            .map { status(it, nowMillis) }
            .sortedWith(
                compareByDescending<RollingBlockStatus> { it.isDue }
                    .thenBy { it.block.nextDueAtMillis ?: Long.MAX_VALUE }
                    .thenBy { it.block.subject }
                    .thenBy { it.block.title }
            )
            .toList()

    /** Records one completed rotation without changing the student's weekly plan. */
    fun recordCycle(
        block: RollingStudyBlock,
        studiedAtMillis: Long,
        mastery: RollingMastery
    ): RollingStudyBlock {
        require(!block.isPaused) { "paused blocks cannot be advanced" }
        val interval = when (mastery) {
            RollingMastery.NOT_STARTED, RollingMastery.NEEDS_REVIEW -> 1
            RollingMastery.DEVELOPING -> maxOf(1, block.rotationIntervalDays / 2)
            RollingMastery.SOLID -> block.rotationIntervalDays
            RollingMastery.MASTERED -> minOf(30, block.rotationIntervalDays * 2)
        }
        return block.copy(
            lastStudiedAtMillis = studiedAtMillis,
            nextDueAtMillis = studiedAtMillis + interval * DAY_MILLIS,
            completedCycles = block.completedCycles + 1,
            mastery = mastery
        )
    }
}
