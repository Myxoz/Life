package com.myxoz.life.vsc.commits

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.myxoz.life.lifecore.GitHub
import com.myxoz.life.lifecore.android.openLink
import com.myxoz.life.lifeui.modifiers.rippleClick
import com.myxoz.life.lifeui.providers.Theme
import com.myxoz.life.lifeui.theme.FontSize
import com.myxoz.life.lifeui.theme.OldColors
import com.myxoz.life.lifeui.theme.TypoStyle
import com.myxoz.life.presentation.R
import com.myxoz.life.storage.api.helper.CommitModification
import com.myxoz.life.storage.api.syncables.CommitSyncable

@Composable
internal fun RenderModifications(modification: CommitModification, commit: CommitSyncable) {
    val context = LocalContext.current
    Row(
        Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .background(Theme.surfaceContainer, RoundedCornerShape(25.dp))
        ,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            Modifier
                .weight(1f)
                .padding(vertical = 10.dp)
        ) {
            Text(
                modification.filename,
                Modifier
                    .padding(start = 10.dp, end = 5.dp)
                ,
                style = TypoStyle(Theme.primary, FontSize.MEDIUM)
            )
            Spacer(Modifier.height(10.dp))
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Min)
                    .weight(1f)
                ,
                verticalAlignment = Alignment.CenterVertically
            ) {
                AddDelItem("Additions", modification.additions, OldColors.Commits.ADDITION)
                VerticalDivider(Modifier.padding(vertical = 5.dp), color = Theme.outlineVariant)
                AddDelItem("Deletions", modification.deletions, OldColors.Commits.DELETION)
                VerticalDivider(Modifier.padding(vertical = 5.dp), color = Theme.outlineVariant)
                AddDelItem("Changes", modification.changes, OldColors.Commits.CHANGE)
            }
        }
        VerticalDivider(Modifier.padding(vertical = 5.dp), color = Theme.outline)
        Icon(
            painterResource(R.drawable.github),
            "Github File",
            Modifier
                .clip(CircleShape)
                .rippleClick{
                    openLink(context, GitHub.generateLinkForFileOfCommit(commit, modification))
                }
                .padding(20.dp)
                .size(30.dp)
            ,
            tint = OldColors.GITHUB
        )
    }
}