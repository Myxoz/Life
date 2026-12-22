package com.myxoz.life.vsc.repos

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.myxoz.life.core.filteredWith
import com.myxoz.life.lifecore.GitHub
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifecore.android.openLink
import com.myxoz.life.lifeui.components.BOTTOMSEARCHBARHEIGHT
import com.myxoz.life.lifeui.components.BottomSearchBar
import com.myxoz.life.lifeui.modifiers.edgeToEdgeGradient
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.presentation.time.formatDayTime
import java.time.ZoneId

@Composable
fun FullScreenRepos(allReposApplicationState: AllReposApplicationState) {
    val nav = LocalNavigation.current
    val context = LocalContext.current
    val repos by allReposApplicationState.allRepos.collectAsState(listOf())
    var displayedRepos by remember(repos) { mutableStateOf(repos) }
    val innerPadding = windowPadding
    val zone = remember { ZoneId.systemDefault() }
    Box(
        Modifier
            .fillMaxSize()
        ,
        contentAlignment = Alignment.BottomCenter
    ) {
        LazyColumn(
            Modifier
                .fillMaxWidth()
                .edgeToEdgeGradient(Theme.background, innerPadding)
            ,
            reverseLayout = true,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                Spacer(Modifier.height(innerPadding.calculateBottomPadding() + BOTTOMSEARCHBARHEIGHT))
            }
            itemsIndexed(displayedRepos, {i, it -> it.commitSha}) {i, it ->
                RepoItem(
                    it.repoOwner+"/",
                    it.repoName,
                    "Last commit: ${it.commitDate?.formatDayTime(zone)}",
                    null,
                    false,
                    i == 0,
                    i == displayedRepos.size-1,
                    {
                        nav.navigate(NavPath.Menu.Repos.Repo(it.repoName))
                    }
                ) {
                    openLink(context, GitHub.generateLinkForRepo(it))
                }
            }
            // Due to reverse layout
            item {
                Spacer(Modifier.height(innerPadding.calculateTopPadding()))
            }
        }
        Box(
            Modifier
                .setMaxTabletWidth()
        ) {
            BottomSearchBar(
                Theme.background,
                innerPadding.calculateBottomPadding(),
                { t -> displayedRepos = repos.filteredWith(t, { it.repoOwner }) { it.repoName } }
            )
        }
    }
}
