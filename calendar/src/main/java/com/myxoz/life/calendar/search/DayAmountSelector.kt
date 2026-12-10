package com.myxoz.life.calendar.search

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.combinedRippleClick

@Composable
internal fun DayAmountSelector(
    dayAmountWrapper: DayAmountWrapper,
    rowHeight: Dp
) {
    val setWidth by dayAmountWrapper.dayAmount.collectAsState()
    val width by animateFloatAsState(setWidth.toFloat())
    val realSize = rowHeight - 8.dp
    Column(
        Modifier
            .size(realSize)
            .combinedRippleClick(dayAmountWrapper::next, onClick = dayAmountWrapper::previous)
    ) {
        repeat(4) { outerRow ->
            val weight by animateFloatAsState(if(width > outerRow * 4) 1000f else 1f)
            Row(
                Modifier
                    .weight(weight)
                    .padding(vertical = 1.dp)
            ) {
                val elementsInRow = if(width >= 4*outerRow.plus(1)) 4f else if(width >= outerRow*4) width % 4 else 1f
                if(elementsInRow != 0f) {
                    repeat(4){
                        val widthPerElem = realSize/elementsInRow
                        Box(Modifier
                            .fillMaxHeight()
                            .width(widthPerElem)
                            .padding(horizontal = 1.dp)
                            .background(Theme.primary, CircleShape)
                        )
                    }
                }
            }
        }
    }
}
