package com.myxoz.life.calendar.feed.renderevents.singleevents

import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.myxoz.life.calendar.feed.events.EventHelper
import com.myxoz.life.calendar.feed.renderevents.RenderTagAndTitleBar
import com.myxoz.life.core.inDoubleHours
import com.myxoz.life.lifeui.reusedcompose.toSp
import com.myxoz.life.presentation.events.FormattableEvent.Companion.formattable
import com.myxoz.life.storage.events.PeopleEvent
import com.myxoz.life.storage.events.SocialEvent
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@Composable
internal fun BoxScope.RenderSocialContent(
    event: SocialEvent,
    eventHelper: EventHelper,
    oneHourDp: Dp,
    isSmall: Boolean,
    segmentLength: Duration
) {
    val people by eventHelper.getPeople(event.people).collectAsState()
    val displayText = people?.joinToString(" · ") { it.name }.orEmpty()
    val formattable = (event as PeopleEvent).formattable()
    if(isSmall) {
        Text(
            displayText,
            Modifier
                .padding(all = 3.dp),
            fontSize = (oneHourDp / 4f).toSp(), // 15.minutes
            color = formattable.textColor,
            overflow = TextOverflow.Ellipsis
        )
    } else Column(
        Modifier
            .align(Alignment.TopCenter)
            .fillMaxSize()
    ) {
        RenderTagAndTitleBar(
            event.eventTags,
            event.title,
            oneHourDp,
            segmentLength,
            formattable
        )
        if(segmentLength >= 45.minutes) {
            val fontSizeHours = ((segmentLength - 1.hours).coerceIn(0.hours, 10.minutes) + 15.minutes)
            val fontSize = (fontSizeHours.inDoubleHours * oneHourDp).toSp()
            Text(
                displayText,
                Modifier
                    .padding(start = 10.dp),
                fontSize = fontSize,
                color = formattable.secondary ?: Color.Red,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(3.dp))
            Text(
                if(event.more) "+ Weitere" else "",
                Modifier
                    .padding(start = 10.dp),
                fontSize = fontSize,
                color = formattable.secondary ?: Color.Red,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
