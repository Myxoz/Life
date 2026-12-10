package com.myxoz.life.lifeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.modifiers.rippleClick

@Composable
fun ActionBar(
    smallActionClick: (()->Unit)?,
    smallContent: (@Composable ()->Unit)?,
    color: Color,
    onLargeClick: ()->Unit,
    largeContent: @Composable ()->Unit
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        val gradientEnd by animateColorAsState(color, tween(2000, easing = LinearEasing))
        if(smallContent!=null){
            Box(
                Modifier
                    .size(75.dp)
                    .background(Theme.surfaceContainerHigh, RoundedCornerShape(25))
                    .clip(RoundedCornerShape(25))
                    .rippleClick {
                        smallActionClick?.invoke()
                    }
                    .padding(22.5.dp)
                ,
                contentAlignment = Alignment.Center
            ) {
                smallContent()
            }
        }
        Box(
            Modifier
                .padding(bottom = 10.dp)
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Theme.surfaceContainerHigh, gradientEnd),
                        startX = 250f
                    ),
                    RoundedCornerShape(25)
                )
                .clip(RoundedCornerShape(25))
                .rippleClick{
                    onLargeClick()
                }
                .height(75.dp)
            ,
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically
            ){
                largeContent()
            }
        }
    }
}
