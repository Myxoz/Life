package com.myxoz.life.calendar.fullscreenevent.edit

import androidx.compose.runtime.Composable
import com.myxoz.life.calendar.CalendarSuper.CalendarEventState.Editing.EditingSyncable.EditingTodo
import com.myxoz.life.core.nullIfEmpty
import com.myxoz.life.lifeui.components.InputField

@Composable
internal fun ModifyTodo(editingTodo: EditingTodo) {
    InputField(editingTodo.short.nullIfEmpty(), "Kategorie/Kurzfassung") {
        editingTodo.short = it
    }
    InputField(editingTodo.details.nullIfEmpty(), "Beschreibung") {
        editingTodo.details = it
    }
}
