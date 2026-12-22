package com.myxoz.life.lifeui.components

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import kotlinx.coroutines.flow.MutableStateFlow

@Composable
fun ButtonGroup(list: List<String>, width: Dp, selectedItem: MutableStateFlow<Int>, onClick: (Int) -> Unit) {
    Box(
        Modifier
            .width(width)
            .background(Theme.secondaryContainer, CircleShape)
    ) {
        Row {
            list.forEachIndexed { i, v ->
                Box(
                    Modifier
                        .clip(CircleShape)
                        .rippleClick {
                            selectedItem.value = i
                            onClick(i)
                        }
                        .width(width / list.size)
                        .padding(vertical = 5.dp)
                ) {
                    Text(
                        v,
                        Modifier.fillMaxWidth(),
                        style = TypoStyle(Theme.secondary, FontSize.MEDIUM),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
        val selectedIndex by selectedItem.collectAsState()
        val offsetLeft by animateDpAsState(selectedIndex * width / list.size)
        Box(
            Modifier
                .offset(x = offsetLeft)
                .width(width / list.size)
                .border(1.dp, Theme.outline, CircleShape)
                .padding(5.dp)
        ) {
            Text(
                "",
                Modifier.fillMaxWidth(),
                style = TypoStyle(Theme.onSecondaryContainer, FontSize.MEDIUM),
                textAlign = TextAlign.Center
            )
        }
    }
}
