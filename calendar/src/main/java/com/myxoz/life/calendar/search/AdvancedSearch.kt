package com.myxoz.life.calendar.search

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.myxoz.life.calendar.CalendarSuper
import com.myxoz.life.calendar.fullscreenevent.CalendarChip
import com.myxoz.life.calendar.fullscreenevent.TagsBar
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.bars.PersonBar
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.ActionBar
import com.myxoz.life.lifeui.reusedcompose.InputField
import com.myxoz.life.lifeui.reusedcompose.rememberLastValid
import com.myxoz.life.lifeui.reusedcompose.setMaxTabletWidth
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.R
import com.myxoz.life.presentation.events.FormattableEvent
import com.myxoz.life.storage.events.additionals.DigSocPlatform
import com.myxoz.life.storage.events.additionals.TimewastePlatform
import com.myxoz.life.storage.events.additionals.Vehicle

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AdvancedSearch(calendarSuper: CalendarSuper){
    val searchField = calendarSuper.search
    val innerPadding = windowPadding
    Column(
        Modifier
            .background(Theme.background)
            .fillMaxSize()
            .padding(innerPadding)
        ,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Column(
            Modifier
                .fillMaxHeight()
                .setMaxTabletWidth()
            ,
            verticalArrangement = Arrangement.spacedBy(15.dp, Alignment.Bottom),
        ) {
            val search = rememberLastValid(searchField.query) { it as? SearchField.SearchMode.Target } ?: return@Column
            val nav = LocalNavigation.current
            if(search.selectedEventTypes.isNotEmpty() && search.selectedEventTypes.all { it == FormattableEvent.DigSoc }){
                TagLikeSelection(DigSocPlatform.entries.toSet(), search.digsocPlatforms){
                    search.putDigSocPlatforms(it)
                }
            }
            if(search.selectedEventTypes.isNotEmpty() && search.selectedEventTypes.all { it == FormattableEvent.Timewaste }){
                TagLikeSelection(TimewastePlatform.entries.toSet(), search.timewastePlatform){
                    search.putTimewastePlatforms(it)
                }
            }
            if(search.selectedEventTypes.isNotEmpty() && search.selectedEventTypes.all { it in FormattableEvent.TagEvents }){
                TagsBar(search.selectedTags) {
                    search.putTags(it)
                }
            }
            if(search.selectedEventTypes.isNotEmpty() && search.selectedEventTypes.all { it in FormattableEvent.TitleEvents }){
                InputField(search.titleQuery, "Title") {
                    search.putTitleQuery(it)
                }
            }
            if(search.selectedEventTypes.isNotEmpty() && search.selectedEventTypes.all { it in FormattableEvent.DetailsEvents }){
                InputField(search.detailsQuery, "Details") {
                    search.putDetailsQuery(it)
                }
            }
            if(search.selectedEventTypes.isNotEmpty() && search.selectedEventTypes.all { it == FormattableEvent.Travel }){
                MultipleLoctionBar(
                    searchField,
                    search.locationFrom,
                    "Von"
                ) {
                    search.putLocationFrom(it)
                }
                TagLikeSelection(Vehicle.entries.toSet(), search.selectedVehicles){
                    search.putVehicles(it)
                }
                MultipleLoctionBar(
                    searchField,
                    search.locationTo,
                    "Nach"
                ) {
                    search.putLocationTo(it)
                }
            }
            CheckBoxRow(search.regexMode, "Regex-Modus") {search.regexMode = it}
            CheckBoxRow(search.ignoreCase, "Groß- und Kleinschreibung ignorieren") {search.ignoreCase = it}
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                for (type in FormattableEvent.entries) {
                    CalendarChip(type, search.selectedEventTypes.contains(type)) {
                        if (!search.selectedEventTypes.contains(type))
                            search.selectedEventTypes += type
                        else
                            search.selectedEventTypes -= type
                    }
                }
            }
            HorizontalDivider(Modifier.clip(CircleShape), color = Theme.outlineVariant)
            PersonBar(
                searchField,
                search.selectedPeople,
                false,
                false,
            ) { people, _ ->
                search.selectedPeople = people
            }
            HorizontalDivider(Modifier.clip(CircleShape), color = Theme.outlineVariant)
            ActionBar(
                {
                    searchField.reset()
                    nav.navigate(NavPath.Home)
                },
                {
                    Icon(painterResource(R.drawable.close), "Close", Modifier.fillMaxSize(), tint = OldColors.SECONDARYFONT)
                },
                OldColors.SELECTED,
                {
                    nav.navigate(NavPath.Home)
                },
            ) {
                Text(
                    "Suchen",
                    style = TypoStyle(
                        Theme.primary,
                        FontSize.LARGE
                    ).copy(fontWeight = FontWeight.W900)
                )
                Spacer(Modifier.width(8.dp))
                Icon(
                    painterResource(R.drawable.arrow_right),
                    "Continue",
                    tint = Theme.primary,
                    modifier = Modifier.height(20.dp)
                )
            }
        }
    }
}
@Composable
private fun CheckBoxRow(isEnabled: Boolean, title: String, onChange: (Boolean)->Unit){
    val textSize = FontSize.MEDIUM.size.toDp()
    Row(
        Modifier
            .fillMaxWidth()
        ,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(isEnabled, onChange, Modifier.size(textSize))
        Text(
            title,
            style = TypoStyle(Theme.secondary, FontSize.MEDIUM),
            modifier = Modifier
                .clickable(null, null){
                    onChange(!isEnabled)
                }
        )
    }
}
