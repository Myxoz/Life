package com.myxoz.life.menu.suboptions

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifecore.navigation.NavigationIntentProvider
import com.myxoz.life.lifeui.modifiers.combinedRippleClick
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.reusedcompose.windowPadding

@Composable
internal fun RenderSubOptions(content: List<SubOption>, navigationIntentProvider: NavigationIntentProvider) {
    val context = LocalContext.current
    val nav = LocalNavigation.current
    val mod = Modifier
        .padding(8.dp)
        .clip(RoundedCornerShape(20.dp))
    FlowRow(
        Modifier
            .setMaxTabletWidth()
            .padding(windowPadding)
        ,
        maxItemsInEachRow = 2,
        verticalArrangement = Arrangement.Bottom,
        horizontalArrangement = Arrangement.End
    ) {
        content.forEachIndexed { i, it ->
            it.Render(mod
                .run {
                    if (i == 0 && content.size % 2 != 0) fillMaxWidth() else weight(1f)
                }
                .combinedRippleClick(
                    onHold = {
                        it.createAndRequestShortcut(context, navigationIntentProvider)
                    }
                ) {
                    nav.navigate(it.route)
                }
            )
        }
    }
}
