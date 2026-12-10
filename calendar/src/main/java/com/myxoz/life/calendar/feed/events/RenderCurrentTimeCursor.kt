package com.myxoz.life.calendar.feed.events

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.calendar.feed.CalendarFeedApplicationState
import com.myxoz.life.core.inDoubleHours
import com.myxoz.life.lifeui.providers.Theme
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId
import kotlin.time.Duration.Companion.days
import kotlin.time.toKotlinDuration

@Composable
internal fun RenderCurrentTimeCursor(
    calendarSuper: CalendarSuper,
    calendarFeedApplicationState: CalendarFeedApplicationState,
    date: LocalDate,
    oneHourDp: Dp,
) {
    val state by calendarSuper.state.collectAsState()
    val isEditing by remember {
        derivedStateOf {
            state is CalendarSuper.CalendarEventState.Editing
        }
    }

    val time by calendarFeedApplicationState.minuteFlow.collectAsState()
    val zone = remember { ZoneId.systemDefault() }
    val diff by remember {
        derivedStateOf {
            val currentTime = time.atZone(zone)!!
            val startOfDay = date.atStartOfDay(zone)
            Duration.between(startOfDay, currentTime).toKotlinDuration()
        }
    }
    // We render the cursor up to 2 days in each direction to support the cursor to smoothly move from one to another day
    if(diff.absoluteValue < 2.days) Box(
        Modifier
            .offset(y = (-5).dp + diff.inDoubleHours * oneHourDp)
            .height(10.dp)
            .alpha(if (isEditing) .3f else .7f)
            .fillMaxWidth()
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .background(Theme.primary, CircleShape)
                .align(Alignment.CenterStart)
                .height(2.dp)
        )
        Box(
            Modifier
                .background(Theme.primary, CircleShape)
                .align(Alignment.CenterStart)
                .size(10.dp)
        )
    }
}