package com.myxoz.life.calendar.feed

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.calendar.feed.events.CalendarComposable
import com.myxoz.life.calendar.feed.popup.BackupIssuesPopup
import com.myxoz.life.calendar.feed.popup.DaySummaryPopUp
import com.myxoz.life.calendar.feed.popup.InstantEventSelectionPopup
import com.myxoz.life.calendar.feed.popup.MainFeedDatePicker
import com.myxoz.life.calendar.search.bottombar.LifeBottomBar
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.windowPadding

@Composable
fun HomeComposable(
    calendarFeedApplicationState: CalendarFeedApplicationState,
    calendarSuper: CalendarSuper
) {
    LaunchedEffect(Unit) {
        calendarSuper.runRecurringHomeTasks()
    }
    Box(
        Modifier
            .background(Theme.surfaceContainer)
            .padding(windowPadding)
    ) {
        Column(
            Modifier
                .fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(Modifier.weight(1f)) {
                CalendarComposable(calendarSuper, calendarFeedApplicationState)
            }
            LifeBottomBar(calendarSuper, calendarFeedApplicationState)
        }
        DaySummaryPopUp(calendarFeedApplicationState.homePopupAggregator)
        BackupIssuesPopup(calendarFeedApplicationState.homePopupAggregator)
        InstantEventSelectionPopup(calendarFeedApplicationState)
        MainFeedDatePicker(calendarFeedApplicationState)
    }
}