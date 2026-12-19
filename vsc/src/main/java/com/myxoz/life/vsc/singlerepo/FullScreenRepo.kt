package com.myxoz.life.vsc.singlerepo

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
import com.myxoz.life.presentation.time.plural
import com.myxoz.life.vsc.repos.RepoItem
import java.time.ZoneId

@Composable
fun FullScreenRepo(repoViewModel: RepoViewModel) {
    val nav = LocalNavigation.current
    val context = LocalContext.current
    val allCommits by repoViewModel.allCommits.collectAsState(listOf())
    var displayedCommits by remember(allCommits) {
        mutableStateOf(allCommits)
    }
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
            itemsIndexed(displayedCommits, {i, it -> it.commitSha}) {i, it ->
                RepoItem(
                    "By ${it.commitAuthor} <${it.commitEmail}>",
                    it.commitMessage ?: "",
                    "${it.additions} Addition${it.additions.plural("s")} · " +
                            "${it.deletions} Deletion${it.deletions.plural("s")} · " +
                            "${it.filesChanged} File${it.filesChanged.plural("s")} changed",
                    it.commitDate?.formatDayTime(zone),
                    true,
                    i == 0,
                    i == displayedCommits.size - 1,
                    {
                        nav.navigate(NavPath.Menu.Repos.Commit(it.commitSha))
                    }
                ) {
                    openLink(context, it.commitUrl ?: "")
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
                {t -> displayedCommits = allCommits.filteredWith(t, {"\n"}) {it.commitMessage?:""}}
            )
        }
    }
}
