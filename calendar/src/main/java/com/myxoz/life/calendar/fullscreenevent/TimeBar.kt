package com.myxoz.life.calendar.fullscreenevent

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myxoz.life.core.minus
import com.myxoz.life.core.toLocalDate
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rippleClick
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.R
import com.myxoz.life.presentation.time.formatDayTime
import com.myxoz.life.presentation.time.formatDuration
import com.myxoz.life.presentation.time.formatToDate
import com.myxoz.life.storage.events.additionals.EventTime
import java.time.ZoneId

@Composable
internal fun TimeBar(
    eventTime: EventTime,
    progress: Float = 0f,
    color: Color,
    updateUSSUSL: (Boolean?, Boolean?) -> Unit
){
    val nav = LocalNavigation.current
    val verticalOffset = FontSize.SMALLM.size.toDp()
    Box(
        Modifier
            .padding(bottom = verticalOffset - 4.dp /* 2*2 */ - 2.dp + 4.dp /* Visual padding */)
    ) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(vertical = 15.dp)
                .border(3.dp, Theme.outlineVariant, RoundedCornerShape(15.dp))
                .padding(vertical = 3.dp)
                .clip(RoundedCornerShape(25))
            ,
        ){
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(15.dp, 10.dp)
                ,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                val uss = eventTime.unspecifiedStart
                val usl = eventTime.unspecifiedLength
                val zone = remember { ZoneId.systemDefault() }
                val startTime = remember(eventTime.start) {
                    eventTime.start.formatDayTime(zone)
                }
                val endTime = remember(eventTime.end) {
                    eventTime.end.formatDayTime(zone)
                }
                val startDate = remember(eventTime.start) {
                    eventTime.start.toLocalDate(zone).formatToDate()
                }
                val endDate = remember(eventTime.end) {
                    eventTime.end.toLocalDate(zone).formatToDate()
                }
                Row {
                    Text(startTime, style = TypoStyle(Theme.primary, FontSize.LARGE, FontFamily.Display), modifier = Modifier.clickable(null, null) {
                        updateUSSUSL(!uss, null)
                    })
                    Text("~", color = if(!uss) Color.Transparent else Theme.primary, fontSize = FontSize.LARGE.size, fontFamily = FontFamily.Display.family)
                }
                Text(startDate, style = TypoStyle(Theme.secondary, FontSize.MEDIUMM), modifier = Modifier.clip(CircleShape).rippleClick{
                    nav.openCalendarAt(eventTime.start.toLocalDate(zone))
                }.padding(2.dp))
                Icon(painterResource(R.drawable.drop_down), "Till", Modifier.rotate(-90f), tint = Theme.tertiary)
                Text(endDate, style = TypoStyle(Theme.secondary, FontSize.MEDIUMM), modifier = Modifier.clip(CircleShape).rippleClick{
                    nav.openCalendarAt(eventTime.end.toLocalDate(zone))
                }.padding(2.dp))
                Row {
                    Text("~", color = if(!usl) Color.Transparent else Theme.primary, fontSize = FontSize.LARGE.size, fontFamily = FontFamily.Display.family)
                    Text(endTime, style = TypoStyle(Theme.primary, FontSize.LARGE, FontFamily.Display), modifier = Modifier.clickable(null, null) {
                        updateUSSUSL(!usl, null)
                    })
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(Theme.tertiaryContainer, CircleShape)
                    .height(6.dp)
            ){
                Box(
                    Modifier
                        .align(Alignment.CenterStart)
                        .background(
                            if(!eventTime.unspecifiedLength)
                                SolidColor(color)
                            else
                                Brush.horizontalGradient(listOf(color, color.copy(alpha = 0.7f), color.copy(alpha = 0.0f)))
                            , CircleShape)
                        .fillMaxHeight()
                        .fillMaxWidth(progress)
                )
            }
        }
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(y = verticalOffset - 4.dp /* 2*2 */ - 2.dp, x = (-15).dp)
                .background(Theme.outlineVariant, shape = RoundedCornerShape(0.dp, 0.dp, 10.dp, 10.dp))
        ) {
            Text(
                (eventTime.end - eventTime.start).formatDuration(),
                Modifier
                    .padding(horizontal = 8.dp, vertical = 2.dp)
                ,
                style = TypoStyle(Theme.secondary, FontSize.MEDIUM, FontFamily.Display)
            )
        }
    }
}
