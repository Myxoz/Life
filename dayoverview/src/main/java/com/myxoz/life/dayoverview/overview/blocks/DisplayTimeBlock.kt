package com.myxoz.life.dayoverview.overview.blocks

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.myxoz.life.core.def
import com.myxoz.life.dayoverview.overview.DayOverviewViewModel
import com.myxoz.life.lifecore.Goals.screenTimeGoal
import com.myxoz.life.lifecore.settings.Feature
import com.myxoz.life.lifecore.settings.LocalSettings
import com.myxoz.life.lifeui.diagrams.chartBasedAnimation
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.time.formatDuration

@Composable
internal fun DisplayTimeBlock(dayOverviewViewModel: DayOverviewViewModel) {
    val settings = LocalSettings.current
    val isScreenTimeEnabled by settings.has(Feature.ScreenTime).collectAsState()
    if(!isScreenTimeEnabled) return
    val rawTimeInMs by dayOverviewViewModel.screenTime.collectAsState()
    val anim = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        anim.animateTo(1f, chartBasedAnimation)
    }
    val nav = LocalNavigation.current
    val displayedTime = rawTimeInMs?.times(anim.value.toDouble())
    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, Theme.outlineVariant,  RoundedCornerShape(25.dp))
            .background(Theme.surfaceContainer, RoundedCornerShape(25.dp))
            .clip(RoundedCornerShape(25.dp))
            .rippleClick{
                nav.navigate(dayOverviewViewModel.screenTimeDetailsPath)
            }
            .padding(20.dp)
    ) {
        Text("Bildschirmzeit", style = TypoStyle(Theme.primary, FontSize.MEDIUM))
        Spacer(Modifier.height(10.dp))
        Box(
            Modifier
                .clip(CircleShape)
        ) {
            Box( // Used for slight rounding errors at the edge
                Modifier
                    .fillMaxSize()
                    .height(50.dp)
                    .background(Theme.surfaceContainerHighest)
            )
            Box(
                Modifier
                    .height(50.dp)
                    .fillMaxWidth(displayedTime?.div(screenTimeGoal)?.toFloat().def(0f))
                    .background(OldColors.SCREENTIME, CircleShape)
            )
            Text(
                displayedTime?.formatDuration(false) ?: "--h --m --s",
                style = TypoStyle(Theme.onPrimaryContainer, FontSize.XLARGE, FontFamily.Display),
                modifier =
                    Modifier
                        .padding(horizontal = 25.dp)
                        .align(Alignment.CenterStart)
            )
        }
    }
}

