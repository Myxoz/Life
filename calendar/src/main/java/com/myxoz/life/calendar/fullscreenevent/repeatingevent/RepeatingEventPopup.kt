package com.myxoz.life.calendar.fullscreenevent.repeatingevent

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.myxoz.life.core.def
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rememberLastValidNonNull
import com.myxoz.life.lifeui.reusedcompose.rippleClick
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.storage.api.extensions.RepeatingEventsExtendable
import com.myxoz.life.storage.api.extensions.RepeatingEventsExtendable.RepeatType.Daily
import com.myxoz.life.storage.api.extensions.RepeatingEventsExtendable.RepeatType.Monthly
import com.myxoz.life.storage.api.extensions.RepeatingEventsExtendable.RepeatType.Weekly
import com.myxoz.life.storage.interfaces.utils.Cached
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

@Composable
internal fun BoxScope.RepeatingEventPopup(
    repeatingEventAggregator: RepeatingEventAggregator
) {
    val visible by repeatingEventAggregator.showRepeatPopup.collectAsState()
    val associated by repeatingEventAggregator.associatedWith.collectAsState(null)
    val associatedSyncedEvent by repeatingEventAggregator.associatedEventFlow.collectAsState(null)
    BackHandler(visible) {
        repeatingEventAggregator.showRepeatPopup.value = false
    }
    AnimatedVisibility(
        visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Theme.background.copy(.5f))
                .clickable(null, null) {
                    repeatingEventAggregator.showRepeatPopup.update { false }
                }
        )
    }
    AnimatedVisibility(
        visible,
        Modifier
            .align(Alignment.Center)
            .pointerInput(Unit) {}
        ,
        enter = fadeIn() + scaleIn(initialScale = .9f),
        exit = fadeOut() + scaleOut(targetScale = .9f)
    ) {
        val validAssociate = rememberLastValidNonNull(associated) ?: return@AnimatedVisibility // Not loaded
        var selectedType by remember(validAssociate) { mutableStateOf(validAssociate.value?.repeat) }
        Column(
            Modifier
                .shadow(10.dp, RoundedCornerShape(20.dp), false)
                .background(Theme.secondaryContainer, RoundedCornerShape(20.dp))
                .padding(20.dp)
                .width(IntrinsicSize.Max)
        ) {
            Text(
                "Wähle einen Wiederholungstyp",
                style = TypoStyle(
                    Theme.primary,
                    FontSize.LARGE
                )
            )
            @Composable
            fun Item(isSelected: Boolean, defValue: Int?, prefixLabel: String, suffixLabel: String, onSelect: (int: Int)-> RepeatingEventsExtendable.RepeatType){
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    var value by remember { mutableStateOf(defValue.def(1).toString()) }
                    RadioButton(isSelected, {
                        selectedType = onSelect(value.toIntOrNull()?:1)
                    },
                        colors = RadioButtonDefaults.colors().copy(Theme.primary, Theme.outlineVariant)
                    )
                    Text(prefixLabel, style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
                    val secondary = Theme.secondary
                    BasicTextField(
                        value,
                        {
                            value = it
                            selectedType = onSelect(value.toIntOrNull()?:1)
                        },
                        Modifier
                            .width(20.dp)
                            .drawWithContent {
                                drawContent()
                                drawLine(
                                    color = secondary,
                                    start = Offset(0f, size.height),
                                    end = Offset(size.width, size.height),
                                    strokeWidth = 1f,
                                )
                            },
                        textStyle = TypoStyle(Theme.primary, FontSize.MEDIUM),
                        cursorBrush = SolidColor(Theme.primary)
                    )
                    Text(suffixLabel, style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
                }
            }
            Item(selectedType is Monthly, (selectedType as? Monthly)?.dayOfMonth, "Jeden ", "ten den Monats") { Monthly(it) }
            Item(selectedType is Daily, (selectedType as? Daily)?.nDays, "Jede ", " Tage") { Daily(it) }
            Item(selectedType is Weekly, (selectedType as? Weekly)?.nWeeks, "Jede ", " Wochen") { Weekly(it) }
            Spacer(Modifier.height(20.dp))
            val coroutineScope = rememberCoroutineScope()
            Row(
                Modifier
                    .fillMaxWidth()
                ,
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                when(validAssociate) {
                    Cached.Null -> Spacer(Modifier)
                    is Cached.Value -> {
                        Box(
                            Modifier
                                .clip(CircleShape)
                                .background(Theme.primary)
                                .rippleClick {
                                    coroutineScope.launch {
                                        repeatingEventAggregator.deleteRepeatingEvent(validAssociate.content)
                                    }
                                    repeatingEventAggregator.showRepeatPopup.value = false
                                }
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text("Beenden", style = TypoStyle(Theme.background, FontSize.LARGE))
                        }
                    }
                }
                Box(
                    Modifier
                        .clip(CircleShape)
                        .background(Theme.primary)
                        .rippleClick {
                            coroutineScope.launch {
                                when(validAssociate) {
                                    Cached.Null ->
                                        repeatingEventAggregator.createRepeatingEvent(
                                            associatedSyncedEvent?: return@launch,
                                            selectedType ?: return@launch
                                        )
                                    is Cached.Value -> repeatingEventAggregator.updateRepeatingEvent(
                                        validAssociate.content,
                                        selectedType ?: return@launch
                                    )
                                }
                                repeatingEventAggregator.showRepeatPopup.value = false
                            }
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text("Erstellen", style = TypoStyle(Theme.background, FontSize.LARGE))
                }
            }
        }
    }
}

