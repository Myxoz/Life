package com.myxoz.life.lifeui.reusedcompose

import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.times
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.presentation.R
import kotlin.math.abs

@Composable
fun LiffyFace(size: Dp){
    val animation = rememberInfiniteTransition()
    val vertical by animation.animateFloat(
        0f,
        1f,
        infiniteRepeatable(
            keyframes {
                val dur = 150
                val offset = 3000
                0f at 0+offset
                1f at dur+offset
                0f at 2*dur+offset
                (-1f) at 3*dur+offset
                0f at 4*dur+offset
                0f at 5000
                durationMillis = 5000
            }
        )
    )
    Icon(
        painterResource(R.drawable.liffy_face),
        "Liffy",
        Modifier
            .rotate(vertical*10)
            .offset(y=-abs(vertical)*.05 * size)
            .size(size)
        ,
        tint = Theme.secondary
    )
}
