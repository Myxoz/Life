package com.myxoz.life.lifeui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.Theme
import kotlin.math.roundToInt

object ToggleButton {
    val ICONSIZE = 30.dp
    val BUTTONPADDING = 10.dp
    val ICONBUTTONSIZE = BUTTONPADDING * 2 + ICONSIZE
    const val NONSELECTEDROUNDINGPERCENTAGE = 30
    @Composable
    fun WithIcon(active: Boolean, icon: Painter, onClick: (Boolean) -> Unit){
        WithContent(active, onClick) {
            Icon(
                icon,
                null,
                Modifier
                    .size(ICONSIZE)
                ,
                tint = Theme.onPrimaryContainer
            )
        }
    }
    @Composable
    fun WithContent(active: Boolean, toggle: (Boolean) -> Unit, content: @Composable ()->Unit){
        val progress by animateFloatAsState(if(active) 1f else 0f) // , tween(easing = LinearEasing)
        val colors by animateColorAsState(if(active) Theme.primaryContainer else Theme.surfaceContainerHighest)
        Box(
            Modifier
                .clip(RoundedCornerShape((progress * (50 - NONSELECTEDROUNDINGPERCENTAGE) + NONSELECTEDROUNDINGPERCENTAGE).roundToInt()))
                .background(colors)
                .rippleClick{ toggle(!active) }
                .padding(BUTTONPADDING)
        ) {
            content()
        }
    }
}
