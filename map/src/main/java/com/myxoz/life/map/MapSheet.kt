package com.myxoz.life.map

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.components.EditToTickAndDiscard
import com.myxoz.life.lifeui.components.ListEditingField
import com.myxoz.life.lifeui.components.ListEntry
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.map.components.ShowSelectScreen
import com.myxoz.life.map.components.ThreeStateBottomSheetState
import com.myxoz.life.map.components.ThreeStateBottomSheetState.Companion.ThreeStateBottomSheet
import kotlinx.coroutines.launch

@Composable
internal fun MapSheet(mapApplicationState: MapApplicationState, innerPadding: PaddingValues) {
    val sheetState = mapApplicationState.sheetState
    val minSheetHeight = FontSize.XLARGE.size.toDp() + 30.dp * 2
    ThreeStateBottomSheet(
        sheetState,
        minSheetHeight,
        Theme.surfaceContainer,
        innerPadding
    ) {
        val sheetState = mapApplicationState.sheetState
        val currentStackItem by mapApplicationState.state.collectAsState()
        BackHandler(currentStackItem !is MapDisplayState.SearchPage) {
            mapApplicationState.popStack()
        }
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
            ,
        ) {
            val iconSize = FontSize.XLARGE.size.toDp()
            val context = LocalContext.current
            val coroutineScope = rememberCoroutineScope()
            if(currentStackItem !is MapDisplayState.SearchPage) {
                val isNotCollapsed = mapApplicationState.sheetState.state != ThreeStateBottomSheetState.SheetValue.Collapsed
                LaunchedEffect(currentStackItem is MapDisplayState.PinNotResolved && isNotCollapsed) {
                    val stackItem = currentStackItem as? MapDisplayState.PinNotResolved
                    if(isNotCollapsed && stackItem != null) {
                        val reversedLocation = MapBoxAPI.reverseGeocode(context, stackItem.lat, stackItem.longitude) ?: return@LaunchedEffect
                        mapApplicationState.updateLastStackItem(reversedLocation)
                    }
                }
                Spacer(Modifier.height(20.dp))
                val displayed = currentStackItem as? MapLocation ?: return@Column
                val asEditing = displayed as? MapDisplayState.EditingLocation
                val locationDisplayable = displayed as? LocationDisplayable
                val isEditing = asEditing != null
                Row(
                    Modifier
                        .fillMaxWidth()
                    ,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val focusManager = LocalFocusManager.current
                    BasicTextField(
                        displayed.displayName,
                        {
                            asEditing?.displayName = it
                        },
                        Modifier
                            .padding(vertical = 5.dp)
                            .weight(1f)
                        ,
                        cursorBrush = SolidColor(Theme.primary),
                        enabled = isEditing,
                        textStyle = TypoStyle(Theme.primary, FontSize.XLARGE, FontFamily.Display),
                        keyboardOptions = KeyboardOptions(
                            capitalization = KeyboardCapitalization.Sentences,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions{
                            focusManager.clearFocus()
                        },
                        maxLines = 1,
                    )
                    EditToTickAndDiscard(
                        isEditing,
                        iconSize,
                        10.dp,
                        {
                            coroutineScope.launch {
                                val error = mapApplicationState.saveEdited(asEditing ?: return@launch)
                                if(error != null) Toast.makeText(context, error, Toast.LENGTH_SHORT).show()
                            }
                        },
                        {
                            mapApplicationState.popStack()
                        },
                        when(displayed) {
                            is MapDisplayState.DisplayedLifeLocation -> false
                            is MapDisplayState.EditingLocation -> displayed.basedOn == null
                            is MapDisplayState.ResolvedLocation, is MapDisplayState.PinNotResolved -> true
                        }.let {
                            if(it) com.myxoz.life.presentation.R.drawable.add else com.myxoz.life.presentation.R.drawable.edit
                        }
                    ) {
                        mapApplicationState.pushToStack((displayed as? Editable)?.toEditing() ?: return@EditToTickAndDiscard)
                    }
                }
                Text(
                    displayed.subTitle,
                    Modifier
                        .offset(y = 20.dp * (1 - sheetState.partialToCollapsed))
                        .alpha(if (isEditing) 0f else sheetState.partialToCollapsed),
                    style = TypoStyle(Theme.secondary, FontSize.MEDIUMM),
                )
                Spacer(Modifier.height(20.dp))
                Row(
                    Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier.weight(1f),
                    ) {
                        BackHandler(asEditing?.selectingCoordsOnMap == true) {
                            asEditing?.selectingCoordsOnMap = false
                        }
                        ListEntry(
                            "Koordinaten",
                            painterResource(com.myxoz.life.presentation.R.drawable.location)
                        ) {
                            ListEditingField(
                                isEditing,
                                locationDisplayable?.toCoords() ?: "",
                                locationDisplayable?.toDMS(),
                                asEditing?.coordsField ?: "",
                                "Koordinaten"
                            ) {
                                asEditing?.setCoords(it)
                            }
                        }
                    }
                    if(isEditing)
                        Box(
                            Modifier
                                .size(iconSize + 10.dp)
                                .background(
                                    if (asEditing.selectingCoordsOnMap) Theme.primaryContainer else Color.Transparent,
                                    CircleShape
                                )
                                .clip(CircleShape)
                                .rippleClick {
                                    asEditing.selectingCoordsOnMap = !asEditing.selectingCoordsOnMap
                                }
                                .padding(10.dp)
                        ) {
                            Icon(
                                painterResource(R.drawable.pick),
                                "Pick",
                                Modifier.fillMaxSize(),
                                if(asEditing.selectingCoordsOnMap) Theme.onPrimaryContainer else Theme.primary
                            )
                        }
                }
                AnimatedVisibility(
                    isEditing || displayed is MapDisplayState.DisplayedLifeLocation
                ) {
                    ListEntry(
                        "Radius in Metern",
                        painterResource(R.drawable.radius)
                    ) {
                        ListEditingField(
                            isEditing,
                            locationDisplayable?.radiusM?.toString() ?: "",
                            null,
                            asEditing?.radiusMField ?: "",
                            "Radius",
                            KeyboardType.Number
                        ) { text ->
                            asEditing?.setRadius(text)
                        }
                    }
                }
                ListEntry(
                    "Hausnummer",
                    painterResource(com.myxoz.life.presentation.R.drawable.house)
                ) {
                    ListEditingField(
                        isEditing,
                        locationDisplayable?.number ?: "",
                        null,
                        asEditing?.numberField ?: "",
                        "Nummer"
                    ) { text ->
                        asEditing?.numberField = text
                    }
                }
                ListEntry(
                    "Straße",
                    painterResource(R.drawable.road)
                ) {
                    ListEditingField(
                        isEditing,
                        locationDisplayable?.street ?: "",
                        null,
                        asEditing?.streetField ?: "",
                        "Straße"
                    ) { text ->
                        asEditing?.streetField = text
                    }
                }
                ListEntry(
                    "Ort, Land",
                    painterResource(R.drawable.globe)
                ) {
                    ListEditingField(
                        isEditing,
                        locationDisplayable?.let{ "${if(it.city != null) it.city+", " else ""}${it.country}" } ?: "",
                        null,
                        asEditing?.cityCountryInput ?: "",
                        "Ort, Land"
                    ) { text ->
                        asEditing?.cityCountryInput = text
                    }
                }
                AnimatedVisibility(
                    isEditing || (displayed is MapDisplayState.DisplayedLifeLocation && displayed.ssid != null)
                ) {
                    ListEntry(
                        "SSID",
                        painterResource(R.drawable.wifi)
                    ) {
                        ListEditingField(
                            isEditing,
                            (displayed as? MapDisplayState.DisplayedLifeLocation)?.ssid ?: "",
                            null,
                            asEditing?.ssid,
                            "WLAN-Name"
                        ) { text ->
                            asEditing?.ssid = text
                        }
                    }
                }
            } else { // No location selected: Searchox
                ShowSelectScreen(
                    mapApplicationState,
                    currentStackItem as? MapDisplayState.SearchPage ?: return@Column
                )
            }
        }
    }
}