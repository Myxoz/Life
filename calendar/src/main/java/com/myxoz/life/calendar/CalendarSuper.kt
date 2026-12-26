package com.myxoz.life.calendar

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.myxoz.life.calendar.feed.events.EventHelper
import com.myxoz.life.calendar.search.SearchField
import com.myxoz.life.core.minus
import com.myxoz.life.core.plus
import com.myxoz.life.core.roundToNearest15Min
import com.myxoz.life.lifecore.instantevents.InstantEventOpener
import com.myxoz.life.presentation.BankingFormating.formatCents
import com.myxoz.life.presentation.R
import com.myxoz.life.storage.api.syncables.ManualTransactionSyncable
import com.myxoz.life.storage.api.syncables.SyncedEvent
import com.myxoz.life.storage.api.syncables.TodoSyncable
import com.myxoz.life.storage.events.EmptyEvent
import com.myxoz.life.storage.events.RawEvent
import com.myxoz.life.storage.events.additionals.EventTime
import com.myxoz.life.storage.interfaces.LocationInterface
import com.myxoz.life.storage.interfaces.PeopleInterface
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.time.Instant
import kotlin.math.abs
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

abstract class CalendarSuper(
    peopleInterface: PeopleInterface,
    locationInterface: LocationInterface
): ViewModel() {
    internal val eventHelper = EventHelper(peopleInterface, locationInterface, viewModelScope)
    internal val search = SearchField(peopleInterface, locationInterface, viewModelScope)
    abstract val instantEventOpener: InstantEventOpener
    private val _state = MutableStateFlow<CalendarEventState>(CalendarEventState.NotEditing)
    internal val state = _state.asStateFlow()

    internal fun editExistingEvent(event: SyncedEvent) {
        _state.value = CalendarEventState.Editing.EditingEvent.ExistingEvent.of(event)
    }

    internal fun editRawEvent(raw: RawEvent) {
        _state.value = CalendarEventState.Editing.EditingEvent.NewEvent(raw)
    }

    internal fun setCalendarEventState(calendarEventState: CalendarEventState) {
        _state.value = calendarEventState
    }

    internal fun updateUSSUSL(newUSS: Boolean?, newUSL: Boolean?) {
        val calendarState = _state.value
        if(calendarState is CalendarEventState.Editing.EditingEvent) {
            val old = calendarState.raw.eventTime
            calendarState.raw = calendarState.raw.copyWithTimeline(old.copy(
                unspecifiedStart = newUSS ?: old.unspecifiedStart,
                unspecifiedLength = newUSL ?: old.unspecifiedLength
            ))
        }
    }

    internal fun updateEventStartEnd(newStart: Instant?, newEnd: Instant?) {
        val roundedStart = newStart?.roundToNearest15Min()
        val roundedEnd = newEnd?.roundToNearest15Min()
        val state = _state.value
        if(state !is CalendarEventState.Editing.EditingEvent) return
        val oldTime = state.raw.eventTime
        val newEventTime = when{
            roundedStart != null && roundedEnd != null -> oldTime.copy(
                start = roundedStart,
                end = roundedEnd.coerceAtLeast(newStart + 15.minutes)
            )
            roundedStart == null && roundedEnd != null -> oldTime.copy(
                end = roundedEnd.coerceAtLeast(oldTime.start + 15.minutes)
            )
            roundedStart != null && roundedEnd == null -> oldTime.copy(
                start = roundedStart.coerceAtMost(oldTime.end - 15.minutes)
            )

            else -> return
        }
        state.raw = state.raw.copyWithTimeline(newEventTime)
    }

    internal fun discardChanges() {
        _state.value = CalendarEventState.NotEditing
    }
    internal fun updateStartTs(ts: Instant) {
        val rounded = ts.roundToNearest15Min()
        when(val state = _state.value) {
            is CalendarEventState.Editing.EditingEvent -> {
                state.raw = state.raw.copyWithTimeline(
                    state.raw.eventTime.copy(
                        start = rounded,
                        end = rounded + state.raw.eventTime.length()
                    )
                )
            }
            is CalendarEventState.Editing.EditingSyncable ->
                state.timestamp = ts
            CalendarEventState.NotEditing -> {
                _state.value = CalendarEventState.Editing.EditingEvent.NewEvent(
                    EmptyEvent(
                        EventTime(
                            rounded,
                            rounded + 1.hours,
                            unspecifiedStart = false,
                            unspecifiedLength = false
                        )
                    )
                )
            }
        }
    }

    internal suspend fun runRecurringHomeTasks() {
        suggestResync()
        refetchAlarmClock()
        autoDetect()
    }

    internal sealed interface CalendarEventState {
        object NotEditing: CalendarEventState
        sealed interface Editing: CalendarEventState {
            sealed class EditingEvent(raw: RawEvent): Editing {
                var raw by mutableStateOf(raw)
                class NewEvent(raw: RawEvent): EditingEvent(raw)
                class ExistingEvent private constructor(
                    val initialSyncedEvent: SyncedEvent,
                    raw: RawEvent
                ): EditingEvent(raw) {
                    // Remove if unnecessary
                    val id = initialSyncedEvent.id
                    companion object {
                        fun of(syncedEvent: SyncedEvent) = ExistingEvent(syncedEvent, syncedEvent.raw)
                    }
                }
            }
            sealed interface EditingSyncable: Editing {
                var timestamp: Instant
                val icon: Int
                val subText: String
                sealed class EditingManualTransaction(
                    initialName: String,
                    initialPurpose: String,
                    amountCents: Int,
                    initialTimestamp: Instant
                ): EditingSyncable {
                    var name by mutableStateOf(initialName)
                    var purpose by mutableStateOf(initialPurpose)
                    var amountCents by mutableStateOf(abs(amountCents).toString())
                    var isNegative by mutableStateOf(amountCents < 0)
                    override var timestamp by mutableStateOf(initialTimestamp)
                    override var icon = R.drawable.cash
                    override val subText by derivedStateOf { amountCents.formatCents() }

                    class ExistingManualTransaction(val backingManualTransaction: ManualTransactionSyncable): EditingManualTransaction(
                        backingManualTransaction.name,
                        backingManualTransaction.purpose.orEmpty(),
                        backingManualTransaction.amountCents,
                        backingManualTransaction.timestamp
                    )
                    class NewManualTransaction(timestamp: Instant):
                        EditingManualTransaction("", "", 0, timestamp)
                }
                sealed class EditingTodo(
                    initialShort: String,
                    initialDetails: String,
                    initialTimestamp: Instant
                ): EditingSyncable {
                    override var timestamp by mutableStateOf(initialTimestamp)
                    var short by mutableStateOf(initialShort)
                    var details by mutableStateOf(initialDetails)
                    override val icon = R.drawable.todos_icon
                    override val subText by derivedStateOf { short }
                    class ExistingTodo(val backingTodo: TodoSyncable): EditingTodo(
                        backingTodo.short,
                        backingTodo.details.orEmpty(),
                        backingTodo.timestamp
                    )
                    class NewTodo(timestamp: Instant):
                        EditingTodo("", "", timestamp)
                }
            }
        }
    }
    abstract fun suggestResync()
    abstract fun refetchAlarmClock()
    /** TODO Call on (Dispatchers.IO) { */
    abstract suspend fun autoDetect()
}