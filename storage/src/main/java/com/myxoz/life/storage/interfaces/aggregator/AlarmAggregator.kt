package com.myxoz.life.storage.interfaces.aggregator

import android.annotation.SuppressLint
import android.net.Uri
import com.myxoz.life.storage.api.LifeJSONObject
import com.myxoz.life.storage.dbwrapper.state.KeyValueStore
import com.myxoz.life.storage.dbwrapper.state.KeyValueStorePrefix
import com.myxoz.life.storage.dbwrapper.state.KeyValueType
import com.myxoz.life.storage.interfaces.utils.Cached
import com.myxoz.life.storage.stored.AlarmSound
import kotlin.time.Duration

class AlarmAggregator internal constructor(keyValueStore: KeyValueStore) {
    val nextAlarmTs = keyValueStore.getAsWritableMutableState(nextAlarmTsKey, Cached.Null)
    val timeToGetReady = keyValueStore.getAsWritableMutableState(timeToGetReadyKey, Duration.ZERO)
    val sound = keyValueStore.getAsWritableMutableState(soundsKey, Cached.Null)
    companion object {
        val prefix = KeyValueStorePrefix("alarm")
        val nextAlarmTsKey = prefix.keyOfType("nextAlarmTs", KeyValueType.Nullable(KeyValueType.InstantType))
        val timeToGetReadyKey = prefix.keyOfType("timeToGetReady", KeyValueType.DurationType)
        val soundsKey = prefix.keyOfType("ringtone", KeyValueType.Nullable(MappedAlarmSoundKey))

    }
    internal object MappedAlarmSoundKey: KeyValueType.MappedValueType<AlarmSound>() {
        @SuppressLint("UseKtx")
        override fun decodeToType(json: LifeJSONObject): AlarmSound? =
            AlarmSound(
                json.getStringOrNull("name") ?: return null,
                Uri.parse(json.getStringOrNull("uri") ?: return null)
            )

        override fun encodeToJSON(value: AlarmSound): LifeJSONObject =
            LifeJSONObject().put("name", value.name).put("uri", value.uri.toString())
    }
}