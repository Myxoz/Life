package com.myxoz.life.dayoverview.overview.blocks

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.myxoz.life.core.def
import com.myxoz.life.lifeui.diagrams.chartBasedAnimation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle

@Composable
internal fun FeelingsBlockItem(name: String, value: Int?, color: Color, fromLeft: Boolean){
    val anim = remember { Animatable(0f) }
    val displayedValue = if(value != null) anim.value else null
    LaunchedEffect(value) {
        anim.animateTo(value?.toFloat() ?: 0f, chartBasedAnimation)
    }
    Box (
        Modifier
            .fillMaxWidth()
            .background(Theme.surfaceContainer, CircleShape)
            .height(70.dp)
            .clip(CircleShape)
    ) {
        Box(
            Modifier
                .fillMaxWidth(displayedValue.def(0f)/100)
                .background(color, CircleShape)
                .fillMaxHeight()
                .align(
                    if(fromLeft) Alignment.CenterStart else Alignment.CenterEnd
                )
        )
        Row(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 35.dp)
            ,
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if(fromLeft) {
                Text(name, style = TypoStyle(Theme.onPrimaryContainer, FontSize.LARGE))
                Text(displayedValue?.toInt()?.toString()?:"--", style = TypoStyle(Theme.onPrimaryContainer, FontSize.DISPLAY, FontFamily.Display).copy(fontWeight = FontWeight.Bold))
            } else {
                Text(displayedValue?.toInt()?.toString()?:"--", style = TypoStyle(Theme.onPrimaryContainer, FontSize.DISPLAY, FontFamily.Display).copy(fontWeight = FontWeight.Bold))
                Text(name, style = TypoStyle(Theme.onPrimaryContainer, FontSize.LARGE))
            }
        }
    }
}
