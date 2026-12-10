package com.myxoz.life.calendar.feed

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.unit.Dp
import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.calendar.feed.instantevents.RenderInstantEvents
import com.myxoz.life.calendar.feed.renderevents.RenderEvents
import com.myxoz.life.core.atStartAsInstant
import java.time.LocalDate
import java.time.ZoneId

@Composable
internal fun RenderEventsAndInstantEvents(
    date: LocalDate,
    calendarSuper: CalendarSuper,
    calendarFeedApplicationState: CalendarFeedApplicationState,
    oneHourDp: Dp,
    width: Dp
) {
    val prerenderedCalendarContent by calendarFeedApplicationState.getPrerenderedContent(date).collectAsState()
    val content = prerenderedCalendarContent ?: return
    RenderInstantEvents(
        content.instantEvents,
        calendarSuper.instantEventOpener,
        oneHourDp,
        date.atStartAsInstant(ZoneId.systemDefault()),
        calendarFeedApplicationState::setInstantEvents,
    )
    RenderEvents(
        calendarSuper.eventHelper,
        content.events,
        calendarSuper,
        date,
        oneHourDp,
        width
    )
}