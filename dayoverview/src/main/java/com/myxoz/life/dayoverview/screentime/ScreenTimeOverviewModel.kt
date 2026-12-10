package com.myxoz.life.dayoverview.screentime

import android.annotation.SuppressLint
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.dayoverview.DateHolder
import com.myxoz.life.lifecore.android.ScreenTimeCollector
import com.myxoz.life.lifecore.android.ScreenTimeCollector.AccUsageDataSession
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifecore.settings.CompositionSettings
import com.myxoz.life.lifecore.settings.Feature
import com.myxoz.life.lifecore.time.updatingTodayFlow
import com.myxoz.life.storage.interfaces.DaySummaryInterface
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import java.time.LocalDate
import java.time.ZoneId

class ScreenTimeOverviewModel(
    private val daySummaryInterface: DaySummaryInterface,
    private val screenTimeCollector: ScreenTimeCollector,
    private val compositionSettings: CompositionSettings,
    initialDate: LocalDate?
): ViewModel(), DateHolder {
    override val date: StateFlow<LocalDate> = when{
        initialDate != null -> MutableStateFlow(initialDate)
        else -> updatingTodayFlow().subscribeToColdFlow(viewModelScope, LocalDate.now())
    }

    internal val showsMore = MutableStateFlow(initialDate != null || initialDate == LocalDate.now())

    internal val zone: ZoneId = ZoneId.systemDefault()
    @OptIn(ExperimentalCoroutinesApi::class)
    @SuppressLint("MissingPermission")
    internal val androidScreenTime: StateFlow<List<AccUsageDataSession>?> = date.flatMapLatest { date ->
        when{
            compositionSettings.hasAssured(Feature.ScreenTime) ->
                screenTimeCollector.getScreenTimeOnAsFlow(date, zone)
            else -> flowOf(null)
        }
    }.subscribeToColdFlow(viewModelScope, null)

    @OptIn(ExperimentalCoroutinesApi::class)
    internal val associatedDaySummary = date.flatMapLatest { date ->
        daySummaryInterface.getDaySummary(date).map { it?.value }
    }.subscribeToColdFlow(viewModelScope, null)
}