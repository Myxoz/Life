package com.myxoz.life.calendar.fullscreenevent

import android.annotation.SuppressLint
import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.calendar.CalendarSuper.CalendarEventState.Editing.EditingSyncable.EditingManualTransaction
import com.myxoz.life.calendar.CalendarSuper.CalendarEventState.Editing.EditingSyncable.EditingTodo
import com.myxoz.life.calendar.fullscreenevent.repeatingevent.RepeatingEventAggregator
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.flows.subscribeToColdFlow
import com.myxoz.life.lifecore.fullscreenevent.EditDisplayable
import com.myxoz.life.lifecore.fullscreenevent.FullScreenable
import com.myxoz.life.lifeui.bars.LocationProvider
import com.myxoz.life.lifeui.bars.PeopleProvider
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.presentation.events.FormattableEvent.Companion.formattable
import com.myxoz.life.storage.api.syncables.SyncedEvent
import com.myxoz.life.storage.interfaces.BankingInterface
import com.myxoz.life.storage.interfaces.CalendarInterface
import com.myxoz.life.storage.interfaces.ExtensionInterface
import com.myxoz.life.storage.interfaces.LocationInterface
import com.myxoz.life.storage.interfaces.PeopleInterface
import com.myxoz.life.storage.interfaces.TodoInterface
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class InspectedEventViewModel(
    initial: NavPath.FullScreenSyncable,
    private val extensionInterface: ExtensionInterface,
    private val calendarSuper: CalendarSuper,
    private val locationInterface: LocationInterface,
    private val peopleInterface: PeopleInterface,
    private val todoInterface: TodoInterface,
    private val calendarInterface: CalendarInterface,
    private val bankingInterface: BankingInterface
): ViewModel(), PeopleProvider, LocationProvider {
    override val allPeopleFlow = peopleInterface.getAllPeople()
    override val allLocationsFlow = locationInterface.getAllLocations().subscribeToColdFlow(viewModelScope, null)
    internal val displayState = MutableStateFlow(initial.fullScreenable)
    internal fun setCalendarEventState(calendarEventState: CalendarSuper.CalendarEventState) {
        calendarSuper.setCalendarEventState(calendarEventState)
    }
    @OptIn(ExperimentalCoroutinesApi::class)
    private val syncedEventFlow = displayState.flatMapLatest { fullScreenable ->
        if(fullScreenable is FullScreenable.Event) {
           calendarInterface.eventById(fullScreenable.id).map { it?.value }
        } else {
            flowOf(null)
        }
    }
    internal val repeatingEventAggregator = RepeatingEventAggregator(
        extensionInterface, syncedEventFlow
    )
    internal val displayEventAggregator = DisplayEventAggregator(
        this,
        this,
        calendarSuper.search,
        calendarSuper::editRawEvent,
        viewModelScope
    )
    @OptIn(ExperimentalCoroutinesApi::class)
    internal val displayContent = displayState.flatMapLatest { fullScreenable ->
        when(fullScreenable) {
            is FullScreenable.Event ->
                calendarInterface.eventById(fullScreenable.id).map {
                    FullDayRenderable.FullDayEvent(it?.value ?: return@map null)
                }
            is FullScreenable.InitialEditing ->
                calendarSuper.state.map {
                    FullDayRenderable.Editing(it as? CalendarSuper.CalendarEventState.Editing ?: return@map null)
                }
        }
    }.subscribeToColdFlow(viewModelScope, null)
    internal val fullScreenAggregator = FullScreenSaveAggregator(
        calendarInterface, bankingInterface, todoInterface, calendarSuper, displayState, displayContent, this::startEditing
    )
    internal fun updateEventUSSUSL(newUSS: Boolean?, newUSL: Boolean?) {
        calendarSuper.updateUSSUSL(newUSS, newUSL)
    }
    private fun startEditing() {
        displayState.value = FullScreenable.InitialEditing()
    }

    @SuppressLint("ComposableNaming")
    @Composable
    internal fun colorSchemeForDisplayState(state: FullDayRenderable?): ColorScheme {
        val theme = Theme
        val color by remember(state) {
            derivedStateOf {
                when(state) {
                    null -> theme.primary
                    is FullDayRenderable.Editing -> {
                        when(state.edit) {
                            is CalendarSuper.CalendarEventState.Editing.EditingEvent ->
                                state.edit.raw.formattable().bg

                            is EditingManualTransaction,
                            is EditingTodo ->
                                theme.primary
                        }
                    }
                    is FullDayRenderable.FullDayEvent -> state.syncedEvent.raw.formattable().bg
                }
            }
        }
        return rememberColorScemeFromColor(color)
    }

    internal sealed interface FullDayRenderable {
        class FullDayEvent(val syncedEvent: SyncedEvent): FullDayRenderable
        class Editing(val edit: CalendarSuper.CalendarEventState.Editing): FullDayRenderable
    }

    init {
        val initial = (initial.fullScreenable as? FullScreenable.InitialEditing)?.displayable
        if(initial != null) {
            viewModelScope.launch {
                calendarSuper.setCalendarEventState(
                    when(initial) {
                        is EditDisplayable.ManualTransactions -> {
                            val manualTransaction = bankingInterface.getManualTransaction(initial.id).first()?.value ?: return@launch
                            EditingManualTransaction.ExistingManualTransaction(manualTransaction)
                        }
                        is EditDisplayable.Todo -> {
                            val todo = todoInterface.getTodo(initial.id).first()?.value ?: return@launch
                            EditingTodo.ExistingTodo(todo)
                        }
                    }
                )
            }
        }
    }
}