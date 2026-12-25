package com.myxoz.life.calendar.fullscreenevent.edit

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.EaseIn
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.reusedcompose.toPx
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.presentation.events.FormattableEvent


@Composable
internal fun CalendarChip(
    type: FormattableEvent,
    isSelected: Boolean,
    setBasicEvent: ()->Unit
) {
    val animationDuration = 500
    val dotSize = 10.dp
    val fontColor by animateColorAsState(if(isSelected) type.textColor else Theme.onTertiaryContainer, tween(animationDuration, easing = LinearEasing))
    val progress by animateFloatAsState(if(isSelected) 1f else 0f, tween(animationDuration, easing = EaseIn))
    val fontSize = FontSize.LARGE.size.toDp()
    val offsetX = (10.dp+dotSize).toPx()
    val offsetY = (10.dp+(fontSize+4.dp-dotSize)/2).toPx()
    val defaultSize = dotSize.toPx()
    Row(
        Modifier
            .padding(vertical = 5.dp)
            .clip(RoundedCornerShape((50 * (progress/2 + .5f)).toInt()))
            .background(Theme.tertiaryContainer, RoundedCornerShape(25))
            .drawBehind{
                val maxWidth = size.width
                drawCircle(
                    type.bg,
                    (maxWidth*progress)+defaultSize/2,
                    Offset(offsetX, offsetY)
                )
            }
            .rippleClick{
                setBasicEvent()
            }
            .padding(10.dp, 5.dp)
            .height(fontSize+4.dp)
            .padding(start = dotSize*2, end = dotSize)
        ,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            type.displayName,
            color = fontColor,
            fontSize = FontSize.LARGE.size,
            modifier = Modifier.offset(x = -progress*dotSize/2)
        )
    }
}
