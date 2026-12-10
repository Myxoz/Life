package com.myxoz.life.calendar.feed.popup

import com.myxoz.life.calendar.feed.topbar.TopBarAggregator
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifecore.time.updatingTodayFlow
import com.myxoz.life.storage.api.API
import com.myxoz.life.storage.interfaces.utils.Cached
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlin.time.Duration

internal class HomePopupAggregator(
    topBarAggregator: TopBarAggregator,
    val lastAPIResponse: StateFlow<API.SyncingResponse?>,
    val viewModelScope: CoroutineScope,
    val getBase64Public: ()->String
) {
    val todayFlow = updatingTodayFlow()
    @OptIn(ExperimentalCoroutinesApi::class)
    internal val yesterdaysStats = todayFlow
        .flatMapLatest { today ->
            val yesterday = today.minusDays(1)
            topBarAggregator.getDaySummary(yesterday).flatMapLatest { cachedFullDay ->
                when(cachedFullDay) {
                    is Cached.Value -> flowOf(null)
                    is Cached.Null -> combine(
                            topBarAggregator.getScreentime(yesterday),
                            topBarAggregator.getSteps(yesterday)
                        ) { screentime, steps ->
                            AggregatedStats(screentime, steps)
                        }
                    null -> emptyFlow()
                }
            }
        }.subscribeToColdFlow(viewModelScope, null)

    internal data class AggregatedStats(val screentime: Duration?, val steps: Long?)
}