package com.myxoz.life.streak

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.core.def
import com.myxoz.life.lifecore.flows.StateFlowCache
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.storage.api.extensions.StreakExtendable
import com.myxoz.life.storage.api.syncables.ExtensionSyncable
import com.myxoz.life.storage.interfaces.CalendarInterface
import com.myxoz.life.storage.interfaces.DaySummaryInterface
import com.myxoz.life.storage.interfaces.ExtensionInterface
import com.myxoz.life.storage.interfaces.ExtensionInterface.Companion.updateAndSyncWith
import com.myxoz.life.storage.interfaces.utils.Cached
import kotlinx.coroutines.flow.MutableStateFlow
import kotlin.random.Random

class StreakApplicationState(
    private val extensionInterface: ExtensionInterface,
    daySummaryInterface: DaySummaryInterface,
    calendarInterface: CalendarInterface,
): ViewModel() {
    val days = mutableStateListOf<Long>()
    val aggregator = StreakAggregator(
        extensionInterface,
        daySummaryInterface,
        calendarInterface,
        viewModelScope
    )
    val allStreaks = aggregator.streaks
    val scrollState = ScrollState(0)
    val scrollStateSubScreen = LazyListState(0)
    val currentStreakCache = StateFlowCache<Long, Cached<StreakExtendable.StreakItem>?> { id ->
        aggregator.getStreak(id).subscribeToColdFlow(viewModelScope, null)
    }
    fun getStreak(id: Long) = currentStreakCache.get(id)
    fun getCurrentStreak(streak: StreakExtendable.StreakItem, timestamp: Long) =
        aggregator.getCurrentStreak(streak, timestamp)
    fun getCurrentStreakValue(streak: StreakExtendable.StreakItem, timestamp: Long, timespan: StreakExtendable.Timespan = streak.timespan) =
        aggregator.getCurrentStreakValue(streak, timespan, timestamp)
    fun getMaxValueFor(streak: StreakExtendable.StreakItem, timespan: StreakExtendable.Timespan = streak.timespan) =
        aggregator.getMaxValue(streak, timespan)
    suspend fun saveAndSyncStreak(item: StreakExtendable.StreakItem, delete: Boolean = false) {
        aggregator.invalidateCacheFor(item)
        extensionInterface.updateAndSyncWith(
            ExtensionSyncable.ExtensionSyncableType.Streak,
        ) { old ->
            StreakExtendable(
                if (item.id > 0)
                    if (delete)
                        old.value?.streaks?.filter { it.id != item.id } ?: listOf()
                    else
                        old.value?.streaks?.map { if (it.id == item.id) item else it } ?: listOf()
                else
                    old.value?.streaks.def(listOf()) + listOf(item.copy(id = generateStreakId()))
            )
        }
    }
    fun generateStreakId() = Random.nextLong()

    val editingStreak = MutableStateFlow<StreakExtendable.StreakItem?>(null)
}