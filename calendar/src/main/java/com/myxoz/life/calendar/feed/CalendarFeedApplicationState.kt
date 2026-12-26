package com.myxoz.life.calendar.feed

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.exponentialDecay
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.snapping.SnapLayoutInfoProvider
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.snapFlingBehavior
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.calendar.feed.events.prerendered.PrerenderedCalendarContent
import com.myxoz.life.calendar.feed.events.prerendered.PrerenderedCalendarContent.Companion.getPrerenderedCalendarContent
import com.myxoz.life.calendar.feed.instantevents.INSTANTEVENTSIZE
import com.myxoz.life.calendar.feed.instantevents.InstantEventAggregator
import com.myxoz.life.calendar.feed.localevents.LocalEventsAggregator
import com.myxoz.life.calendar.feed.popup.HomePopupAggregator
import com.myxoz.life.calendar.feed.topbar.TopBarAggregator
import com.myxoz.life.calendar.search.DayAmountWrapper
import com.myxoz.life.core.Rangable.Companion.rangableTo
import com.myxoz.life.core.def
import com.myxoz.life.lifecore.android.ScreenTimeCollector
import com.myxoz.life.lifecore.flows.StateFlowCache
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifecore.instantevents.InstantEvent
import com.myxoz.life.lifecore.instantevents.InstantEventOpener
import com.myxoz.life.lifecore.settings.CompositionSettings
import com.myxoz.life.lifecore.time.updatingMinuteFlow
import com.myxoz.life.lifecore.time.updatingTodayFlow
import com.myxoz.life.presentation.time.getShortMonthByCalendarMonth
import com.myxoz.life.storage.AutoDetectLocalEvent
import com.myxoz.life.storage.api.API
import com.myxoz.life.storage.dbwrapper.state.KeyValueStore
import com.myxoz.life.storage.events.RawEvent
import com.myxoz.life.storage.interfaces.BankingInterface
import com.myxoz.life.storage.interfaces.CalendarInterface
import com.myxoz.life.storage.interfaces.CommitsInterface
import com.myxoz.life.storage.interfaces.DaySummaryInterface
import com.myxoz.life.storage.interfaces.ExtensionInterface
import com.myxoz.life.storage.interfaces.LocationInterface
import com.myxoz.life.storage.interfaces.PeopleInterface
import com.myxoz.life.storage.interfaces.StepInterface
import com.myxoz.life.storage.interfaces.TodoInterface
import com.myxoz.life.storage.interfaces.aggregator.AlarmAggregator
import com.myxoz.life.storage.stored.CalendarStored
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import kotlin.time.Duration.Companion.hours

