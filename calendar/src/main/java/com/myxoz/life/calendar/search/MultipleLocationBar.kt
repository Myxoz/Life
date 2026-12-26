package com.myxoz.life.calendar.search

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myxoz.life.core.filteredWith
import com.myxoz.life.core.nullIfEmpty
import com.myxoz.life.lifeui.bars.LocationProvider
import com.myxoz.life.lifeui.components.Chip
import com.myxoz.life.lifeui.components.ImeActionClicked
import com.myxoz.life.lifeui.components.InputField
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontColor
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyleOld
import com.myxoz.life.presentation.LocationFormatting
import com.myxoz.life.presentation.calendar.asFormattable
import com.myxoz.life.storage.events.additionals.TagLike

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun MultipleLoctionBar(
    locationProvider: LocationProvider,
    defaultSelectedLocations: Set<Long>,
    placeholder: String,
    updateLocations: (Set<Long>)->Unit
){
    val selectedLocations = remember { defaultSelectedLocations.toMutableStateList() }
    val allLocations by locationProvider.allLocationsFlow.collectAsState()
    var search: String? by remember {
        mutableStateOf(null)
    }
    val leftItems by remember {
        derivedStateOf {
            val locations = allLocations?.filter {
                it.id !in selectedLocations
            } ?: listOf()
            val search = search
            if(search != null)
                locations.filteredWith(search, { LocationFormatting.formatAddress(it, true) }){ it.name }
            else
                locations
        }
    }
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        FlowRow(
            Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            selectedLocations.forEach { person ->
                val decPerson = allLocations?.firstOrNull { it.id == person }
                Chip({
                    selectedLocations.remove(person)
                    updateLocations(selectedLocations.toSet())
                }) {
                    Text(
                        decPerson?.name?:"NULL",
                        style = TypoStyleOld(FontColor.PRIMARY, FontSize.SMALL)
                    )
                }
            }
        }
        Row(
            Modifier
                .horizontalScroll(rememberScrollState())
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(5.dp),
        ) {
            leftItems.forEach { person ->
                Chip({
                    selectedLocations.add(person.id)
                    updateLocations(selectedLocations.toSet())
                }) {
                    Text(
                        person.name,
                        style = TypoStyleOld(FontColor.SECONDARY, FontSize.SMALL)
                    )
                }
            }
        }
        InputField(
            null,
            placeholder,
            onImeAction = {
                return@InputField if (search != null) {
                    leftItems.getOrNull(0)?.apply { selectedLocations.add(this.id); updateLocations(selectedLocations.toSet()) }
                    ImeActionClicked(
                        false,
                        clearField = true
                    )
                } else {
                    ImeActionClicked(
                        true,
                        clearField = false
                    )
                }
            }) {
            search = it.nullIfEmpty()
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <T: TagLike> TagLikeSelection(allTags: Set<T>, defaultSelectedTags: Set<T>, updateTags: (Set<T>)->Unit){
    val selectedTags = remember { defaultSelectedTags.toMutableStateList() }
    val height = FontSize.MEDIUM.size.toDp()
    val notSelectedTags by remember {
        derivedStateOf {
            allTags.filter { it !in selectedTags }
        }
    }
    FlowRow(
        Modifier
            .fillMaxWidth()
        ,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        (selectedTags.map{it to true} + notSelectedTags.map{it to false}).forEach {
            Box(
                Modifier
                    .background(Theme.secondaryContainer, CircleShape)
                    .clip(CircleShape)
                    .rippleClick{
                        if(it.second) {
                            selectedTags.remove(it.first)
                            updateTags(selectedTags.toSet())
                        } else {
                            selectedTags.add(it.first)
                            updateTags(selectedTags.toSet())
                        }
                    }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
            ){
                Icon(
                    painterResource(it.first.asFormattable().drawable),
                    "Icon",
                    Modifier
                        .size(height),
                    if(it.second) Theme.primary else Theme.secondary.copy(.5f)
                )
            }
        }
    }
}