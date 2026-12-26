package com.myxoz.life.alarm.alarming

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifeui.bars.LocationProvider
import com.myxoz.life.storage.api.syncables.SyncedEvent
import com.myxoz.life.storage.interfaces.CalendarInterface
import com.myxoz.life.storage.interfaces.LocationInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

class AlarmingViewModel(
    locationInterface: LocationInterface,
    private val calendarInterface: CalendarInterface,
    internal val dismiss: ()-> Unit,
    internal val snooze: ()-> Unit
): ViewModel(), LocationProvider {
    internal val nextEvent = MutableStateFlow<SyncedEvent?>(null)
    override val allLocationsFlow = locationInterface.getAllLocations().subscribeToColdFlow(viewModelScope, null)

    init {
        viewModelScope.launch {
            nextEvent.value = calendarInterface.getNonSleepEventAfter(System.currentTimeMillis())
        }
    }
}