package com.myxoz.life.calendar.feed.events

import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.withFrameNanos
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.calendar.feed.events.prerendered.PrerenderedEvent.Segment
import com.myxoz.life.calendar.feed.instantevents.INSTANTEVENTSIZE
import com.myxoz.life.calendar.feed.instantevents.RenderInstantEventContent
import com.myxoz.life.calendar.feed.renderevents.RenderEventContentByType
import com.myxoz.life.core.inDoubleHours
import com.myxoz.life.core.minus
import com.myxoz.life.core.plus
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.fullscreenevent.FullScreenable
import com.myxoz.life.lifeui.modifiers.boxShadow
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.presentation.events.FormattableEvent.Companion.formattable
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlin.math.abs
import kotlin.time.Duration.Companion.hours

@Composable
internal fun BoxScope.RenderEditing(
    calendarSuper: CalendarSuper,
    startOfDay: Instant,
    endOfDay: Instant,
    oneHourDp: Dp,
) {
    val instantEventSize = INSTANTEVENTSIZE * oneHourDp
    val editedState by calendarSuper.state.collectAsState()
    val density = LocalDensity.current
    val oneHourPx = with(density) { oneHourDp.toPx() }
    when(val state = editedState) {
        is CalendarSuper.CalendarEventState.Editing.EditingEvent -> {
            RenderEventEditing(
                calendarSuper.eventHelper,
                state,
                calendarSuper,
                startOfDay,
                endOfDay,
                oneHourDp,
                oneHourPx,
            )
        }
        is CalendarSuper.CalendarEventState.Editing.EditingSyncable -> {
            RenderEditSyncable(
                calendarSuper,
                state,
                startOfDay,
                endOfDay,
                instantEventSize,
                oneHourDp,
                oneHourPx
            )
        }
        // We could also add else -> here, but this is compiler asserted
        is CalendarSuper.CalendarEventState.NotEditing -> {}
    }
}
// Claude, problem is that an Instant needs precission which just rounding to a float cannot provide
@Composable
fun animateInstantAsState(
    targetValue: Instant,
    stiffness: Float = Spring.StiffnessMedium,
): State<Instant> {
    val shown = remember { mutableStateOf(targetValue) }
    val target by rememberUpdatedState(targetValue)

    LaunchedEffect(Unit) {
        val spring = spring<Float>(stiffness = stiffness).vectorize(Float.VectorConverter)
        val zero = AnimationVector1D(0f)
        var velocity = zero

        while (true) {
            snapshotFlow { target }.first { it != shown.value }
            var lastFrame = withFrameNanos { it }

            while (shown.value != target) {
                val now = withFrameNanos { it }
                val dt = now - lastFrame
                lastFrame = now

                // seconds left to the target
                val x = AnimationVector1D(Duration.between(target, shown.value).toMillis() / 1000f)
                val newX = spring.getValueFromNanos(dt, x, zero, velocity)
                velocity = spring.getVelocityFromNanos(dt, x, zero, velocity)

                shown.value =
                    if (abs(newX.value) < 30f) { // closer than 30 s: done
                        velocity = zero
                        target
                    } else target.plusMillis((newX.value * 1000).toLong())
            }
        }
    }
    return shown
}

