package com.myxoz.life.calendar.feed.events

import com.myxoz.life.lifecore.flows.StateFlowCache
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.storage.api.syncables.LocationSyncable
import com.myxoz.life.storage.api.syncables.PersonSyncable
import com.myxoz.life.storage.interfaces.LocationInterface
import com.myxoz.life.storage.interfaces.PeopleInterface
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow

internal class EventHelper(
    peopleInterface: PeopleInterface,
    locationInterface: LocationInterface,
    viewModelScope: CoroutineScope
) {
    private val getPersonFlowCache = StateFlowCache<Set<Long>, List<PersonSyncable>?> {
        peopleInterface.getPeople(it).subscribeToColdFlow(viewModelScope, null)
    }
    val allPeopleFlow = peopleInterface.getAllPeople()
    fun getPeople(people: Set<Long>) = getPersonFlowCache.get(people)

    private val getLocationByIdFLowCache = StateFlowCache<Long, LocationSyncable?>{
        if(it == 0L) return@StateFlowCache MutableStateFlow(null)
        locationInterface.getLocationById(it).subscribeToColdFlow(viewModelScope, null)
    }
    val allLocationFlow = locationInterface.getAllLocations()
    fun getLocationById(locationId: Long) = getLocationByIdFLowCache.get(locationId)
}