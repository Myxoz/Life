package com.myxoz.life.calendar.fullscreenevent

import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.core.nullIfEmpty
import com.myxoz.life.lifeui.bars.LocationBar
import com.myxoz.life.lifeui.bars.LocationProvider
import com.myxoz.life.lifeui.bars.PeopleProvider
import com.myxoz.life.lifeui.bars.PersonBar
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.InputField
import com.myxoz.life.presentation.events.FormattableEvent
import com.myxoz.life.presentation.events.FormattableEvent.Companion.formattable
import com.myxoz.life.storage.events.DigSocEvent
import com.myxoz.life.storage.events.EmptyEvent
import com.myxoz.life.storage.events.HobbyEvent
import com.myxoz.life.storage.events.LearnEvent
import com.myxoz.life.storage.events.SleepEvent
import com.myxoz.life.storage.events.SocialEvent
import com.myxoz.life.storage.events.SpontEvent
import com.myxoz.life.storage.events.TimewasteEvent
import com.myxoz.life.storage.events.TravelEvent
import com.myxoz.life.storage.events.WorkEvent
import com.myxoz.life.storage.events.additionals.DigSocPlatform
import com.myxoz.life.storage.events.additionals.TimewastePlatform

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ModifyEvent(
    editingEvent: CalendarSuper.CalendarEventState.Editing.EditingEvent,
    peopleProvider: PeopleProvider,
    locationProvider: LocationProvider
) {
    val event = editingEvent.raw
    when (event) {
        is EmptyEvent -> {}
        is SleepEvent -> {}
        is SpontEvent -> {
            TagsBar(event.eventTags) {
                editingEvent.raw = event.copy(eventTags = it)
            }
            InputField(event.title.ifEmpty { null }, "Titel") {
                editingEvent.raw = event.copy(title = it)
            }
        }

        is HobbyEvent -> {
            TagsBar(event.eventTags) {
                editingEvent.raw = event.copy(eventTags = it)
            }
            InputField(event.details?.ifEmpty { null }, "Details", multiline = true) {
                editingEvent.raw = event.copy(details = it.nullIfEmpty())
            }
            InputField(event.title.ifEmpty { null }, "Titel") {
                editingEvent.raw = event.copy(title = it)
            }
        }

        is WorkEvent -> {
            TagsBar(event.eventTags) {
                editingEvent.raw = event.copy(eventTags = it)
            }
            InputField(event.details?.ifEmpty { null }, "Details", multiline = true) {
                editingEvent.raw = event.copy(details = it.nullIfEmpty())
            }
            InputField(event.title.ifEmpty { null }, "Titel") {
                editingEvent.raw = event.copy(title = it)
            }
        }

        is LearnEvent -> {
            TagsBar(event.eventTags) {
                editingEvent.raw = event.copy(eventTags = it)
            }
            InputField(event.details?.ifEmpty { null }, "Details", multiline = true) {
                editingEvent.raw = event.copy(details = it.nullIfEmpty())
            }
            InputField(event.title.ifEmpty { null }, "Titel") {
                editingEvent.raw = event.copy(title = it)
            }
        }

        is SocialEvent -> {
            TagsBar(event.eventTags) {
                editingEvent.raw = event.copy(eventTags = it)
            }
            PersonBar(peopleProvider, event.people, event.more, true) { people, more ->
                editingEvent.raw = event.copy(people = people, more = more)
            }
            InputField(event.title.ifEmpty { null }, "Titel") {
                editingEvent.raw = event.copy(title = it)
            }
        }

        is DigSocEvent -> {
            PersonBar(peopleProvider, event.people, false, false) { people, _ ->
                editingEvent.raw = event.copy(people = people)
            }
            TimeBasedTagLikeSelection(DigSocPlatform.entries.toList(), event.digSocEntries) {
                editingEvent.raw = event.copy(digSocEntries = it)
            }
            InputField(event.title.ifEmpty { null }, "Titel") {
                editingEvent.raw = event.copy(title = it)
            }
        }
        is TimewasteEvent -> {
            TimeBasedTagLikeSelection(TimewastePlatform.entries.toList(), event.timewastePlatforms) {
                editingEvent.raw = event.copy(timewastePlatforms = it)
            }
            InputField(event.title.ifEmpty { null }, "Titel") {
                editingEvent.raw = event.copy(title = it)
            }
        }

        is TravelEvent -> {
            LocationBar(locationProvider, event.from) {
                editingEvent.raw = event.copy(from = it)
            }
            VehicleSelection(event.vehicles) {
                editingEvent.raw = event.copy(vehicles = it)
            }
            LocationBar(locationProvider,event.to) {
                editingEvent.raw = event.copy(to = it)
            }
        }
    }
    if (event.formattable() != FormattableEvent.Sleep && event.formattable() != FormattableEvent.Empty) {
        HorizontalDivider(color = Theme.outline, thickness = 3.dp)
    }
}