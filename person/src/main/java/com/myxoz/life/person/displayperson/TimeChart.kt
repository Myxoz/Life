package com.myxoz.life.person.displayperson

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.min
import com.myxoz.life.lifeui.components.ButtonGroup
import com.myxoz.life.lifeui.diagrams.PieChart
import com.myxoz.life.lifeui.modifiers.SCREENMAXWIDTH
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.person.displayperson.ProfileInfoModel.Companion.formatPercent
import com.myxoz.life.presentation.events.FormattableEvent
import com.myxoz.life.presentation.time.formatDuration
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun TimeChart(profileInfoModel: ProfileInfoModel) {
    val conf = LocalWindowInfo.current.containerDpSize
    val screenWidth = min(conf.width, SCREENMAXWIDTH)
    val smallerScreenDimension = min(screenWidth, conf.height)
    Column(
        Modifier
            .background(Theme.surfaceContainerHigh, RoundedCornerShape(20.dp))
            .clip(RoundedCornerShape(20.dp))
            .rippleClick {}
            .padding(10.dp)
        ,
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        val width = smallerScreenDimension*.95f-10.dp*2
        Text("Aufteilung", style = TypoStyle(Theme.secondary, FontSize.MEDIUM), modifier = Modifier.fillMaxWidth())
        val chart = remember {
            PieChart()
        }
        val boxWidth = width
        LaunchedEffect(Unit) {
            profileInfoModel.pieChart.collect {
                chart.update(it?:return@collect)
            }
        }
        val scale by profileInfoModel.chartScale.collectAsState()
        ButtonGroup(
            ProfileInfoModel.ProfileInfoChartScale.ascendingEntries.map { it.displayName },
            boxWidth,
            ProfileInfoModel.ProfileInfoChartScale.ascendingEntries.indexOf(scale)
        ) {
            profileInfoModel.chartScale.value = ProfileInfoModel.ProfileInfoChartScale.ascendingEntries[it]
        }
        Box(Modifier.size(width*.8f)){
            chart.Render()
        }
        val chartUnit by profileInfoModel.chartUnit.collectAsState()
        ButtonGroup(
            listOf("Prozent", "Zeit"),
            boxWidth,
            chartUnit
        ) {
            profileInfoModel.chartUnit.value = it
        }
        val fontSize = FontSize.MEDIUM.size.toDp()
        Column(
            Modifier
                .width(width),
            Arrangement.spacedBy(10.dp)
        ) {
            val components by chart.components.collectAsState()
            val acc = components.values.sumOf { it.value }
            components.forEach { (displayName, part) ->
                if(part.value <= 0.0) return@forEach
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(CircleShape)
                    ,
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(fontSize)
                                .background(part.color, CircleShape)
                        )
                        Spacer(Modifier.width(10.dp))
                        Text(
                            displayName,
                            style = TypoStyle(Theme.primary, FontSize.LARGE)
                        )
                    }
                    Text(
                        if(chartUnit==0) (part.value / acc).formatPercent(2) else part.value.milliseconds.formatDuration(),
                        style = TypoStyle(Theme.primary, FontSize.LARGE)
                    )
                }
            }
            HorizontalDivider(color = Theme.outline)
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(CircleShape)
                ,
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        Modifier
                            .size(fontSize)
                            .background(
                                Brush.sweepGradient(FormattableEvent.entries.map { it.bg }),
                                CircleShape
                            ) // Should be the same
                    )
                    Spacer(Modifier.width(10.dp))
                    Text(
                        "Summe",
                        style = TypoStyle(Theme.primary, FontSize.LARGE)
                    )
                }
                Text(
                    if(chartUnit==0) 1.0.formatPercent(2) else acc.milliseconds.formatDuration(),
                    style = TypoStyle(Theme.primary, FontSize.LARGE)
                )
            }
        }
    }
}