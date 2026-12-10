package com.myxoz.life.dayoverview.overview.blocks

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.myxoz.life.dayoverview.overview.DayOverviewViewModel
import com.myxoz.life.lifeui.diagrams.PieChart
import com.myxoz.life.lifeui.modifiers.getMaxTabletScreenWidth
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle

@Composable
internal fun EventTypeChart(dayOverviewViewModel: DayOverviewViewModel) {
    val chart = remember { PieChart() }
    LaunchedEffect(Unit) {
        dayOverviewViewModel.chart.collect(chart::update)
    }
    Column(
        Modifier
            .fillMaxWidth()
            .border(1.dp, Theme.outlineVariant,  RoundedCornerShape(25.dp))
            .background(Theme.surfaceContainer, RoundedCornerShape(25.dp))
            .clip(RoundedCornerShape(25.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Aufteilung", style = TypoStyle(Theme.primary, FontSize.MEDIUM), modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(10.dp))
        Box(Modifier.size(getMaxTabletScreenWidth() *.7f)){
            chart.Render()
        }
    }
}
