package com.myxoz.life.transactions.feed

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.BankingFormating.formatCents
import java.time.LocalDate

@Composable
internal fun BankingDaySummary(sum: Int, date: LocalDate) {
    Row(
        Modifier
            .padding(top = 5.dp, bottom = 20.dp)
            .border(2.dp, Theme.outlineVariant, CircleShape)
            // .background(Theme.surfaceContainer, RoundedCornerShape(20.dp))
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 5.dp)
        ,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val nav = LocalNavigation.current
        Text(
            text = "${date.dayOfMonth.toString().padStart(2, '0')}.${
                date.monthValue.toString().padStart(2, '0')
            }.${date.year}",
            style = TypoStyle(Theme.secondary, FontSize.MEDIUM),
            modifier = Modifier
                .clip(CircleShape)
                .rippleClick{
                    nav.openCalendarAt(date)
                }
        )
        Text(
            text = sum.formatCents(true),
            fontSize = FontSize.MEDIUM.size,
            color = if (sum < 0) OldColors.Transactions.MINUS else OldColors.Transactions.PLUS
        )
    }
}