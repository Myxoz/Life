package com.myxoz.life.dayoverview.screentime

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myxoz.life.core.def
import com.myxoz.life.core.sumOf
import com.myxoz.life.dayoverview.overview.DateText
import com.myxoz.life.lifecore.android.ScreenTimeCollector.AccUsageDataSession
import com.myxoz.life.lifeui.modifiers.edgeToEdgeGradient
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rememberAsymmetricalVerticalCornerRadius
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.R
import com.myxoz.life.presentation.time.formatDuration
import kotlin.time.Duration

@Composable
fun ScreenTimeOverview(screenTimeOverviewModel: ScreenTimeOverviewModel) {
    val context = LocalContext.current
    val innerPadding = windowPadding
    Box(
        Modifier
            .fillMaxSize()
            .edgeToEdgeGradient(Theme.background, innerPadding)
            .verticalScroll(rememberScrollState())
        ,
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            Modifier
                .setMaxTabletWidth()
                .fillMaxHeight()
            ,
        ) {
            DateText(screenTimeOverviewModel, "Screentime")
            Spacer(Modifier.height(20.dp))
            val showsMore by screenTimeOverviewModel.showsMore.collectAsState()
            val pm = remember { context.packageManager }
            val associatedDaySummary by screenTimeOverviewModel.associatedDaySummary.collectAsState()
            val androidScreenTime by screenTimeOverviewModel.androidScreenTime.collectAsState()
            val rawDisplayedEntries by remember {
                derivedStateOf {
                    if(showsMore) androidScreenTime else associatedDaySummary?.topApps?.map {
                        AccUsageDataSession(it.packagename, it.duration)
                    }
                }
            }
            val displayedEntries = rawDisplayedEntries
            Column(
                Modifier
                    .fillMaxWidth()
                    .animateContentSize()
                ,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                displayedEntries?.forEachIndexed { i, it ->
                    AppItemComposable(it, pm, i == 0, i == displayedEntries.size - 1 && showsMore)
                }
            }
            Spacer(Modifier.height(3.dp))
            AnimatedVisibility(!showsMore) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(rememberAsymmetricalVerticalCornerRadius(displayedEntries.isNullOrEmpty(), true))
                        .rippleClick {
                            screenTimeOverviewModel.showsMore.value = true
                        }
                        .background(Theme.surfaceContainerHigh)
                        .padding(10.dp)
                    ,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painterResource(R.drawable.drop_down),
                        "Open",
                        Modifier.size(FontSize.LARGE.size.toDp()  + 10.dp),
                        Theme.primary
                    )
                    Row(
                        Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Other", style = TypoStyle(Theme.primary, FontSize.LARGE))
                    }
                    val fullScreenSyncable = associatedDaySummary
                    val otherScreenTime =
                        if(fullScreenSyncable != null)
                            (fullScreenSyncable.screenTime - displayedEntries?.sumOf { it.duration }.def(Duration.ZERO)).formatDuration(false)
                        else
                            "???"
                    Text(
                        otherScreenTime,
                        style = TypoStyle(Theme.secondary, FontSize.MEDIUM)
                    )
                }
            }
            Spacer(Modifier.height(innerPadding.calculateBottomPadding()))
        }
    }
}