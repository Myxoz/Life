package com.myxoz.life.dayoverview.overview.blocks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.myxoz.life.dayoverview.overview.DayOverviewViewModel
import com.myxoz.life.lifeui.theme.OldColors

@Composable
internal fun FeelingsBlock(dayOverviewViewModel: DayOverviewViewModel){
    val rawDaySummary by dayOverviewViewModel.daySummary.collectAsState()
    Column (
        Modifier
            .fillMaxWidth()
        ,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        FeelingsBlockItem("Zufriedenheit", rawDaySummary?.happyness, OldColors.HAPPYNESS, true)
        FeelingsBlockItem("Stress", rawDaySummary?.stress, OldColors.STRESS, false)
        FeelingsBlockItem("Produktivität", rawDaySummary?.successfulness, OldColors.PRODUCTIVITY, true)
    }
}
