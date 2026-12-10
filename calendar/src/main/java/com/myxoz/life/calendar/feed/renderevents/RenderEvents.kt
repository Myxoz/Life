package com.myxoz.life.calendar.feed.renderevents

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.Dp
import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.calendar.feed.events.EventHelper
import com.myxoz.life.calendar.feed.events.prerendered.PrerenderedEvent
import com.myxoz.life.calendar.feed.events.prerendered.RenderPrerenderedEvent
import com.myxoz.life.core.atEndAsInstant
import com.myxoz.life.core.atStartAsInstant
import java.time.LocalDate
import java.time.ZoneId

@Composable
internal fun RenderEvents(
    eventHelper: EventHelper,
    semgments: List<PrerenderedEvent>,
    calendarSuper: CalendarSuper,
    date: LocalDate,
    oneHourDp: Dp,
    width: Dp
) {
    val editedEvent by calendarSuper.state.collectAsState()
    val zone = ZoneId.systemDefault()
    val startOfDay = date.atStartAsInstant(zone)
    val endOfDay = date.atEndAsInstant(zone)
    for(segmentedEvent in semgments) {
        val isBeeingEdited by remember {
            derivedStateOf {
                val searchState = (editedEvent as? CalendarSuper.CalendarEventState.Editing.EditingEvent.ExistingEvent)
                searchState?.id == segmentedEvent.event.id
            }
        }
        if(isBeeingEdited) continue
        key(segmentedEvent.event.id) {
            RenderPrerenderedEvent(
                eventHelper,
                segmentedEvent,
                calendarSuper.search,
                oneHourDp,
                startOfDay,
                endOfDay,
                width,
                calendarSuper::editExistingEvent
            )
        }
    }
}
