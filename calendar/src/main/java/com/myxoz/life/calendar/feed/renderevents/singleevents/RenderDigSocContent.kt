package com.myxoz.life.calendar.feed.renderevents.singleevents

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.Dp
import com.myxoz.life.calendar.feed.events.EventHelper
import com.myxoz.life.calendar.feed.events.prerendered.PrerenderedEvent
import com.myxoz.life.calendar.feed.renderevents.RenderBasicEventContent
import com.myxoz.life.presentation.events.FormattableEvent.Companion.formattable
import com.myxoz.life.storage.events.DigSocEvent
import com.myxoz.life.storage.events.RawEvent
import kotlin.time.Duration

@Composable
internal fun RenderDigSocContent(
    event: DigSocEvent,
    eventHelper: EventHelper,
    segment: PrerenderedEvent.Segment,
    oneHourDp: Dp,
    segmentLength: Duration
) {
    val people by eventHelper.getPeople(event.people).collectAsState()
    val displayText = people?.joinToString(" · ") { it.name }.orEmpty()
    RenderBasicEventContent(
        event.title,
        displayText,
        displayText,
        !segment.isLeft,
        event.digSocEntries.map { it.type }.toSet(),
        (event as RawEvent).formattable(),
        oneHourDp,
        segmentLength
    )
}