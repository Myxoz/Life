package com.myxoz.life.calendar.feed.renderevents.singleevents

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.myxoz.life.calendar.feed.events.EventHelper
import com.myxoz.life.core.inDoubleHours
import com.myxoz.life.lifeui.modifiers.ArrowDirection
import com.myxoz.life.lifeui.modifiers.drawArrowBehind
import com.myxoz.life.lifeui.reusedcompose.toPx
import com.myxoz.life.lifeui.reusedcompose.toSp
import com.myxoz.life.presentation.calendar.VehicleFormatting.Companion.formattable
import com.myxoz.life.presentation.events.FormattableEvent.Companion.formattable
import com.myxoz.life.storage.events.TravelEvent
import com.myxoz.life.storage.events.additionals.Vehicle
import kotlin.time.Duration
import kotlin.time.Duration.Companion.hours
import kotlin.time.Duration.Companion.minutes

@Composable
internal fun RenderTravelContent(
    event: TravelEvent,
    eventHelper: EventHelper,
    oneHourDp: Dp,
    segmentLength: Duration
) {
    val formattable = event.formattable()
    val secondary = formattable.secondary ?: Color.Red
    val from by eventHelper.getLocationById(event.from).collectAsState()
    val to by eventHelper.getLocationById(event.to).collectAsState()
    val fromDisplay = from?.name ?: "Von"
    val toDisplay = to?.name ?: "Nach"
    val density = LocalDensity.current
    val size = when(segmentLength) {
        in Duration.ZERO..30.minutes -> segmentLength.inDoubleHours
        in 30.minutes..45.minutes -> segmentLength.inDoubleHours / 2 // Two lines
        in 45.minutes..1.5.hours -> segmentLength.inDoubleHours / 3 // 1:1:1
        else -> 30.minutes.inDoubleHours
    } * oneHourDp
    val fontSize = size.toSp(density)
    when(segmentLength) {
        in Duration.ZERO..30.minutes -> {
            Row(
                Modifier
                    .fillMaxWidth()
                    .fillMaxHeight()
                    .padding(horizontal = 3.dp)
                ,
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ){
                Location(fromDisplay, formattable.textColor, fontSize)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    RenderVehicles(event.vehicles.map { it.type }.toSet(), size, secondary)
                    Spacer(Modifier/*.width(3.dp) */)
                    Box(Modifier.width(1.5*size).height(size).drawArrowBehind(ArrowDirection.Right, size.toPx()/2, formattable.textColor))
                }
                Location(toDisplay, formattable.textColor, fontSize)
            }
        }
        in 30.minutes..45.minutes -> {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 5.dp)
            ) {
                Row(
                    Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Location(fromDisplay, formattable.textColor, fontSize)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        RenderVehicles(event.vehicles.map { it.type }.toSet(), size, secondary)
                    }
                }
                Row(
                    Modifier.fillMaxWidth().weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(3.dp, Alignment.End),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(Modifier.width(1.5*size).height(size).drawArrowBehind(ArrowDirection.Right, size.toPx()/2, formattable.textColor))
                    Spacer(Modifier.width(3.dp))
                    Location(toDisplay, formattable.textColor, fontSize)
                }
            }
        }
        else -> {
            Column(
                Modifier.fillMaxSize().padding(horizontal = 5.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Location(fromDisplay, formattable.textColor, fontSize)
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                ) {
                    Box(
                        Modifier
                            .width(2*size)
                            .fillMaxHeight()
                            .drawArrowBehind(
                                ArrowDirection.Down,
                                size.toPx() * 1.5f,
                                formattable.textColor
                            )
                    )
                    Row(
                        Modifier
                            .align(Alignment.CenterStart)
                            .run{
                                if(segmentLength >= 2.hours)
                                    offset(x = 1.5 * size).background(formattable.bg, CircleShape).padding(horizontal = 2.dp)
                                else
                                    padding(start = size/2).background(formattable.bg, RoundedCornerShape(size/5))
                            }
                        ,
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        RenderVehicles(event.vehicles.map { it.type }.toSet(), size, secondary)
                    }
                }
                Location(toDisplay, formattable.textColor, fontSize)
            }
        }
    }
}

@Composable
private fun RenderVehicles(
    vehicles: Set<Vehicle>,
    size: Dp,
    color: Color
) {
    vehicles.forEach {
        Icon(
            painterResource(it.formattable().drawable),
            it.formattable().name,
            if(it == Vehicle.Bus) Modifier.width(2f*size).height(size) else Modifier.size(size),
            color
        )
    }
}

@Composable
private fun Location(text: String, color: Color, fontSize: TextUnit) {
    Text(text, color = color, fontSize = fontSize, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
}