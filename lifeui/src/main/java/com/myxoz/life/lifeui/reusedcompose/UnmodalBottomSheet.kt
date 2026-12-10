package com.myxoz.life.lifeui.reusedcompose

import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.providers.Theme

@Composable
fun UnmodalBottomSheet(isVisible: Boolean, close: ()->Unit, content: @Composable ()->Unit) {
    AnimatedVisibility(
        isVisible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .background(Color.Black.copy(0.4f))
                .clickable(null, null) {
                    close()
                }
        )
    }
    AnimatedVisibility(
        isVisible,
        enter = slideInVertically{it},
        exit = slideOutVertically{it},
    ) {
        var progress by remember { mutableFloatStateOf(0f) }
        PredictiveBackHandler {
            it.collect { col ->
                progress = col.progress
            }
            close()
        }
        Box(
            Modifier
                .fillMaxSize()
                .graphicsLayer {
                    transformOrigin = TransformOrigin(.5f, 1f)
                    scaleX = (1 - progress * .15f)
                    scaleY = (1 - progress * .15f)
                }
        ) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(Theme.surfaceContainer, RoundedCornerShape(20.dp, 20.dp))
                    .pointerInput(Unit) {} // Block underlying scroll
                    .padding(15.dp)
                    .align(Alignment.BottomCenter)
                ,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .pointerInput(Unit){
                            close()
                        }
                        .padding(vertical = 10.dp)
                    ,
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        Modifier.width(30.dp).height(4.dp).background(Theme.outline, CircleShape)
                    )
                }
                content()
            }
        }
    }
}

