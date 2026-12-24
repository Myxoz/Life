package com.myxoz.life.lifeui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rememberAsymmetricalVerticalCornerRadius
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.BankingFormating.formatCents
import com.myxoz.life.presentation.BankingFormating.getIcon
import com.myxoz.life.presentation.time.formatDayTime
import com.myxoz.life.storage.api.helper.MixedBankingEntity
import java.time.ZoneId

@Composable
fun BankingEntryComposable(entry: MixedBankingEntity, isFirst: Boolean, isLast: Boolean) {
    val nav = LocalNavigation.current
    Column(
        Modifier
            .padding(vertical = 2.5.dp)
            .clip(rememberAsymmetricalVerticalCornerRadius(isFirst, isLast))
            .alpha(if(entry.isCashlessPayment) .5f else 1f)
            .background(Theme.surfaceContainerHigh)
            .rippleClick{
                nav.navigate(NavPath.Transactions.Details(entry.key.first, entry.key.second))
            }
            .padding(horizontal = 20.dp, vertical = 15.dp)
        ,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
            ,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val height = FontSize.MEDIUMM.size.toDp()
                Icon(
                    painterResource(entry.getIcon()),
                    "Payment Type",
                    Modifier
                        .height(height)
                        .width(height),
                    Theme.secondary
                )
                Text(
                    entry.categorization,
                    style = TypoStyle(Theme.secondary, FontSize.MEDIUMM)
                )
            }
            val zone = remember { ZoneId.systemDefault() }
            Text(
                entry.timestamp.formatDayTime(zone),
                style = TypoStyle(Theme.secondary, FontSize.MEDIUMM)
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
            ,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                Modifier
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    entry.title,
                    style = TypoStyle(Theme.primary, FontSize.LARGE),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    entry.subTitle,
                    style = TypoStyle(Theme.secondary, FontSize.SMALLM),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Text(
                entry.amount.formatCents(),
                color = if(entry.amount > 0) OldColors.Transactions.PLUS else OldColors.Transactions.MINUS,
                fontFamily = FontFamily.Display.family,
                fontSize = FontSize.XLARGE.size,
            )
        }
    }
}

