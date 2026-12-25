package com.myxoz.life.calendar.fullscreenevent

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myxoz.life.calendar.CalendarSuper.CalendarEventState
import com.myxoz.life.calendar.fullscreenevent.InspectedEventViewModel.FullDayRenderable
import com.myxoz.life.calendar.fullscreenevent.edit.CalendarChips
import com.myxoz.life.calendar.fullscreenevent.edit.ModifyEvent
import com.myxoz.life.calendar.fullscreenevent.edit.ModifyManualTransaction
import com.myxoz.life.calendar.fullscreenevent.edit.ModifyTodo
import com.myxoz.life.calendar.fullscreenevent.repeatingevent.RepeatingEventPopup
import com.myxoz.life.core.minus
import com.myxoz.life.lifecore.fullscreenevent.FullScreenable
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.LocalColors
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rememberLastValid
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.time.updatingSecond

@Composable
fun FullScreenEvent(
    inspectedEventViewModel: InspectedEventViewModel,
) {
    val displayContent by inspectedEventViewModel.displayContent.collectAsState()
    val displayState by inspectedEventViewModel.displayState.collectAsState()
    val colorScheme = inspectedEventViewModel.colorSchemeForDisplayState(displayContent)
    val animatedColorScheme = animateColorSchemeAsState(colorScheme)
    CompositionLocalProvider(
        LocalColors provides animatedColorScheme,
        LocalTextSelectionColors provides TextSelectionColors(animatedColorScheme.primary,animatedColorScheme.primary.copy(alpha = 0.4f))
    ) {
        Box(
            Modifier
                .background(Theme.background)
                .fillMaxSize()
            ,
            contentAlignment = Alignment.BottomCenter
        ) {
            Column(
                Modifier
                    .padding(windowPadding)
                    .setMaxTabletWidth()
                ,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                val asDisplayEvent = displayContent as? FullDayRenderable.FullDayEvent
                val asEventEditing = (displayContent as? FullDayRenderable.Editing)?.edit as? CalendarEventState.Editing.EditingEvent
                val eventTime = asDisplayEvent?.syncedEvent?.raw?.eventTime ?: asEventEditing?.raw?.eventTime
                if(eventTime != null) {
                    val now by updatingSecond()
                    TimeBar(
                        eventTime,
                        if(now >= eventTime.start) if(now <= eventTime.end) ((now - eventTime.start) / eventTime.length()).toFloat() else 1f else 0f,
                        Theme.surfaceContainer,
                        inspectedEventViewModel::updateEventUSSUSL
                    )
                }
                Box(
                    Modifier.weight(1f),
                ) {
                    androidx.compose.animation.AnimatedVisibility(
                        displayState is FullScreenable.Event,
                        enter = fadeIn() + slideInHorizontally { it/2 },
                        exit = fadeOut() + slideOutHorizontally { -it/2 }
                    ) {
                        val validFullScreenEditable = rememberLastValid(displayContent) { it as? FullDayRenderable.FullDayEvent } ?: return@AnimatedVisibility
                        DisplayFullScreenEvent(
                            inspectedEventViewModel.displayEventAggregator,
                            inspectedEventViewModel.repeatingEventAggregator,
                            validFullScreenEditable.syncedEvent
                        )
                    }
                    androidx.compose.animation.AnimatedVisibility(
                        displayState is FullScreenable.InitialEditing,
                        enter = fadeIn() + slideInHorizontally { it/2 },
                        exit = fadeOut() + slideOutHorizontally { -it/2 }
                    ) {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState(), reverseScrolling = true)
                            ,
                            verticalArrangement = Arrangement.spacedBy(10.dp, Alignment.Bottom)
                        ) {
                            val validFullScreenDisplayable = rememberLastValid(displayContent) { it as? FullDayRenderable.Editing } ?: return@AnimatedVisibility
                            when(validFullScreenDisplayable.edit) {
                                is CalendarEventState.Editing.EditingEvent ->
                                    ModifyEvent(
                                        validFullScreenDisplayable.edit,
                                        inspectedEventViewModel,
                                        inspectedEventViewModel
                                    )

                                is CalendarEventState.Editing.EditingSyncable.EditingManualTransaction ->
                                    ModifyManualTransaction(validFullScreenDisplayable.edit)

                                is CalendarEventState.Editing.EditingSyncable.EditingTodo ->
                                    ModifyTodo(validFullScreenDisplayable.edit)
                            }
                            if(validFullScreenDisplayable.edit !is CalendarEventState.Editing.EditingEvent) {
                                SyncableChips(validFullScreenDisplayable.edit) {
                                    inspectedEventViewModel.setCalendarEventState(it)
                                }
                            }
                            if(validFullScreenDisplayable.edit is CalendarEventState.Editing.EditingEvent) {
                                CalendarChips(validFullScreenDisplayable.edit.raw) {
                                    validFullScreenDisplayable.edit.raw = it
                                }
                            }
                        }
                    }
                }
                BottomButton(inspectedEventViewModel.fullScreenAggregator)
            }
            RepeatingEventPopup(inspectedEventViewModel.repeatingEventAggregator)
        }
    }
}