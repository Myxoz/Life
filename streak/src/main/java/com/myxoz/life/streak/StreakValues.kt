package com.myxoz.life.streak

import com.myxoz.life.core.minus
import com.myxoz.life.core.sumOfDuration
import com.myxoz.life.storage.api.extensions.StreakExtendable
import com.myxoz.life.storage.api.extensions.StreakExtendable.DayTargetType
import com.myxoz.life.storage.api.syncables.FullDaySyncable
import com.myxoz.life.storage.api.syncables.SyncedEvent
import com.myxoz.life.storage.events.PeopleEvent
import com.myxoz.life.storage.events.TagEvent
import com.myxoz.life.storage.events.TitleEvent
import java.time.Instant
import kotlin.time.Duration

fun StreakExtendable.StreakTarget.EventTarget.currentStreakValue(events: List<SyncedEvent>, atLeast: Boolean, start: Instant, end: Instant): Long {
    val foundEvents = events
        .filter {
            typeMatches(it.raw) &&
            (title != null && (it.raw as? TitleEvent)?.title == title) &&
            ((it.raw as? TagEvent)?.eventTags?.containsAll(tags) ?: true) &&
            ((it.raw as? PeopleEvent)?.people?.containsAll(people) ?: true) &&
            (!searchEventAmount || it.raw.eventTime.start >= start)
        }
    if(searchEventAmount) return if(atLeast) foundEvents.size.toLong() else foundEvents.size.toLong()
    val eventLength = foundEvents.sumOfDuration {
        (minOf(end, it.raw.eventTime.end) - maxOf(start, it.raw.eventTime.start)).coerceAtLeast(Duration.ZERO)
    }
    return (if(atLeast) eventLength else eventLength).inWholeMilliseconds
}
fun StreakExtendable.StreakTarget.DayTarget.currentStreakValue(events: List<FullDaySyncable>): Long = when(type) {
    DayTargetType.Steps -> events.sumOf { it.steps }.toLong()
    DayTargetType.Screentime -> events.sumOf { it.screenTime.inWholeMilliseconds }
}