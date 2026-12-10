package com.myxoz.life.dayoverview.overview.blocks

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.myxoz.life.dayoverview.overview.DayOverviewViewModel
import com.myxoz.life.lifecore.Goals.stepsGoal
import com.myxoz.life.lifecore.settings.Feature
import com.myxoz.life.lifecore.settings.LocalSettings
import com.myxoz.life.lifeui.diagrams.chartBasedAnimation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.FormatDistance.formatMToDistance
import com.myxoz.life.presentation.R

@Composable
internal fun DisplayStepsBlock(dayOverviewViewModel: DayOverviewViewModel){
    val settings = LocalSettings.current
    val isStepsEnabled by settings.has(Feature.StepCounting).collectAsState()
    if(!isStepsEnabled) return
    val anim = remember { Animatable(0f) }
    val rawSteps by dayOverviewViewModel.steps.collectAsState()
    LaunchedEffect(rawSteps) {
        anim.animateTo(rawSteps?.toFloat()?:0f, chartBasedAnimation)
    }
    val steps = anim.value.takeIf { rawSteps != null }
    Column (
        Modifier
            .fillMaxWidth()
            .border(1.dp, Theme.outlineVariant,  RoundedCornerShape(25.dp))
            .background(Theme.surfaceContainer, RoundedCornerShape(25.dp))
            .clip(RoundedCornerShape(25.dp))
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(painterResource(R.drawable.walk), "Walk", Modifier.size(50.dp, 50.dp), Theme.primary)
            Box(
                Modifier
                    .height(50.dp)
                    .fillMaxWidth()
                    .background(Theme.surfaceContainerHighest, CircleShape)
                    .clip(CircleShape)
            ) {
                Box(
                    Modifier
                        .fillMaxWidth((steps?.div(stepsGoal)?.coerceIn(0.0, 1.0)?:0.0).toFloat())
                        .height(50.dp)
                        .background(OldColors.STEPS, CircleShape)
                )
                Text(
                    steps?.toInt()?.toString()?:"Keine",
                    Modifier
                        .align(
                            Alignment.CenterEnd
                        )
                        .padding(horizontal = 25.dp)
                    ,
                    style = TypoStyle(Theme.onPrimaryContainer, FontSize.XLARGE, FontFamily.Display)
                )
            }
        }
        Row(
            Modifier
                .fillMaxWidth()
            ,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Schritte", style = TypoStyle(Theme.primary, FontSize.MEDIUM).copy(fontWeight = FontWeight.Bold))
            Text(
                "${if(steps!=null) "ca. ${(steps*.7).toInt().formatMToDistance()} · " else ""}${((steps?:0f) / stepsGoal * 100).toInt()}%",
                style = TypoStyle(Theme.primary, FontSize.MEDIUM).copy(fontWeight = FontWeight.Bold)
            )
        }
    }
}

