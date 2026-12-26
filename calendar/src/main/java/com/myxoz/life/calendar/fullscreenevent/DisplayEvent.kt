package com.myxoz.life.calendar.fullscreenevent

import android.icu.util.Calendar
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifecore.GMaps
import com.myxoz.life.lifecore.HVV
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.bars.TimedTagLikeBar
import com.myxoz.life.lifeui.components.Chip
import com.myxoz.life.lifeui.modifiers.ArrowDirection
import com.myxoz.life.lifeui.modifiers.drawArrowBehind
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.reusedcompose.toPx
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.R
import com.myxoz.life.presentation.calendar.EventTagFormatting.Companion.formattable
import com.myxoz.life.storage.api.syncables.SyncedEvent
import com.myxoz.life.storage.events.DetailsEvent
import com.myxoz.life.storage.events.DigSocEvent
import com.myxoz.life.storage.events.PeopleEvent
import com.myxoz.life.storage.events.SocialEvent
import com.myxoz.life.storage.events.TagEvent
import com.myxoz.life.storage.events.TimewasteEvent
import com.myxoz.life.storage.events.TitleEvent
import com.myxoz.life.storage.events.TravelEvent

@Composable
internal fun DisplayEvent(fullEvent: SyncedEvent, displayEventAggregator: DisplayEventAggregator) {
    val context = LocalContext.current
    val nav = LocalNavigation.current
    Column(
        Modifier
            .verticalScroll(rememberScrollState())
        ,
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Spacer(Modifier.height(20.dp))
        val rawEvent = fullEvent.raw
        if (rawEvent is TitleEvent) {
            Text(
                rawEvent.title.takeIf { it.isNotBlank() } ?: "Kein Titel",
                Modifier
                    .fillMaxWidth(),
                style =
                    if (rawEvent.title.isNotBlank())
                        TypoStyle(Theme.primary, FontSize.XXLARGE, FontFamily.Display)
                    else
                        TypoStyle(Theme.secondary, FontSize.XXLARGE).copy(fontStyle = FontStyle.Italic)
            )
        }
        if (rawEvent is DetailsEvent && rawEvent.details != null) {
            Text(
                rawEvent.details ?: "",
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp),
                style = TypoStyle(Theme.secondary, FontSize.MEDIUM)
            )
        }
        Spacer(Modifier.height(10.dp))
        if (rawEvent is TagEvent) {
            val tagsHeight = FontSize.SMALL.size.toDp() + 2.dp
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rawEvent.eventTags.forEach {
                    Row(
                        Modifier
                            .padding(vertical = 5.dp)
                            .background(Theme.secondaryContainer, CircleShape)
                            .clip(CircleShape)
                            .rippleClick{
                                displayEventAggregator.searchWith {
                                    this.putTags(this.selectedTags + it)
                                }
                                nav.navigate(NavPath.Home)
                            }
                            .padding(horizontal = 10.dp, vertical = 5.dp)
                        ,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painterResource(it.formattable().drawable),
                            it.formattable().displayName,
                            modifier = Modifier.height(tagsHeight),
                            tint = Theme.onSecondaryContainer
                        )
                        Text(
                            it.formattable().displayName,
                            color = Theme.onSecondaryContainer,
                            fontSize = FontSize.MEDIUM.size
                        )
                    }
                }
            }
        }
        if(rawEvent is DigSocEvent) {
            TimedTagLikeBar(rawEvent.digSocEntries) {
                displayEventAggregator.searchWith {
                    this.putDigSocPlatforms(setOf(it))
                }
                nav.navigate(NavPath.Home)
            }
        }
        if(rawEvent is TimewasteEvent) {
            TimedTagLikeBar(rawEvent.timewastePlatforms) {
                displayEventAggregator.searchWith {
                    putTimewastePlatforms(setOf(it))
                }
                nav.navigate(NavPath.Home)
            }
        }
        if (rawEvent is PeopleEvent) {
            val allPeople by displayEventAggregator.allPeopleFlow.collectAsState(listOf())
            val displayedPeople by remember{
                derivedStateOf {
                    allPeople.filter { it.id in rawEvent.people }
                }
            }
            Spacer(Modifier.height(10.dp))
            Text("Mit:", style = TypoStyle(Theme.onSecondaryContainer, FontSize.LARGE))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                displayedPeople.forEach {
                    Chip(
                        {
                            nav.navigate(NavPath.Menu.Contacts.SpecificPerson.FullScreen(it.id))
                        }, {
                            displayEventAggregator.searchWith {
                                selectedPeople = setOf(it.id)
                            }
                            nav.navigate(NavPath.Home)
                        }
                    ) {
                        Text(
                            it.name,
                            style = TypoStyle(Theme.onSecondaryContainer, FontSize.MEDIUM)
                        )
                    }
                }
                if(rawEvent is SocialEvent && rawEvent.more)
                    Chip(null, null, color = Color.Transparent) {
                        Text("+ Weitere", style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
                    }
            }
        }
        if (rawEvent is TravelEvent) {
            val allLocations by displayEventAggregator.allLocationsFlow.collectAsState()
            val from by remember {
                derivedStateOf {
                    allLocations?.find { it.id == rawEvent.from }
                }
            }
            val to by remember {
                derivedStateOf {
                    allLocations?.find { it.id == rawEvent.to }
                }
            }
            val size = FontSize.MEDIUM.size.toDp()
            Column(
                Modifier
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                RenderLocation(from, true, rawEvent.eventTime)
                Row(
                    Modifier
                        .height(IntrinsicSize.Min)
                        .fillMaxWidth()
                    ,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Column(
                        verticalArrangement = Arrangement.SpaceEvenly,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            Modifier
                                .padding(vertical = 2.dp)
                                .clip(CircleShape)
                                .background(Theme.primaryContainer).rippleClick {
                                    GMaps.openRouteInGoogleMaps(context, from, to)
                                }.padding(5.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.gmaps),
                                "Maps",
                                Modifier.size(size)
                                ,
                                Theme.onPrimaryContainer
                            )
                        }
                        val calendar = remember { Calendar.getInstance() }
                        Box(
                            Modifier
                                .padding(vertical = 2.dp)
                                .clip(CircleShape)
                                .background(Theme.primaryContainer).rippleClick {
                                    HVV.openHVV(context, from, to, rawEvent.eventTime, true)
                                }.padding(5.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.hvv),
                                "HVV",
                                Modifier.size(size)
                                ,
                                Theme.onPrimaryContainer
                            )
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .drawArrowBehind(ArrowDirection.Down, 10.dp.toPx(), Theme.primary)
                        ,
                    )
                    Spacer(Modifier.width(5.dp))
                    TimedTagLikeBar(rawEvent.vehicles)
                }
                RenderLocation(to, false, rawEvent.eventTime)
            }
        }
    }
}