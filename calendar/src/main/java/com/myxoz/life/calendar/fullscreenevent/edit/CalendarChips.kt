package com.myxoz.life.calendar.fullscreenevent.edit

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.myxoz.life.presentation.events.FormattableEvent
import com.myxoz.life.storage.events.DetailsEvent
import com.myxoz.life.storage.events.DigSocEvent
import com.myxoz.life.storage.events.HobbyEvent
import com.myxoz.life.storage.events.LearnEvent
import com.myxoz.life.storage.events.PeopleEvent
import com.myxoz.life.storage.events.RawEvent
import com.myxoz.life.storage.events.SleepEvent
import com.myxoz.life.storage.events.SocialEvent
import com.myxoz.life.storage.events.SpontEvent
import com.myxoz.life.storage.events.TagEvent
import com.myxoz.life.storage.events.TimewasteEvent
import com.myxoz.life.storage.events.TitleEvent
import com.myxoz.life.storage.events.TravelEvent
import com.myxoz.life.storage.events.WorkEvent

@Composable
internal fun CalendarChips(event: RawEvent, updateEvent: (RawEvent)->Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        CalendarChip(
            FormattableEvent.Sleep,
            event is SleepEvent
        ) {
            updateEvent(SleepEvent(event.eventTime))
        }
        CalendarChip(
            FormattableEvent.Spont,
            event is SpontEvent
        ) {
            updateEvent(SpontEvent(
                event.eventTime,
                if (event is TagEvent) event.eventTags else setOf(),
                if (event is TitleEvent) event.title else ""
            ))
        }
        CalendarChip(
            FormattableEvent.Hobby,
            event is HobbyEvent
        ) {
            updateEvent(HobbyEvent(
                event.eventTime,
                if (event is TagEvent) ((event as TagEvent).eventTags) else setOf(),
                if (event is TitleEvent) (event as TitleEvent).title else "",
                if (event is DetailsEvent) (event as DetailsEvent).details else null
            ))
        }
        CalendarChip(
            FormattableEvent.Learn,
            event is LearnEvent
        ) {
            updateEvent(LearnEvent(
                event.eventTime,
                if (event is TagEvent) ((event as TagEvent).eventTags) else setOf(),
                if (event is TitleEvent) (event as TitleEvent).title else "",
                if (event is DetailsEvent) (event as DetailsEvent).details else null
            ))
        }
        CalendarChip(
            FormattableEvent.Social,
            event is SocialEvent
        ) {
            updateEvent(SocialEvent(
                event.eventTime,
                if (event is TagEvent) ((event as TagEvent).eventTags) else setOf(),
                if (event is TitleEvent) (event as TitleEvent).title else "",
                if (event is PeopleEvent) (event as PeopleEvent).people else setOf(),
                false
            ))
        }
        CalendarChip(
            FormattableEvent.Travel,
            event is TravelEvent
        ) {
            updateEvent(TravelEvent(
                event.eventTime,
                0L,
                0L,
                listOf(),
            ))
        }
        CalendarChip(
            FormattableEvent.DigSoc,
            event is DigSocEvent
        ) {
            updateEvent(DigSocEvent(
                event.eventTime,
                listOf(),
                if (event is TitleEvent) event.title else "",
                if (event is PeopleEvent) event.people else setOf(),
            ))
        }
        CalendarChip(
            FormattableEvent.Work,
            event is WorkEvent
        ) {
            updateEvent(WorkEvent(
                event.eventTime,
                if (event is TagEvent) event.eventTags else setOf(),
                if (event is TitleEvent) event.title else "",
                if (event is DetailsEvent) event.details else null
            ))
        }
        CalendarChip(
            FormattableEvent.Timewaste,
            event is TimewasteEvent
        ) {
            updateEvent(TimewasteEvent(
                event.eventTime,
                listOf(),
                if (event is TitleEvent) (event as TitleEvent).title else ""
            ))
        }
    }
}
