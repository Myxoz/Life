package com.myxoz.life.calendar.search

import com.myxoz.life.lifecore.settings.Preference
import com.myxoz.life.storage.dbwrapper.state.KeyValueStore
import com.myxoz.life.storage.stored.CalendarStored
import kotlinx.coroutines.flow.StateFlow

internal class DayAmountWrapper(keyValueStore: KeyValueStore) {
    val availableDisplayDaysBitmask: StateFlow<Int> = Preference.AvailableDisplayDaysBitmask.asMutableState(keyValueStore)
    val displayedDays = keyValueStore.getAsWritableMutableState(CalendarStored.DisplayedDays.key, 2)
    fun previous() {
        val displayingElements = availableDisplayDaysBitmask.value
        val maxBit = 31 - displayingElements.countLeadingZeroBits()
        val minBit = displayingElements.countTrailingZeroBits()
        if (displayingElements == 0) return // No bit set
        displayedDays.value = if (minBit < displayedDays.value)
            31 - displayingElements.and((1.shl(displayedDays.value) - 1)).countLeadingZeroBits()
        else
            maxBit.coerceAtMost(16)
    }
    fun next() {
        val displayingElements = availableDisplayDaysBitmask.value
        val maxBit = 31 - displayingElements.countLeadingZeroBits()
        val minBit = displayingElements.countTrailingZeroBits()
        if (displayingElements == 0) return // No bit set
        displayedDays.value = if (maxBit > displayedDays.value)
            displayingElements.and((1.shl(displayedDays.value + 1) - 1).inv()).countTrailingZeroBits()
        // Yes I like Rust, why did you ask?
        else
            minBit.coerceAtLeast(1)
    }
}