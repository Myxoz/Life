package com.myxoz.life.calendar.feed.popup

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rememberLastValidNonNull
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.lifeui.time.updatingToday
import com.myxoz.life.presentation.time.formatDuration

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DaySummaryPopUp(
    homePopupAggregator: HomePopupAggregator,
) {
    var showDayPopup by remember { mutableStateOf(false) }
    var navigationFinished by remember { mutableStateOf(false) }
    val nav = LocalNavigation.current
    LaunchedEffect(Unit) {
        nav.fullyNavigatedTo(NavPath.Home::class).collect { finished ->
            if(finished) navigationFinished = true
        }
    }
    val aggregatedStats by homePopupAggregator.yesterdaysStats.collectAsState()
    LiffyPopup(
        aggregatedStats == null && navigationFinished,
        "Hey!",
        "Trage deinen gestrigen Tag endgültig ein",
        {
            showDayPopup = false
        },
        {
            nav.navigate(NavPath.SummarizeDay)
        },
        "Eintragen",
    ) {
        val validStats = rememberLastValidNonNull(aggregatedStats) ?: return@LiffyPopup
        Spacer(Modifier.height(20.dp))
        val day by updatingToday()
        val yesterday = day.minusDays(1)
        Text(
            "${yesterday.dayOfMonth}.${yesterday.monthValue}.${yesterday.year}",
            style = TypoStyle(Theme.primary, FontSize.MEDIUM)
        )
        if(validStats.steps != null || validStats.screentime != null)
            Column(
                Modifier
                    .fillMaxWidth()
                    .border(1.dp, Theme.outlineVariant, RoundedCornerShape(25.dp))
                    .padding(horizontal = 25.dp, vertical = 20.dp)
            ) {
                if(validStats.steps != null) {
                    Text(
                        "Schritte",
                        style = TypoStyle(Theme.primary, FontSize.SMALL)
                    )
                    Text(
                        validStats.steps.toString(),
                        style = TypoStyle(
                            Theme.secondary,
                            FontSize.XLARGE,
                            FontFamily.Display
                        )
                    )
                }
                if(validStats.screentime != null) {
                    Spacer(Modifier.height(20.dp))
                    Text(
                        "Bildschirmzeit",
                        style = TypoStyle(Theme.primary, FontSize.SMALL)
                    )
                    Text(
                        validStats.screentime.formatDuration(false),
                        style = TypoStyle(
                            Theme.secondary,
                            FontSize.XLARGE,
                            FontFamily.Display
                        )
                    )
                }
            }
        Spacer(Modifier.height(20.dp))
        HorizontalDivider(color = Theme.outlineVariant, thickness = 3.dp, modifier = Modifier.clip(CircleShape))
        Spacer(Modifier)
    }
}
