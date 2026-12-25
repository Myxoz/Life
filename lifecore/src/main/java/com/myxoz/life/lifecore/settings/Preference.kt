package com.myxoz.life.lifecore.settings

import com.myxoz.life.storage.dbwrapper.state.KeyValueStore
import com.myxoz.life.storage.stored.SettingsStored

sealed class Preference<T>(
    val storedSetting: SettingsStored<T>,
    val default: T
) {
    object AvailableDisplayDaysBitmask: Preference<Int>(SettingsStored.DisplayedDaysOption, 0b10101110)
    fun asMutableState(keyValueStore: KeyValueStore) = keyValueStore.getAsWritableMutableState(storedSetting.key, default)
}