package com.myxoz.life.calendar.fullscreenevent

import com.myxoz.life.calendar.search.SearchField
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifeui.bars.LocationProvider
import com.myxoz.life.lifeui.bars.PeopleProvider
import com.myxoz.life.storage.api.syncables.SyncedEvent
import com.myxoz.life.storage.events.RawEvent
import kotlinx.coroutines.CoroutineScope

internal class DisplayEventAggregator(
    peopleProvider: PeopleProvider,
    locationProvider: LocationProvider,
    private val search: SearchField,
    private val editRawEvent: (RawEvent)-> Unit,
    viewModelScope: CoroutineScope
): PeopleProvider, LocationProvider {
    internal fun searchWith(applied: SearchField.SearchMode.Target.() -> Unit) =
        search.openCalendarWithSearch(applied)

    fun duplicateEvent(syncedEvent: SyncedEvent) {
        editRawEvent(syncedEvent.raw)
    }

    override val allPeopleFlow = peopleProvider.allPeopleFlow
    override val allLocationsFlow = locationProvider.allLocationsFlow.subscribeToColdFlow(viewModelScope, null)
}