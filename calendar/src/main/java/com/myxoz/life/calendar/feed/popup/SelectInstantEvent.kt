package com.myxoz.life.calendar.feed.popup

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myxoz.life.calendar.feed.CalendarFeedApplicationState
import com.myxoz.life.lifeui.components.UnmodalBottomSheet
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rememberLastValidNonNull
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.calendar.InstantEventFormatting.Companion.formattable
import com.myxoz.life.presentation.time.formatDayTime
import java.time.ZoneId


@Composable
internal fun InstantEventSelectionPopup(calendarFeedApplicationState: CalendarFeedApplicationState) {
    val instantEvents by calendarFeedApplicationState.showInstantEventSelection.collectAsState()
    val nav = LocalNavigation.current
    UnmodalBottomSheet(
        !instantEvents.isNullOrEmpty(),
        {calendarFeedApplicationState.showInstantEventSelection.value = null},
    ) {
        val lastValid = rememberLastValidNonNull(instantEvents) ?: return@UnmodalBottomSheet
        Column {
            lastValid.forEach {
                val formattable = it.formattable()
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                        .rippleClick { it.openInstantEvent(calendarFeedApplicationState.instantEventOpener, nav) }
                        .padding(10.dp)
                    ,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        painterResource(formattable.icon),
                        formattable.subText,
                        Modifier
                            .background(Theme.primary, CircleShape)
                            .padding(5.dp)
                    )
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val zone = remember { ZoneId.systemDefault() }
                        Text(formattable.subText, style = TypoStyle(Theme.primary, FontSize.LARGE))
                        Text(formattable.timestamp.formatDayTime(zone), style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
                    }
                }
            }
        }
    }
}