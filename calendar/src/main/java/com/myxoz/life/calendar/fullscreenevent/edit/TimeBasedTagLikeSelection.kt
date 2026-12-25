package com.myxoz.life.calendar.fullscreenevent.edit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.visualtransformation.TimeBasedVisualTransformation.formatDurationToTimedTagLikeDisplayable
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontColor
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.lifeui.theme.TypoStyleOld
import com.myxoz.life.lifeui.visualtransformation.TimeBasedVisualTransformation
import com.myxoz.life.presentation.calendar.asFormattable
import com.myxoz.life.storage.events.additionals.TagLike
import com.myxoz.life.storage.events.additionals.TimedTagLikeContainer
import kotlin.time.Duration


@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun <T: TagLike> TimeBasedTagLikeSelection(allSelectables: List<T>, defSelection: List<TimedTagLikeContainer<T>>, setSelectionTo: (List<TimedTagLikeContainer<T>>) -> Unit){
    val iconHeight = FontSize.MEDIUM.size.toDp()
    val selectedTagLike = remember { defSelection.toMutableStateList() }
    val textMeasurer = rememberTextMeasurer()
    var itemWasAdded by remember { mutableStateOf(false) }
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        selectedTagLike.forEach { item ->
            key(item.type){
                val focusRequester = remember {
                    FocusRequester()
                }
                Row(
                    Modifier
                        .background(Theme.primaryContainer, CircleShape)
                        .clip(CircleShape)
                        .rippleClick{
                            selectedTagLike.removeIf { it.type == item.type}
                            setSelectionTo(selectedTagLike)
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                    ,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ){
                    var text by remember { mutableStateOf(item.duration.formatDurationToTimedTagLikeDisplayable()) }
                    var layoutComplete by remember { mutableStateOf(false) }
                    LaunchedEffect(Unit) {
                        if(itemWasAdded) focusRequester.requestFocus()
                    }
                    Icon(
                        painterResource(item.type.asFormattable().drawable),
                        null,
                        Modifier.height(iconHeight),
                        tint = Theme.onPrimaryContainer
                    )
                    val textWidth = with(LocalDensity.current){
                        textMeasurer.measure(
                            TimeBasedVisualTransformation.toTransformed(text),
                            style = TypoStyleOld(FontColor.PRIMARY, FontSize.MEDIUM),
                        ).size.width.toDp()
                    }
                    val focusManager = LocalFocusManager.current
                    BasicTextField(
                        if(layoutComplete) text else "LD",
                        {
                            text = it
                            val index = selectedTagLike.indexOf(item)
                            if(index==-1) return@BasicTextField
                            selectedTagLike[index] =
                                TimedTagLikeContainer(
                                    item.type,
                                    TimeBasedVisualTransformation.displayMinutesToDuration(it)
                                )
                            setSelectionTo(selectedTagLike)
                        },
                        textStyle = TypoStyle(Theme.onPrimaryContainer, FontSize.MEDIUM),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done,
                        ),
                        keyboardActions = KeyboardActions{
                            focusManager.clearFocus(true)
                        },
                        modifier = Modifier
                            .height(iconHeight)
                            .focusRequester(focusRequester)
                            .offset(y = if(layoutComplete) iconHeight/8 else 0.dp)
                            .width(if(textWidth < 1.dp) 1.dp else textWidth),
                        cursorBrush = SolidColor(Theme.onPrimaryContainer),
                        visualTransformation = TimeBasedVisualTransformation,
                        onTextLayout = { layoutComplete = true }
                    )
                }
            }
        }
        allSelectables.filter { selectable -> selectedTagLike.none{it.type==selectable} }.forEach { item ->
            key(item){
                Row(
                    Modifier
                        .background(Theme.secondaryContainer, CircleShape)
                        .clip(CircleShape)
                        .rippleClick{
                            selectedTagLike.add(
                                TimedTagLikeContainer(
                                    item,
                                    Duration.ZERO
                                )
                            )
                            setSelectionTo(selectedTagLike)
                            itemWasAdded=true
                        }
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                    ,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ){
                    Icon(
                        painterResource(item.asFormattable().drawable),
                        null,
                        Modifier.height(iconHeight),
                        tint = Theme.onSecondaryContainer
                    )
                }
            }
        }
    }
}
