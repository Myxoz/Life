package com.myxoz.life.calendar.feed.events.prerendered

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.myxoz.life.core.inDoubleHours
import com.myxoz.life.core.minus
import com.myxoz.life.storage.api.syncables.SyncedEvent
import java.time.Instant
import kotlin.time.Duration

internal class PrerenderedEvent(
    val event: SyncedEvent,
    val segments: List<Segment>,
    val nextToPeople: Set<Long>
) {
    data class Segment(
        val isFullWidth: Boolean,
        val isLeft: Boolean,
        val hasContent: Boolean,
        val segmentStart: Instant,
        val segmentEnd: Instant
    ) {
        // internal fun length() = (segmentEnd - segmentStart)
        internal fun getDurationInRange(rangeStart: Instant, rangeEnd: Instant): Duration =
            (minOf(rangeEnd, segmentEnd) - maxOf(rangeStart, segmentStart)).coerceAtLeast(Duration.ZERO)
        internal fun getTopPadding(oneHour: Dp, startOfDay: Instant) =
            (segmentStart - startOfDay).coerceAtLeast(Duration.ZERO).inDoubleHours * oneHour + 1.dp
        internal fun getHeightDp(oneHour: Dp, startOfDay: Instant, endOfDay: Instant) =
            (getDurationInRange(startOfDay, endOfDay).inDoubleHours * oneHour - 1.dp).coerceAtLeast(0.dp)
    }
}