package com.herzamora.tasksandhabits.domain
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Test

class HabitStatusTest {
    private val today = LocalDate.of(2026, 11, 10)
    private val createdOn = LocalDate.of(2026, 11, 1)
    private fun statusOf(date: LocalDate, vararg logged: LocalDate): HabitStatus =
        HabitStatus.of(date, today, createdOn, logged.toSet())
    @Test
    fun `a past day with a log is done`() {
        val day = LocalDate.of(2026, 11, 5)
        assertEquals(HabitStatus.DONE, statusOf(day, day))
    }
    @Test
    fun `a past day without a log is missed`() {
        assertEquals(HabitStatus.MISSED, statusOf(LocalDate.of(2026, 11, 5)))
    }
    @Test
    fun `the creation day itself counts as missed if it was not logged`() {
        assertEquals(HabitStatus.MISSED, statusOf(createdOn))
    }
    @Test
    fun `today without a log is pending`() {
        assertEquals(HabitStatus.PENDING, statusOf(today))
    }
    @Test
    fun `today with a log is done`() {
        assertEquals(HabitStatus.DONE, statusOf(today, today))
    }
    @Test
    fun `a day before the habit existed is not applicable`() {
        assertEquals(HabitStatus.NOT_APPLICABLE, statusOf(LocalDate.of(2026, 10, 31)))
    }
    @Test
    fun `a future day without a log is not applicable`() {
        assertEquals(HabitStatus.NOT_APPLICABLE, statusOf(today.plusDays(1)))
    }
    @Test
    fun `a log always wins, even before the creation day`() {
        val day = LocalDate.of(2026, 10, 31)
        assertEquals(HabitStatus.DONE, statusOf(day, day))
    }
    @Test
    fun `a habit created today has no missed days`() {
        val status = HabitStatus.of(
            date = today.minusDays(1),
            today = today,
            createdOn = today,
            completedDates = emptySet(),
        )
        assertEquals(HabitStatus.NOT_APPLICABLE, status)
    }
}