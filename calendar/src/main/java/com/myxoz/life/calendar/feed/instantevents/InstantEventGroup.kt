package com.myxoz.life.calendar.feed.instantevents

import com.myxoz.life.lifecore.instantevents.InstantEvent
import java.time.Instant

internal class InstantEventGroup(
    val instantEvents: List<InstantEvent>,
    val start: Instant = instantEvents.minOf { it.timestamp },
    val end: Instant = instantEvents.maxOf { it.timestamp }
)
