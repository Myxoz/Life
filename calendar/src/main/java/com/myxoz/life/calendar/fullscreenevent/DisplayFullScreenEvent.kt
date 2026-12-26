package com.myxoz.life.calendar.fullscreenevent

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myxoz.life.calendar.R
import com.myxoz.life.calendar.fullscreenevent.repeatingevent.RepeatingEventAggregator
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.events.FormattableEvent.Companion.formattable
import com.myxoz.life.presentation.time.formatDateTime
import com.myxoz.life.storage.api.syncables.SyncedEvent
import kotlinx.coroutines.launch
import java.time.ZoneId

@Composable
internal fun DisplayFullScreenEvent(
    displayEventAggregator: DisplayEventAggregator,
    repeatingEventAggregator: RepeatingEventAggregator,
    event: SyncedEvent
) {
    Column(
        Modifier
            .fillMaxSize()
        ,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        DisplayEvent(event, displayEventAggregator)
        val coroutineScope = rememberCoroutineScope()
        val nav = LocalNavigation.current
        Column(
            Modifier.fillMaxWidth()
        ) {
            Row(
                Modifier
                    .height(IntrinsicSize.Min)
                    .fillMaxWidth()
                ,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End)
            ) {
                Row(
                    Modifier
                        .clip(CircleShape)
                        .rippleClick {
                            coroutineScope.launch {
                                displayEventAggregator.duplicateEvent(event)
                                nav.navigate(NavPath.Home)
                            }
                        }
                        .background(Theme.surfaceContainerHighest)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .height(IntrinsicSize.Min)
                    ,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        painterResource(R.drawable.duplicate),
                        "Copy",
                        Modifier
                            .aspectRatio(1f)
                            .size(FontSize.SMALLM.size.times(1.5f).toDp())
                        ,
                        Theme.primary
                    )
                    Text(
                        "Duplizieren",
                        style = TypoStyle(
                            Theme.secondary,
                            FontSize.SMALL
                        )
                    )
                }
                val associatedWith by repeatingEventAggregator.associatedWith.collectAsState(null)
                Row(
                    Modifier
                        .clip(CircleShape)
                        .rippleClick {
                            coroutineScope.launch {
                                repeatingEventAggregator.showRepeatPopup.value = true
                            }
                        }
                        .background(Theme.surfaceContainerHighest)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .height(IntrinsicSize.Min)
                    ,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        painterResource(R.drawable.repeat),
                        "Repeat",
                        Modifier
                            .aspectRatio(1f)
                            .size(FontSize.SMALLM.size.times(1.5f).toDp())
                        ,
                        Theme.primary
                    )
                    Text(
                        if(associatedWith?.value != null) "Bearbeiten" else "Wiederholen",
                        style = TypoStyle(
                            Theme.secondary,
                            FontSize.SMALL
                        )
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            val zone = remember { ZoneId.systemDefault() }
            Text(
                "Erstellt " + event.created.formatDateTime(zone) +
                        if (event.edited != null) " · Bearbeitet ${event.edited?.formatDateTime(zone)}" else "",
                Modifier
                    .fillMaxWidth(),
                style = TypoStyle(Theme.secondary, FontSize.SMALLM)
            )
            Spacer(Modifier.height(10.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(event.raw.formattable().bg, RoundedCornerShape(25))
                    .clip(RoundedCornerShape(25))
                    .rippleClick {
                        displayEventAggregator.searchWith {
                            selectedEventTypes = setOf(event.raw.formattable())
                        }
                        nav.navigate(NavPath.Home)
                    }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    event.raw.formattable().displayName,
                    color = event.raw.formattable().textColor,
                    fontSize = FontSize.MEDIUM.size
                )
            }
        }
    }
}
