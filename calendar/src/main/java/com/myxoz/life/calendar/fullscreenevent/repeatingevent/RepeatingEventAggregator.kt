package com.myxoz.life.calendar.fullscreenevent.repeatingevent

import com.myxoz.life.storage.api.extensions.RepeatingEventsExtendable.RepeatType
import com.myxoz.life.storage.api.extensions.RepeatingEventsExtendable.RepeatingEvent
import com.myxoz.life.storage.api.syncables.ExtensionSyncable
import com.myxoz.life.storage.api.syncables.SyncedEvent
import com.myxoz.life.storage.interfaces.ExtensionInterface
import com.myxoz.life.storage.interfaces.ExtensionInterface.Companion.flowFor
import com.myxoz.life.storage.interfaces.utils.Cached
import com.myxoz.life.storage.interfaces.utils.Cached.Companion.cached
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.combine

internal class RepeatingEventAggregator(
    val extensionInterface: ExtensionInterface,
    val associatedEventFlow: Flow<SyncedEvent?>
) {
    val showRepeatPopup = MutableStateFlow(false)
    val repeatingEvents = extensionInterface.flowFor(ExtensionSyncable.ExtensionSyncableType.RepeatingEvents)
    val associatedWith = combine(associatedEventFlow, repeatingEvents) { associatedWith, repeatingEvents ->
        if(associatedWith == null || repeatingEvents?.value == null) return@combine null
        when(repeatingEvents) {
            Cached.Null -> Cached.Null
            is Cached.Value ->
                repeatingEvents.content.events.find { associatedWith.id in it.associatedEvents }.cached
        }

    }
    suspend fun createRepeatingEvent(event: SyncedEvent, type: RepeatType) =
        extensionInterface.createRepeatingEvent(event, type)

    suspend fun deleteRepeatingEvent(repeatingEvent: RepeatingEvent) =
        extensionInterface.deleteRepeatingEvent(repeatingEvent)

    suspend fun updateRepeatingEvent(repeatingEvent: RepeatingEvent, newType: RepeatType) =
        extensionInterface.updateRepeatingEvent(repeatingEvent, newType)
}