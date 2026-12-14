package dev.practicejournal.core

import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.transformLatest

/**
 * Today's date in the clock's timezone, emitted again at each 00:00, when the day ends
 * (spec §3.3). Everything that needs "today" reads it from here, so tests can fix the clock.
 *
 * [timeChanges] ticks when the phone's time or timezone is changed: the date is read again
 * and the wait for midnight worked out afresh, instead of sleeping on the old answer.
 */
@OptIn(ExperimentalCoroutinesApi::class)
fun today(clock: Clock, timeChanges: Flow<Unit> = emptyFlow()): Flow<LocalDate> =
    merge(flowOf(Unit), timeChanges)
        .transformLatest {
            while (true) {
                val now = ZonedDateTime.now(clock)
                emit(now.toLocalDate())
                delay(timeUntilNextMidnight(now).toMillis())
            }
        }
        .distinctUntilChanged()

/** Usually 24 h from midnight, but 23 h or 25 h on the days the clocks change. */
internal fun timeUntilNextMidnight(now: ZonedDateTime): Duration {
    val nextMidnight = now.toLocalDate().plusDays(1).atStartOfDay(now.zone)
    return Duration.between(now, nextMidnight)
}
