package com.myxoz.life.calendar.search.bottombar

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.myxoz.life.calendar.R
import com.myxoz.life.calendar.search.SearchField
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.rippleClick

@Composable
internal fun TargetButton(rowHeight: Dp, searchField: SearchField) {
    val navController = LocalNavigation.current
    val targetShape = RoundedCornerShape(20, 50, 50, 20)
    Box(
        Modifier
            .clip(targetShape)
            .size(rowHeight)
            .background(Theme.secondaryContainer, targetShape)
            .padding(7.dp)
            .rippleClick {
                searchField.query
                navController.navigate(NavPath.AdvancedSearch)
            }
    ) {
        Icon(painterResource(R.drawable.target), "Search Specific", Modifier.fillMaxSize(), Theme.primary)
    }
}