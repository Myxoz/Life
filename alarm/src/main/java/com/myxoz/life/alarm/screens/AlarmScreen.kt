package com.myxoz.life.alarm.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.myxoz.life.alarm.AlarmApplicationState
import com.myxoz.life.alarm.composables.AlarmItem
import com.myxoz.life.alarm.composables.NextEventInformation
import com.myxoz.life.alarm.composables.RenderClockVisual
import com.myxoz.life.core.minus
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.settings.Feature
import com.myxoz.life.lifecore.settings.LocalSettings
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.lifeui.time.updatingMinute
import com.myxoz.life.lifeui.visualtransformation.TimeBasedVisualTransformation
import com.myxoz.life.lifeui.visualtransformation.TimeBasedVisualTransformation.formatDurationToTimedTagLikeDisplayable
import com.myxoz.life.presentation.R
import com.myxoz.life.presentation.time.formatDayTime
import com.myxoz.life.presentation.time.formatDuration
import com.myxoz.life.storage.interfaces.utils.Cached
import java.time.ZoneId

@Composable
fun AlarmScreen(alarmApplicationState: AlarmApplicationState) {
    LaunchedEffect(Unit) {
        alarmApplicationState.refresh()
    }
    Column(
        Modifier
            .fillMaxSize()
            .background(Theme.background)
            .padding(windowPadding)
        ,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val nav = LocalNavigation.current
        val rawNextEvent by alarmApplicationState.nextEvent.collectAsState()
        val nextEvent = rawNextEvent
        if(nextEvent == null) {
            Text("Kein nächstes Event", style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
            return@Column
        }
        NextEventInformation(nextEvent, alarmApplicationState)
        Spacer(Modifier.weight(1f))
        RenderClockVisual(alarmApplicationState, nextEvent.raw.eventTime.start)
        Spacer(Modifier.weight(1f))
        Column(
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val nextAlarmTs by alarmApplicationState.nextScheduled.collectAsState()
            val minuteFlow by updatingMinute()
            val zone = remember { ZoneId.systemDefault() }
            val nextAlarmDisplayText = nextAlarmTs.value?.let {nextAlarm ->
                "Nächster Alarm in ${(nextAlarm - minuteFlow).formatDuration()} um ${nextAlarm.formatDayTime(zone)}"
            } ?: ""
            Text(nextAlarmDisplayText, style = TypoStyle(Theme.secondary, FontSize.SMALLM))
            AlarmItem("Alarmton") {
                val alarmSound by alarmApplicationState.alarmSound.collectAsState()
                Row(
                    Modifier
                        .background(Theme.secondaryContainer, CircleShape)
                        .clip(CircleShape)
                        .rippleClick{
                            nav.navigate(NavPath.Menu.Alarm.SoundSettings)
                        }
                        .padding(horizontal = 15.dp, vertical = 10.dp)
                        .weight(1f, false)
                    ,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(alarmSound.value?.name ?: "Systemstandard", Modifier.weight(1f, false), style = TypoStyle(Theme.onSecondaryContainer, FontSize.SMALLM), overflow = TextOverflow.Ellipsis, maxLines = 1)
                    Icon(painterResource(R.drawable.settings), "Settings", Modifier.size(FontSize.SMALLM.size.toDp()), Theme.onSecondaryContainer)
                }
            }
            AlarmItem("Zeit zum Aufstehen") {
                val isEditable by remember {
                    derivedStateOf {
                        nextAlarmTs == Cached.Null
                    }
                }
                val timeToGetReadyMinutes by alarmApplicationState.timeToGetReady.collectAsState()
                val focusManager = LocalFocusManager.current
                val textMeasurer = rememberTextMeasurer()
                val text = timeToGetReadyMinutes.formatDurationToTimedTagLikeDisplayable()
                val textWidth = with(LocalDensity.current){
                    textMeasurer.measure(
                        TimeBasedVisualTransformation.toTransformed(text),
                        style = TypoStyle(Theme.onSecondary, FontSize.MEDIUM),
                    ).size.width.toDp()
                }
                BasicTextField(
                    text,
                    {
                        alarmApplicationState.timeToGetReady.value = TimeBasedVisualTransformation.displayMinutesToDuration(it.trimStart('0'))
                    },
                    enabled = isEditable,
                    textStyle = TypoStyle(Theme.onSecondary, FontSize.MEDIUM),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                    keyboardActions = KeyboardActions{
                        focusManager.clearFocus(true)
                    },
                    modifier = Modifier
                        .background(if(isEditable) Theme.primary else Theme.secondary, RoundedCornerShape(25))
                        .padding(horizontal = 15.dp, vertical = 10.dp)
                        .height(FontSize.MEDIUM.size.toDp())
                        .width(if(textWidth < 1.dp) 1.dp else textWidth),
                    cursorBrush = SolidColor(Theme.onSecondary),
                    visualTransformation = TimeBasedVisualTransformation,
                )
            }
            val settings = LocalSettings.current
            val hasAlarmsPermission by settings.has(Feature.LifeAlarmClock).collectAsState()
            val alarmIsSet = nextAlarmTs != Cached.Null
            val context = LocalContext.current
            Box(
                Modifier
                    .setMaxTabletWidth()
                    .padding(10.dp)
                    .background(if(!hasAlarmsPermission || !alarmIsSet) Theme.primary else Theme.secondary, CircleShape)
                    .clip(CircleShape)
                    .rippleClick{
                        if(!settings.hasAssured(Feature.LifeAlarmClock)) {
                            nav.navigate(NavPath.Menu.More.Settings.Permissions)
                        } else if(!alarmIsSet) {
                            alarmApplicationState.setAlarm(nextEvent.raw.eventTime.start, context)
                        } else {
                            alarmApplicationState.removeAlarm(context)
                        }
                    }
                    .padding(vertical = 20.dp)
                ,
                contentAlignment = Alignment.Center
            ) {
                val text = when {
                    !hasAlarmsPermission -> "Zu Wecker Berechtigung"
                    !alarmIsSet -> "Wecker stellen"
                    else -> "Alarm aufhalten"
                }
                Text(text, style = TypoStyle(Theme.onPrimary, FontSize.LARGE, FontFamily.Display))
            }
        }
    }
}