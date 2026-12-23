package com.myxoz.life.map.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.myxoz.life.core.filteredWith
import com.myxoz.life.core.nullIfEmpty
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.map.LocationDisplayable
import com.myxoz.life.map.MapApplicationState
import com.myxoz.life.map.MapDisplayState
import com.myxoz.life.presentation.R
import kotlinx.coroutines.launch


@Composable
internal fun ShowSelectScreen(mapApplicationState: MapApplicationState, startScreen: MapDisplayState.SearchPage) {
    val allLocations by mapApplicationState.allLocations.collectAsState()
    val showAll by remember { mutableStateOf(false) }
    val lifeSearchResults by remember(allLocations) {
        derivedStateOf {
            val all = allLocations.filteredWith(
                startScreen.inputQuery.nullIfEmpty() ?: return@derivedStateOf listOf(),
                {
                    it.toAddress()
                }
            ) {
                it.displayName
            }
            if(showAll) all else all.take(5)
        }
    }
    val coroutineScope = rememberCoroutineScope()
    SearchField(mapApplicationState, startScreen) {
        if (lifeSearchResults.isNotEmpty()) {
            mapApplicationState.animateSelectLocation(lifeSearchResults.getOrNull(0) ?: return@SearchField)
        } else {
            coroutineScope.launch {
                startScreen.onlineSearchResults =
                    mapApplicationState.loadSearchResults(startScreen.inputQuery)
            }
        }
    }
    Row(
        Modifier
            .fillMaxWidth()
            .offset(y = (1 - mapApplicationState.sheetState.partialToCollapsed) * 10.dp)
        ,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            "Life Search",
            style = TypoStyle(Theme.secondary, FontSize.MEDIUMM)
        )
        val nav = LocalNavigation.current
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(
                "Alle",
                Modifier
                    .rippleClick{

                    }
                ,
                style = TypoStyle(Theme.secondary, FontSize.MEDIUMM)
            )
            Icon(
                painterResource(R.drawable.arrow_right),
                "All",
                Modifier.size(FontSize.MEDIUMM.size.toDp()),
                OldColors.TERTIARYFONT
            )
        }
    }
    Spacer(Modifier.height(10.dp))
    val onClick: (LocationDisplayable) -> Unit = { coroutineScope.launch {
        mapApplicationState.animateSelectLocation(it)
    } }
    SearchResults(lifeSearchResults, onClick) {}
    Spacer(Modifier.height(20.dp))
    Row(
        Modifier
            .fillMaxWidth()
        ,
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            "Mapbox Search",
            style = TypoStyle(Theme.secondary, FontSize.MEDIUMM)
        )
    }
    Spacer(Modifier.height(10.dp))
    SearchResults(startScreen.onlineSearchResults, onClick)  {
        coroutineScope.launch {
            startScreen.onlineSearchResults = mapApplicationState.loadSearchResults(startScreen.inputQuery)
        }
    }
}