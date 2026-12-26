package com.myxoz.life.calendar.fullscreenevent

import android.widget.Toast
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.calendar.CalendarSuper.CalendarEventState.Editing.EditingEvent
import com.myxoz.life.calendar.CalendarSuper.CalendarEventState.Editing.EditingSyncable.EditingManualTransaction
import com.myxoz.life.calendar.CalendarSuper.CalendarEventState.Editing.EditingSyncable.EditingTodo
import com.myxoz.life.calendar.fullscreenevent.edit.getInvalidReason
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.fullscreenevent.FullScreenable
import com.myxoz.life.lifeui.components.ActionBar
import com.myxoz.life.lifeui.components.LifeProgressIndicator
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontColor
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyleOld
import com.myxoz.life.presentation.R
import kotlinx.coroutines.launch

@Composable
internal fun BottomButton(fullScreenAggregator: FullScreenSaveAggregator) {
    val nav = LocalNavigation.current
    val calendarSuperState by fullScreenAggregator.calendarSuperState.collectAsState()
    val displayState by fullScreenAggregator.displayState.collectAsState()
    val displayContent by fullScreenAggregator.displayContent.collectAsState()
    Column(
        Modifier
            .fillMaxWidth(.95f)
    ) {
        Spacer(Modifier.height(20.dp))
        HorizontalDivider(Modifier.clip(CircleShape), color = Theme.outlineVariant, thickness = 3.dp)
        Spacer(Modifier.height(20.dp))
        var isSending by remember { mutableStateOf(false) }
        var affectsDelete by remember { mutableStateOf(false) }
        val coroutineScope = rememberCoroutineScope()
        val context = LocalContext.current
        ActionBar(
            {
                if(isSending) return@ActionBar
                coroutineScope.launch {
                    affectsDelete = true
                    isSending = true
                    when(val stateContent = displayContent) {
                        is InspectedEventViewModel.FullDayRenderable.Editing -> when(val superState = calendarSuperState) {
                            is EditingEvent.ExistingEvent ->
                                fullScreenAggregator.removeSyncedEvent(superState)

                            is EditingManualTransaction.ExistingManualTransaction ->
                                fullScreenAggregator.removeManualTransaction(superState)

                            is EditingTodo.ExistingTodo ->
                                fullScreenAggregator.removeTodo(superState)

                            is EditingTodo.NewTodo,
                            is EditingManualTransaction.NewManualTransaction,
                            is EditingEvent.NewEvent ->
                                fullScreenAggregator.discardChanges()
                            CalendarSuper.CalendarEventState.NotEditing -> { /* no-op, shouldnt happen */ }
                        }

                        is InspectedEventViewModel.FullDayRenderable.FullDayEvent ->
                            fullScreenAggregator.removeSyncedEvent(stateContent)
                        null -> { /* no-op */ }
                    }
                    isSending = false
                    nav.back()
                }
            },
            {
                if(!affectsDelete)
                    Icon(painterResource(R.drawable.delete), "Delete", Modifier.fillMaxSize(), Theme.onSecondaryContainer)
                else
                    if(isSending)
                        LifeProgressIndicator(Modifier.fillMaxHeight(), color = Theme.primary)
            },
            calendarSuperState.let {
               if(it is CalendarSuper.CalendarEventState.Editing && getInvalidReason(it) != null)
                   Theme.primaryContainer else Theme.surfaceContainer
            },
            {
                if(isSending) return@ActionBar
                when(val stateContent = displayContent) {
                    is InspectedEventViewModel.FullDayRenderable.Editing -> {
                        val invalidReson = getInvalidReason(stateContent.edit)
                        if(invalidReson != null) {
                            Toast.makeText(context, invalidReson, Toast.LENGTH_SHORT).show()
                            return@ActionBar
                        }
                        coroutineScope.launch {
                            isSending = true
                            when (val superState = calendarSuperState) {
                                is EditingEvent -> fullScreenAggregator.createOrUpdateEvent(superState)
                                is EditingManualTransaction -> fullScreenAggregator.createOrUpdateManualTransaction(superState)
                                is EditingTodo -> fullScreenAggregator.createOrUpdateTodo(superState)
                                CalendarSuper.CalendarEventState.NotEditing -> { /* no-op, shouldnt happen */ }
                            }
                            fullScreenAggregator.discardChanges()
                            nav.back()
                            isSending = false
                        }
                    }
                    is InspectedEventViewModel.FullDayRenderable.FullDayEvent -> {
                        fullScreenAggregator.edit(stateContent)
                        nav.navigate(NavPath.FullScreenSyncable(FullScreenable.InitialEditing()), true)
                    }
                    null -> { /* no-op, not yet loaded */ }
                }
            }
        ) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
            ) { // We need this to keep the size up
                androidx.compose.animation.AnimatedVisibility(
                    displayState is FullScreenable.InitialEditing,
                    Modifier.fillMaxSize(),
                    enter = fadeIn() + slideInHorizontally { it / 2 },
                    exit = fadeOut() + slideOutHorizontally { -it / 2 }
                ) {
                    Row(
                        Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        if (!affectsDelete && isSending){
                            LifeProgressIndicator(Modifier.fillMaxHeight(), color = Theme.primary)}
                        else
                        {
                            Text(
                                if (
                                    calendarSuperState is EditingTodo.NewTodo ||
                                    calendarSuperState is EditingEvent.NewEvent ||
                                    calendarSuperState is EditingManualTransaction.NewManualTransaction
                                ) "Hinzufügen" else "Ändern",
                                style = TypoStyleOld(
                                    FontColor.PRIMARY,
                                    FontSize.LARGE
                                ).copy(fontWeight = FontWeight.W900)
                            )
                            Spacer(Modifier.width(8.dp))
                            Icon(
                                painterResource(R.drawable.arrow_right),
                                "Continue",
                                tint = OldColors.PRIMARYFONT,
                                modifier = Modifier.height(20.dp)
                            )
                        }
                    }
                }
                androidx.compose.animation.AnimatedVisibility(
                    displayState is FullScreenable.Event,
                    Modifier.fillMaxSize(),
                    enter = fadeIn() + slideInHorizontally { it / 2 },
                    exit = fadeOut() + slideOutHorizontally { -it / 2 }
                ) {
                    Row(
                        Modifier.fillMaxSize(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Text(
                            "Bearbeiten",
                            style = TypoStyleOld(
                                FontColor.PRIMARY,
                                FontSize.LARGE
                            ).copy(fontWeight = FontWeight.W900)
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            painterResource(R.drawable.arrow_right),
                            "Continue",
                            tint = OldColors.PRIMARYFONT,
                            modifier = Modifier.height(20.dp)
                        )
                    }
                }
            }
        }
    }
}
