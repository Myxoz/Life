package com.myxoz.life.storage.stored

import com.myxoz.life.storage.dbwrapper.state.KeyValueStoreKey
import com.myxoz.life.storage.dbwrapper.state.KeyValueStorePrefix
import com.myxoz.life.storage.dbwrapper.state.KeyValueType

sealed class MapStored<T>(
    val key: KeyValueStoreKey<T>
) {
    companion object {
        private val keyPrefix = KeyValueStorePrefix("map")
    }
    object Zoom: MapStored<Double>(keyPrefix.keyOfType("zoom", KeyValueType.DoubleType))
    object MapCenterLong: MapStored<Double>(keyPrefix.keyOfType("map_center_long", KeyValueType.DoubleType))
    object MapCenterLat: MapStored<Double>(keyPrefix.keyOfType("map_center_lat", KeyValueType.DoubleType))
    object MapPitch: MapStored<Double>(keyPrefix.keyOfType("map_pitch", KeyValueType.DoubleType))
    object MapBearing: MapStored<Double>(keyPrefix.keyOfType("map_bearing", KeyValueType.DoubleType))
}