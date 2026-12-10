package com.myxoz.life.lifeui.bars

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myxoz.life.core.filteredWith
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.Chip
import com.myxoz.life.lifeui.reusedcompose.ImeActionClicked
import com.myxoz.life.lifeui.reusedcompose.InputField
import com.myxoz.life.lifeui.reusedcompose.RowChip
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.LocationFormatting
import com.myxoz.life.storage.api.syncables.LocationSyncable
import kotlinx.coroutines.launch

@Composable
fun LocationBar(
    locationProvider: LocationProvider,
    defaultLocation: Long,
    setLocation: (Long)->Unit
){
    var selectedLocation by remember { mutableLongStateOf(defaultLocation) }
    val nav = LocalNavigation.current
    val allLocations by locationProvider.allLocationsFlow.collectAsState(listOf())
    val decodedLocation: LocationSyncable? by remember {
        derivedStateOf {
            allLocations.find { it.id == selectedLocation }
        }
    }
    var search: String? by remember {
        mutableStateOf(null)
    }
    val leftItems by remember {
        derivedStateOf {
            val locs = allLocations.filter {
                it.id != selectedLocation
            }
            val search = search
            if(search != null)
                locs.filteredWith(search, { LocationFormatting.formatAddress(it, false) }){ it.name }
            else
                locs
        }
    }
    val coroutineScope = rememberCoroutineScope()
    val setLocationTo = { it: Long ->
        selectedLocation = it
        setLocation(it)
    }
    val editLocation = { it: LocationSyncable ->
        coroutineScope.launch {
            nav.navigate(NavPath.Menu.Map(it.id))
        }
    }
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Row(
            Modifier
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            if (decodedLocation != null) {
                Chip(
                    {
                        setLocationTo(0L)
                    }, {
                        editLocation(decodedLocation ?: return@Chip)
                    },
                    color = Theme.primaryContainer
                ) {
                    Text(
                        decodedLocation?.name ?: "NULL",
                        style = TypoStyle(Theme.onPrimaryContainer, FontSize.SMALL)
                    )
                }
            } else {
                Chip(
                    {
                        nav.navigate(NavPath.Menu.Map())
                    },
                    color = Theme.secondaryContainer
                ) {
                    Text(
                        "Neu",
                        style = TypoStyle(Theme.onSecondaryContainer, FontSize.SMALL)
                    )
                }
            }
            Box(
                Modifier
                    .padding(horizontal = 10.dp)
                    .background(Theme.outlineVariant, CircleShape)
                    .padding(horizontal = 1.dp)
                    .height(20.dp)
            )
            Row(
                Modifier
                    .horizontalScroll(rememberScrollState())
                    .weight(1f)
                ,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                leftItems.forEachIndexed { i, location ->
                    RowChip ({
                        setLocationTo(location.id)
                    }, {
                        editLocation(location)
                    },
                        isFirst = i == 0,
                        isLast = i == leftItems.size - 1
                    ) {
                        Text(
                            location.name,
                            style = TypoStyle(Theme.onSecondaryContainer, FontSize.SMALL)
                        )
                    }
                }
            }
        }
        InputField(null, decodedLocation?.name ?: "Standort", onImeAction = {
            return@InputField if(search!=null) {
                leftItems.getOrNull(0)?.apply { setLocationTo(this.id) }
                ImeActionClicked(true, clearField = true)
            } else {
                ImeActionClicked(true, clearField = false)
            }
        }) {
            search = it.ifEmpty { null }
        }
    }
}
