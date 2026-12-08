package com.herzamora.tasksandhabits.domain
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flow

/** The only place the rest of the app asks "what day is it?". */
interface TodayProvider {
    /** The current local date. */
    fun today(): LocalDate
    /** Emits the current date right away, and again every time the date changes. */
    fun observeToday(): Flow<LocalDate>
}

class SystemTodayProvider(
    private val clock: Clock = Clock.systemDefaultZone(),
) : TodayProvider {
    override fun today(): LocalDate = LocalDate.now(clock)
    override fun observeToday(): Flow<LocalDate> = flow {
        while (true) {
            val now = ZonedDateTime.now(clock)
            val today = now.toLocalDate()
            emit(today)

            val nextMidnight = today.plusDays(1).atStartOfDay(clock.zone)
            val untilMidnight = Duration.between(now, nextMidnight).toMillis() + 1
            // Never sleep longer than a minute, so a manual change of the
            // device clock is noticed quickly.
            delay(minOf(untilMidnight, RECHECK_MILLIS))
        }
    }.distinctUntilChanged()
    private companion object {
        const val RECHECK_MILLIS = 60_000L
    }
}
