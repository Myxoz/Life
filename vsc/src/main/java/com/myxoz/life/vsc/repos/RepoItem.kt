package com.myxoz.life.vsc.repos

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rememberAsymmetricalVerticalCornerRadius
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.R

@Composable
internal fun RepoItem(
    subTitle: String,
    title: String,
    subsubTitle: String,
    date: String?,
    smaller: Boolean,
    isFirst: Boolean,
    isLast: Boolean,
    onClick: (()->Unit)? = null,
    onClickAction: ()->Unit
) {
    Row(
        Modifier
            .setMaxTabletWidth()
            .height(IntrinsicSize.Min)
            .padding(vertical = 3.dp)
            .clip(rememberAsymmetricalVerticalCornerRadius(isFirst, isLast, reverse = true))
            .background(Theme.surfaceContainerHigh)
            .rippleClick(onClick!=null) {
                onClick?.invoke()
            }
            .padding(horizontal = 15.dp, vertical = 10.dp)
        ,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            Modifier
                .weight(1f)
        ) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(subTitle, Modifier.weight(1f), style = TypoStyle(Theme.secondary, if(smaller) FontSize.SMALLM else FontSize.MEDIUM), maxLines = 1, overflow = TextOverflow.Ellipsis)
                if(date != null) Text(date, style = TypoStyle(Theme.secondary, if(smaller) FontSize.SMALLM else FontSize.MEDIUM))
            }
            Spacer(Modifier.height(5.dp))
            Text(title, style = TypoStyle(Theme.primary, if(smaller) FontSize.LARGE else FontSize.XLARGE, FontFamily.Display), maxLines = 1 + (if(smaller) 1 else 0), overflow = TextOverflow.Ellipsis)
            Spacer(Modifier.height(10.dp))
            Text(subsubTitle, style = TypoStyle(Theme.secondary, FontSize.SMALLM))
        }
        Spacer(Modifier.width(10.dp))
        VerticalDivider(color = Theme.outline)
        Icon(
            painterResource(R.drawable.github),
            "Github File",
            Modifier
                .clip(CircleShape)
                .rippleClick{
                    onClickAction()
                }
                .padding(20.dp)
                .size(30.dp)
            ,
            tint = OldColors.GITHUB
        )
    }
}
