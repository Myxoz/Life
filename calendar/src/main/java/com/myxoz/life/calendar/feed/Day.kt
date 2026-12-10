package com.myxoz.life.calendar.feed

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.calendar.feed.events.RenderCurrentTimeCursor
import com.myxoz.life.calendar.feed.events.RenderEditing
import com.myxoz.life.calendar.feed.events.RenderMoveClickInterceptorIfEditing
import com.myxoz.life.calendar.feed.renderevents.RenderLocalEvents
import com.myxoz.life.calendar.feed.topbar.DayTopBar
import com.myxoz.life.core.atEndAsInstant
import com.myxoz.life.core.atStartAsInstant
import com.myxoz.life.core.minus
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import kotlin.time.Duration.Companion.hours

internal val screenTimeGoal = 4.hours
internal const val stepsGoal = 6000.0
@Composable
internal fun DayComposable(
    calendarSuper: CalendarSuper,
    calendarFeedApplicationState: CalendarFeedApplicationState,
    date: LocalDate,
    fullWidth: Dp,
    fullHeight: Dp
) {
    Column(
        Modifier
            .width(fullWidth)
    ) {
        val width = fullWidth * .97f
        DayTopBar(calendarFeedApplicationState.topBarAggregator, date)
        Box(
            Modifier
                .weight(1f)
                .width(width)
        ) {
            val zone = remember { ZoneId.systemDefault() }
            val startOfDay: Instant = remember(date) { date.atStartAsInstant(zone) }
            val endOfDay: Instant = remember(date) { date.atEndAsInstant(zone) }

            // Fuck daylight saving time. This is mostly 24 but can be 23 oder 25, I hate calendars
            val hoursToday = remember { (endOfDay - startOfDay).inWholeHours.toInt() }
            val oneHourDp = fullHeight / hoursToday
            BackgroundTiles(calendarSuper, hoursToday, startOfDay)
            Box( // Day Content
                Modifier
                    .fillMaxSize()
                    .clip(RoundedCornerShape(10.dp))
            ) {
                RenderMoveClickInterceptorIfEditing(calendarSuper, date)

                RenderEditing(
                    calendarSuper,
                    startOfDay,
                    endOfDay,
                    oneHourDp,
                )

                RenderEventsAndInstantEvents(
                    date,
                    calendarSuper,
                    calendarFeedApplicationState,
                    oneHourDp,
                    width
                )

                RenderLocalEvents(
                    calendarSuper.eventHelper,
                    date,
                    calendarFeedApplicationState.localEventsAggregator,
                    oneHourDp
                )

                RenderCurrentTimeCursor(calendarSuper, calendarFeedApplicationState, date, oneHourDp)
            }
        }
    }
}