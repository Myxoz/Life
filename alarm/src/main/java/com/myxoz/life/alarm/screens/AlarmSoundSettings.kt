package com.myxoz.life.alarm.screens

import android.media.MediaPlayer
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonColors
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.myxoz.life.alarm.AlarmApplicationState
import com.myxoz.life.lifeui.modifiers.edgeToEdgeGradient
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.storage.stored.AlarmSound

@Composable
fun AlarmSoundSettings(alarmApplicationState: AlarmApplicationState){
    val context = LocalContext.current
    val allSounds = remember {
        alarmApplicationState.getAllAlarmSounds(context)
    }
    val selectedAlarm by alarmApplicationState.alarmSound.collectAsState()
    val mediaPlayer = remember { MediaPlayer().apply {
        isLooping = true
    } }
    fun previewSound(sound: AlarmSound){
        if(!alarmApplicationState.hasWarnedFullSound) {
            Toast.makeText(context, "Der Alarm spielt immer auf voller Lautstärke", Toast.LENGTH_LONG).show()
            alarmApplicationState.hasWarnedFullSound = true
        }
        mediaPlayer.apply {
            mediaPlayer.reset()
            mediaPlayer.setDataSource(context, sound.uri)
            mediaPlayer.prepare()
            mediaPlayer.start()
        }
    }
    DisposableEffect(Unit) {
        onDispose { mediaPlayer.release() }
    }
    Column(
        Modifier
            .fillMaxSize()
            .background(Theme.background)
    ) {
        LazyColumn(
            Modifier
                .weight(1f)
                .fillMaxSize()
                .edgeToEdgeGradient(Theme.background, windowPadding)
            ,
            horizontalAlignment = Alignment.CenterHorizontally,
            contentPadding = windowPadding,
        ) {
            items(allSounds, {it.uri}){
                Row(
                    Modifier
                        .setMaxTabletWidth()
                        .rippleClick{
                            alarmApplicationState.setAlarmSound(it)
                            previewSound(it)
                        }
                    ,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        it.name,
                        Modifier
                            .weight(1f)
                        ,
                        style = TypoStyle(Theme.primary, FontSize.MEDIUM)
                    )
                    RadioButton(
                        selectedAlarm == it,
                        {
                            alarmApplicationState.setAlarmSound(it)
                            previewSound(it)
                        },
                        colors = RadioButtonColors(
                            Theme.primary,
                            Theme.outline,
                            Theme.primary,
                            Theme.outline,
                        )
                    )
                }
            }
        }
    }
}