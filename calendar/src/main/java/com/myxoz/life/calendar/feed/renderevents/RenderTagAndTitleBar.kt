package com.myxoz.life.calendar.feed.renderevents

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.myxoz.life.core.inDoubleHours
import com.myxoz.life.lifeui.reusedcompose.toSp
import com.myxoz.life.presentation.calendar.asFormattable
import com.myxoz.life.presentation.events.FormattableEvent
import com.myxoz.life.storage.events.additionals.EventTag
import com.myxoz.life.storage.events.additionals.TagLike
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@Composable
internal fun RenderTagAndTitleBar(
    tags: Set<TagLike>,
    title: String?,
    oneHourDp: Dp,
    segmentLength: Duration,
    formattable: FormattableEvent
) {
    val tagColors = formattable.tagColors ?: return
    val height = when(segmentLength) {
        in 0.minutes..45.minutes -> segmentLength.inDoubleHours * oneHourDp
        in 45.minutes..1.hours -> (45.minutes - (segmentLength - 45.minutes)/3).inDoubleHours * oneHourDp
        else -> (2/3f) /* 40.minutes.inDoubleHours */ * oneHourDp
    }
    Row(
        verticalAlignment = Alignment.Top
    ) {
        val startPadding = (segmentLength / 15.minutes - 1).coerceIn(0.0, 2.0).dp
        val fontHeight = (.7f*height).toSp()
        var optimalScaling by remember { mutableFloatStateOf(1f) }
        val displayTags = tags.filter { it!= EventTag.S }
        if(displayTags.isNotEmpty()) {
            Row(
                Modifier
                    .padding(start = startPadding)
                    .height(height)
                    .run {
                        if (segmentLength > 15.minutes) {
                            padding(vertical = startPadding)
                                .background(tagColors.CONTAINER, CircleShape)
                                .padding(horizontal = 8.dp, vertical = 1.dp)
                        } else {
                            padding(start = 2.dp)
                        }
                    },
                horizontalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                displayTags.forEach {
                    Icon(
                        painterResource(it.asFormattable().drawable),
                        null,
                        Modifier.height(height * optimalScaling),
                        if(segmentLength <= 15.minutes) formattable.textColor else tagColors.ICON
                    )
                }
            }
        }
        Text(
            title?:"",
            Modifier
                .padding(start = 4.dp, top = height*.1f, end = 4.dp)
                .align(Alignment.CenterVertically)
            ,
            fontSize = fontHeight * optimalScaling,
            color = formattable.textColor,
            overflow = TextOverflow.Ellipsis
        )
    }
}
