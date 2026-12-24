package com.myxoz.life.calendar.feed.events

import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.core.atEndAsInstant
import com.myxoz.life.core.atStartAsInstant
import com.myxoz.life.core.minus
import com.myxoz.life.core.plus
import java.time.LocalDate
import java.time.ZoneId
import kotlin.time.times

@Composable
internal fun RenderMoveClickInterceptorIfEditing(calendarSuper: CalendarSuper, date: LocalDate) {
    val state by calendarSuper.state.collectAsState()
    val isEditing = state is CalendarSuper.CalendarEventState.Editing
    if (isEditing) {
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(date) {
                    val zone = ZoneId.systemDefault()
                    detectTapGestures {
                        val verticalOffset = (it.y / size.height).toDouble().coerceIn(0.0, 1.0)
                        val timeTillTomorrow = date.atEndAsInstant(zone) - date.atStartAsInstant(zone)
                        calendarSuper.updateStartTs(
                            date.atStartAsInstant(ZoneId.systemDefault()) + verticalOffset * timeTillTomorrow
                        )
                    }
                }
        )
    }
}
