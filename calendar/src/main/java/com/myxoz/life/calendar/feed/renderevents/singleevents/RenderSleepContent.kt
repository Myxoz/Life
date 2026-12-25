package com.myxoz.life.calendar.feed.renderevents.singleevents

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.myxoz.life.calendar.feed.events.prerendered.PrerenderedEvent
import com.myxoz.life.core.inDoubleHours
import com.myxoz.life.lifeui.reusedcompose.toSp
import com.myxoz.life.presentation.R
import com.myxoz.life.presentation.events.FormattableEvent.Companion.formattable
import com.myxoz.life.presentation.time.formatDuration
import com.myxoz.life.storage.events.SleepEvent
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@Composable
internal fun BoxScope.RenderSleepContent(
    event: SleepEvent,
    segment: PrerenderedEvent.Segment,
    oneHourDp: Dp,
    segmentLength: Duration
) {
    val isSmall = !segment.isLeft
    Row(
        Modifier
            .padding(horizontal = if(isSmall) 2.dp else 5.dp)
            .fillMaxWidth()
            .align(Alignment.TopCenter)
            .height(segmentLength.coerceIn(0.hours, 30.minutes).inDoubleHours * oneHourDp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = if(isSmall) Arrangement.Center else Arrangement.SpaceBetween
    ) {
        if(!isSmall) Icon(
            painterResource(if(segmentLength <= 30.minutes) R.drawable.sleep_horr else R.drawable.sleep),
            "Sleep",
            Modifier
                .height(((segmentLength.inDoubleHours*.9f).coerceIn(0.0, 0.5) * oneHourDp)),
            tint = event.formattable().textColor
        )
        Text(
            event.eventTime.length().formatDuration(),
            fontSize = ((segmentLength.inDoubleHours*.9f).coerceIn(0.0, if(!isSmall) .5 else .375) * oneHourDp).toSp(),
            color = event.formattable().textColor,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

