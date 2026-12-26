package com.myxoz.life.lifeui.bars

import com.myxoz.life.storage.api.syncables.LocationSyncable
import kotlinx.coroutines.flow.StateFlow

interface LocationProvider {
    val allLocationsFlow: StateFlow<List<LocationSyncable>?>
}
