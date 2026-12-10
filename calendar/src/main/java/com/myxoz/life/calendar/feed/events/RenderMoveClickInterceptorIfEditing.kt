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
import com.myxoz.life.core.atStartAsInstant
import com.myxoz.life.core.plus
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import kotlin.time.times
import kotlin.time.toKotlinDuration

@Composable
internal fun RenderMoveClickInterceptorIfEditing(calendarSuper: CalendarSuper, date: LocalDate) {
    val state by calendarSuper.state.collectAsState()
    val isEditing = state is CalendarSuper.CalendarEventState.Editing
    if (isEditing) {
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(date) {
                    detectTapGestures {
                        val verticalOffset = (it.y / size.height).toDouble().coerceIn(0.0, 1.0)
                        val timeTillTomorrow = Duration.between(date, date.plusDays(1)).toKotlinDuration()
                        calendarSuper.updateStartTs(
                            date.atStartAsInstant(ZoneId.systemDefault()) + verticalOffset * timeTillTomorrow
                        )
                    }
                }
        )
    }
}
