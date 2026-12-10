package com.myxoz.life.dayoverview.overview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myxoz.life.dayoverview.overview.blocks.BankingBlock
import com.myxoz.life.dayoverview.overview.blocks.BirthdayBlock
import com.myxoz.life.dayoverview.overview.blocks.DisplayStepsBlock
import com.myxoz.life.dayoverview.overview.blocks.DisplayTimeBlock
import com.myxoz.life.dayoverview.overview.blocks.EventTypeChart
import com.myxoz.life.dayoverview.overview.blocks.FeelingsBlock
import com.myxoz.life.lifeui.modifiers.edgeToEdgeGradient
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.windowPadding

@Composable
fun DayOverviewComposable(dayOverviewViewModel: DayOverviewViewModel){
    val innerPadding = windowPadding
    Box(
        Modifier
            .fillMaxSize()
            .edgeToEdgeGradient(Theme.background, innerPadding)
            .verticalScroll(rememberScrollState())
        ,
        Alignment.BottomCenter
    ) {
        Column(
            Modifier
                .setMaxTabletWidth()
            ,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            DateText(dayOverviewViewModel)
            FeelingsBlock(dayOverviewViewModel)
            Spacer(Modifier)
            BirthdayBlock(dayOverviewViewModel)
            DisplayStepsBlock(dayOverviewViewModel)
            DisplayTimeBlock(dayOverviewViewModel)
            BankingBlock(dayOverviewViewModel)
            EventTypeChart(dayOverviewViewModel)
            Spacer(Modifier.height(innerPadding.calculateBottomPadding()))
        }
    }
}
