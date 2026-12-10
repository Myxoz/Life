package com.myxoz.life.calendar.feed.renderevents

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import com.myxoz.life.calendar.feed.events.EventHelper
import com.myxoz.life.calendar.feed.events.prerendered.PrerenderedEvent
import com.myxoz.life.calendar.feed.renderevents.singleevents.RenderDigSocContent
import com.myxoz.life.calendar.feed.renderevents.singleevents.RenderSleepContent
import com.myxoz.life.calendar.feed.renderevents.singleevents.RenderSocialContent
import com.myxoz.life.calendar.feed.renderevents.singleevents.RenderTravelContent
import com.myxoz.life.presentation.events.FormattableEvent.Companion.formattable
import com.myxoz.life.storage.events.DigSocEvent
import com.myxoz.life.storage.events.EmptyEvent
import com.myxoz.life.storage.events.HobbyEvent
import com.myxoz.life.storage.events.LearnEvent
import com.myxoz.life.storage.events.RawEvent
import com.myxoz.life.storage.events.SleepEvent
import com.myxoz.life.storage.events.SocialEvent
import com.myxoz.life.storage.events.SpontEvent
import com.myxoz.life.storage.events.TimewasteEvent
import com.myxoz.life.storage.events.TravelEvent
import com.myxoz.life.storage.events.WorkEvent
import kotlin.time.Duration

@Composable
internal fun BoxScope.RenderEventContentByType(
    eventHelper: EventHelper,
    event: RawEvent,
    segment: PrerenderedEvent.Segment,
    oneHourDp: Dp,
    segmentLength: Duration
) {
    val isSmall = !segment.isLeft
    when(event) {
        is DigSocEvent -> RenderDigSocContent(event, eventHelper, segment, oneHourDp, segmentLength)
        is EmptyEvent -> { /* No content */ }
        is HobbyEvent ->
            RenderBasicEventContent(
                event.title,
                event.details,
                event.title,
                isSmall,
                event.eventTags,
                event.formattable(),
                oneHourDp,
                segmentLength
            )
        is LearnEvent ->
            RenderBasicEventContent(
                event.title,
                event.details,
                event.title,
                isSmall,
                event.eventTags,
                event.formattable(),
                oneHourDp,
                segmentLength
            )

        is SleepEvent -> RenderSleepContent(event, segment, oneHourDp, segmentLength)
        is SocialEvent -> RenderSocialContent(event, eventHelper, oneHourDp, isSmall, segmentLength)
        is SpontEvent -> RenderTagAndTitleBar(event.eventTags, event.title, oneHourDp, segmentLength, event.formattable())
        is TimewasteEvent ->
            RenderTagAndTitleBar(
                event.timewastePlatforms.map{it.type}.toSet(),
                event.title,
                oneHourDp,
                segmentLength,
                event.formattable()
            )
        is TravelEvent -> RenderTravelContent(event, eventHelper, oneHourDp, segmentLength)
        is WorkEvent ->
            RenderBasicEventContent(
                event.title,
                event.details,
                event.title,
                isSmall,
                event.eventTags,
                event.formattable(),
                oneHourDp,
                segmentLength
            )
    }
}