@Composable
private fun BoxScope.RenderEventEditing(
    eventHelper: EventHelper,
    editedEvent: CalendarSuper.CalendarEventState.Editing.EditingEvent,
    calendarSuper: CalendarSuper,
    startOfDay: Instant,
    endOfDay: Instant,
    oneHourDp: Dp,
    oneHourPx: Float,
) {
    val start by animateInstantAsState(editedEvent.raw.eventTime.start)
    val end by animateInstantAsState(editedEvent.raw.eventTime.end)
    val slowRaw = editedEvent.raw.copyWithTimeline(
        editedEvent.raw.eventTime.copy(start = start, end = end)
    )
    if(!slowRaw.eventTime.overlaps(startOfDay, endOfDay)) return
    val formattableEvent = slowRaw.formattable()
    val gradientBottom = remember(formattableEvent) {
        Brush.radialGradient(
            listOf(formattableEvent.bg, Color.Transparent),
            Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY), 100f
        )
    }
    val gradientTop = remember {
        Brush.radialGradient(
            listOf(formattableEvent.bg, Color.Transparent),
            Offset(0f, 0f), 100f
        )
    }
    val segment = remember(slowRaw.eventTime) {
        Segment(
            isFullWidth = true,
            isLeft = true,
            hasContent = true,
            segmentStart = slowRaw.eventTime.start,
            segmentEnd = slowRaw.eventTime.end,
        )
    }
    val nav = LocalNavigation.current
    val zone = ZoneId.systemDefault()

    suspend fun PointerInputScope.dragEvent(start: Boolean, end: Boolean) {
        var totalDrag = 0f
        var ev = editedEvent.raw.eventTime
        this.detectVerticalDragGestures(
            onDragStart = {
                ev = editedEvent.raw.eventTime; totalDrag = 0f
            }
        ) { _, it ->
            totalDrag += it
            val offsetInMs = (totalDrag / oneHourPx).toDouble().hours
            calendarSuper.updateEventStartEnd(
                newStart = if(start) ev.start + offsetInMs else null,
                newEnd = if(end) ev.end + offsetInMs else null,
            )
        }
    }

    val bottomDragger: @Composable BoxScope.() -> Unit = @Composable {
        Box(
            Modifier
                .fillMaxWidth(0.4f)
                .height(if(slowRaw.eventTime.end <= endOfDay) oneHourDp * 2 else 0.dp)
                .align(Alignment.BottomEnd)
                .background(
                    gradientBottom,
                    RoundedCornerShape(10.dp)
                )
                .pointerInput("end") {
                    dragEvent(false, end = true)
                },
            Alignment.Center
        ) {}
    }
    val topDragger: @Composable BoxScope.() -> Unit = @Composable {
        Box(
            Modifier
                .fillMaxWidth(0.4f)
                .height(if(slowRaw.eventTime.start >= startOfDay) oneHourDp * 2 else  0.dp)
                .align(Alignment.TopStart)
                .background(
                    gradientTop,
                    RoundedCornerShape(10.dp)
                )
                .pointerInput("start") {
                    dragEvent(true, end = false)
                },
            Alignment.Center
        ) {}
    }
    Box(
        Modifier
            .fillMaxWidth()
            .padding(top = segment.getTopPadding(oneHourDp, startOfDay))
            .clickable(null, null) {
                nav.navigate(NavPath.FullScreenSyncable(FullScreenable.InitialEditing()))
            }
            .pointerInput("move_newday") {
                dragEvent(true, end = true)
            }
            .height(segment.getHeightDp(oneHourDp, startOfDay, endOfDay))
            .border(
                2.dp,
                formattableEvent.bg,
                RoundedCornerShape(10.dp)
            )
            .boxShadow(
                alpha = .25f,
                blur = 10.dp,
                shape = RoundedCornerShape(10.dp)
            )
    ) {
        topDragger()
        bottomDragger()
        Box(
            Modifier
                .fillMaxSize()
                .alpha(.7f)
                .background(
                    getBackgroundBrush(
                        6 / 7f /* Just no */,
                        formattableEvent.bg,
                        slowRaw.eventTime.unspecifiedStart,
                        slowRaw.eventTime.unspecifiedLength
                    ),
                    RoundedCornerShape(10.dp)
                )
        ) {
            RenderEventContentByType(
                eventHelper,
                slowRaw,
                segment,
                oneHourDp,
                segment.getDurationInRange(startOfDay, endOfDay)
            )
        }
    }
    Box(
        Modifier
            .align(Alignment.TopCenter)
            .offset(
                y = -FontSize.LARGE.size.toDp() + segment.getTopPadding(
                    oneHourDp,
                    startOfDay
                ).run { if (this == 1.dp) (-2).dp else this })
            .clickable(null, null) {
                nav.navigate(NavPath.FullScreenSyncable(FullScreenable.InitialEditing()))
            }
            .pointerInput("top_bar") {
                dragEvent(true, end = false)
            }
    ) {
        val start = remember(slowRaw.eventTime.start) {
            slowRaw.eventTime.start.atZone(zone)
        }
        Text(
            "${if (start.hour <= 9) "0" else ""}${start.hour}:${if (start.minute <= 9) "0" else ""}${start.minute}",
            Modifier
                .background(
                    formattableEvent.bg,
                    RoundedCornerShape(50, 50, 0, 0)
                )
                .padding(horizontal = 5.dp, vertical = 2.dp),
            color = formattableEvent.textColor,
            textAlign = TextAlign.Right
        )
    }
    Box(
        Modifier
            .align(Alignment.TopCenter)
            .offset(
                y = segment.getTopPadding(oneHourDp, startOfDay) +
                        segment.getHeightDp(oneHourDp, startOfDay, endOfDay) - 1.dp
            )
            .clickable(null, null) {
                nav.navigate(NavPath.FullScreenSyncable(FullScreenable.InitialEditing()))
            }
            .pointerInput("bottom_bar") {
                dragEvent(false, end = true)
            }
    ) {
        val end = remember(slowRaw.eventTime.end) {
            slowRaw.eventTime.end.atZone(zone)
        }
        Text(
            "${if (end.hour <= 9) "0" else ""}${end.hour}:${if (end.minute <= 9) "0" else ""}${end.minute}",
            Modifier
                .background(
                    formattableEvent.bg,
                    RoundedCornerShape(0, 0, 50, 50)
                )
                .padding(horizontal = 5.dp, vertical = 2.dp),
            color = formattableEvent.textColor,
            textAlign = TextAlign.Left
        )
    }
}

@Composable
private fun RenderEditSyncable(
    calendarSuper: CalendarSuper,
    syncable: CalendarSuper.CalendarEventState.Editing.EditingSyncable,
    startOfDay: Instant,
    endOfDay: Instant,
    instantEventSize: Dp,
    oneHourDp: Dp,
    oneHourPx: Float
) {
    if (syncable.timestamp in startOfDay..endOfDay) {
        Box(
            Modifier
                .offset(y = (syncable.timestamp - startOfDay).inDoubleHours * oneHourDp - instantEventSize / 2)
                .height(instantEventSize)
                .fillMaxWidth()
                .pointerInput("start") {
                    var totalDrag = 0f
                    this.detectVerticalDragGestures(
                        onDragStart = {
                            totalDrag = 0f
                        }
                    ) { _, it ->
                        totalDrag += it
                        val offsetDuration = (totalDrag / oneHourPx).toDouble().hours
                        calendarSuper.updateStartTs(syncable.timestamp + offsetDuration)
                    }
                },
            contentAlignment = Alignment.CenterEnd
        ) {
            RenderInstantEventContent(
                oneHourDp,
                syncable.icon,
                syncable.subText,
                true
            ) { }
        }
    }
}

private fun getBackgroundBrush(alpha: Float = 1f, bg: Color, uss: Boolean, usl: Boolean) =
    if(!uss && !usl)
        SolidColor(bg.copy(alpha))
    else
        Brush.verticalGradient(
            listOf(
                if(uss) Color.Transparent else bg.copy(alpha),
                bg.copy(alpha),
                if(usl) Color.Transparent else bg.copy(alpha)
            )
        )