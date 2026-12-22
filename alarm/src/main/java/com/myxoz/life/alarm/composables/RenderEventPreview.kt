package com.myxoz.life.alarm.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.fullscreenevent.FullScreenable
import com.myxoz.life.lifeui.bars.LocationProvider
import com.myxoz.life.lifeui.modifiers.ArrowDirection
import com.myxoz.life.lifeui.modifiers.drawArrowBehind
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.reusedcompose.toPx
import com.myxoz.life.lifeui.reusedcompose.toSp
import com.myxoz.life.presentation.calendar.asFormattable
import com.myxoz.life.presentation.events.FormattableEvent
import com.myxoz.life.presentation.events.FormattableEvent.Companion.formattable
import com.myxoz.life.storage.api.syncables.SyncedEvent
import com.myxoz.life.storage.events.DigSocEvent
import com.myxoz.life.storage.events.EmptyEvent
import com.myxoz.life.storage.events.SleepEvent
import com.myxoz.life.storage.events.TagEvent
import com.myxoz.life.storage.events.TimewasteEvent
import com.myxoz.life.storage.events.TitleEvent
import com.myxoz.life.storage.events.TravelEvent
import com.myxoz.life.storage.events.additionals.EventTag
import com.myxoz.life.storage.events.additionals.TagLike

@Composable
internal fun RenderEventPreview(syncedEvent: SyncedEvent, locationProvider: LocationProvider) {
    val height = 40.dp
    val nav = LocalNavigation.current
    Box(
        Modifier
            .background(syncedEvent.raw.formattable().bg, CircleShape)
            .clip(CircleShape)
            .rippleClick{
                nav.navigate(NavPath.FullScreenSyncable(FullScreenable.Event(syncedEvent.id)))
            }
            .padding(5.dp, 5.dp, 10.dp, 5.dp)
    ) {
        when(val event = syncedEvent.raw) {
            is DigSocEvent -> RenderTagAndTitleBar(
                event.digSocEntries.map { it.type }.toSet(),
                event.title,
                event.formattable(),
                height
            )
            is TimewasteEvent -> RenderTagAndTitleBar(
                event.timewastePlatforms.map { it.type }.toSet(),
                event.title,
                event.formattable(),
                height
            )
            is TravelEvent -> {
                val fontHeight = (.7f*height).toSp()
                val allLocations by locationProvider.allLocationsFlow.collectAsState(listOf())
                val from by remember { derivedStateOf {
                    allLocations.find { it.id == event.from }
                } }
                val to by remember { derivedStateOf {
                    allLocations.find { it.id == event.to }
                } }
                val fromDisplay = from?.name ?: "Von"
                val toDisplay = to?.name ?: "Nach"
                Row(
                    Modifier
                        .padding(horizontal = 5.dp)
                        .height(IntrinsicSize.Min)
                    ,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Text(fromDisplay, color = event.formattable().textColor, fontSize = fontHeight)
                    Box(
                        Modifier
                            .width(20.dp)
                            .fillMaxHeight()
                            .drawArrowBehind(ArrowDirection.Right, (height/5).toPx(), event.formattable().secondary ?: Color.Red)
                    )
                    Text(toDisplay, color = event.formattable().textColor, fontSize = fontHeight)
                }
            }
            is TitleEvent -> RenderTagAndTitleBar(
                (event as? TagEvent)?.eventTags ?: setOf(),
                event.title,
                event.formattable(),
                height
            )
            is EmptyEvent -> {}
            is SleepEvent -> { /* A sleep event cannot be the next non sleep event */ }
        }
    }
}

@Composable
private fun RenderTagAndTitleBar(
    tags: Set<TagLike>,
    title: String,
    formattable: FormattableEvent,
    barHeight: Dp,
) {
    val tagColors = formattable.tagColors ?: return
    val height = .75 * barHeight
    Row(
        verticalAlignment = Alignment.CenterVertically
    ) {
        val startPadding = 2.dp
        val fontHeight = (.7f*height).toSp()
        val displayTags = tags.filter { it!= EventTag.S }
        if(displayTags.isNotEmpty()) {
            Row(
                Modifier
                    .padding(start = startPadding)
                    .height(height)
                    .padding(vertical = startPadding)
                    .background(tagColors.CONTAINER, CircleShape)
                    .padding(horizontal = 8.dp, vertical = 1.dp)
                ,
                horizontalArrangement = Arrangement.spacedBy(1.dp),
            ) {
                displayTags.forEach {
                    Icon(
                        painterResource(it.asFormattable().drawable),
                        null,
                        Modifier.height(height),
                        tagColors.ICON
                    )
                }
            }
        }
        Text(
            title,
            Modifier
                .padding(start = 4.dp, top = height*.1f, end = 4.dp)
                .align(Alignment.CenterVertically)
            ,
            fontSize = fontHeight,
            color = formattable.textColor,
            overflow = TextOverflow.Ellipsis
        )
    }
}
