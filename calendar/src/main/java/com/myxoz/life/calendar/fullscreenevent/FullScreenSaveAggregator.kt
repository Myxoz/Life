package com.myxoz.life.calendar.fullscreenevent

import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.calendar.CalendarSuper.CalendarEventState.Editing.EditingEvent
import com.myxoz.life.calendar.CalendarSuper.CalendarEventState.Editing.EditingSyncable
import com.myxoz.life.core.def
import com.myxoz.life.core.nullIfEmpty
import com.myxoz.life.lifecore.fullscreenevent.FullScreenable
import com.myxoz.life.storage.interfaces.BankingInterface
import com.myxoz.life.storage.interfaces.CalendarInterface
import com.myxoz.life.storage.interfaces.TodoInterface
import kotlinx.coroutines.flow.StateFlow

internal class FullScreenSaveAggregator(
    private val calendarInterface: CalendarInterface,
    private val bankingInterface: BankingInterface,
    private val todoInterface: TodoInterface,
    private val calendarSuper: CalendarSuper,
    internal val displayState: StateFlow<FullScreenable>,
    internal val displayContent: StateFlow<InspectedEventViewModel.FullDayRenderable?>,
    val startEditing: ()-> Unit,
) {
    internal val calendarSuperState = calendarSuper.state

    internal suspend fun removeSyncedEvent(calendarEventState: EditingEvent.ExistingEvent) =
        calendarInterface.removeSyncedEvent(calendarEventState.initialSyncedEvent)

    internal suspend fun removeSyncedEvent(calendarEventState: InspectedEventViewModel.FullDayRenderable.FullDayEvent) =
        calendarInterface.removeSyncedEvent(calendarEventState.syncedEvent)

    internal suspend fun createOrUpdateEvent(event: EditingEvent) {
        when(event) {
            is EditingEvent.ExistingEvent -> calendarInterface.updateSyncedEvent(event.initialSyncedEvent, event.raw)
            is EditingEvent.NewEvent -> calendarInterface.createSyncedEvent(event.raw)
        }
    }

    internal fun discardChanges() = calendarSuper.discardChanges()
    suspend fun removeManualTransaction(state: EditingSyncable.EditingManualTransaction.ExistingManualTransaction) {
        bankingInterface.deleteManualTransaction(state.backingManualTransaction)
    }
    suspend fun createOrUpdateManualTransaction(superState: EditingSyncable.EditingManualTransaction) {
        bankingInterface.mergeAndSave(
            (superState as? EditingSyncable.EditingManualTransaction.ExistingManualTransaction)?.backingManualTransaction,
            superState.name,
            superState.purpose,
            superState.amountCents.toIntOrNull().def(0) * (if(superState.isNegative) -1 else 1),
            superState.timestamp,
        )
    }

    suspend fun removeTodo(superState: EditingSyncable.EditingTodo.ExistingTodo) {
        todoInterface.delete(superState.backingTodo)
    }
    suspend fun createOrUpdateTodo(superState: EditingSyncable.EditingTodo) {
        todoInterface.updateOrCreate(
            (superState as? EditingSyncable.EditingTodo.ExistingTodo)?.backingTodo,
            superState.timestamp,
            superState.short,
            superState.details.nullIfEmpty(),
            false
        )
    }

    fun edit(syncedEvent: InspectedEventViewModel.FullDayRenderable.FullDayEvent) {
        calendarSuper.editExistingEvent(syncedEvent.syncedEvent)
        startEditing()
    }
}