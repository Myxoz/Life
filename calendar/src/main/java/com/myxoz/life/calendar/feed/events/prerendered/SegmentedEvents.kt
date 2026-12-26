package com.myxoz.life.calendar.feed.events.prerendered

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.myxoz.life.calendar.feed.events.EventHelper
import com.myxoz.life.calendar.feed.instantevents.INSTANTEVENTSIZE
import com.myxoz.life.calendar.feed.renderevents.RenderEventContentByType
import com.myxoz.life.calendar.search.SearchField
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.fullscreenevent.FullScreenable
import com.myxoz.life.lifeui.modifiers.combinedRippleClick
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.presentation.events.FormattableEvent.Companion.formattable
import com.myxoz.life.storage.api.syncables.SyncedEvent
import java.time.Instant


@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun RenderPrerenderedEvent(
    eventHelper: EventHelper,
    prerenderedEvent: PrerenderedEvent,
    search: SearchField,
    oneHour: Dp,
    startOfDay: Instant,
    endOfDay: Instant,
    width: Dp,
    editEvent: (SyncedEvent)->Unit,
) {
    val isSearched = search.query.isSearched(prerenderedEvent)
    Box(
        Modifier
            .fillMaxSize()
            .alpha(if (isSearched) 1f else 0.3f)
    ) {
        val instantEventSize = INSTANTEVENTSIZE * oneHour
        val nav = LocalNavigation.current
        for (segment in prerenderedEvent.segments) {
            val bg = prerenderedEvent.event.raw.formattable().bg
            Box(
                Modifier
                    .padding(
                        top = segment.getTopPadding(oneHour, startOfDay),
                        start = if (!segment.isLeft) (width - instantEventSize).coerceAtLeast(0.dp) else 0.dp
                    )
                    .height(segment.getHeightDp(oneHour, startOfDay, endOfDay))
                    .width(if (segment.isFullWidth) width else if (segment.isLeft) width - instantEventSize else instantEventSize)
                    .clip(RoundedCornerShape(10.dp))
                    .combinedRippleClick( {
                        editEvent(prerenderedEvent.event)
                    } ) {
                        nav.navigate(NavPath.FullScreenSyncable(FullScreenable.Event(prerenderedEvent.event.id)))
                    }
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                if(prerenderedEvent.event.raw.eventTime.unspecifiedStart) Color.Transparent else bg,
                                bg,
                                if(prerenderedEvent.event.raw.eventTime.unspecifiedLength) Color.Transparent else bg
                            )
                        ),
                        RoundedCornerShape(10.dp)
                    )
            ) {
                if(segment.hasContent) {
                    RenderEventContentByType(
                        eventHelper,
                        prerenderedEvent.event.raw,
                        segment,
                        oneHour,
                        segment.getDurationInRange(startOfDay, endOfDay)
                    )
                }
            }
        }
    }
}