package com.isaactony.streakly.data

import org.junit.Assert.assertEquals
import org.junit.Test

class HabitTest {
    private val today = 20_000L
    private fun habit(vararg days: Long, created: Long = today - 100) =
        Habit(1, "Test", "💧", 0xFF000000, created, days.toSet())

    @Test fun `streak counts consecutive days ending today`() =
        assertEquals(3, habit(today, today - 1, today - 2, today - 4).currentStreak(today))

    @Test fun `streak survives until today is checked off`() =
        assertEquals(2, habit(today - 1, today - 2).currentStreak(today))

    @Test fun `streak breaks after a missed day`() =
        assertEquals(0, habit(today - 2, today - 3).currentStreak(today))

    @Test fun `best streak finds the longest run`() =
        assertEquals(4, habit(1, 2, 3, 4, 10, 11, today).bestStreak())

    @Test fun `best streak of empty habit is zero`() = assertEquals(0, habit().bestStreak())

    @Test fun `completion rate is bounded by habit age`() =
        assertEquals(0.5f, habit(today, created = today - 1).completionRate(30, today), 0.001f)

    @Test fun `completion rate over 30 days`() =
        assertEquals(15f / 30f, habit(*(0L until 15L).map { today - it }.toLongArray()).completionRate(30, today), 0.001f)
}
