package com.myxoz.life.streak

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import com.myxoz.life.presentation.R

@Composable
fun StreakFlameActive(blurRadius: Dp){
    Image(
        painterResource(R.drawable.streak_flame),
        "",
        Modifier
            .blur(
                blurRadius,
                BlurredEdgeTreatment.Unbounded
            )
            .fillMaxSize()
    )
    Image(
        painterResource(R.drawable.streak_flame),
        "",
        Modifier
            .fillMaxSize()
    )
}
