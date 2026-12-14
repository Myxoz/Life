package com.myxoz.life.alarm.alarming

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.myxoz.life.alarm.composables.NextEventInformation
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle

@Composable
fun AlarmingScreen(alarmingViewModel: AlarmingViewModel){
    Column(
        Modifier
            .fillMaxSize()
            .background(Theme.primary)
            .padding(windowPadding)
        ,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.weight(1f))
        Text("Guten Morgen!", style = TypoStyle(Theme.onPrimary, FontSize.XLARGE, FontFamily.Display))
        Spacer(Modifier.weight(1f))
        val nextRawEvent by alarmingViewModel.nextEvent.collectAsState()
        val nextEvent = nextRawEvent
        if(nextEvent != null) {
            Box(
                Modifier
                    .setMaxTabletWidth()
                    .background(Theme.primaryContainer, RoundedCornerShape(30.dp))
                    .padding(20.dp)
                ,
            )  {
                NextEventInformation(nextEvent, alarmingViewModel)
            }
        }
        Spacer(Modifier.weight(3f))
        Box(
            Modifier
                .setMaxTabletWidth()
                .background(Theme.primaryContainer, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .rippleClick(run = alarmingViewModel.dismiss)
                .padding(vertical = 30.dp)
            ,
            contentAlignment = Alignment.Center
        ) {
            Text("Alarm beenden", style = TypoStyle(Theme.onPrimaryContainer, FontSize.LARGE))
        }
        Spacer(Modifier.weight(.5f))
        Box(
            Modifier
                .setMaxTabletWidth()
                .background(Theme.primaryContainer, RoundedCornerShape(30.dp))
                .clip(RoundedCornerShape(30.dp))
                .rippleClick(run = alarmingViewModel.snooze)
                .padding(vertical = 60.dp)
            ,
            contentAlignment = Alignment.Center
        ) {
            Text("5m Snooze", style = TypoStyle(Color.White, FontSize.XXLARGE, FontFamily.Display))
        }
        Spacer(Modifier.weight(.5f))
    }
}
