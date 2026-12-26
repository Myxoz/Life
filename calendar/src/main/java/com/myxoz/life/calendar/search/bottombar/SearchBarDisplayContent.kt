package com.myxoz.life.calendar.search.bottombar

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.myxoz.life.calendar.search.SearchField
import com.myxoz.life.core.nullIfEmpty
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.R
import com.myxoz.life.presentation.calendar.asFormattable
import com.myxoz.life.storage.events.additionals.TagLike

@Composable
internal fun RowScope.SearchBarDisplayContent(rowHeight: Dp, search: SearchField) {
    val focusManager = LocalFocusManager.current
    var hasFocus by remember { mutableStateOf(false) }
    BackHandler(hasFocus) {
        focusManager.clearFocus()
    }
    val query = search.query
    val iconSize = FontSize.LARGE.size.toDp()
    val nav = LocalNavigation.current
    if(query is SearchField.SearchMode.Target) {
        val allPeople by search.allPeople.collectAsState(listOf())
        val allPeopleMap = remember(allPeople) {
            // I'm still impressed this works
            // allPeople.groupBy { it.id }.mapValues { it.value.first() }
            // Yeah and it also sucked
            allPeople.associateBy { it.id }
        }
        val allLocations by search.allLocations.collectAsState(listOf())
        val allLocationsMap = remember(allLocations) {
            allLocations.groupBy { it.id }.mapValues { it.value.first() }
        }
        Row(
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(50, 20, 20, 50))
                .background(Theme.secondaryContainer, RoundedCornerShape(50, 20, 20, 50))
                .rippleClick { nav.navigate(NavPath.AdvancedSearch) }
                .padding(horizontal = 5.dp)
                .height(rowHeight)
            ,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .weight(1f)
                ,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                val eventTypes = query.selectedEventTypes
                if(eventTypes.isNotEmpty()) {
                    Box(Modifier
                        .background(Theme.secondary, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        .width((eventTypes.size + 1) * iconSize / 2)
                    ) {
                        eventTypes.forEachIndexed { i, type ->
                            Box(
                                Modifier
                                    .offset(x = iconSize / 2 * i)
                                    .background(type.bg, CircleShape)
                                    .size(iconSize)
                            )
                        }
                    }
                }

                for (like in arrayOf<Set<TagLike>>(query.selectedTags, query.selectedVehicles, query.timewastePlatform, query.digsocPlatforms)) {
                    if(like.isEmpty()) continue
                    Row(Modifier
                        .background(Theme.secondary, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        ,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        for (tag in like) {
                            Icon(
                                painterResource(tag.asFormattable().drawable),
                                "Taglike",
                                Modifier.size(iconSize),
                                Theme.onSecondary
                            )
                        }
                    }
                }

                val people = query.selectedPeople
                val locationsFrom = query.locationFrom
                val locationsTo = query.locationTo
                for (string in arrayOf(
                    if (people.isNotEmpty()) "Mit: " + people.mapNotNull { allPeopleMap[it] }.joinToString(", ") { it.name } else null,
                    if (locationsFrom.isNotEmpty()) "Abfahrt: " + locationsFrom.mapNotNull { allLocationsMap[it] }.joinToString(", ") { it.name } else null,
                    if (locationsTo.isNotEmpty()) "Ankunft: " + locationsTo.mapNotNull { allLocationsMap[it] }.joinToString(", ") { it.name } else null,
                )) {
                    if(string==null) continue
                    Box(Modifier
                        .background(Theme.secondary, CircleShape)
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                        ,
                        contentAlignment = Alignment.Center
                    ) {
                        Text(string, style = TypoStyle(Theme.onSecondary, FontSize.MEDIUM))
                    }
                }
            }
            Icon(
                painterResource(R.drawable.close),
                "End",
                Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .rippleClick {
                        focusManager.clearFocus()
                        search.reset()
                    }
                ,
                Theme.primary,
            )
        }
    } else {
        val inputedValue = (query as? SearchField.SearchMode.Text)?.query?.nullIfEmpty()
        BasicTextField(
            inputedValue ?: "",
            {
                search.setText(it)
            },
            Modifier
                .weight(1f)
                .onFocusChanged {
                    hasFocus = it.hasFocus || it.isFocused || it.isCaptured
                },
//            placeholder = @Composable{
//                Text("Filtern / Finden", style = TypoStyle(FontColor.SECONDARY, FontSize.LARGE))
//            },
//            colors = TextFieldDefaults.colors(
//                unfocusedContainerColor = Color.Transparent,
//                focusedContainerColor = Color.Transparent,
//                focusedIndicatorColor = Color.Transparent,
//                unfocusedIndicatorColor = Color.Transparent
//            ),
            decorationBox = @Composable { innerTextField ->
                Box(Modifier
                    .background(Theme.secondaryContainer, RoundedCornerShape(50, 20, 20, 50))
                    .fillMaxWidth()
                    .padding(start = 15.dp, end = 5.dp)
                    .height(rowHeight),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (hasFocus || inputedValue != null) {
                        Row(
                            Modifier
                                .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                Modifier
                                    .weight(1f)
                            ) {
                                innerTextField()
                            }
                            Icon(
                                painterResource(R.drawable.close),
                                "End",
                                Modifier
                                    .size(20.dp)
                                    .clip(CircleShape)
                                    .rippleClick {
                                        focusManager.clearFocus()
                                        search.reset()
                                    },
                                Theme.primary
                            )
                        }
                    } else {
                        Text(
                            "Suchen / Finden",
                            Modifier.align(Alignment.Center),
                            style = TypoStyle(Theme.secondary, FontSize.LARGE),
                        )
                    }
                }
            },
            singleLine = true,
            cursorBrush = SolidColor(Theme.primary),
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Search
            ),
            keyboardActions = KeyboardActions(onSearch = {
                focusManager.clearFocus()
            }),
            textStyle = TypoStyle(Theme.secondary, FontSize.LARGE)
        )
    }
}