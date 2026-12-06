package com.nexus.learning.domain.vocabulary

import java.time.Duration
import java.time.Instant
import kotlin.math.max

/**
 * A small SM-2-inspired scheduler. Review history should be persisted by the
 * repository layer; this class only calculates the next state.
 *
 * Quality scale:
 * 0 = complete blackout, 1 = incorrect, 2 = difficult/incorrect,
 * 3 = correct with substantial effort, 4 = correct, 5 = effortless.
 */
data class ReviewGrade(val quality: Int) {
    init { require(quality in 0..5) { "Quality must be between 0 and 5." } }
}

data class ReviewSchedule(
    val repetitions: Int = 0,
    val easeFactor: Double = 2.5,
    val intervalDays: Int = 0,
    val dueAt: Instant = Instant.now()
)

object SpacedRepetition {
    fun next(current: ReviewSchedule, grade: ReviewGrade, reviewedAt: Instant): ReviewSchedule {
        val q = grade.quality
        val updatedEase = max(
            1.3,
            current.easeFactor + (0.1 - (5 - q) * (0.08 + (5 - q) * 0.02))
        )

        if (q < 3) {
            return ReviewSchedule(
                repetitions = 0,
                easeFactor = updatedEase,
                intervalDays = 1,
                dueAt = reviewedAt.plus(Duration.ofDays(1))
            )
        }

        val nextRepetitions = current.repetitions + 1
        val interval = when (nextRepetitions) {
            1 -> 1
            2 -> 3
            else -> max(1, (current.intervalDays * updatedEase).toInt())
        }

        return ReviewSchedule(
            repetitions = nextRepetitions,
            easeFactor = updatedEase,
            intervalDays = interval,
            dueAt = reviewedAt.plus(Duration.ofDays(interval.toLong()))
        )
    }
}
