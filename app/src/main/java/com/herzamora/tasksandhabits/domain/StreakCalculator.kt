package com.herzamora.tasksandhabits.domain
import java.time.LocalDate

object StreakCalculator {
    /**
     * Number of consecutive logged days, counting back from today.
     * If today is not logged yet, counting starts from yesterday, so the streak
     * is only lost once a whole day passes without a log.
     */
    fun currentStreak(completedDates: Set<LocalDate>, today: LocalDate): Int {
        var cursor = if (today in completedDates) today else today.minusDays(1)
        var streak = 0
        while (cursor in completedDates) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }
}