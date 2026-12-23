package com.myxoz.life.map.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.map.LocationDisplayable
import com.myxoz.life.presentation.R

@Composable
internal fun RenderLocationListItem(it: LocationDisplayable, onClick: ()->Unit) {
    Row(
        Modifier
            .clip(RoundedCornerShape(15.dp))
            .fillMaxWidth()
            .rippleClick(run = onClick)
            .padding(horizontal = 15.dp, vertical = 15.dp)
        ,
        horizontalArrangement = Arrangement.spacedBy(15.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painterResource(R.drawable.location),
            "Location",
            Modifier.size(20.dp),
            Theme.primary
        )
        Column{
            Text(
                it.displayName,
                style = TypoStyle(Theme.primary, FontSize.LARGE)
            )
            Spacer(Modifier.height(2.dp))
            Text(
                it.toAddress(false),
                style = TypoStyle(Theme.secondary, FontSize.SMALLM)
            )
        }
    }
}
