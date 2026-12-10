package com.myxoz.life.calendar.feed.renderevents

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.reusedcompose.toSp
import com.myxoz.life.presentation.events.FormattableEvent
import com.myxoz.life.storage.events.additionals.TagLike
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours

@Composable
internal fun RenderBasicEventContent(
    title: String,
    details: String?,
    smallText: String,
    isSmall: Boolean,
    tags: Set<TagLike>?,
    eventColors: FormattableEvent,
    oneHourDp: Dp,
    segmentLength: Duration,
) {
    if(isSmall){
        Text(
            smallText,
            Modifier
                .padding(all = 3.dp),
            fontSize = (oneHourDp / 4f).toSp(),
            color = eventColors.textColor,
            overflow = TextOverflow.Ellipsis
        )
    } else Column(
        Modifier
            .fillMaxSize()
    ) {
        RenderTagAndTitleBar(tags?:setOf(), title, oneHourDp, segmentLength, eventColors)
        if(segmentLength >= 1.hours && details != null) {
            Text(
                details,
                Modifier
                    .padding(start = 10.dp),
                fontSize = (oneHourDp / 3f).toSp(),
                color = eventColors.secondary!!,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
