package com.myxoz.life.calendar.search

import com.myxoz.life.lifecore.settings.Preference
import com.myxoz.life.storage.dbwrapper.state.KeyValueStore
import com.myxoz.life.storage.stored.CalendarStored

internal class DayAmountWrapper(keyValueStore: KeyValueStore) {
    val dayAmount = Preference.DisplayedDaysOptions.asMutableState(keyValueStore)
    val displayedDays = keyValueStore.getAsWritableMutableState(CalendarStored.DisplayedDays.key, 2)
    fun previous() {
        val displayingElements = displayedDays.value
        val maxBit = 31 - displayingElements.countLeadingZeroBits()
        val minBit = displayingElements.countTrailingZeroBits()
        if (displayingElements == 0) return // No bit set
        dayAmount.value = if (minBit < dayAmount.value)
            31 - displayingElements.and((1.shl(dayAmount.value) - 1)).countLeadingZeroBits()
        else
            maxBit
    }
    fun next() {
        val displayingElements = displayedDays.value
        val maxBit = 31 - displayingElements.countLeadingZeroBits()
        val minBit = displayingElements.countTrailingZeroBits()
        if (displayingElements == 0) return // No bit set
        dayAmount.value = if (maxBit > dayAmount.value)
            displayingElements.and((1.shl(dayAmount.value + 1) - 1).inv()).countTrailingZeroBits()
        // Yes I like Rust, why did you ask?
        else
            minBit
    }
}