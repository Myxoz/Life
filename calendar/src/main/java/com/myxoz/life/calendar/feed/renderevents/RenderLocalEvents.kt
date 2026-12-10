package com.myxoz.life.calendar.feed.renderevents

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.myxoz.life.calendar.feed.events.EventHelper
import com.myxoz.life.calendar.feed.events.prerendered.PrerenderedEvent
import com.myxoz.life.calendar.feed.localevents.LocalEventsAggregator
import com.myxoz.life.core.atEndAsInstant
import com.myxoz.life.core.atStartAsInstant
import com.myxoz.life.lifeui.reusedcompose.combinedRippleClick
import com.myxoz.life.lifeui.reusedcompose.rippleClick
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.presentation.events.FormattableEvent.Companion.formattable
import java.time.LocalDate
import java.time.ZoneId

@Composable
internal fun BoxScope.RenderLocalEvents(
    eventHelper: EventHelper,
    date: LocalDate,
    localEventsAggregator: LocalEventsAggregator,
    oneHourDp: Dp
) {
    val collectedLocalEvents by localEventsAggregator.getLocalEvents(date).collectAsState()
    val zone = ZoneId.systemDefault()
    val startOfDay = date.atStartAsInstant(zone)
    val endOfDay = date.atEndAsInstant(zone)
    if (collectedLocalEvents == null) return
    for(event in collectedLocalEvents) {
        val segment = remember(event) {
            PrerenderedEvent.Segment(
                isFullWidth = true,
                isLeft = false,
                hasContent = true,
                segmentStart = event.event.eventTime.start,
                segmentEnd = event.event.eventTime.end
            )
        }
        key(event.event) {
            Box(
                Modifier
                    .padding(top = segment.getTopPadding(oneHourDp, startOfDay))
                    .height(segment.getHeightDp(oneHourDp, startOfDay, endOfDay))
                    .background(event.event.formattable().bg.copy(.5f), RoundedCornerShape(10.dp))
                    .fillMaxWidth()
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .alpha(.5f)
                ) {
                    RenderEventContentByType(
                        eventHelper,
                        event.event,
                        segment,
                        oneHourDp,
                        segment.getDurationInRange(startOfDay, endOfDay)
                    )
                }
                Row(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .fillMaxSize(),
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .background(OldColors.ACCEPT)
                            .clip(RoundedCornerShape(10.dp))
                            .rippleClick {
                                localEventsAggregator.acceptLocalEvent(event)
                            }
                    )
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .background(OldColors.DECLINE)
                            .clip(RoundedCornerShape(10.dp))
                            .combinedRippleClick(onHold = {
                                localEventsAggregator.removeLocalEvent(event)
                            }) {}
                    )
                }
            }
        }
    }
}
