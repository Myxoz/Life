package com.myxoz.life.lifeui.reusedcompose

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import com.myxoz.life.lifeui.R

@Composable
fun LifeProgressIndicator(modifier: Modifier, color: Color){
    Box(
        modifier
            .aspectRatio(1f)
    ) {
        val infiniteAnimation = rememberInfiniteTransition()
        val rotation by infiniteAnimation.animateFloat(
            0f,
            360f,
            infiniteRepeatable(
                tween(2000, easing = LinearEasing))
        )
        Icon(
            painterResource(R.drawable.life_icon_outer_trimmed),
            "Loading",
            Modifier
                .fillMaxSize()
                .rotate(rotation)
            ,
            color
        )
        Icon(
            painterResource(R.drawable.life_icon_center_trimmed),
            null,
            Modifier
                .fillMaxSize()
            ,
            color
        )
    }
}