abstract class CalendarFeedApplicationState(
    store: KeyValueStore,
    screenTimeCollector: ScreenTimeCollector,
    internal val instantEventOpener: InstantEventOpener,
    settings: CompositionSettings,
    internal val calendarInterface: CalendarInterface,
    internal val bankingInterface: BankingInterface,
    internal val daySummaryInterface: DaySummaryInterface,
    internal val stepInterface: StepInterface,
    extensionInterface: ExtensionInterface,
    internal val peopleInterface: PeopleInterface,
    internal val locationInterface: LocationInterface,
    alarmAggregator: AlarmAggregator,
    commitsInterface: CommitsInterface,
    todoInterface: TodoInterface,
    lastAPIResponse: StateFlow<API.SyncingResponse?>
): ViewModel() {
    private val instantEventAggregator = InstantEventAggregator(
        calendarInterface,
        commitsInterface,
        bankingInterface,
        todoInterface,
        alarmAggregator
    )
    internal val topBarAggregator = TopBarAggregator(
        screenTimeCollector,
        viewModelScope,
        settings,
        peopleInterface,
        stepInterface,
        daySummaryInterface
    )
    internal val localEventsAggregator = LocalEventsAggregator(
        extensionInterface,
        calendarInterface,
        viewModelScope
    )
    internal val homePopupAggregator = HomePopupAggregator(
        topBarAggregator,
        lastAPIResponse,
        viewModelScope,
        this::getBase64Public
    )
    internal val dayAmountWrapper = DayAmountWrapper(settings.localSettings)
    private var isInitialized = false
    internal val isSelectDayVisible = MutableStateFlow(false)
    internal val minuteFlow = updatingMinuteFlow.subscribeToColdFlow(viewModelScope, Instant.now()!!)
    private val currentCalendarDisplayDate = store.getAsWritableMutableState(CalendarStored.VisibleDate.key, LocalDate.now())
    internal val currentYear = currentCalendarDisplayDate.map { it.year }
        .subscribeToColdFlow(viewModelScope, LocalDate.now().year)
    internal val currentShortMonth = currentCalendarDisplayDate.map { getShortMonthByCalendarMonth(it.month) }
        .subscribeToColdFlow(viewModelScope, getShortMonthByCalendarMonth(currentCalendarDisplayDate.value.month))
    internal val days = MutableStateFlow(listOf(currentCalendarDisplayDate.value))
    internal val dayAmount = store.getAsWritableMutableState(CalendarStored.DisplayedDays.key, 2)
    internal val lazyListState = LazyListState(0, 0)
    internal val snapFlingBehavior = snapFlingBehavior(
        SnapLayoutInfoProvider(lazyListState, SnapPosition.Start),
        exponentialDecay(3f),
        spring(stiffness = Spring.StiffnessMediumLow)
    )
    internal val showInstantEventSelection = MutableStateFlow<List<InstantEvent>?>(null)
    internal fun setInstantEvents(newInstantEvents: List<InstantEvent>) {
        showInstantEventSelection.value = newInstantEvents
    }

    private suspend fun onDayScrolled(index: Int) {
        val current = days.value.getOrNull(index) ?: return
        currentCalendarDisplayDate.value = current
        val startOfRange = current.minusDays(dayAmount.value * 3L)
        val endOfRange = current.plusDays(dayAmount.value * 3L)
        val between = startOfRange.rangableTo(endOfRange).between

        days.update { days ->
            (days + between).distinct().sorted()
        }

        val snap = days.value
        var earliestMissing: LocalDate? = null
        var lastWasMissing = false
        suspend fun prefetch(from: LocalDate, to: LocalDate){
            calendarInterface.prefetchDays(from, to)
            bankingInterface.prepareBeween(from, to)
            daySummaryInterface.prefetchDay(from, to)
        }

        for (day in between) {
            if (day !in snap) {
                if (!lastWasMissing) {
                    earliestMissing = day
                }
                lastWasMissing = true
            } else {
                if (lastWasMissing && earliestMissing != null) {
                    prefetch(earliestMissing, day.minusDays(1))
                    earliestMissing = null
                }
                lastWasMissing = false
            }
        }

        if (lastWasMissing && earliestMissing != null) {
            calendarInterface.prefetchDays(earliestMissing, endOfRange)
        }
    }
    fun setDate(selectedDate: LocalDate) {
        days.value = listOf(selectedDate)
    }
    @Composable
    internal fun ObserveLazyListState() {
        LaunchedEffect(this) {
            if (!isInitialized) {
                onDayScrolled(0)
                isInitialized = true
            }
            launch {
                snapshotFlow { lazyListState.firstVisibleItemIndex }
                    .collect { index ->
                        onDayScrolled(index)
                    }
            }
            launch {
                updatingTodayFlow.collect {
                    stepInterface.insertYesterdayIfNeeded(it)
                }
            }
        }
    }

    abstract fun getBase64Public(): String
    private fun getPrerenderedEvents(date: LocalDate) = combine(
        calendarInterface.eventsForDay(date).filterNotNull(),
        instantEventAggregator.getInstantEventsForDay(date),
    ) { events, instantEvents ->
        getPrerenderedCalendarContent(
            events.def(listOf()),
            instantEvents,
            INSTANTEVENTSIZE.hours
        )
    }
    private val prerenderedEventCache = StateFlowCache<LocalDate, PrerenderedCalendarContent?> { date ->
        getPrerenderedEvents(date).subscribeToColdFlow(viewModelScope, null)
    }
    internal fun getPrerenderedContent(date: LocalDate) = prerenderedEventCache.get(date)
    internal sealed class LocalEventDisplayable(val event: RawEvent) {
        class AutoDetectLocalEventDisplayable(val autoDetectable: AutoDetectLocalEvent): LocalEventDisplayable(autoDetectable.raw)
        class RepeatingEventDisplayable(
            raw: RawEvent,
            val repeatingId: Long
        ): LocalEventDisplayable(raw)
    }
}