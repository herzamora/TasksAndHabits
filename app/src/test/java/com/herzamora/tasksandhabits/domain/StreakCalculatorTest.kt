package com.herzamora.tasksandhabits.domain
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class StreakCalculatorTest {
    private val today = LocalDate.of(2026, 11, 10)
    private fun daysAgo(n: Long): LocalDate = today.minusDays(n)
    private fun streak(vararg dates: LocalDate): Int =
        StreakCalculator.currentStreak(dates.toSet(), today)
    @Test
    fun `no logs gives zero`() {
        assertEquals(0, streak())
    }
    @Test
    fun `only today gives one`() {
        assertEquals(1, streak(today))
    }
    @Test
    fun `only yesterday gives one because today is not over yet`() {
        assertEquals(1, streak(daysAgo(1)))
    }
    @Test
    fun `today and yesterday give two`() {
        assertEquals(2, streak(today, daysAgo(1)))
    }
    @Test
    fun `a gap ends the streak`() {
        // today and yesterday, then a missed day, then older logs that no longer count
        assertEquals(2, streak(today, daysAgo(1), daysAgo(3), daysAgo(4)))
    }
    @Test
    fun `done today but not yesterday gives one`() {
        assertEquals(1, streak(today, daysAgo(2), daysAgo(3)))
    }
    @Test
    fun `a streak that ended before yesterday is lost`() {
        assertEquals(0, streak(daysAgo(2), daysAgo(3)))
    }
    @Test
    fun `a long chain ending today is fully counted across months and years`() {
        val chain = (0L until 400L).map { daysAgo(it) }.toSet()
        assertEquals(400, StreakCalculator.currentStreak(chain, today))
    }
    @Test
    fun `a long chain ending yesterday is also counted`() {
        val chain = (1L..400L).map { daysAgo(it) }.toSet()
        assertEquals(400, StreakCalculator.currentStreak(chain, today))
    }
    @Test
    fun `future dates are ignored`() {
        assertEquals(1, streak(today, today.plusDays(1)))
        assertEquals(0, streak(today.plusDays(1)))
    }
}