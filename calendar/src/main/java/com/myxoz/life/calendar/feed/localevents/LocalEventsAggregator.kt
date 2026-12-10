package com.myxoz.life.calendar.feed.localevents

import com.myxoz.life.calendar.feed.CalendarFeedApplicationState.LocalEventDisplayable
import com.myxoz.life.lifecore.flows.StateFlowCache
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.storage.api.syncables.ExtensionSyncable
import com.myxoz.life.storage.interfaces.CalendarInterface
import com.myxoz.life.storage.interfaces.ExtensionInterface
import com.myxoz.life.storage.interfaces.ExtensionInterface.Companion.flowFor
import com.myxoz.life.storage.interfaces.utils.Cached
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId

internal class LocalEventsAggregator(
    val extensionInterface: ExtensionInterface,
    val calendarInterface: CalendarInterface,
    val viewModelScope: CoroutineScope
) {
    // LocalEvents
    internal fun removeLocalEvent(event: LocalEventDisplayable) {
        viewModelScope.launch {
            when(event) {
                is LocalEventDisplayable.AutoDetectLocalEventDisplayable -> {
                    calendarInterface.removeAutoDetectLocalEvent(event.autoDetectable.localId)
                }
                is LocalEventDisplayable.RepeatingEventDisplayable -> {
                    extensionInterface.moveRepeatingLocalEvent(event.repeatingId)
                }
            }
        }
    }
    internal fun acceptLocalEvent(event: LocalEventDisplayable) {
        viewModelScope.launch {
            when (event) {
                is LocalEventDisplayable.AutoDetectLocalEventDisplayable -> {
                    calendarInterface.removeAutoDetectLocalEvent(event.autoDetectable.localId)
                    calendarInterface.createSyncedEvent(event.event)
                }

                is LocalEventDisplayable.RepeatingEventDisplayable -> {
                    val newEvent = calendarInterface.createSyncedEvent(event.event)
                    extensionInterface.addNewEventIdAndMoveRepeatingEvent(event.repeatingId, newEvent.id)
                }
            }
        }
    }
    private val repeatingEvents = extensionInterface.flowFor(ExtensionSyncable.ExtensionSyncableType.RepeatingEvents)
    private val zone = ZoneId.systemDefault()
    private fun repeatingEventsDayed(date: LocalDate): Flow<List<LocalEventDisplayable.RepeatingEventDisplayable>> {
        val dayStart = date.atStartOfDay(zone).toInstant()
        val dayEnd = date.plusDays(1).atStartOfDay(zone).toInstant()
        return repeatingEvents.mapNotNull { extendable ->
            when(extendable) {
                null, Cached.Null -> null
                is Cached.Value -> {
                    extendable.content.events.mapNotNull { repeatingEvent ->
                        val unmovedEventTimeline = repeatingEvent.event.eventTime
                        val nextStart = repeatingEvent.repeat.getNext(unmovedEventTimeline.start)
                        val nextEnd = repeatingEvent.repeat.getNext(unmovedEventTimeline.end)
                        val newEventTime = unmovedEventTimeline.copy(start = nextStart, end = nextEnd)
                        if(!newEventTime.overlaps(dayStart, dayEnd)) return@mapNotNull null
                        LocalEventDisplayable.RepeatingEventDisplayable(
                            repeatingEvent.event.copyWithTimeline(newEventTime),
                            repeatingEvent.id
                        )
                    }
                }
            }
        }
    }

    private val localEventsFlowCache = StateFlowCache<LocalDate, List<LocalEventDisplayable>?>{ date ->
        combine(
            repeatingEventsDayed(date),
            calendarInterface.getAutoDetectEventAt(date)
                .mapNotNull { list -> list?.map { LocalEventDisplayable.AutoDetectLocalEventDisplayable(it) } }
        ) { repeatingEvents, autodetectEvents ->
            repeatingEvents + autodetectEvents
        }.subscribeToColdFlow(viewModelScope, null)
    }

    internal fun getLocalEvents(date: LocalDate) = localEventsFlowCache.get(date)
}