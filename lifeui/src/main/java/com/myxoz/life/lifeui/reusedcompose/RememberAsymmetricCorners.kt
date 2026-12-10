package com.myxoz.life.lifeui.reusedcompose

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
fun rememberAsymmetricalVerticalCornerRadius(isFirst: Boolean, isLast: Boolean, scaling: Int = 24, reverse: Boolean = false) = remember(isFirst, isLast) { RoundedCornerShape(
    if((!reverse && isFirst) || (reverse && isLast)) scaling else scaling/2,
    if((!reverse && isFirst) || (reverse && isLast)) scaling else scaling/2,
    if((reverse && isFirst) || (!reverse && isLast)) scaling else scaling/2,
    if((reverse && isFirst) || (!reverse && isLast)) scaling else scaling/2,
) }

@Composable
fun rememberAsymmetricalHorrizontalCornerRadius(isFirst: Boolean, isLast: Boolean, scaling: Int = 24, reverse: Boolean = false) = remember(isFirst, isLast) { RoundedCornerShape(
    if((!reverse && isFirst) || (reverse && isLast)) scaling else scaling/2,
    if((reverse && isFirst) || (!reverse && isLast)) scaling else scaling/2,
    if((reverse && isFirst) || (!reverse && isLast)) scaling else scaling/2,
    if((!reverse && isFirst) || (reverse && isLast)) scaling else scaling/2,
) }
