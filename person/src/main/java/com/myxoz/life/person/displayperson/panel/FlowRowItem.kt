package com.myxoz.life.person.displayperson.panel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRowScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.toDp
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle

@Composable
internal fun FlowRowScope.FlowRowItem(title: String, icon: Int, text: String, modifier: Modifier = Modifier, onClick: ()->Unit) {
    Column(
        Modifier
            .weight(1f)
            .fillMaxWidth()
            .background(Theme.surfaceContainerHigh, RoundedCornerShape(25))
            .clip(RoundedCornerShape(25))
            .rippleClick{onClick()}
            .then(modifier)
            .padding(10.dp)
        ,
        verticalArrangement = Arrangement.spacedBy(7.dp)
    ) {
        val iconSize = FontSize.MEDIUM.size.toDp() * 1.5f
        Text(title, style = TypoStyle(Theme.secondary, FontSize.MEDIUM))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(painterResource(icon), "Icon", Modifier.size(iconSize), Theme.primary)
            Text(text, style = TypoStyle(Theme.primary, FontSize.MEDIUM))
        }
    }
}
