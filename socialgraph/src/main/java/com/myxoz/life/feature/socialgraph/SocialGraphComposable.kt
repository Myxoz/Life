package com.myxoz.life.feature.socialgraph

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.providers.LocalNavigation
import kotlin.time.Duration.Companion.days

@Composable
fun SocialGraph(socialGraphApplicationState: SocialGraphApplicationState){
    LaunchedEffect(Unit) {
        socialGraphApplicationState.keepNodesUpdated()
    }
    val nav = LocalNavigation.current
    Box(Modifier.fillMaxSize()) {
        SocialGraphGraph(
            socialGraphApplicationState.socialGraph,
            { socialGraphApplicationState.allPeopleForIds(it) }
        ) { personId ->
            nav.navigate(NavPath.Menu.Contacts.SpecificPerson.FullScreen(
                personId,
                socialGraphApplicationState.controlPanel.chartScale.days?.days?.inWholeMilliseconds)
            )
        }
        SocialGraphButtons(socialGraphApplicationState)
    }
}