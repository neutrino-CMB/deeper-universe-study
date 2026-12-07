package com.nexus.learning.reminders

import java.util.Calendar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DailyReviewDigestSchedulerTest {
    @Test
    fun schedulesForTheNextLocalEightOClock() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 7, 7, 30, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val delay = DailyReviewDigestScheduler.nextRunDelayMillis(now.timeInMillis, 8)
        val next = Calendar.getInstance().apply { timeInMillis = now.timeInMillis + delay }

        assertEquals(8, next.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, next.get(Calendar.MINUTE))
        assertEquals(30 * 60_000L, delay)
    }

    @Test
    fun schedulesTomorrowWhenTheDailyTimeHasPassed() {
        val now = Calendar.getInstance().apply {
            set(2026, Calendar.DECEMBER, 7, 8, 1, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val delay = DailyReviewDigestScheduler.nextRunDelayMillis(now.timeInMillis, 8)
        val next = Calendar.getInstance().apply { timeInMillis = now.timeInMillis + delay }

        assertEquals(8, next.get(Calendar.HOUR_OF_DAY))
        assertEquals(0, next.get(Calendar.MINUTE))
        assertEquals(8, next.get(Calendar.DAY_OF_MONTH))
        assertTrue(delay > 23L * 60L * 60L * 1000L)
    }
}
