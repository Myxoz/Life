package com.myxoz.life.calendar.fullscreenevent.edit

import com.myxoz.life.calendar.CalendarSuper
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

internal fun getInvalidReason(state: CalendarSuper.CalendarEventState.Editing): String? {
    return when(state) {
        is CalendarSuper.CalendarEventState.Editing.EditingEvent -> {
            when(val event = state.raw) {
                is EmptyEvent -> "Wähle einen anderen Eventtyp"
                is SleepEvent -> null // Sleep cant be invalid
                is SpontEvent -> when{
                    event.title.isEmpty() -> "Gib einen Titel ein"
                    else -> null
                }
                is HobbyEvent -> when{
                    event.title.isEmpty() -> "Gib einen Titel ein"
                    else -> null
                }
                is LearnEvent -> when{
                    event.title.isEmpty() -> "Gib einen Titel ein"
                    else -> null
                }
                is SocialEvent -> when{
                    event.title.isEmpty() -> "Gib einen Titel ein"
                    event.people.isEmpty() && !event.more -> "Du bist nicht alleine"
                    else -> null
                }
                is TravelEvent -> when{
                    event.from == 0L -> "Spezifiziere den Abfahrtsort"
                    event.vehicles.isEmpty() -> "Wähle mindestens ein Verkehrsmittel"
                    event.to == 0L -> "Spezifiziere den Ankunftsort"
                    else -> null
                }
                is DigSocEvent -> when {
                    event.digSocEntries.isEmpty() -> "Wähle mindestens eine Platform aus"
                    event.people.isEmpty() -> "Du bist nicht alleine"
                    else -> null
                }
                is WorkEvent -> when{
                    event.title.isEmpty() -> "Gib einen Titel ein"
                    else -> null
                }
                is TimewasteEvent -> when{
                    event.timewastePlatforms.isEmpty() -> "Wähle mindestens eine Platform aus"
                    else -> null
                }
            }
        }
        is CalendarSuper.CalendarEventState.Editing.EditingSyncable.EditingManualTransaction -> {
            when{
                state.name.isEmpty() -> "Gib einen Namen ein"
                state.amountCents.trim().toIntOrNull()?.takeIf { it != 0 } == null -> "Gib einen gültigen Betrag ein"
                else -> null
            }
        }
        is CalendarSuper.CalendarEventState.Editing.EditingSyncable.EditingTodo -> {
            when {
                state.short.isBlank() -> "Gib eine Kurzbeschreibung ein"
                else -> null
            }
        }
    }
}