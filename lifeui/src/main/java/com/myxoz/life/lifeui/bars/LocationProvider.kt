package com.myxoz.life.lifeui.bars

import com.myxoz.life.storage.api.syncables.LocationSyncable
import kotlinx.coroutines.flow.Flow

interface LocationProvider {
    val allLocationsFlow: Flow<List<LocationSyncable>>
}
