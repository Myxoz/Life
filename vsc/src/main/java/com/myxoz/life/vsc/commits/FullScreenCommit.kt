package com.myxoz.life.vsc.commits

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.myxoz.life.core.toLocalDate
import com.myxoz.life.lifecore.NavPath
import com.myxoz.life.lifeui.modifiers.edgeToEdgeGradient
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.modifiers.setMaxTabletWidth
import com.myxoz.life.lifeui.providers.LocalNavigation
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.reusedcompose.windowPadding
import com.myxoz.life.lifeui.theme.FontFamily
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.time.formatDayTime
import java.time.ZoneId

@Composable
fun FullScreenCommit(commitViewModel: CommitViewModel) {
    val commit by commitViewModel.commit.collectAsState(null)
    val displayCommit = commit ?: return
    val ordered = remember(displayCommit) { displayCommit.modifications.sortedByDescending { it.changes } }
    val innerPadding = windowPadding
    val zone = remember { ZoneId.systemDefault() }
    Box(
        Modifier
            .edgeToEdgeGradient(Theme.background, innerPadding)
            .fillMaxHeight()
        ,
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            Modifier
                .setMaxTabletWidth()
        ) {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Spacer(Modifier.height(innerPadding.calculateTopPadding()))
                }
                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                        ,
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val nav = LocalNavigation.current
                        Text(
                            "${displayCommit.repoOwner}/${displayCommit.repoName}",
                            Modifier
                                .weight(1f)
                                .rippleClick{
                                    nav.navigate(NavPath.Menu.Repos.Commit(displayCommit.commitSha))
                                }
                            ,
                            style = TypoStyle(Theme.secondary, FontSize.MEDIUM),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            displayCommit.commitDate?.formatDayTime(zone) ?: "",
                            Modifier
                                .rippleClick{
                                    displayCommit.commitDate?.let {
                                        nav.openCalendarAt(it.toLocalDate(zone))
                                    }
                                }
                            ,
                            style = TypoStyle(Theme.secondary, FontSize.MEDIUM),
                            maxLines = 1
                        )
                    }
                }
                item {
                    Spacer(Modifier.height(10.dp))
                }
                item {
                    Text(
                        displayCommit.commitMessage?:"Keine",
                        style = TypoStyle(Theme.primary, FontSize.XLARGE, FontFamily.Display)
                            .copy(fontStyle = if(displayCommit.commitMessage == null) FontStyle.Italic else FontStyle.Normal)
                    )
                }
                item {
                    Text(displayCommit.commitSha, style = TypoStyle(Theme.tertiary, FontSize.MEDIUM))
                }
                item {
                    Spacer(Modifier.height(1.dp))
                }
                item {
                    ChangesBox(displayCommit)
                }
                item {
                    Spacer(Modifier.height(1.dp))
                }
                item {
                    HorizontalDivider(color = Theme.outline)
                }
                item {
                    Spacer(Modifier.height(1.dp))
                }
                items(ordered,{it.filename}) { modifications ->
                    RenderModifications(modifications, displayCommit)
                }
                item {
                    Spacer(Modifier.height(innerPadding.calculateBottomPadding()))
                }
            }
        }
    }
}