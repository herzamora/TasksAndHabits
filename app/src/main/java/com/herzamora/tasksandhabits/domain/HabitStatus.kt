package com.herzamora.tasksandhabits.domain
import java.time.LocalDate

/** What a habit's day looks like. Derived from the logs; never stored. */
enum class HabitStatus {
    /** A log exists for that day. */
    DONE,
    /** The day is over, the habit already existed, and there is no log. */
    MISSED,
    /** It is today and not logged yet: still possible to do. */
    PENDING,
    /** Before the habit existed, or in the future, with no log. */
    NOT_APPLICABLE;
    companion object {
        fun of(
            date: LocalDate,
            today: LocalDate,
            createdOn: LocalDate,
            completedDates: Set<LocalDate>,
        ): HabitStatus = when {
            date in completedDates -> DONE
            date == today -> PENDING
            date < today && date >= createdOn -> MISSED
            else -> NOT_APPLICABLE
        }
    }
}