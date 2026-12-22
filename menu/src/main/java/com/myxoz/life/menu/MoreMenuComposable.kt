package com.myxoz.life.menu

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.myxoz.life.lifecore.navigation.NavigationIntentProvider
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.menu.suboptions.ItemLists
import com.myxoz.life.menu.suboptions.RenderSubOptions

@Composable
fun MoreMenuComposable(navigationIntentProvider: NavigationIntentProvider) {
    Box(
        Modifier
            .background(Theme.background)
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
        ,
        Alignment.BottomCenter
    ) {
        RenderSubOptions(ItemLists.moreMenu, navigationIntentProvider)
    }
}
