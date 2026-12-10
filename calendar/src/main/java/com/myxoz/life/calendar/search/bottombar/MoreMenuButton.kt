package com.myxoz.life.calendar.search.bottombar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.myxoz.life.calendar.R
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rippleClick
import com.myxoz.life.lifeui.shapes.MaterialShapes
import com.myxoz.life.lifeui.shapes.toShape

@Composable
internal fun MoreMenuButton(rowHeight: Dp) {
    val nav = LocalNavigation.current
    Box(
        Modifier
            .clip(MaterialShapes.Puffy.toShape())
            .size(rowHeight)
            .background(Theme.primary)
            .padding(7.dp)
            .rippleClick {
                nav.navigate(NavPath.Menu.MenuItems)
            }
    ) {
        Icon(painterResource(R.drawable.menu), "Life", Modifier.fillMaxSize(), Theme.onPrimary)
    }
}
