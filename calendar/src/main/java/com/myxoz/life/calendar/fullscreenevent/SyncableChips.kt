package com.myxoz.life.calendar.fullscreenevent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myxoz.life.calendar.CalendarSuper.CalendarEventState.Editing
import com.myxoz.life.calendar.CalendarSuper.CalendarEventState.Editing.EditingEvent
import com.myxoz.life.calendar.CalendarSuper.CalendarEventState.Editing.EditingSyncable
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.matchInstrinsicHeight
import com.myxoz.life.lifeui.reusedcompose.rippleClick
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.R

@Composable
internal fun SyncableChip(icon: Int, title: String, selected: Boolean, select: ()-> Unit) {
    Row(
        Modifier
            .clip(CircleShape)
            .background(Theme.tertiaryContainer)
            .then(
                if (selected)
                    Modifier.border(
                        1.dp,
                        Theme.outline,
                        CircleShape
                    ) else Modifier
            )
            .padding(15.dp, 5.dp)
            .height(IntrinsicSize.Min)
            .rippleClick {
                if (!selected) select()
            },
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Icon(
            painterResource(icon),
            "Option",
            Modifier.matchInstrinsicHeight()
            ,
            Theme.onTertiaryContainer
        )
        Text(title, style = TypoStyle(Theme.onTertiaryContainer, FontSize.SMALL))
    }
}

@Composable
internal fun SyncableChips(selectedSyncable: Editing, setSyncable: (EditingSyncable)-> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        SyncableChip(R.drawable.cash, "Echtgeld", selectedSyncable is EditingSyncable.EditingManualTransaction) {
            when(selectedSyncable) {
                is EditingEvent -> {
                    setSyncable(EditingSyncable.EditingManualTransaction.NewManualTransaction(selectedSyncable.raw.eventTime.start))
                }
                is EditingSyncable.EditingManualTransaction -> { /* no-op, already of this type */ }
                is EditingSyncable.EditingTodo -> {
                    setSyncable(EditingSyncable.EditingManualTransaction.NewManualTransaction(selectedSyncable.timestamp))
                }
            }
        }
        SyncableChip(R.drawable.todos_icon, "Todo", selectedSyncable is EditingSyncable.EditingManualTransaction) {
            when(selectedSyncable) {
                is EditingEvent -> {
                    setSyncable(EditingSyncable.EditingTodo.NewTodo(selectedSyncable.raw.eventTime.start))
                }
                is EditingSyncable.EditingManualTransaction -> {
                    setSyncable(EditingSyncable.EditingTodo.NewTodo(selectedSyncable.timestamp))
                }
                is EditingSyncable.EditingTodo -> { /* no-op, already of this type */ }
            }
        }
    }
}
