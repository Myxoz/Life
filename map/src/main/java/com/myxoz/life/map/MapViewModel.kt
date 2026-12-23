package com.myxoz.life.map

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.storage.interfaces.LocationInterface
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MapViewModel(
    mapApplicationState: MapApplicationState,
    locationInterface: LocationInterface,
    initialLocation: Long?
): ViewModel() {
    init {
        if(initialLocation != null) {
            viewModelScope.launch {
                val location = locationInterface.getAllLocations().first().find { it.id == initialLocation } ?: return@launch
                mapApplicationState.focusLocation(location)
            }
        }
    }
}