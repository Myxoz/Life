package com.myxoz.life.lifeui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.modifiers.combinedRippleClick
import com.myxoz.life.lifeui.reusedcompose.rememberAsymmetricalHorrizontalCornerRadius

@Composable
fun RowChip(onClick: (()->Unit)?=null, onHold: (()->Unit)?=null, spacing: Dp = 0.dp, color: Color=Theme.secondaryContainer, isFirst: Boolean, isLast: Boolean, content: @Composable RowScope.()->Unit){
    Row(
        Modifier
            .clip(rememberAsymmetricalHorrizontalCornerRadius(isFirst, isLast, 50))
            .background(color)
            .combinedRippleClick({
                onHold?.invoke()
            }, onClick!=null || onHold!=null){
                onClick?.invoke()
            }
            .padding(horizontal = 10.dp, vertical = 5.dp)
        ,
        horizontalArrangement = Arrangement.spacedBy(spacing),
        verticalAlignment = Alignment.CenterVertically
    ) {
        content()
    }
}

