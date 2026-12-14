package com.myxoz.life.alarm.composables

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myxoz.life.core.minus
import com.myxoz.life.lifeui.bars.LocationProvider
import com.myxoz.life.lifeui.diagrams.chartBasedDurationAnimation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.lifeui.time.updatingMinute
import com.myxoz.life.presentation.time.formatDayTime
import com.myxoz.life.presentation.time.formatDuration
import com.myxoz.life.storage.api.syncables.SyncedEvent
import java.time.ZoneId
import kotlin.time.Duration

@Composable
internal fun NextEventInformation(
    nextEvent: SyncedEvent,
    locationsProvider: LocationProvider
) {
    Column(
        Modifier
            .fillMaxWidth()
        ,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(15.dp)
    ) {
        val zone = remember { ZoneId.systemDefault() }
        val currentTime by updatingMinute()
        Spacer(Modifier)
        Text("Nächstes Event:", style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
        RenderEventPreview(nextEvent, locationsProvider)
        Text("Um ${nextEvent.raw.eventTime.start.formatDayTime(zone)} in", style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
        val animatedTime = remember { Animatable(Duration.ZERO, DurationTwoWayConverter) }
        LaunchedEffect(currentTime, nextEvent.raw.eventTime.start) {
            animatedTime.animateTo(nextEvent.raw.eventTime.start - currentTime, chartBasedDurationAnimation)
        }
        Text(animatedTime.value.formatDuration(false), style = TypoStyle(Theme.primary, FontSize.XXLARGE, FontFamily.Display))
    }
}
