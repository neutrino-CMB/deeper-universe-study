package com.nexus.learning.domain.rolling

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RollingStudyPlannerTest {
    private val day = 24L * 60L * 60L * 1000L

    @Test
    fun dueBlocksArePrioritizedAndPausedOrMasteredBlocksAreHidden() {
        val now = 20L * day
        val due = RollingStudyBlock("1", "数学", "圆锥曲线", nextDueAtMillis = now - day)
        val upcoming = RollingStudyBlock("2", "物理", "电磁感应", nextDueAtMillis = now + 2 * day)
        val paused = RollingStudyBlock("3", "化学", "有机推断", nextDueAtMillis = now, isPaused = true)
        val mastered = RollingStudyBlock("4", "生物", "遗传", mastery = RollingMastery.MASTERED)

        val queue = RollingStudyPlanner.activeQueue(listOf(upcoming, paused, mastered, due), now)

        assertEquals(listOf("1", "2"), queue.map { it.block.id })
        assertTrue(queue.first().isDue)
        assertFalse(queue.last().isDue)
        assertEquals(2, queue.last().daysUntilDue)
    }

    @Test
    fun neverStudiedBlockWithoutDueDateIsDueImmediately() {
        val status = RollingStudyPlanner.status(
            RollingStudyBlock("new", "化学", "有机推断"),
            nowMillis = 10L * day
        )
        assertTrue(status.isDue)
        assertEquals(null, status.daysUntilDue)
    }

    @Test
    fun recordingCycleSchedulesNextRotationBasedOnMastery() {
        val block = RollingStudyBlock("1", "物理", "力学综合", rotationIntervalDays = 6)
        val updated = RollingStudyPlanner.recordCycle(block, 10L * day, RollingMastery.DEVELOPING)

        assertEquals(1, updated.completedCycles)
        assertEquals(10L * day, updated.lastStudiedAtMillis)
        assertEquals(13L * day, updated.nextDueAtMillis)
        assertEquals(RollingMastery.DEVELOPING, updated.mastery)
    }

    @Test(expected = IllegalArgumentException::class)
    fun pausedBlockCannotBeAdvanced() {
        RollingStudyPlanner.recordCycle(
            RollingStudyBlock("1", "数学", "导数", isPaused = true),
            1L,
            RollingMastery.SOLID
        )
    }
}
