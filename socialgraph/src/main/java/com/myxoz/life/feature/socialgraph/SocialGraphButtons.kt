package com.myxoz.life.feature.socialgraph

import android.annotation.SuppressLint
import android.graphics.Matrix
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.graphics.shapes.Morph
import androidx.graphics.shapes.toPath
import androidx.graphics.shapes.transformed
import com.myxoz.life.core.minus
import com.myxoz.life.core.nextOrFirst
import com.myxoz.life.core.previousOrLast
import com.myxoz.life.lifeui.components.ToggleButton
import com.myxoz.life.lifeui.modifiers.combinedRippleClick
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.shapes.MaterialShapes
import com.myxoz.life.lifeui.shapes.toShape
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.lifeui.time.updatingToday
import com.myxoz.life.presentation.time.formatToDate
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.abs
import kotlin.math.pow
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun BoxScope.SocialGraphButtons(socialGraphApplicationState: SocialGraphApplicationState) {
    Box(
        Modifier
            .align(Alignment.BottomCenter)
            .setMaxTabletWidth()
            .padding(bottom = windowPadding.calculateBottomPadding())
        ,
    ) {
        val panel = socialGraphApplicationState.controlPanel
        val endDate by panel.endDate()
        val panelVisibilityProgress by animateFloatAsState(if(panel.isVisible) 1f else 0f, SocialGraphPanel.animation)
        LaunchedEffect(panel.isPlaying) {
            while(panel.isPlaying) {
                delay((1.1f.pow(panel.playingSpeedExponent) * 1000L / 5).toLong().milliseconds)
                panel.setEndDate(endDate.plusDays(1).coerceAtMost(LocalDate.now()))
            }
        }
        AnimatedVisibility(
            panel.isVisible,
            enter = fadeIn(SocialGraphPanel.animation) + slideInVertically(SocialGraphPanel.animationIntOffset) { it/5 },
            exit = fadeOut(SocialGraphPanel.animation) + slideOutVertically(SocialGraphPanel.animationIntOffset) { it/5 }
        ) {
            val boxShape = RoundedCornerShape(ToggleButton.ICONBUTTONSIZE * 0.3f + 10.dp)
            Column(
                Modifier
                    .alpha(panelVisibilityProgress)
                    .background(Theme.surfaceContainer, boxShape)
                    .border(panelVisibilityProgress.dp, Theme.outlineVariant, boxShape)
                    .padding(10.dp)
            ) {
                val startDate by socialGraphApplicationState.earliestEventFlow.collectAsState()
                val today by updatingToday()
                val zone = ZoneId.systemDefault()
                Box(
                    Modifier
                        .fillMaxWidth()
                        .pointerInput(today, startDate) {
                            var startProgress = 0.0
                            var totalDrag = 0f
                            val start = startDate
                            val end = today
                            val range = end - start
                            if (range <= 0L) return@pointerInput

                            detectHorizontalDragGestures({
                                val currentDate = panel.endDate(today)
                                startProgress = (currentDate - start).toDouble() / range
                                totalDrag = 0f
                            }) { _, dragAmount ->
                                totalDrag += dragAmount
                                val progress = (startProgress + totalDrag / size.width.toDouble()).coerceIn(0.0, 1.0)
                                val newDate = start.plusDays((progress * range).toLong())
                                panel.setEndDate(newDate)
                            }
                        },
                    contentAlignment = Alignment.CenterStart
                ) {
                    val dayProgress = (endDate - startDate).toFloat() / (today - startDate)
                    Row(
                        Modifier
                            .height(3.dp)
                            .align(Alignment.CenterStart)
                            .padding(horizontal = 10.dp)
                        ,
                        verticalAlignment = Alignment.CenterVertically
                    ){
                        val durationWidthPercentage by animateFloatAsState(
                            run {
                                val durationDays = panel.chartScale.days
                                if(durationDays != null) {
                                    durationDays.toFloat() / (today - startDate)
                                } else 1f
                            },
                            SocialGraphPanel.animation
                        )
                        val firstBlockWidth = (dayProgress - durationWidthPercentage).coerceAtLeast(0f)
                        Box(
                            Modifier
                                .fillMaxWidth(firstBlockWidth)
                                .height(2.dp)
                                .padding(horizontal = 1.dp)
                                .background(Theme.outline, CircleShape)
                        )
                        Box(
                            Modifier
                                .fillMaxWidth(durationWidthPercentage.coerceAtMost(dayProgress) / (1-firstBlockWidth))
                                .height(5.dp)
                                .padding(horizontal = 3.dp)
                                .background(Theme.primary, CircleShape)
                        )
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(2.dp)
                                .padding(horizontal = 1.dp)
                                .background(Theme.outline, CircleShape)
                        )
                    }
                    Box(
                        Modifier
                            .align(BiasAlignment(dayProgress * 2 - 1, 0f))
                            .size(15.dp)
                            .align(Alignment.CenterStart)
                            .background(Theme.primary, CircleShape)
                    )
                }
                Spacer(Modifier.height(5.dp))
                Row(
                    Modifier
                        .padding(horizontal = 10.dp)
                    ,
                    verticalAlignment = Alignment.Top
                ) {
                    val zone = ZoneId.systemDefault()
                    val days = panel.chartScale.days
                    val timelineInDays = today - startDate
                    val displayedStartDate by animateFloatAsState(
                        if(days == null) 0f else {
                            val millis = endDate.minusDays(days).coerceAtLeast(startDate) - startDate
                            millis.toFloat() / timelineInDays
                        },
                        SocialGraphPanel.animation
                    )
                    val timelineStartDate = startDate.plusDays((displayedStartDate * timelineInDays).toLong())
                    Text(
                        timelineStartDate.formatToDate(),
                        Modifier.weight(1f),
                        style = TypoStyle(Theme.outline, FontSize.SMALL)
                    )
                    val animationProgress by animateFloatAsState(if(panel.isPlaying) 1f else 0f)
                    val morph = remember {
                        val rotationMatrix = Matrix().apply { setRotate(90f) }
                        Morph(
                            MaterialShapes.Triangle.transformed(rotationMatrix),
                            MaterialShapes.Bun.transformed(rotationMatrix),
                        )
                    }
                    val path = remember(animationProgress) {
                        morph.toPath(animationProgress).asComposePath()
                    }
                    val playColor by animateColorAsState(
                        if(!panel.isPlaying) Theme.outline else Theme.primary,
                        SocialGraphPanel.animationColor
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val iconSize = FontSize.XLARGE.size.toDp()
                        Icon(
                            painterResource(R.drawable.fast_rewind),
                            "Fast rewind",
                            Modifier
                                .size(iconSize)
                                .clip(CircleShape)
                                .rippleClick{
                                    panel.playingSpeedExponent++
                                },
                            playColor
                        )
                        Box(Modifier
                            .size(iconSize)
                            .rippleClick{
                                panel.isPlaying = !panel.isPlaying
                            }
                            .background(playColor, path.toShape())
                        )
                        Icon(
                            painterResource(R.drawable.fast_forward),
                            "Fast forward",
                            Modifier
                                .size(iconSize)
                                .clip(CircleShape)
                                .rippleClick{
                                    panel.playingSpeedExponent--
                                },
                            playColor
                        )
                    }
                    Text(
                        endDate.formatToDate(),
                        Modifier.weight(1f),
                        style = TypoStyle(Theme.outline, FontSize.SMALL),
                        textAlign = TextAlign.End
                    )
                }
                Spacer(Modifier.height(50.dp + 20.dp))
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(10.dp)
            ,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                Modifier
                    .weight(1f)
                    .graphicsLayer{
                        translationX = (-size.width + ToggleButton.ICONBUTTONSIZE.toPx()) * panelVisibilityProgress
                    },
                contentAlignment = Alignment.CenterEnd
            ) {
                ToggleButton.WithIcon(panel.addMyself, painterResource(R.drawable.graph_hub)) {
                    panel.addMyself = !panel.addMyself
                }
            }
            Box(
                Modifier
                    .clip(CircleShape)
                    .background(Theme.primary)
                    .height(50.dp)
                    .combinedRippleClick({
                        panel.chartScale = panel.chartScale.previousOrLast()
                    }){
                        panel.chartScale = panel.chartScale.nextOrFirst()
                    }
                    .padding(horizontal = 20.dp)
                ,
                contentAlignment = Alignment.Center
            ) {
                val fontSize = FontSize.MEDIUM.size.toDp()
                SocialGraphPanel.SocialGraphScale.entries.forEach { scale ->
                    val multiplier = when(socialGraphApplicationState.controlPanel.chartScale) {
                        scale -> 1f
                        scale.nextOrFirst(), scale.previousOrLast() -> 0.5f
                        else -> 0f
                    }
                    val alpha by animateFloatAsState(multiplier)
                    val offsetMult by animateFloatAsState((scale.ordinal - panel.chartScale.ordinal).toFloat())
                    @SuppressLint("UseOfNonLambdaOffsetOverload")
                    Text(
                        scale.displayName,
                        Modifier
                            .offset(y = fontSize * offsetMult)
                            .alpha(alpha)
                            .scale(1 - abs(offsetMult)*.5f), style = TypoStyle(Theme.onPrimary, FontSize.MEDIUM))
                }
            }
            Box(
                Modifier
                    .weight(1f)
                    .graphicsLayer{
                        translationX = (size.width - ToggleButton.ICONBUTTONSIZE.toPx()) * panelVisibilityProgress
                    },
                contentAlignment = Alignment.CenterStart
            ) {
                ToggleButton.WithIcon(panel.isVisible, painterResource(R.drawable.history)) {
                    panel.isVisible = !panel.isVisible
                }
            }
        }
    }
}
