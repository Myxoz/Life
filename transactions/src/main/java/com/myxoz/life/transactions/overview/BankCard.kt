package com.myxoz.life.transactions.overview

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.ldc.Bank
import com.myxoz.life.lifeui.modifiers.holdToCopy
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.storage.api.syncables.PersonSyncable
import com.myxoz.life.transactions.R
import kotlinx.coroutines.launch

@Composable
internal fun BankCard(
    from: String,
    fromIBAN: String,
    resolvedBank: Bank?,
    person: PersonSyncable?
) {
    val animatedOffsetX = remember { Animatable(0f) }
    val animatedOffsetY = remember { Animatable(0f) }
    val scale = remember { Animatable(1f) }
    var showResolvedBank by remember { mutableStateOf(false) }

    val rotationY = (animatedOffsetX.value / 10f)
    val rotationX = (-animatedOffsetY.value / 10f)

    val coroutineScope = rememberCoroutineScope()
    Box(
        Modifier
            .graphicsLayer {
                this.rotationY = rotationY
                this.rotationX = rotationX
                this.cameraDistance = 12f * density
                this.translationX = animatedOffsetX.value * 0.1f
                this.translationY = animatedOffsetY.value * 0.1f
                this.scaleX = scale.value
                this.scaleY = scale.value
            }
            .zIndex(1f)
            .shadow(10.dp, RoundedCornerShape(10))
            .height(220.dp)
            .aspectRatio(1.5857725f)
            // Based on https://de.wikipedia.org/wiki/ISO/IEC_7810#ID-1
            .background(
                Brush.radialGradient(
                    listOf(
                        OldColors.Myxoz.ACC,
                        OldColors.Myxoz.MAIN
                    ),
                    center = Offset(Float.POSITIVE_INFINITY, 0f),
                    radius = 600f
                ),
                RoundedCornerShape(10)
            )
            .padding(vertical = 15.dp, horizontal = 20.dp)
            .pointerInput(Unit) {
                val end =  {
                    fun animateTo(animatable: Animatable<Float, AnimationVector1D>, to: Float) {
                        coroutineScope.launch {
                            animatable.animateTo(
                                to,
                                spring(
                                    dampingRatio = Spring.DampingRatioMediumBouncy,
                                    stiffness = Spring.StiffnessLow
                                )
                            )
                        }
                    }
                    animateTo(animatedOffsetY, 0f)
                    animateTo(animatedOffsetX, 0f)
                    animateTo(scale, 1f)
                }
                detectDragGestures(
                    onDragEnd = {
                        end()
                    },
                    onDragCancel = {
                        end()
                    },
                    onDrag = { change, dragAmount ->
                        change.consume()
                        coroutineScope.launch {
                            animatedOffsetX.snapTo(animatedOffsetX.value + dragAmount.x*.6f)
                            animatedOffsetY.snapTo(animatedOffsetY.value + dragAmount.y*.6f)
                        }
                        coroutineScope.launch {
                            scale.animateTo(0.9f, spring(
                                dampingRatio = Spring.DampingRatioMediumBouncy,
                                stiffness = Spring.StiffnessVeryLow
                            ))
                        }
                    }
                )
            }
    ) {
        Icon(
            painterResource(R.drawable.myxoz_card_text),
            "Myxoz",
            Modifier
                .height(30.dp)
                .align(Alignment.TopEnd),
            Color.Black
        )
        Column(
            Modifier.align(Alignment.BottomStart)
        ) {
            val screens = LocalNavigation.current
            Row(
                Modifier
                    .height(IntrinsicSize.Min)
                ,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    from + person?.let { " (${person.name})" }.orEmpty(),
                    Modifier
                        .clickable(null, null, person != null) {
                            screens.navigate(
                                NavPath.Menu.Contacts.SpecificPerson.FullScreen(
                                    person?.id ?: return@clickable
                                )
                            )
                        }
                    ,
                    style = TypoStyle(Theme.primary, FontSize.MLARGE),
                    textAlign = TextAlign.Start
                )
            }
            if(!showResolvedBank || resolvedBank == null) {
                if(fromIBAN.isNotBlank())
                    Text(
                        fromIBAN.uppercase().chunked(4).joinToString(" "),
                        style = TypoStyle(Theme.secondary, FontSize.MEDIUM),
                        modifier = Modifier
                            .holdToCopy(fromIBAN) {
                                showResolvedBank = !showResolvedBank
                            }
                    )
            } else {
                Text(
                    resolvedBank.format(),
                    style = TypoStyle(Theme.secondary, FontSize.MEDIUM),
                    modifier = Modifier
                        .clickable(null, null) {
                            showResolvedBank =! showResolvedBank
                        }
                )
            }
        }
    }
}
